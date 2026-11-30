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
import com.stario.launcher.sheet.widgets.WidgetSize;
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
            validate(widgets);
            return new ArrayList<>(widgets);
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
        widgets.add(new HomeWidget("home.time", HomeWidget.Type.TIME, WidgetSize.SMALL,
                new HomeWidget.Position(0, 1)));
        widgets.add(new HomeWidget("home.battery", HomeWidget.Type.BATTERY, WidgetSize.SMALL,
                new HomeWidget.Position(1, 1)));
        widgets.add(new HomeWidget("home.music", HomeWidget.Type.MUSIC, WidgetSize.MEDIUM,
                new HomeWidget.Position(0, 2)));
        return widgets;
    }
}
