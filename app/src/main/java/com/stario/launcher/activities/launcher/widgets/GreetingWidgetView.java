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
import android.content.SharedPreferences;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.color.MaterialColors;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.stario.launcher.R;
import com.stario.launcher.Stario;
import com.stario.launcher.activities.launcher.widgets.glance.extensions.weather.Weather;
import com.stario.launcher.preferences.Entry;
import com.stario.launcher.utils.Utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class GreetingWidgetView extends LinearLayout {
    private final TextView greetingText;
    private final TextView dateText;
    private final LinearLayout weatherContainer;
    private final ImageView weatherIcon;
    private final TextView weatherText;
    private final SharedPreferences weatherPreferences;
    private final SharedPreferences.OnSharedPreferenceChangeListener weatherPreferenceListener;
    private boolean hasForecast;
    private boolean forecastReceiverRegistered;

    private final BroadcastReceiver forecastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String iconCode = intent.getStringExtra(Weather.EXTRA_ICON_CODE);
            if (iconCode == null || !intent.hasExtra(Weather.EXTRA_TEMPERATURE)) {
                hasForecast = false;
                updateWeatherVisibility();
                return;
            }
            updateForecast(iconCode, intent.getDoubleExtra(Weather.EXTRA_TEMPERATURE, 0d));
        }
    };

    public GreetingWidgetView(@NonNull Context context) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setMinimumHeight(getResources().getDimensionPixelSize(
                R.dimen.home_widget_greeting_min_height));

        weatherPreferences = ((Stario) context.getApplicationContext())
                .getSharedPreferences(Entry.WEATHER);
        weatherPreferenceListener = (preferences, key) -> {
            if (Weather.FORECAST_KEY.equals(key)) {
                updateWeatherVisibility();
            }
        };

        greetingText = new TextView(context);
        greetingText.setGravity(Gravity.CENTER);
        greetingText.setSingleLine(true);
        greetingText.setIncludeFontPadding(false);
        greetingText.setTypeface(WidgetFonts.googleSans(context, 700));
        greetingText.setLetterSpacing(-0.04f);
        greetingText.setTextColor(MaterialColors.getColor(
                greetingText, com.google.android.material.R.attr.colorOnSurface));
        greetingText.setShadowLayer(
                getResources().getDimension(R.dimen.home_widget_greeting_shadow_radius),
                0f,
                getResources().getDimension(R.dimen.home_widget_greeting_shadow_offset),
                MaterialColors.getColor(
                        greetingText, com.google.android.material.R.attr.colorSurface));
        greetingText.setAutoSizeTextTypeUniformWithConfiguration(
                getResources().getDimensionPixelSize(R.dimen.home_widget_greeting_min_text_size),
                getResources().getDimensionPixelSize(R.dimen.home_widget_greeting_title_text_size),
                1,
                TypedValue.COMPLEX_UNIT_PX);
        addView(greetingText, new LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        LinearLayout dateWeatherRow = new LinearLayout(context);
        dateWeatherRow.setOrientation(LinearLayout.HORIZONTAL);
        dateWeatherRow.setGravity(Gravity.CENTER);
        LayoutParams dateWeatherLayout = new LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        dateWeatherLayout.topMargin = getResources().getDimensionPixelSize(
                R.dimen.home_widget_greeting_date_top_margin);
        addView(dateWeatherRow, dateWeatherLayout);

        dateText = new TextView(context);
        dateText.setGravity(Gravity.CENTER);
        dateText.setSingleLine(true);
        dateText.setIncludeFontPadding(false);
        dateText.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.home_widget_greeting_date_text_size));
        dateText.setTypeface(WidgetFonts.googleSans(context, 500));
        dateText.setTextColor(MaterialColors.getColor(
                dateText, com.google.android.material.R.attr.colorOnSurfaceVariant));
        dateWeatherRow.addView(dateText, new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        weatherContainer = new LinearLayout(context);
        weatherContainer.setOrientation(LinearLayout.HORIZONTAL);
        weatherContainer.setGravity(Gravity.CENTER);
        weatherContainer.setVisibility(GONE);
        LayoutParams weatherLayout = new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        weatherLayout.leftMargin = getResources().getDimensionPixelSize(
                R.dimen.home_widget_greeting_date_top_margin);
        dateWeatherRow.addView(weatherContainer, weatherLayout);

        weatherText = new TextView(context);
        weatherText.setSingleLine(true);
        weatherText.setIncludeFontPadding(false);
        weatherText.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.home_widget_greeting_date_text_size));
        weatherText.setTypeface(WidgetFonts.googleSans(context, 400));
        weatherText.setTextColor(MaterialColors.getColor(
                weatherText, com.google.android.material.R.attr.colorOnSurfaceVariant));
        weatherContainer.addView(weatherText, new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        weatherIcon = new ImageView(context);
        weatherIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int weatherIconSize = getResources().getDimensionPixelSize(
                R.dimen.home_widget_greeting_weather_icon_size);
        LayoutParams weatherIconLayout = new LayoutParams(weatherIconSize, weatherIconSize);
        weatherIconLayout.leftMargin = getResources().getDimensionPixelSize(
                R.dimen.home_widget_greeting_date_top_margin);
        weatherContainer.addView(weatherIcon, weatherIconLayout);

        String cachedIcon = weatherPreferences.getString(Weather.FORECAST_ICON_CACHE_KEY, null);
        if (cachedIcon != null && weatherPreferences.contains(
                Weather.FORECAST_TEMPERATURE_CACHE_KEY)) {
            double cachedTemperature = Double.longBitsToDouble(weatherPreferences.getLong(
                    Weather.FORECAST_TEMPERATURE_CACHE_KEY, 0L));
            updateForecast(cachedIcon, cachedTemperature);
        }
        update();
    }

    public void update() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int greetingResource = hour >= 12 && hour <= 18
                ? R.string.good_afternoon
                : hour > 18 ? R.string.good_evening : R.string.good_morning;
        String greeting = getResources().getString(greetingResource);

        Locale locale = getResources().getConfiguration().getLocales().get(0);
        Calendar today = Calendar.getInstance();
        Date now = today.getTime();
        String date;
        if ("en".equals(locale.getLanguage())) {
            int day = today.get(Calendar.DAY_OF_MONTH);
            String month = new SimpleDateFormat("MMMM", locale).format(now);
            date = month + " " + day + getOrdinalSuffix(day);
        } else {
            String datePattern = DateFormat.getBestDateTimePattern(locale, "dMMMM");
            date = new SimpleDateFormat(datePattern, locale).format(now);
        }

        greetingText.setText(greeting);
        dateText.setText(date);
        setContentDescription(greeting + ", " + date);
        updateWeatherVisibility();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        weatherPreferences.registerOnSharedPreferenceChangeListener(weatherPreferenceListener);
        LocalBroadcastManager.getInstance(getContext()).registerReceiver(forecastReceiver,
                new IntentFilter(Weather.ACTION_FORECAST_UPDATED));
        forecastReceiverRegistered = true;
        updateWeatherVisibility();
    }

    @Override
    protected void onDetachedFromWindow() {
        weatherPreferences.unregisterOnSharedPreferenceChangeListener(weatherPreferenceListener);
        if (forecastReceiverRegistered) {
            LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(forecastReceiver);
            forecastReceiverRegistered = false;
        }
        super.onDetachedFromWindow();
    }

    private String getOrdinalSuffix(int day) {
        if (day >= 11 && day <= 13) {
            return "th";
        }
        switch (day % 10) {
            case 1:
                return "st";
            case 2:
                return "nd";
            case 3:
                return "rd";
            default:
                return "th";
        }
    }

    private void updateForecast(String iconCode, double temperatureCelsius) {
        boolean imperial = weatherPreferences.getBoolean(Weather.IMPERIAL_KEY,
                Utils.isSystemUsingImperial(getContext()));
        double temperature = imperial ? Utils.toFahrenheit(temperatureCelsius) : temperatureCelsius;
        String unit = imperial ? "°F" : "°C";
        Locale locale = getResources().getConfiguration().getLocales().get(0);
        String summary = getResources().getString(Weather.getSummary(iconCode));
        String formattedTemperature = String.format(locale, "· %d%s",
                Math.round(temperature), unit);
        weatherText.setText(formattedTemperature);
        weatherText.setContentDescription(String.format(locale, "%d%s, %s",
                Math.round(temperature), unit, summary));
        weatherIcon.setImageResource(Weather.getIcon(iconCode));
        hasForecast = true;
        updateWeatherVisibility();
    }

    private void updateWeatherVisibility() {
        if (weatherContainer == null) {
            return;
        }
        boolean enabled = weatherPreferences.getBoolean(Weather.FORECAST_KEY, true);
        weatherContainer.setVisibility(enabled && hasForecast ? VISIBLE : GONE);
    }
}
