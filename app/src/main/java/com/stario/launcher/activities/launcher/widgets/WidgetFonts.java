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

import androidx.core.content.res.ResourcesCompat;

import com.stario.launcher.R;

final class WidgetFonts {
    private WidgetFonts() {
    }

    static Typeface googleSans(Context context, int weight) {
        int fallbackResource = weight >= 700 ? R.font.dm_sans_bold
                : weight >= 600 ? R.font.dm_sans_semi_bold
                : weight >= 500 ? R.font.dm_sans_medium
                : R.font.dm_sans_regular;
        String family = weight == 500 ? "google-sans-medium" : "google-sans";
        return systemTypeface(context, family, weight >= 600 ? Typeface.BOLD : Typeface.NORMAL,
                fallbackResource);
    }

    static Typeface googleSansDisplay(Context context) {
        return systemTypeface(context, "google-sans-display", Typeface.BOLD,
                R.font.dm_sans_bold);
    }

    private static Typeface systemTypeface(Context context, String family, int style,
                                            int fallbackResource) {
        Typeface requested = Typeface.create(family, style);
        if (!requested.equals(Typeface.create("sans-serif", style))) {
            return requested;
        }
        Typeface fallback = ResourcesCompat.getFont(context, fallbackResource);
        return fallback != null ? fallback : Typeface.create("sans-serif", style);
    }
}
