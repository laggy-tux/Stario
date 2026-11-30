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

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.format.DateFormat;
import android.text.style.AbsoluteSizeSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.color.MaterialColors;
import com.stario.launcher.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class TimeWidgetView extends LinearLayout {
    private final TextView timeText;
    private final TextView dayChip;
    private boolean receiverRegistered;

    private final BroadcastReceiver timeChangeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateTime();
        }
    };

    public TimeWidgetView(@NonNull Context context) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);

        timeText = new TextView(context);
        timeText.setGravity(Gravity.CENTER);
        timeText.setSingleLine(true);
        timeText.setIncludeFontPadding(false);
        timeText.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        timeText.setFontFeatureSettings("'tnum'");
        timeText.setTextColor(MaterialColors.getColor(
                timeText, com.google.android.material.R.attr.colorOnSurface));
        timeText.setAutoSizeTextTypeUniformWithConfiguration(
                Math.round(getResources().getDimension(R.dimen.home_widget_time_min_text_size)),
                Math.round(getResources().getDimension(R.dimen.home_widget_time_max_text_size)),
                Math.round(getResources().getDimension(R.dimen.home_widget_time_text_size_step)),
                TypedValue.COMPLEX_UNIT_PX);
        addView(timeText, new LayoutParams(
                LayoutParams.MATCH_PARENT, 0, 1f));

        dayChip = new TextView(context);
        dayChip.setGravity(Gravity.CENTER);
        dayChip.setSingleLine(true);
        dayChip.setIncludeFontPadding(false);
        dayChip.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.home_widget_time_chip_text_size));
        dayChip.setTextColor(MaterialColors.getColor(
                dayChip, com.google.android.material.R.attr.colorOnSurface));
        dayChip.setMinHeight(getResources().getDimensionPixelSize(
                R.dimen.home_widget_time_chip_min_height));
        int horizontalPadding = getResources().getDimensionPixelSize(
                R.dimen.home_widget_time_chip_horizontal_padding);
        int verticalPadding = getResources().getDimensionPixelSize(
                R.dimen.home_widget_time_chip_vertical_padding);
        dayChip.setPadding(horizontalPadding, verticalPadding,
                horizontalPadding, verticalPadding);

        GradientDrawable chipBackground = new GradientDrawable();
        chipBackground.setColor(Color.TRANSPARENT);
        chipBackground.setCornerRadius(getResources().getDimension(
                R.dimen.home_widget_time_chip_corner_radius));
        chipBackground.setStroke(getResources().getDimensionPixelSize(
                        R.dimen.home_widget_time_chip_stroke_width),
                MaterialColors.getColor(dayChip, androidx.appcompat.R.attr.colorPrimary));
        dayChip.setBackground(chipBackground);

        LayoutParams chipLayout = new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        chipLayout.gravity = Gravity.CENTER_HORIZONTAL;
        chipLayout.topMargin = getResources().getDimensionPixelSize(
                R.dimen.home_widget_time_chip_top_margin);
        addView(dayChip, chipLayout);

        updateTime();
    }

    public void start() {
        if (receiverRegistered) {
            return;
        }

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_TIME_TICK);
        filter.addAction(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        filter.addAction(Intent.ACTION_LOCALE_CHANGED);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getContext().registerReceiver(timeChangeReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            getContext().registerReceiver(timeChangeReceiver, filter);
        }
        receiverRegistered = true;
        updateTime();
    }

    public void stop() {
        if (!receiverRegistered) {
            return;
        }

        getContext().unregisterReceiver(timeChangeReceiver);
        receiverRegistered = false;
    }

    private void updateTime() {
        Locale locale = getResources().getConfiguration().getLocales().get(0);
        boolean is24Hour = DateFormat.is24HourFormat(getContext());
        String skeleton = is24Hour ? "Hm" : "hm";
        String timePattern = DateFormat.getBestDateTimePattern(locale, skeleton);
        Date now = new Date();
        String formattedTime = new SimpleDateFormat(timePattern, locale).format(now);
        String displayTime;
        String period = null;

        if (is24Hour) {
            displayTime = formattedTime;
        } else {
            String periodText = new SimpleDateFormat("a", locale).format(now);
            int periodIndex = formattedTime.indexOf(periodText);
            if (periodIndex >= 0) {
                StringBuilder timeWithoutPeriod = new StringBuilder(formattedTime);
                timeWithoutPeriod.delete(periodIndex, periodIndex + periodText.length());
                displayTime = timeWithoutPeriod.toString().trim();
                period = periodText;
            } else {
                displayTime = formattedTime;
            }
        }

        timeText.setText(displayTime);
        timeText.setContentDescription(formattedTime);

        String dayOfMonth = new SimpleDateFormat("d", locale).format(now);
        SpannableStringBuilder chipText = new SpannableStringBuilder(dayOfMonth);
        if (period != null) {
            chipText.append(' ');
            int periodStart = chipText.length();
            chipText.append(period);
            int periodSize = getResources().getDimensionPixelSize(
                    R.dimen.home_widget_time_ampm_text_size);
            chipText.setSpan(new AbsoluteSizeSpan(periodSize), periodStart,
                    chipText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        dayChip.setText(chipText);
        dayChip.setContentDescription(dayOfMonth);
    }
}
