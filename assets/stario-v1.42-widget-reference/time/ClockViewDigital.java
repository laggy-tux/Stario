package com.stario.launcher.p001ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import androidx.core.content.res.ResourcesCompat;
import com.stario.launcher.C1486R;
import java.util.Calendar;
import java.util.TimeZone;

/* loaded from: classes2.dex */
public class ClockViewDigital extends View {
    private static final int DEFAULT_NUMBER_TEXT_COLOR = 0;
    private static final int DEFAULT_SWEEP_HAND_COLOR = Color.parseColor("#7575ff");
    private static final float DEFAULT_SWEEP_HAND_WIDTH = dipToPx(1.0f);
    private static final float MIN_HEIGHT_DP = 50.0f;
    private static final float MIN_WIDTH_DP = 50.0f;
    float[] corners;
    private boolean mAnimation;
    private final Paint mDecoration;
    private final Paint mDotPaint;
    private final Paint mHourPaint;
    private final int mMinHeight;
    private final int mMinWidth;
    private final Paint mMinutePaint;
    private int mNumberTextColor;
    private final Rect mPaintRect;
    private final Paint mSecondPaint;
    private boolean mShowNumbers;
    private boolean mShowSweepHand;
    private boolean mShowThickMarkers;
    private boolean mShowThinMarkers;
    private int mSweepHandColor;
    private float mSweepHandWidth;
    private TimeZone mTimeZone;
    private Path path;
    private SharedPreferences sharedPreferences;

    public ClockViewDigital(Context context) {
        this(context, null);
        init(context, null);
    }

    public ClockViewDigital(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
        init(context, attributeSet);
    }

    public ClockViewDigital(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mShowThickMarkers = true;
        this.mShowThinMarkers = true;
        this.mShowNumbers = true;
        this.mShowSweepHand = true;
        this.mAnimation = true;
        this.mMinWidth = (int) dipToPx(50.0f);
        this.mMinHeight = (int) dipToPx(50.0f);
        this.mPaintRect = new Rect();
        this.mHourPaint = new Paint();
        this.mMinutePaint = new Paint();
        this.mDotPaint = new Paint();
        this.mSecondPaint = new Paint();
        this.mDecoration = new Paint();
        this.corners = new float[]{1000.0f, 1000.0f, 1000.0f, 1000.0f, 1000.0f, 1000.0f, 1000.0f, 1000.0f};
        init(context, attributeSet);
    }

    private void initAttributes(Context context, AttributeSet attributeSet) {
        this.sharedPreferences = context.getSharedPreferences("AppSettings", 0);
        if (attributeSet != null) {
            TypedArray obtainStyledAttributes = context.obtainStyledAttributes(attributeSet, C1486R.styleable.ClockView);
            this.mNumberTextColor = obtainStyledAttributes.getColor(11, 0);
            this.mSweepHandColor = obtainStyledAttributes.getColor(20, DEFAULT_SWEEP_HAND_COLOR);
            this.mSweepHandWidth = obtainStyledAttributes.getDimension(21, DEFAULT_SWEEP_HAND_WIDTH);
            this.mShowThickMarkers = obtainStyledAttributes.getBoolean(18, this.mShowThickMarkers);
            this.mShowThinMarkers = obtainStyledAttributes.getBoolean(19, this.mShowThinMarkers);
            this.mShowNumbers = obtainStyledAttributes.getBoolean(16, this.mShowNumbers);
            this.mShowSweepHand = obtainStyledAttributes.getBoolean(17, this.mShowSweepHand);
            this.mAnimation = obtainStyledAttributes.getBoolean(0, this.mAnimation);
            String string = obtainStyledAttributes.getString(26);
            if (!TextUtils.isEmpty(string)) {
                this.mTimeZone = TimeZone.getTimeZone(string);
            } else {
                this.mTimeZone = TimeZone.getDefault();
            }
            obtainStyledAttributes.recycle();
        }
    }

    private void init(Context context, AttributeSet attributeSet) {
        initAttributes(context, attributeSet);
        initPaint();
        final Handler handler = new Handler(Looper.getMainLooper());
        new Runnable() { // from class: com.stario.launcher.ui.ClockViewDigital.1
            @Override // java.lang.Runnable
            public void run() {
                ClockViewDigital.this.invalidate();
                handler.postDelayed(this, 1000L);
            }
        }.run();
    }

    private void initPaint() {
        Typeface font = ResourcesCompat.getFont(getContext(), C1486R.font.schibsted_grotesk_black);
        Typeface font2 = ResourcesCompat.getFont(getContext(), C1486R.font.dm_sans_medium);
        this.mHourPaint.setAntiAlias(true);
        this.mHourPaint.setColor(this.mNumberTextColor);
        this.mHourPaint.setTextAlign(Paint.Align.CENTER);
        this.mHourPaint.setStyle(Paint.Style.FILL);
        this.mHourPaint.setTypeface(font);
        this.mMinutePaint.setAntiAlias(true);
        this.mMinutePaint.setColor(this.mNumberTextColor);
        this.mMinutePaint.setTextAlign(Paint.Align.LEFT);
        this.mMinutePaint.setStyle(Paint.Style.FILL);
        this.mMinutePaint.setTypeface(font);
        this.mDotPaint.setAntiAlias(true);
        this.mDotPaint.setColor(this.mNumberTextColor);
        this.mDotPaint.setTextAlign(Paint.Align.CENTER);
        this.mDotPaint.setStyle(Paint.Style.FILL);
        this.mDotPaint.setTypeface(font);
        this.mSecondPaint.setAntiAlias(true);
        this.mSecondPaint.setColor(this.mNumberTextColor);
        this.mSecondPaint.setTextAlign(Paint.Align.CENTER);
        this.mSecondPaint.setStyle(Paint.Style.FILL);
        this.mSecondPaint.setTypeface(font2);
        this.mDecoration.setAntiAlias(true);
        this.mDecoration.setColor(this.mSweepHandColor);
        this.mDecoration.setStyle(Paint.Style.STROKE);
        this.mDecoration.setStrokeCap(Paint.Cap.ROUND);
        this.mDecoration.setStrokeWidth(this.mSweepHandWidth);
        this.path = new Path();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int mode = View.MeasureSpec.getMode(i);
        int mode2 = View.MeasureSpec.getMode(i2);
        int size = View.MeasureSpec.getSize(i);
        int size2 = View.MeasureSpec.getSize(i2);
        if (mode != 1073741824) {
            size = this.mMinWidth;
        }
        if (mode2 != 1073741824) {
            size2 = this.mMinHeight;
        }
        this.mDotPaint.setTextSize(spToPx(40.0f));
        this.mHourPaint.setTextSize(spToPx(40.0f));
        this.mMinutePaint.setTextSize(spToPx(20.0f));
        this.mSecondPaint.setTextSize(spToPx(20.0f));
        this.mPaintRect.set(0, 0, size, size2);
        Paint.FontMetrics fontMetrics = this.mSecondPaint.getFontMetrics();
        this.path.reset();
        this.path.addRoundRect(this.mPaintRect.centerX() - spToPx(20.0f), (this.mPaintRect.centerY() + ((fontMetrics.ascent - fontMetrics.descent) / 2.0f)) - (this.mDecoration.getStrokeWidth() * 1.5f), this.mPaintRect.centerX() + spToPx(20.0f), this.mPaintRect.centerY() + (this.mDecoration.getStrokeWidth() * 1.5f), this.corners, Path.Direction.CW);
        setMeasuredDimension(size, size2);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Calendar calendar = Calendar.getInstance(this.mTimeZone);
        float f = calendar.get(10);
        float f2 = calendar.get(12);
        float f3 = calendar.get(13);
        drawHour(canvas, f, f2, calendar.get(9), this.sharedPreferences.getBoolean("isAMPMon", false));
        drawSecond(canvas, f3, calendar.get(9), this.sharedPreferences.getBoolean("isAMPMon", false));
        canvas.drawPath(this.path, this.mDecoration);
    }

    private void drawHour(Canvas canvas, float f, float f2, int i, boolean z) {
        Paint.FontMetrics fontMetrics = this.mHourPaint.getFontMetrics();
        if (z ? f == 0.0f : i == 1) {
            f += 12.0f;
        }
        String valueOf = String.valueOf((int) f);
        if (valueOf.length() < 2) {
            valueOf = "0" + valueOf;
        }
        String valueOf2 = String.valueOf((int) f2);
        if (valueOf2.length() < 2) {
            valueOf2 = "0" + valueOf2;
        }
        canvas.drawText(valueOf + ":" + valueOf2, this.mPaintRect.centerX(), this.mPaintRect.centerY(), this.mHourPaint);
        canvas.translate(0.0f, -(fontMetrics.ascent + fontMetrics.descent));
    }

    private void drawSecond(Canvas canvas, float f, int i, boolean z) {
        Paint.FontMetrics fontMetrics = this.mSecondPaint.getFontMetrics();
        if (z) {
            canvas.drawText(i == 1 ? "PM" : "AM", this.mPaintRect.centerX(), this.mPaintRect.centerY() - ((fontMetrics.ascent - fontMetrics.descent) / 40.0f), this.mSecondPaint);
            return;
        }
        String valueOf = String.valueOf((int) f);
        if (valueOf.length() < 2) {
            valueOf = "0" + valueOf;
        }
        canvas.drawText(valueOf, this.mPaintRect.centerX(), this.mPaintRect.centerY() - ((fontMetrics.ascent - fontMetrics.descent) / 40.0f), this.mSecondPaint);
    }

    private static float dipToPx(float f) {
        return TypedValue.applyDimension(1, f, Resources.getSystem().getDisplayMetrics());
    }

    private static float spToPx(float f) {
        return TypedValue.applyDimension(2, f, Resources.getSystem().getDisplayMetrics());
    }
}
