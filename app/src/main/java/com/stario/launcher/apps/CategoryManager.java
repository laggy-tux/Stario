/*
 * Copyright (C) 2025 Răzvan Albu
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>
 */

package com.stario.launcher.apps;

import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.os.UserHandle;
import android.util.Log;

import androidx.annotation.NonNull;

import com.stario.launcher.R;
import com.stario.launcher.Stario;
import com.stario.launcher.apps.interfaces.LauncherApplicationListener;
import com.stario.launcher.apps.interfaces.LauncherProfileListener;
import com.stario.launcher.preferences.Entry;
import com.stario.launcher.ui.utils.UiUtils;
import com.stario.launcher.utils.Utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CategoryManager {
    private static final HashMap<Integer, Integer> DEFAULT_CATEGORIES = new HashMap<>() {{
        putIfAbsent(MANAGED_CATEGORY, R.string.managed);
        putIfAbsent(NO_CATEGORY, R.string.unsorted);
        putIfAbsent(0, R.string.games);
        putIfAbsent(1, R.string.audio);
        putIfAbsent(2, R.string.video);
        putIfAbsent(3, R.string.images);
        putIfAbsent(4, R.string.social);
        putIfAbsent(5, R.string.news);
        putIfAbsent(6, R.string.maps);
        putIfAbsent(7, R.string.productivity);
        putIfAbsent(8, R.string.accessibility);
        putIfAbsent(9, R.string.finance);
        putIfAbsent(10, R.string.health);
        putIfAbsent(11, R.string.personalization);
        putIfAbsent(12, R.string.sports);
    }};
    private static final int NO_CATEGORY = -1;
    private static final int MANAGED_CATEGORY = -2;
    private static CategoryManager instance = null;

    private final Map<UserHandle, LauncherApplicationListener> profileListeners;
    private final HashMap<String, String> resolvedCategoryResources;
    private final CategoryMappings.Comparator<Category> comparator;
    private final List<CategoryListener> categoryListeners;
    private final SharedPreferences customCategoryNames;
    private final SharedPreferences remappedCategories;
    private final List<Category> categories;

    private CategoryManager(@NonNull Stario stario) {
        this.categories = Collections.synchronizedList(new ArrayList<>());
        this.remappedCategories = stario.getSharedPreferences(Entry.CATEGORIES);
        this.customCategoryNames = stario.getSharedPreferences(Entry.CATEGORY_NAMES);
        this.resolvedCategoryResources = new HashMap<>();
        this.profileListeners = new HashMap<>();
        this.categoryListeners = new ArrayList<>();

        CategoryMappings.from(stario);
        comparator = CategoryMappings.getCategoryComparator();

        for (ProfileApplicationManager manager : ProfileManager.getInstance().getProfiles()) {
            registerProfile(manager);
        }

        ProfileManager.getInstance()
                .addLauncherProfileListener(new LauncherProfileListener() {
                    @Override
                    public void onInserted(UserHandle handle) {
                        ProfileApplicationManager manager = ProfileManager
                                .getInstance().getProfile(handle);

                        if (manager != null) {
                            registerProfile(manager);
                        }
                    }

                    @Override
                    public void onRemoved(UserHandle handle) {
                        unregisterProfile(handle);
                    }
                });
    }

    public static CategoryManager from(Stario stario) {
        if (instance == null) {
            instance = new CategoryManager(stario);
        }

        DEFAULT_CATEGORIES.forEach((id, resource) ->
                instance.resolvedCategoryResources.put(Utils.intToUUID(id).toString(),
                        stario.getResources().getString(resource))
        );

        return instance;
    }

    public static CategoryManager getInstance() {
        if (instance == null) {
            throw new RuntimeException("Applications not initialized.");
        }

        return instance;
    }

    private void registerProfile(ProfileApplicationManager manager) {
        LauncherApplicationListener listener = new LauncherApplicationListener() {
            @Override
            public void onUpdated(LauncherApplication application) {
                for (Category category : categories) {
                    if (category.applications.contains(application)) {
                        for (Category.CategoryItemListener itemListener : category.listeners) {
                            itemListener.onUpdated(application);
                        }
                    }
                }
            }
        };

        manager.addApplicationListener(listener);
        profileListeners.put(manager.handle, listener);
    }

    private void unregisterProfile(UserHandle handle) {
        LauncherApplicationListener listener = profileListeners.remove(handle);
        ProfileApplicationManager manager = ProfileManager.getInstance().getProfile(handle);

        if (manager != null && listener != null) {
            manager.removeApplicationListener(listener);
        }
    }

    public void addOnReadyListener(CategoryManager.OnLoadReadyListener readyListener) {
        if (isReady()) {
            readyListener.onReady();

            return;
        }

        for (ProfileApplicationManager manager : ProfileManager.getInstance().getProfiles()) {
            manager.addOnReadyListener(m -> {
                if (isReady()) {
                    readyListener.onReady();
                }
            });
        }
    }

    public boolean isReady() {
        for (ProfileApplicationManager manager : ProfileManager.getInstance().getProfiles()) {
            if (!manager.isReady()) {
                return false;
            }
        }

        return true;
    }

    public Category get(int index) {
        return categories.get(index);
    }

    public Category get(UUID identifier) {
        for (Category category : categories) {
            if (category.identifier.equals(identifier)) {
                return category;
            }
        }

        return null;
    }

    public UUID getIdentifier(String name) {
        return getIdentifier(name, false);
    }

    public UUID getIdentifier(String name, boolean includeDefaults) {
        if (name == null) {
            return null;
        }

        ArrayList<UUID> testedDefaults = new ArrayList<>();

        for (Category category : categories) {
            String categoryName = getCategoryName(category.identifier);

            if (categoryName != null && categoryName.equalsIgnoreCase(name)) {
                return category.identifier;
            }

            if (resolvedCategoryResources.containsKey(category.identifier.toString())) {
                testedDefaults.add(category.identifier);
            }
        }

        if (includeDefaults) {
            for (Map.Entry<String, String> tester : resolvedCategoryResources.entrySet()) {
                if (tester.getValue().equalsIgnoreCase(name) &&
                        !testedDefaults.contains(UUID.fromString(tester.getKey()))) {

                    return UUID.fromString(tester.getKey());
                }
            }
        }

        return null;
    }

    public String getCategoryName(UUID identifier) {
        String name = customCategoryNames.getString(identifier.toString(), null);

        if (name == null) {
            name = resolvedCategoryResources.get(identifier.toString());
        }

        return name;
    }

    private int indexOf(UUID identifier) {
        for (int index = 0; index < size(); index++) {
            if (get(index).identifier.equals(identifier)) {
                return index;
            }
        }

        return NO_CATEGORY;
    }

    public int indexOf(Category category) {
        return categories.indexOf(category);
    }

    public List<Category> getAll() {
        return Collections.unmodifiableList(categories);
    }

    public String getSuggestion(String input) {
        if (input == null) {
            return null;
        }

        for (String tester : resolvedCategoryResources.values()) {
            if (tester.toLowerCase().startsWith(input.toLowerCase())) {
                return tester;
            }
        }

        for (Category category : categories) {
            String name = getCategoryName(category.identifier);

            if (name != null && name.toLowerCase().startsWith(input.toLowerCase())) {
                return name;
            }
        }

        return null;
    }

    private String getRemappedCategoryKey(@NonNull ApplicationInfo info, @NonNull UserHandle handle) {
        return handle.equals(ProfileManager.getOwner()) ?
                info.packageName : info.packageName + ":" + handle.hashCode();
    }

    public @NonNull UUID getCategoryIdentifier(@NonNull ApplicationInfo applicationInfo, @NonNull UserHandle handle) {
        String key = getRemappedCategoryKey(applicationInfo, handle);

        if (remappedCategories.contains(key)) {
            String identifier = remappedCategories.getString(key, null);

            try {
                return UUID.fromString(identifier);
            } catch (IllegalArgumentException exception) {
                remappedCategories.edit()
                        .remove(key)
                        .apply();
            }
        }

        if (!handle.equals(ProfileManager.getOwner())) {
            return Utils.intToUUID(MANAGED_CATEGORY);
        }

        return Utils.intToUUID(applicationInfo.category);
    }

    public int size() {
        return categories.size();
    }

    private synchronized int addCategory(UUID identifier) {
        Category categoryToAdd = new Category(identifier);

        int left = 0;
        int right = size() - 1;

        while (left <= right) {
            int middle = (left + right) / 2;

            Category categoryAtMiddle = get(middle);
            int compareValue = comparator.compare(categoryAtMiddle, categoryToAdd);

            if (compareValue < 0) {
                left = middle + 1;
            } else if (compareValue > 0) {
                right = middle - 1;
            } else {
                return middle;
            }
        }

        categories.add(left, categoryToAdd);

        for (CategoryListener listener : categoryListeners) {
            listener.onCreated(categoryToAdd);
        }

        return left;
    }

    public UUID addCustomCategory(String name) {
        UUID identifier = getIdentifier(name, true);
        if (identifier == null) {
            identifier = UUID.randomUUID();

            customCategoryNames.edit()
                    .putString(identifier.toString(), name).apply();
        } else {
            if (indexOf(identifier) == NO_CATEGORY) {
                addCategory(identifier);
            }
        }

        return identifier;
    }

    public void updateCategory(LauncherApplication application, UUID uuid) {
        if (uuid == null || application.getCategory().equals(uuid)) {
            return;
        }

        remappedCategories.edit()
                .putString(getRemappedCategoryKey(application.info, application.handle), uuid.toString())
                .apply();

        UUID category = getCategoryIdentifier(application.info, application.handle);

        if (!application.category.equals(category)) {
            removeApplication(application);
            application.category = category;
            addApplication(application);
        }
    }

    public void updateCategory(UUID categoryIdentifier, String text) {
        if (getIdentifier(text, true) != null) {
            return;
        }

        customCategoryNames.edit()
                .putString(categoryIdentifier.toString(), text)
                .apply();

        for (CategoryListener listener : categoryListeners) {
            listener.onChanged(get(categoryIdentifier));
        }
    }

    public synchronized void addApplication(LauncherApplication application) {
        ProfileApplicationManager manager =
                ProfileManager.getInstance()
                        .getProfile(application.getProfile());

        if (manager != null && manager.isVisibleToUser(application)) {
            UiUtils.post(() -> {
                int index = indexOf(application.getCategory());

                if (index == NO_CATEGORY) {
                    index = addCategory(application.getCategory());
                }

                Category category = get(index);
                category.addApplication(application);
            });
        }
    }

    public synchronized void removeApplication(LauncherApplication application) {
        int index = indexOf(application.getCategory());

        if (index != NO_CATEGORY) {
            UiUtils.post(() -> {
                Category category = get(index);
                category.removeApplication(application);

                if (category.getSize() == 0) {
                    for (CategoryListener listener : categoryListeners) {
                        listener.onPrepareRemoval(category);
                    }

                    category.clearListeners();
                    categories.remove(index);

                    for (CategoryListener listener : categoryListeners) {
                        listener.onRemoved(category);
                    }
                }
            });
        }
    }

    public void swap(int index1, int index2) {
        Collections.swap(categories, index1, index2);

        comparator.updatePermutation();
    }

    public String exportCategoryLayoutJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("version", 1);

            JSONArray categoriesArray = new JSONArray();

            List<Category> allCategories = getAll();
            for (Category category : allCategories) {
                JSONObject categoryObj = new JSONObject();
                categoryObj.put("id", category.identifier.toString());

                String name = getCategoryName(category.identifier);
                if (name != null) {
                    categoryObj.put("name", name);
                }

                JSONArray appsArray = new JSONArray();
                List<LauncherApplication> apps = category.getAll();
                for (LauncherApplication app : apps) {
                    if (app == LauncherApplication.FALLBACK_APP) {
                        continue;
                    }
                    JSONObject appObj = new JSONObject();
                    appObj.put("packageName", app.getInfo().packageName);

                    String key = getRemappedCategoryKey(app.getInfo(), app.getProfile());
                    appObj.put("key", key);

                    appsArray.put(appObj);
                }

                categoryObj.put("apps", appsArray);
                categoriesArray.put(categoryObj);
            }

            root.put("categories", categoriesArray);
            return root.toString(2);
        } catch (JSONException e) {
            Log.e("CategoryManager", "Error generating layout JSON", e);
            return "";
        }
    }

    public synchronized boolean importCategoryLayoutJson(String json) {
        if (json == null || json.isEmpty()) {
            return false;
        }

        try {
            JSONObject root = new JSONObject(json);
            if (!root.has("categories")) {
                return false;
            }

            JSONArray categoriesArray = root.getJSONArray("categories");

            Map<String, LauncherApplication> appMapByKey = new HashMap<>();
            Map<String, LauncherApplication> appMapByPackage = new HashMap<>();
            Set<LauncherApplication> allInstalledApps = new HashSet<>();

            for (ProfileApplicationManager profileManager : ProfileManager.getInstance().getProfiles()) {
                for (LauncherApplication app : profileManager.getAllApplications()) {
                    allInstalledApps.add(app);
                    String key = getRemappedCategoryKey(app.getInfo(), app.getProfile());
                    appMapByKey.put(key, app);
                    appMapByPackage.put(app.getInfo().packageName, app);
                }
            }

            Set<LauncherApplication> assignedApps = new HashSet<>();
            List<Category> newCategoryList = new ArrayList<>();
            Map<UUID, String> newCustomNames = new HashMap<>();

            SharedPreferences.Editor remappedEditor = remappedCategories.edit();

            for (int i = 0; i < categoriesArray.length(); i++) {
                JSONObject catObj = categoriesArray.getJSONObject(i);
                String idStr = catObj.has("id") ? catObj.getString("id") : null;
                String nameStr = catObj.has("name") ? catObj.getString("name") : null;

                UUID catUuid = null;
                if (idStr != null) {
                    try {
                        catUuid = UUID.fromString(idStr);
                    } catch (IllegalArgumentException ignored) {
                    }
                }

                if (catUuid == null && nameStr != null) {
                    catUuid = getIdentifier(nameStr, true);
                }
                if (catUuid == null) {
                    catUuid = UUID.randomUUID();
                }

                if (nameStr != null) {
                    newCustomNames.put(catUuid, nameStr);
                }

                Category category = get(catUuid);
                if (category == null) {
                    category = new Category(catUuid);
                }
                category.applications.clear();

                if (catObj.has("apps")) {
                    JSONArray appsArray = catObj.getJSONArray("apps");
                    for (int j = 0; j < appsArray.length(); j++) {
                        JSONObject appObj = appsArray.getJSONObject(j);
                        String pkg = appObj.has("packageName") ? appObj.getString("packageName") : null;
                        String key = appObj.has("key") ? appObj.getString("key") : null;

                        LauncherApplication app = null;
                        if (key != null) {
                            app = appMapByKey.get(key);
                        }
                        if (app == null && pkg != null) {
                            app = appMapByPackage.get(pkg);
                        }

                        if (app != null && !assignedApps.contains(app)) {
                            assignedApps.add(app);
                            String appKey = getRemappedCategoryKey(app.getInfo(), app.getProfile());
                            remappedEditor.putString(appKey, catUuid.toString());
                            app.category = catUuid;
                            category.applications.add(app);
                        }
                    }
                }

                if (category.getSize() > 0 || catObj.has("apps")) {
                    category.updatePermutation();
                    newCategoryList.add(category);
                }
            }

            // Unassigned installed apps -> push to Unsorted Category
            UUID unsortedUuid = Utils.intToUUID(NO_CATEGORY);
            Category unsortedCategory = null;

            for (Category existing : newCategoryList) {
                if (existing.identifier.equals(unsortedUuid)) {
                    unsortedCategory = existing;
                    break;
                }
            }

            for (LauncherApplication app : allInstalledApps) {
                if (!assignedApps.contains(app)) {
                    app.category = unsortedUuid;
                    String appKey = getRemappedCategoryKey(app.getInfo(), app.getProfile());
                    remappedEditor.putString(appKey, unsortedUuid.toString());

                    if (unsortedCategory == null) {
                        unsortedCategory = get(unsortedUuid);
                        if (unsortedCategory == null) {
                            unsortedCategory = new Category(unsortedUuid);
                        }
                        unsortedCategory.applications.clear();
                        newCategoryList.add(unsortedCategory);
                    }

                    if (!unsortedCategory.applications.contains(app)) {
                        unsortedCategory.applications.add(app);
                    }
                }
            }

            if (unsortedCategory != null) {
                unsortedCategory.updatePermutation();
            }

            remappedEditor.apply();

            if (!newCustomNames.isEmpty()) {
                SharedPreferences.Editor nameEditor = customCategoryNames.edit();
                for (Map.Entry<UUID, String> entry : newCustomNames.entrySet()) {
                    nameEditor.putString(entry.getKey().toString(), entry.getValue());
                }
                nameEditor.apply();
            }

            synchronized (categories) {
                categories.clear();
                categories.addAll(newCategoryList);
            }

            comparator.updatePermutation();

            UiUtils.post(() -> {
                for (CategoryListener listener : categoryListeners) {
                    if (listener != null) {
                        listener.onRemoved(null);
                    }
                }
            });

            return true;
        } catch (Exception e) {
            Log.e("CategoryManager", "Error importing layout JSON", e);
            return false;
        }
    }

    public void addOnCategoryUpdateListener(CategoryListener updateListener) {
        if (updateListener != null) {
            categoryListeners.add(updateListener);
        }
    }

    public void removeOnCategoryUpdateListener(CategoryListener updateListener) {
        if (updateListener != null) {
            categoryListeners.remove(updateListener);
        }
    }

    /**
     * These callbacks do not guarantee that will be run on the UI thread
     */
    public interface CategoryListener {
        default void onCreated(Category category) {
        }

        default void onChanged(Category category) {
        }

        /**
         * This will always be called before {@link #onRemoved(Category)}
         */
        default void onPrepareRemoval(Category category) {
        }

        /**
         * This will always be called after {@link #onPrepareRemoval(Category)}
         */
        default void onRemoved(Category category) {
        }
    }

    public interface OnLoadReadyListener {
        void onReady();
    }
}