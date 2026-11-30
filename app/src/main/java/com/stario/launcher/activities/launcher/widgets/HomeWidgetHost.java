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
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.stario.launcher.Stario;
import com.stario.launcher.activities.launcher.widgets.glance.extensions.media.Media;
import com.stario.launcher.themes.ThemedActivity;
import com.stario.launcher.ui.common.grid.DraggableGridItem;
import com.stario.launcher.ui.common.grid.DynamicGridLayout;
import com.stario.launcher.ui.utils.animation.Animation;

import java.util.ArrayList;
import java.util.List;

public class HomeWidgetHost {
    private final ThemedActivity activity;
    private final HomeWidgetStore store;
    private final HomeWidgetRegistry registry;
    private final List<DraggableGridItem> gridItems = new ArrayList<>();
    private final List<GreetingWidgetView> greetingWidgets = new ArrayList<>();
    private final List<TimeWidgetView> timeWidgets = new ArrayList<>();
    private final List<BatteryWidgetView> batteryWidgets = new ArrayList<>();
    private final List<DraggableGridItem> clockGridItems = new ArrayList<>();
    private final SharedPreferences settingsPreferences;
    private final SharedPreferences.OnSharedPreferenceChangeListener preferenceListener;
    private final Media media = new Media();
    private final Media.WidgetListener mediaWidgetListener;
    private DraggableGridItem musicGridItem;
    private MusicWidgetView musicWidgetView;
    private boolean started;

    public HomeWidgetHost(@NonNull ThemedActivity activity) {
        this.activity = activity;
        this.store = new HomeWidgetStore((Stario) activity.getApplicationContext());
        this.registry = new HomeWidgetRegistry();
        this.settingsPreferences = activity.getApplicationContext().getSettings();
        this.preferenceListener = (preferences, key) -> {
            if (ClockWidget.CLOCK_WIDGET_KEY.equals(key) ||
                    Media.PREFERENCE_ENTRY.equals(key)) {
                updatePreferenceVisibility();
            }
        };
        this.mediaWidgetListener = track -> {
            if (musicWidgetView == null || musicGridItem == null) {
                return;
            }
            if (!settingsPreferences.getBoolean(Media.PREFERENCE_ENTRY, false)) {
                musicWidgetView.setTrack(null);
                musicGridItem.setVisibility(View.GONE);
                return;
            }
            musicWidgetView.setTrack(track);
            animateMusicWidget(track != null);
        };
    }

    public void attach(@NonNull DynamicGridLayout container) {
        if (!gridItems.isEmpty()) {
            return;
        }

        for (HomeWidget widget : store.load()) {
            DraggableGridItem item = new DraggableGridItem(activity);
            String layoutId = "home.card.v2." + widget.id;
            item.itemId = layoutId;
            View renderedWidget = registry.render(activity, widget);
            if (renderedWidget instanceof GreetingWidgetView) {
                greetingWidgets.add((GreetingWidgetView) renderedWidget);
            } else if (renderedWidget instanceof WidgetCard) {
                View content = ((WidgetCard) renderedWidget).getChildAt(0);
                if (content instanceof TimeWidgetView) {
                    timeWidgets.add((TimeWidgetView) content);
                    clockGridItems.add(item);
                } else if (content instanceof BatteryWidgetView) {
                    batteryWidgets.add((BatteryWidgetView) content);
                    clockGridItems.add(item);
                } else if (content instanceof MusicWidgetView) {
                    musicWidgetView = (MusicWidgetView) content;
                    musicWidgetView.setPlaybackAction(media::togglePlayback);
                    item.setVisibility(View.GONE);
                }
            }
            item.addView(renderedWidget, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            HomeWidget.Size size = widget.size;
            DynamicGridLayout.ItemLayoutData layoutData = new DynamicGridLayout.ItemLayoutData(
                    layoutId, widget.position.column, widget.position.row, size.width, size.height);
            layoutData.minColSpan = size.width;
            layoutData.maxColSpan = size.width;
            layoutData.minRowSpan = size.height;
            layoutData.maxRowSpan = size.height;

            container.addItem(item, layoutData);
            if (item.getParent() == container) {
                gridItems.add(item);
                if (widget.type == HomeWidget.Type.MUSIC) {
                    musicGridItem = item;
                }
            }
        }

        if (musicGridItem != null) {
            media.addWidgetListener(mediaWidgetListener);
        }
        settingsPreferences.registerOnSharedPreferenceChangeListener(preferenceListener);
        updatePreferenceVisibility();
    }

    public void onStart() {
        started = true;
        updatePreferenceVisibility();
        for (GreetingWidgetView greetingWidget : greetingWidgets) {
            greetingWidget.update();
        }
    }

    public void onStop() {
        started = false;
        media.stopWidgetTracking();
        for (TimeWidgetView timeWidget : timeWidgets) {
            timeWidget.stop();
        }
        for (BatteryWidgetView batteryWidget : batteryWidgets) {
            batteryWidget.stop();
        }
    }

    private void updatePreferenceVisibility() {
        boolean clockEnabled = settingsPreferences.getBoolean(
                ClockWidget.CLOCK_WIDGET_KEY, true);
        for (DraggableGridItem item : clockGridItems) {
            item.setVisibility(clockEnabled ? View.VISIBLE : View.GONE);
        }
        if (started) {
            for (TimeWidgetView timeWidget : timeWidgets) {
                if (clockEnabled) {
                    timeWidget.start();
                } else {
                    timeWidget.stop();
                }
            }
            for (BatteryWidgetView batteryWidget : batteryWidgets) {
                if (clockEnabled) {
                    batteryWidget.start();
                } else {
                    batteryWidget.stop();
                }
            }
        }

        boolean mediaEnabled = settingsPreferences.getBoolean(Media.PREFERENCE_ENTRY, false);
        if (musicGridItem != null) {
            if (!mediaEnabled) {
                musicWidgetView.setTrack(null);
                musicGridItem.setVisibility(View.GONE);
                media.stopWidgetTracking();
            } else if (started) {
                media.startWidgetTracking(activity);
            }
        }
    }

    public void detach(@NonNull DynamicGridLayout container) {
        onStop();
        settingsPreferences.unregisterOnSharedPreferenceChangeListener(preferenceListener);
        media.removeWidgetListener(mediaWidgetListener);
        for (DraggableGridItem item : gridItems) {
            if (item.getParent() == container) {
                container.removeItem(item);
            }
        }
        gridItems.clear();
        greetingWidgets.clear();
        timeWidgets.clear();
        batteryWidgets.clear();
        clockGridItems.clear();
        musicGridItem = null;
        musicWidgetView = null;
    }

    private void animateMusicWidget(boolean visible) {
        if (visible) {
            musicGridItem.animate().cancel();
            if (musicGridItem.getVisibility() != View.VISIBLE) {
                musicGridItem.setVisibility(View.VISIBLE);
                musicGridItem.setAlpha(0f);
                musicGridItem.setScaleY(0.96f);
            }
            musicGridItem.animate().alpha(1f).scaleY(1f)
                    .setDuration(Animation.SHORT.getDuration()).start();
        } else if (musicGridItem.getVisibility() == View.VISIBLE) {
            musicGridItem.animate().cancel();
            musicGridItem.animate().alpha(0f).scaleY(0.96f)
                    .setDuration(Animation.SHORT.getDuration())
                    .withEndAction(() -> {
                        if (musicWidgetView != null && !musicWidgetView.hasTrack()) {
                            musicGridItem.setVisibility(View.GONE);
                        }
                    }).start();
        }
    }
}
