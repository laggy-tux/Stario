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

import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.stario.launcher.Stario;
import com.stario.launcher.sheet.widgets.WidgetSize;
import com.stario.launcher.themes.ThemedActivity;
import com.stario.launcher.ui.common.grid.DraggableGridItem;
import com.stario.launcher.ui.common.grid.DynamicGridLayout;

import java.util.ArrayList;
import java.util.List;

public class HomeWidgetHost {
    private final ThemedActivity activity;
    private final HomeWidgetStore store;
    private final HomeWidgetRegistry registry;
    private final List<DraggableGridItem> gridItems = new ArrayList<>();
    private final List<TimeWidgetView> timeWidgets = new ArrayList<>();
    private final List<BatteryWidgetView> batteryWidgets = new ArrayList<>();

    public HomeWidgetHost(@NonNull ThemedActivity activity) {
        this.activity = activity;
        this.store = new HomeWidgetStore((Stario) activity.getApplicationContext());
        this.registry = new HomeWidgetRegistry();
    }

    public void attach(@NonNull DynamicGridLayout container) {
        if (!gridItems.isEmpty()) {
            return;
        }

        for (HomeWidget widget : store.load()) {
            DraggableGridItem item = new DraggableGridItem(activity);
            item.itemId = widget.id;
            WidgetCard card = registry.render(activity, widget);
            if (card.getChildAt(0) instanceof TimeWidgetView) {
                timeWidgets.add((TimeWidgetView) card.getChildAt(0));
            } else if (card.getChildAt(0) instanceof BatteryWidgetView) {
                batteryWidgets.add((BatteryWidgetView) card.getChildAt(0));
            }
            item.addView(card, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            WidgetSize size = widget.size;
            DynamicGridLayout.ItemLayoutData layoutData = new DynamicGridLayout.ItemLayoutData(
                    widget.id, widget.position.column, widget.position.row, size.width, size.height);
            layoutData.minColSpan = size.width;
            layoutData.maxColSpan = size.width;
            layoutData.minRowSpan = size.height;
            layoutData.maxRowSpan = size.height;

            container.addItem(item, layoutData);
            if (item.getParent() == container) {
                gridItems.add(item);
            }
        }
    }

    public void onStart() {
        for (TimeWidgetView timeWidget : timeWidgets) {
            timeWidget.start();
        }
        for (BatteryWidgetView batteryWidget : batteryWidgets) {
            batteryWidget.start();
        }
    }

    public void onStop() {
        for (TimeWidgetView timeWidget : timeWidgets) {
            timeWidget.stop();
        }
        for (BatteryWidgetView batteryWidget : batteryWidgets) {
            batteryWidget.stop();
        }
    }

    public void detach(@NonNull DynamicGridLayout container) {
        onStop();
        for (DraggableGridItem item : gridItems) {
            if (item.getParent() == container) {
                container.removeItem(item);
            }
        }
        gridItems.clear();
        timeWidgets.clear();
        batteryWidgets.clear();
    }
}
