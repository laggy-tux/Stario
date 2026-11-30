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
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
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
    private final TextView timeChip;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean receiverRegistered;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!receiverRegistered) {
                return;
            }
            updateTime();
            long delayToNextSecond = 1000 - System.currentTimeMillis() % 1000;
            handler.postDelayed(this, delayToNextSecond);
        }
    };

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

        timeChip = new TextView(context);
        timeChip.setGravity(Gravity.CENTER);
        timeChip.setSingleLine(true);
        timeChip.setIncludeFontPadding(false);
        timeChip.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.home_widget_time_chip_text_size));
        timeChip.setTextColor(MaterialColors.getColor(
                timeChip, com.google.android.material.R.attr.colorOnSurface));
        timeChip.setMinHeight(getResources().getDimensionPixelSize(
                R.dimen.home_widget_time_chip_min_height));
        int horizontalPadding = getResources().getDimensionPixelSize(
                R.dimen.home_widget_time_chip_horizontal_padding);
        int verticalPadding = getResources().getDimensionPixelSize(
                R.dimen.home_widget_time_chip_vertical_padding);
        timeChip.setPadding(horizontalPadding, verticalPadding,
                horizontalPadding, verticalPadding);

        GradientDrawable chipBackground = new GradientDrawable();
        chipBackground.setColor(Color.TRANSPARENT);
        chipBackground.setCornerRadius(getResources().getDimension(
                R.dimen.home_widget_time_chip_corner_radius));
        chipBackground.setStroke(getResources().getDimensionPixelSize(
                        R.dimen.home_widget_time_chip_stroke_width),
                MaterialColors.getColor(timeChip, androidx.appcompat.R.attr.colorPrimary));
        timeChip.setBackground(chipBackground);

        LayoutParams chipLayout = new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        chipLayout.gravity = Gravity.CENTER_HORIZONTAL;
        chipLayout.topMargin = getResources().getDimensionPixelSize(
                R.dimen.home_widget_time_chip_top_margin);
        addView(timeChip, chipLayout);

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
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    public void stop() {
        handler.removeCallbacks(ticker);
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
        String chipText;
        String displayTime = formattedTime;

        if (is24Hour) {
            chipText = new SimpleDateFormat("ss", locale).format(now);
        } else {
            chipText = new SimpleDateFormat("a", locale).format(now);
            int periodIndex = formattedTime.indexOf(chipText);
            if (periodIndex >= 0) {
                displayTime = (formattedTime.substring(0, periodIndex) +
                        formattedTime.substring(periodIndex + chipText.length())).trim();
            }
        }

        timeText.setText(displayTime);
        timeText.setContentDescription(formattedTime);
        timeChip.setText(chipText);
        timeChip.setContentDescription(chipText);
    }
}
