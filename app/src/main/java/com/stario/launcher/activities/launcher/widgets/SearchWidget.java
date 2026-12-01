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

import android.app.ActivityOptions;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.ImageView;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.stario.launcher.R;
import com.stario.launcher.activities.settings.Settings;
import com.stario.launcher.preferences.Vibrations;
import com.stario.launcher.sheet.SheetsFocusController;
import com.stario.launcher.sheet.drawer.dialog.ApplicationsDialog;
import com.stario.launcher.sheet.drawer.search.SearchEngine;
import com.stario.launcher.themes.ThemedActivity;
import com.stario.launcher.ui.utils.UiUtils;

public class SearchWidget {
    public static final String SEARCH_WIDGET_KEY = "com.stario.HOMESCREEN_SEARCH_WIDGET_VISIBLE";

    private final SharedPreferences preferences;
    private final ThemedActivity activity;

    private SharedPreferences.OnSharedPreferenceChangeListener listener;
    private View searchWidgetView;

    public SearchWidget(ThemedActivity activity) {
        this.activity = activity;
        this.preferences = activity.getApplicationContext().getSettings();
    }

    public void attach(View searchWidgetContainer) {
        this.searchWidgetView = searchWidgetContainer;
        if (searchWidgetView == null) {
            return;
        }

        ImageView searchEngineIcon = searchWidgetView.findViewById(R.id.search_engine);
        if (searchEngineIcon != null) {
            SearchEngine engine = SearchEngine.getEngine(activity.getApplicationContext());
            if (engine != null) {
                searchEngineIcon.setImageDrawable(engine.getDrawable(activity));
            }
        }

        View settingsButton = searchWidgetView.findViewById(R.id.settings_container);
        if (settingsButton == null) {
            settingsButton = searchWidgetView.findViewById(R.id.settings);
        }
        if (settingsButton != null) {
            settingsButton.setOnClickListener(v -> {
                Vibrations.getInstance().vibrate();

                Intent intent = new Intent(activity, Settings.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);

                activity.startActivity(intent,
                        ActivityOptions.makeSceneTransitionAnimation(activity).toBundle());
            });
        }

        View queryView = searchWidgetView.findViewById(R.id.query);
        if (queryView != null) {
            queryView.setOnTouchListener(SheetsFocusController.createClickTouchListener(
                    view1 -> {
                        Vibrations.getInstance().vibrate();

                        //noinspection deprecation
                        LocalBroadcastManager.getInstance(activity)
                                .sendBroadcastSync(new Intent(ApplicationsDialog.INTENT_LAUNCH_SEARCH));
                    }));
        }

        listener = (sharedPreferences, key) -> {
            if (SEARCH_WIDGET_KEY.equals(key)) {
                updateVisibility(sharedPreferences.getBoolean(SEARCH_WIDGET_KEY, true));
            }
        };
        preferences.registerOnSharedPreferenceChangeListener(listener);

        updateVisibility(preferences.getBoolean(SEARCH_WIDGET_KEY, true));
    }

    private void updateVisibility(boolean shouldBeVisible) {
        UiUtils.post(() -> {
            if (searchWidgetView != null) {
                searchWidgetView.setVisibility(shouldBeVisible ? View.VISIBLE : View.GONE);
            }
        });
    }

    public void detach() {
        if (listener != null) {
            preferences.unregisterOnSharedPreferenceChangeListener(listener);
        }
    }
}
