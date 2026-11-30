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

import android.animation.ValueAnimator;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.BatteryManager;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.color.MaterialColors;
import com.stario.launcher.R;

import java.text.NumberFormat;

public final class BatteryWidgetView extends LinearLayout {
    private static final String TAG = "BatteryWidgetView";
    private static final long ANIMATION_DURATION_MS = 250L;
    private final BatteryRingView ringView;
    private final TextView percentageText;
    private boolean receiverRegistered;
    private boolean hasBatteryState;
    private ValueAnimator progressAnimator;

    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateBatteryState(intent);
        }
    };

    public BatteryWidgetView(@NonNull Context context) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);

        ringView = new BatteryRingView(context);
        addView(ringView, new LayoutParams(
                getResources().getDimensionPixelSize(R.dimen.home_widget_battery_ring_size),
                getResources().getDimensionPixelSize(R.dimen.home_widget_battery_ring_size)));

        percentageText = new TextView(context);
        percentageText.setGravity(Gravity.CENTER);
        percentageText.setSingleLine(true);
        percentageText.setIncludeFontPadding(false);
        percentageText.setTypeface(android.graphics.Typeface.create(
                "sans-serif", android.graphics.Typeface.BOLD));
        percentageText.setTextColor(MaterialColors.getColor(
                percentageText, com.google.android.material.R.attr.colorOnSurface));
        percentageText.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.home_widget_battery_percentage_text_size));
        percentageText.setAutoSizeTextTypeUniformWithConfiguration(
                Math.round(getResources().getDimension(
                        R.dimen.home_widget_battery_percentage_min_text_size)),
                Math.round(getResources().getDimension(
                        R.dimen.home_widget_battery_percentage_text_size)),
                Math.round(getResources().getDimension(
                        R.dimen.home_widget_battery_percentage_text_size_step)),
                TypedValue.COMPLEX_UNIT_PX);
        LayoutParams percentageLayout = new LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        percentageLayout.topMargin = getResources().getDimensionPixelSize(
                R.dimen.home_widget_battery_percentage_top_margin);
        addView(percentageText, percentageLayout);

        setBatteryPercentage(0);
    }

    public void start() {
        if (receiverRegistered) {
            return;
        }

        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent stickyIntent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            stickyIntent = getContext().registerReceiver(
                    batteryReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            stickyIntent = getContext().registerReceiver(batteryReceiver, filter);
        }
        receiverRegistered = true;
        if (stickyIntent != null) {
            updateBatteryState(stickyIntent);
        }
    }

    public void stop() {
        if (receiverRegistered) {
            getContext().unregisterReceiver(batteryReceiver);
            receiverRegistered = false;
        }
        if (progressAnimator != null) {
            progressAnimator.cancel();
            progressAnimator = null;
        }
    }

    private void updateBatteryState(Intent intent) {
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 0);
        if (level < 0 || scale <= 0) {
            Log.w(TAG, "Ignoring battery update with invalid level or scale.");
            return;
        }

        int status = intent.getIntExtra(
                BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN);
        boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL;
        float percentage = Math.max(0f, Math.min(100f, level * 100f / scale));
        setBatteryState(percentage, charging);
    }

    private void setBatteryState(float percentage, boolean charging) {
        boolean animate = hasBatteryState;
        hasBatteryState = true;
        ringView.setCharging(charging);
        setBatteryPercentage(Math.round(percentage));

        if (progressAnimator != null) {
            progressAnimator.cancel();
            progressAnimator = null;
        }
        if (!animate) {
            ringView.setProgress(percentage);
            return;
        }

        progressAnimator = ValueAnimator.ofFloat(ringView.getProgress(), percentage);
        progressAnimator.setDuration(ANIMATION_DURATION_MS);
        progressAnimator.addUpdateListener(animation ->
                ringView.setProgress((Float) animation.getAnimatedValue()));
        progressAnimator.start();
    }

    private void setBatteryPercentage(int percentage) {
        NumberFormat formatter = NumberFormat.getPercentInstance(
                getResources().getConfiguration().getLocales().get(0));
        formatter.setMaximumFractionDigits(0);
        formatter.setMinimumFractionDigits(0);
        percentageText.setText(formatter.format(percentage / 100f));
    }

    private static final class BatteryRingView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF ringBounds = new RectF();
        private final Path iconPath = new Path();
        private final float density;
        private final float strokeWidth;
        private final int progressColor;
        private final int trackColor;
        private final int iconColor;
        private float progress;
        private boolean charging;

        BatteryRingView(Context context) {
            super(context);
            density = getResources().getDisplayMetrics().density;
            strokeWidth = getResources().getDimension(R.dimen.home_widget_battery_ring_stroke_width);
            progressColor = MaterialColors.getColor(
                    this, androidx.appcompat.R.attr.colorPrimary);
            int primaryColor = progressColor;
            trackColor = (primaryColor & 0x00ffffff) | (0x38 << 24);
            iconColor = MaterialColors.getColor(
                    this, com.google.android.material.R.attr.colorOnSurface);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void setProgress(float progress) {
            this.progress = Math.max(0f, Math.min(100f, progress));
            invalidate();
        }

        float getProgress() {
            return progress;
        }

        void setCharging(boolean charging) {
            this.charging = charging;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float centerX = getWidth() / 2f;
            float centerY = getHeight() / 2f;
            float radius = Math.min(getWidth(), getHeight()) / 2f - strokeWidth / 2f;
            ringBounds.set(centerX - radius, centerY - radius,
                    centerX + radius, centerY + radius);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokeWidth);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(trackColor);
            canvas.drawArc(ringBounds, 270f, 360f, false, paint);
            if (progress > 0f) {
                paint.setColor(progressColor);
                canvas.drawArc(ringBounds, 270f, progress * 3.6f, false, paint);
            }

            drawPhone(canvas, centerX, centerY);
            if (charging) {
                drawBolt(canvas, centerX, centerY);
            }
        }

        private void drawPhone(Canvas canvas, float centerX, float centerY) {
            float width = getResources().getDimension(R.dimen.home_widget_battery_phone_width);
            float height = getResources().getDimension(R.dimen.home_widget_battery_phone_height);
            RectF phone = new RectF(centerX - width / 2f, centerY - height / 2f,
                    centerX + width / 2f, centerY + height / 2f);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, 1.7f * density));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(iconColor);
            canvas.drawRoundRect(phone, 3f * density, 3f * density, paint);
            canvas.drawLine(centerX - 3f * density, phone.top + 4f * density,
                    centerX + 3f * density, phone.top + 4f * density, paint);
            canvas.drawCircle(centerX, phone.bottom - 3f * density,
                    0.8f * density, paint);
        }

        private void drawBolt(Canvas canvas, float centerX, float centerY) {
            float halfWidth = getResources().getDimension(
                    R.dimen.home_widget_battery_bolt_half_width);
            float halfHeight = getResources().getDimension(
                    R.dimen.home_widget_battery_bolt_half_height);
            iconPath.reset();
            iconPath.moveTo(centerX + halfWidth * 0.1f, centerY - halfHeight);
            iconPath.lineTo(centerX - halfWidth, centerY + halfHeight * 0.05f);
            iconPath.lineTo(centerX - halfWidth * 0.12f, centerY + halfHeight * 0.05f);
            iconPath.lineTo(centerX - halfWidth * 0.28f, centerY + halfHeight);
            iconPath.lineTo(centerX + halfWidth, centerY - halfHeight * 0.16f);
            iconPath.lineTo(centerX + halfWidth * 0.15f, centerY - halfHeight * 0.16f);
            iconPath.close();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(progressColor);
            canvas.drawPath(iconPath, paint);
        }
    }
}
