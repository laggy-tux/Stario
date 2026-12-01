/*
 * Copyright (C) 2026 Răzvan Albu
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

package com.stario.launcher.activities.launcher.widgets;

import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.gson.reflect.TypeToken;
import com.stario.launcher.Stario;
import com.stario.launcher.preferences.Entry;
import com.stario.launcher.utils.Utils;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HomeWidgetStore {
    private static final String TAG = "HomeWidgetStore";
    private static final String LAYOUT_KEY = "layout";
    private static final Type WIDGET_LIST_TYPE = new TypeToken<List<HomeWidget>>() {
    }.getType();

    private final SharedPreferences preferences;

    public HomeWidgetStore(@NonNull Stario context) {
        preferences = context.getSharedPreferences(Entry.WIDGETS, "HOME_CARDS");
    }

    @NonNull
    public synchronized List<HomeWidget> load() {
        String serialized = preferences.getString(LAYOUT_KEY, null);
        if (serialized == null) {
            List<HomeWidget> defaults = createDefaultLayout();
            save(defaults);
            return defaults;
        }

        try {
            List<HomeWidget> widgets = Utils.getGsonInstance().fromJson(serialized, WIDGET_LIST_TYPE);
            if (widgets == null) {
                throw new IllegalArgumentException("Home widget layout cannot be null.");
            }

            List<HomeWidget> result = new ArrayList<>();
            boolean removedLegacyMusic = false;
            for (HomeWidget widget : widgets) {
                if (widget != null && widget.type == null && "home.music".equals(widget.id)) {
                    removedLegacyMusic = true;
                    continue;
                }
                result.add(widget);
            }

            validate(result);
            boolean hasGreeting = result.stream()
                    .anyMatch(widget -> widget.type == HomeWidget.Type.GREETING);
            boolean needsLayoutMigration = removedLegacyMusic || !hasGreeting || result.stream().anyMatch(widget ->
                    widget.type == HomeWidget.Type.TIME && widget.size != HomeWidget.Size.SQUARE ||
                            widget.type == HomeWidget.Type.BATTERY && widget.size != HomeWidget.Size.SQUARE ||
                            widget.type == HomeWidget.Type.GREETING && widget.size != HomeWidget.Size.HEADER);
            if (needsLayoutMigration) {
                for (HomeWidget widget : result) {
                    switch (widget.type) {
                        case TIME:
                            widget.size = HomeWidget.Size.SQUARE;
                            widget.position = new HomeWidget.Position(0, 1);
                            break;
                        case BATTERY:
                            widget.size = HomeWidget.Size.SQUARE;
                            widget.position = new HomeWidget.Position(2, 1);
                            break;
                        case GREETING:
                            widget.size = HomeWidget.Size.HEADER;
                            widget.position = new HomeWidget.Position(0, 0);
                            break;
                    }
                }
                if (!hasGreeting) {
                    result.add(0, new HomeWidget("home.greeting", HomeWidget.Type.GREETING,
                            HomeWidget.Size.HEADER, new HomeWidget.Position(0, 0)));
                }
                save(result);
            }
            return result;
        } catch (RuntimeException exception) {
            Log.e(TAG, "Could not read the home widget layout; restoring the default layout.", exception);
            List<HomeWidget> defaults = createDefaultLayout();
            save(defaults);
            return defaults;
        }
    }

    public synchronized void save(@NonNull List<HomeWidget> widgets) {
        validate(widgets);
        preferences.edit().putString(LAYOUT_KEY, Utils.getGsonInstance().toJson(widgets)).apply();
    }

    private static void validate(List<HomeWidget> widgets) {
        if (widgets == null) {
            throw new IllegalArgumentException("Home widget layout cannot be null.");
        }

        Set<String> ids = new HashSet<>();
        for (HomeWidget widget : widgets) {
            if (widget == null || !widget.isValid() || !ids.add(widget.id)) {
                throw new IllegalArgumentException("Home widget layout contains an invalid or duplicate item.");
            }
        }
    }

    @NonNull
    private static List<HomeWidget> createDefaultLayout() {
        List<HomeWidget> widgets = new ArrayList<>();
        widgets.add(new HomeWidget("home.greeting", HomeWidget.Type.GREETING, HomeWidget.Size.HEADER,
                new HomeWidget.Position(0, 0)));
        widgets.add(new HomeWidget("home.time", HomeWidget.Type.TIME, HomeWidget.Size.SQUARE,
                new HomeWidget.Position(0, 1)));
        widgets.add(new HomeWidget("home.battery", HomeWidget.Type.BATTERY, HomeWidget.Size.SQUARE,
                new HomeWidget.Position(2, 1)));
        return widgets;
    }
}
