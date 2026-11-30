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
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import com.stario.launcher.R;

public class WidgetCard extends MaterialCardView {
    public WidgetCard(@NonNull Context context) {
        super(context);

        int padding = getResources().getDimensionPixelSize(R.dimen.home_widget_card_padding);
        setCardBackgroundColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurfaceContainer));
        setRadius(getResources().getDimension(R.dimen.home_widget_card_corner_radius));
        setCardElevation(0f);
        setStrokeWidth(0);
        setUseCompatPadding(false);
        setContentPadding(padding, padding, padding, padding);
        setMinimumHeight(getResources().getDimensionPixelSize(R.dimen.home_widget_card_min_height));
        setClickable(false);
        setFocusable(false);
    }

    public void setContent(@NonNull View content) {
        removeAllViews();
        addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }
}
