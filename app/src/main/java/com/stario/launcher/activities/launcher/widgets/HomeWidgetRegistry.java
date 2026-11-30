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

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.color.MaterialColors;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class HomeWidgetRegistry {
    private final Map<HomeWidget.Type, Renderer> renderers =
            new EnumMap<>(HomeWidget.Type.class);

    public HomeWidgetRegistry() {
        register(HomeWidget.Type.TIME, (context, widget) -> new TimeWidgetView(context));
        register(HomeWidget.Type.BATTERY, (context, widget) ->
                createPlaceholder(context, "BAT", "Battery widget"));
        register(HomeWidget.Type.MUSIC, (context, widget) ->
                createPlaceholder(context, "MUSIC", "Music widget"));
    }

    public void register(@NonNull HomeWidget.Type type, @NonNull Renderer renderer) {
        renderers.put(Objects.requireNonNull(type), Objects.requireNonNull(renderer));
    }

    @NonNull
    public WidgetCard render(@NonNull Context context, @NonNull HomeWidget widget) {
        Renderer renderer = renderers.get(widget.type);
        if (renderer == null) {
            throw new IllegalArgumentException("No renderer registered for " + widget.type);
        }

        View content = renderer.render(context, widget);
        if (content == null) {
            throw new IllegalStateException("Renderer returned no content for " + widget.type);
        }

        WidgetCard card = new WidgetCard(context);
        if (widget.type == HomeWidget.Type.TIME) {
            int horizontalPadding = context.getResources().getDimensionPixelSize(
                    com.stario.launcher.R.dimen.home_widget_time_card_horizontal_padding);
            int verticalPadding = context.getResources().getDimensionPixelSize(
                    com.stario.launcher.R.dimen.home_widget_card_padding);
            card.setContentPadding(horizontalPadding, verticalPadding,
                    horizontalPadding, verticalPadding);
        }
        card.setContent(content);
        return card;
    }

    private static View createPlaceholder(Context context, String label, String description) {
        TextView placeholder = new TextView(context);
        placeholder.setText(label);
        placeholder.setContentDescription(description);
        placeholder.setGravity(Gravity.CENTER);
        placeholder.setSingleLine(true);
        placeholder.setTextSize(16);
        placeholder.setAutoSizeTextTypeUniformWithConfiguration(
                8, 16, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        placeholder.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        placeholder.setTextColor(MaterialColors.getColor(placeholder, com.google.android.material.R.attr.colorOnSurfaceVariant));
        return placeholder;
    }

    public interface Renderer {
        View render(Context context, HomeWidget widget);
    }
}
