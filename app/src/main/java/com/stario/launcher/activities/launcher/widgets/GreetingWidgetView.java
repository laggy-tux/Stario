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

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.ColorUtils;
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
    private static final int DARK_SHADOW_ALPHA = 140;
    private static final int LIGHT_SHADOW_ALPHA = 110;

    private final TextView greetingText;
    private final TextView dateText;
    private final LinearLayout weatherContainer;
    private final ImageView weatherIcon;
    private final TextView weatherText;
    private final SharedPreferences weatherPreferences;
    private final SharedPreferences.OnSharedPreferenceChangeListener weatherPreferenceListener;
    private final WallpaperManager wallpaperManager;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final float maxGreetingTextSizePx;
    private final float minGreetingTextSizePx;
    private final float shadowRadius;
    private final float shadowOffset;
    private boolean hasForecast;
    private boolean forecastReceiverRegistered;
    private boolean wallpaperListenerRegistered;

    private final WallpaperManager.OnColorsChangedListener wallpaperColorsListener =
            (colors, which) -> {
                if ((which & WallpaperManager.FLAG_SYSTEM) != 0) {
                    applyWallpaperTextColor(resolveWallpaperTextColor(colors));
                }
            };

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
        setClipChildren(false);
        setClipToPadding(false);
        setMinimumHeight(getResources().getDimensionPixelSize(
                R.dimen.home_widget_greeting_min_height));

        wallpaperManager = WallpaperManager.getInstance(context);
        maxGreetingTextSizePx = getResources().getDimension(
                R.dimen.home_widget_greeting_title_text_size);
        minGreetingTextSizePx = getResources().getDimension(
                R.dimen.home_widget_greeting_min_text_size);
        shadowRadius = getResources().getDimension(R.dimen.home_widget_greeting_shadow_radius);
        shadowOffset = getResources().getDimension(R.dimen.home_widget_greeting_shadow_offset);

        weatherPreferences = ((Stario) context.getApplicationContext())
                .getSharedPreferences(Entry.WEATHER);
        weatherPreferenceListener = (preferences, key) -> {
            if (Weather.FORECAST_KEY.equals(key)) {
                updateWeatherVisibility();
            }
        };

        Typeface titleTypeface = ResourcesCompat.getFont(context, R.font.dm_sans_black);
        Typeface subtitleBase = ResourcesCompat.getFont(context, R.font.dm_sans_medium);
        Typeface subtitleItalic = Typeface.create(
                subtitleBase != null ? subtitleBase : Typeface.DEFAULT, Typeface.ITALIC);

        greetingText = new TextView(context);
        greetingText.setGravity(Gravity.CENTER);
        greetingText.setMaxLines(1);
        greetingText.setEllipsize(TextUtils.TruncateAt.END);
        greetingText.setIncludeFontPadding(false);
        greetingText.setTypeface(titleTypeface != null
                ? titleTypeface : WidgetFonts.googleSans(context, 700));
        greetingText.setLetterSpacing(-0.04f);
        greetingText.setTextSize(TypedValue.COMPLEX_UNIT_PX, maxGreetingTextSizePx);
        greetingText.addOnLayoutChangeListener((view, left, top, right, bottom,
                                                oldLeft, oldTop, oldRight, oldBottom) -> {
            if ((right - left) != (oldRight - oldLeft)) {
                fitGreetingTextSize(right - left);
            }
        });
        addView(greetingText, new LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        LinearLayout dateWeatherRow = new LinearLayout(context);
        dateWeatherRow.setOrientation(LinearLayout.HORIZONTAL);
        dateWeatherRow.setGravity(Gravity.CENTER);
        dateWeatherRow.setClipChildren(false);
        dateWeatherRow.setClipToPadding(false);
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
        dateText.setTypeface(subtitleItalic);
        dateWeatherRow.addView(dateText, new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        weatherContainer = new LinearLayout(context);
        weatherContainer.setOrientation(LinearLayout.HORIZONTAL);
        weatherContainer.setGravity(Gravity.CENTER_VERTICAL);
        weatherContainer.setVisibility(GONE);
        LayoutParams weatherLayout = new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        weatherLayout.leftMargin = getResources().getDimensionPixelSize(
                R.dimen.home_widget_greeting_weather_top_margin);
        dateWeatherRow.addView(weatherContainer, weatherLayout);

        weatherText = new TextView(context);
        weatherText.setSingleLine(true);
        weatherText.setIncludeFontPadding(false);
        weatherText.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.home_widget_greeting_date_text_size));
        weatherText.setTypeface(subtitleItalic);
        weatherContainer.addView(weatherText, new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        weatherIcon = new ImageView(context);
        weatherIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int weatherIconSize = getResources().getDimensionPixelSize(
                R.dimen.home_widget_greeting_weather_icon_size);
        LayoutParams weatherIconLayout = new LayoutParams(weatherIconSize, weatherIconSize);
        weatherIconLayout.leftMargin = getResources().getDimensionPixelSize(
                R.dimen.home_widget_greeting_weather_top_margin);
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
        fitGreetingTextSize(greetingText.getWidth());
        dateText.setText(date);
        setContentDescription(greeting + ", " + date);
        updateWallpaperTextColor();
        updateWeatherVisibility();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        weatherPreferences.registerOnSharedPreferenceChangeListener(weatherPreferenceListener);
        LocalBroadcastManager.getInstance(getContext()).registerReceiver(forecastReceiver,
                new IntentFilter(Weather.ACTION_FORECAST_UPDATED));
        forecastReceiverRegistered = true;
        if (wallpaperManager != null && !wallpaperListenerRegistered) {
            wallpaperManager.addOnColorsChangedListener(wallpaperColorsListener, mainHandler);
            wallpaperListenerRegistered = true;
        }
        updateWallpaperTextColor();
        updateWeatherVisibility();
    }

    @Override
    protected void onDetachedFromWindow() {
        weatherPreferences.unregisterOnSharedPreferenceChangeListener(weatherPreferenceListener);
        if (forecastReceiverRegistered) {
            LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(forecastReceiver);
            forecastReceiverRegistered = false;
        }
        if (wallpaperManager != null && wallpaperListenerRegistered) {
            wallpaperManager.removeOnColorsChangedListener(wallpaperColorsListener);
            wallpaperListenerRegistered = false;
        }
        super.onDetachedFromWindow();
    }

    private void fitGreetingTextSize(int viewWidth) {
        int availableWidth = viewWidth - greetingText.getPaddingLeft() - greetingText.getPaddingRight();
        CharSequence text = greetingText.getText();
        if (availableWidth <= 0 || text == null || text.length() == 0) {
            return;
        }

        TextPaint paint = new TextPaint(greetingText.getPaint());
        float size = maxGreetingTextSizePx;
        paint.setTextSize(size);
        float measured = paint.measureText(text, 0, text.length());
        if (measured > availableWidth) {
            size = Math.max(minGreetingTextSizePx, size * (availableWidth / measured));
        }

        if (Math.abs(greetingText.getTextSize() - size) > 0.5f) {
            greetingText.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
        }
    }

    private void updateWallpaperTextColor() {
        WallpaperColors colors = wallpaperManager != null
                ? wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) : null;
        android.util.Log.d("GreetingWallpaper", "colors=" + colors);
        applyWallpaperTextColor(resolveWallpaperTextColor(colors));
    }

    @ColorInt
    private int resolveWallpaperTextColor(@Nullable WallpaperColors colors) {
        if (colors != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                boolean supportsDarkText = (colors.getColorHints()
                        & WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0;
                return supportsDarkText ? Color.BLACK : Color.WHITE;
            }
            return ColorUtils.calculateLuminance(colors.getPrimaryColor().toArgb()) > 0.5
                    ? Color.BLACK : Color.WHITE;
        }
        int nightMask = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return nightMask == Configuration.UI_MODE_NIGHT_NO ? Color.BLACK : Color.WHITE;
    }

    private void applyWallpaperTextColor(@ColorInt int textColor) {
        int shadowColor = textColor == Color.BLACK
                ? Color.argb(LIGHT_SHADOW_ALPHA, 255, 255, 255)
                : Color.argb(DARK_SHADOW_ALPHA, 0, 0, 0);

        greetingText.setTextColor(textColor);
        greetingText.setShadowLayer(shadowRadius, 0f, shadowOffset, shadowColor);

        dateText.setTextColor(textColor);
        dateText.setShadowLayer(shadowRadius, 0f, shadowOffset, shadowColor);

        weatherText.setTextColor(textColor);
        weatherText.setShadowLayer(shadowRadius, 0f, shadowOffset, shadowColor);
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
        String formattedTemperature = String.format(locale, "• %d%s",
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
