package com.stario.launcher.p001ui;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.ViewCompat;
import com.stario.launcher.C1486R;
import java.util.Calendar;
import java.util.TimeZone;

/* loaded from: classes2.dex */
public class ClockViewAnalog extends View {
    private static final int DEFAULT_HOUR_HAND_COLOR = -16777216;
    private static final int DEFAULT_NUMBER_TEXT_COLOR = -16777216;
    private static final int DEFAULT_SWEEP_HAND_COLOR = -16777216;
    private static final float MIN_HEIGHT_DP = 50.0f;
    private static final float MIN_WIDTH_DP = 50.0f;
    private Calendar mCalendar;
    private float mHour;
    private int mHourHandColor;
    private final Paint mHourHandPaint;
    private float mHourHandWidth;
    private int mMilliSecond;
    private final int mMinHeight;
    private final int mMinWidth;
    private float mMinute;
    private int mMinuteHandColor;
    private final Paint mMinuteHandPaint;
    private float mMinuteHandWidth;
    private final TextPaint mNumberPaint;
    private int mNumberTextColor;
    private final Rect mPaintRect;
    private int mRefreshRectBottom;
    private int mRefreshRectLeft;
    private int mRefreshRectRight;
    private int mRefreshRectTop;
    private float mSecond;
    private boolean mShowNumbers;
    private boolean mShowSweepHand;
    private boolean mShowThickMarkers;
    private boolean mShowThinMarkers;
    private int mSweepHandColor;
    private final Paint mSweepHandPaint;
    private TimeZone mTimeZone;
    private String mTimeZoneId;
    private final Path shapePath;
    private int type;
    private static final float DEFAULT_THICK_MARKER_LENGTH = dipToPx(20.0f);
    private static final float DEFAULT_HOUR_HAND_WIDTH = dipToPx(5.0f);
    private static final float DEFAULT_MINUTE_HAND_WIDTH = dipToPx(3.0f);

    public ClockViewAnalog(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ClockViewAnalog(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.type = 0;
        this.mShowThickMarkers = true;
        this.mShowThinMarkers = true;
        this.mShowNumbers = true;
        this.mShowSweepHand = true;
        this.mMinWidth = (int) dipToPx(50.0f);
        this.mMinHeight = (int) dipToPx(50.0f);
        this.mPaintRect = new Rect();
        this.mNumberPaint = new TextPaint();
        this.mHourHandPaint = new Paint();
        this.mMinuteHandPaint = new Paint();
        this.mSweepHandPaint = new Paint();
        this.shapePath = new Path();
        init(context, attributeSet);
    }

    private void initAttributes(Context context, AttributeSet attributeSet) {
        TypedArray obtainStyledAttributes = context.obtainStyledAttributes(attributeSet, C1486R.styleable.ClockView);
        this.mNumberTextColor = obtainStyledAttributes.getColor(11, ViewCompat.MEASURED_STATE_MASK);
        this.mMinuteHandColor = obtainStyledAttributes.getColor(8, ViewCompat.MEASURED_STATE_MASK);
        this.mHourHandColor = obtainStyledAttributes.getColor(4, ViewCompat.MEASURED_STATE_MASK);
        this.mSweepHandColor = obtainStyledAttributes.getColor(20, ViewCompat.MEASURED_STATE_MASK);
        this.mHourHandWidth = obtainStyledAttributes.getDimension(5, DEFAULT_HOUR_HAND_WIDTH);
        this.mMinuteHandWidth = obtainStyledAttributes.getDimension(10, DEFAULT_MINUTE_HAND_WIDTH);
        this.mShowThickMarkers = obtainStyledAttributes.getBoolean(18, this.mShowThickMarkers);
        this.mShowThinMarkers = obtainStyledAttributes.getBoolean(19, this.mShowThinMarkers);
        this.mShowNumbers = obtainStyledAttributes.getBoolean(16, this.mShowNumbers);
        this.mShowSweepHand = obtainStyledAttributes.getBoolean(17, this.mShowSweepHand);
        String string = obtainStyledAttributes.getString(26);
        this.mTimeZoneId = string;
        if (!TextUtils.isEmpty(string)) {
            this.mTimeZone = TimeZone.getTimeZone(this.mTimeZoneId);
        } else {
            this.mTimeZone = TimeZone.getDefault();
        }
        obtainStyledAttributes.recycle();
    }

    private void init(Context context, AttributeSet attributeSet) {
        initAttributes(context, attributeSet);
        initPaint();
        final Handler handler = new Handler(Looper.getMainLooper());
        new Runnable() { // from class: com.stario.launcher.ui.ClockViewAnalog.1
            @Override // java.lang.Runnable
            public void run() {
                ClockViewAnalog.this.invalidate();
                handler.postDelayed(this, 1000L);
            }
        }.run();
    }

    private void initPaint() {
        this.mNumberPaint.setAntiAlias(true);
        this.mNumberPaint.setColor(this.mNumberTextColor);
        this.mNumberPaint.setTextAlign(Paint.Align.CENTER);
        this.mNumberPaint.setAlpha(70);
        this.mNumberPaint.setTypeface(ResourcesCompat.getFont(getContext(), C1486R.font.schibsted_grotesk_black));
        this.mHourHandPaint.setAntiAlias(true);
        this.mHourHandPaint.setColor(this.mHourHandColor);
        this.mHourHandPaint.setStyle(Paint.Style.STROKE);
        this.mHourHandPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mHourHandPaint.setStrokeWidth(this.mHourHandWidth);
        this.mMinuteHandPaint.setAntiAlias(true);
        this.mMinuteHandPaint.setColor(this.mMinuteHandColor);
        this.mMinuteHandPaint.setStyle(Paint.Style.STROKE);
        this.mMinuteHandPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mMinuteHandPaint.setStrokeWidth(this.mMinuteHandWidth);
        this.mSweepHandPaint.setAntiAlias(true);
        this.mSweepHandPaint.setColor(this.mSweepHandColor);
        this.mSweepHandPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        this.mSweepHandPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mSweepHandPaint.setStrokeJoin(Paint.Join.ROUND);
        this.mSweepHandPaint.setStrokeWidth(this.mMinuteHandWidth);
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
        int i3 = size / 2;
        int i4 = size2 / 2;
        int min = Math.min(size, size2);
        this.mNumberPaint.setTextSize(size / 3.0f);
        int i5 = min / 2;
        this.mPaintRect.set(i3 - i5, i4 - i5, i3 + i5, i4 + i5);
        setMeasuredDimension(size, size2);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.translate(this.mPaintRect.centerX(), this.mPaintRect.centerY());
        this.mCalendar = Calendar.getInstance(this.mTimeZone);
        this.mMinute = r0.get(12);
        this.mHour = this.mCalendar.get(10);
        float f = this.mCalendar.get(13);
        this.mSecond = f;
        this.mMilliSecond = (int) ((f * 1000.0f) + this.mCalendar.get(14));
        drawNumbers(canvas);
        drawHourHand(canvas, this.mHour, this.mMinute, this.mSecond);
        drawSweepHand(canvas, this.mMilliSecond);
        drawMinuteHand(canvas, this.mMinute, this.mSecond);
    }

    private void drawNumbers(Canvas canvas) {
        int width = this.mPaintRect.width() / 2;
        Paint.FontMetrics fontMetrics = this.mNumberPaint.getFontMetrics();
        float f = (-fontMetrics.ascent) + fontMetrics.descent;
        int i = 0;
        for (int i2 = 0; i2 < 360; i2 += 90) {
            i += 3;
            double d = (i2 * 3.141592653589793d) / 180.0d;
            String valueOf = String.valueOf(i);
            float f2 = width;
            float f3 = DEFAULT_THICK_MARKER_LENGTH;
            float f4 = f / 2.0f;
            canvas.drawText(valueOf, ((f2 - (f3 / 2.1f)) - f4) * ((float) Math.cos(d)), (((f2 - (f3 / 2.1f)) - f4) * ((float) Math.sin(d))) - ((fontMetrics.ascent + fontMetrics.descent) / 2.0f), this.mNumberPaint);
        }
    }

    private void drawHourHand(Canvas canvas, float f, float f2, float f3) {
        this.mNumberPaint.getFontMetrics();
        double d = (((f - 3.0f) * 3.141592653589793d) / 6.0d) + ((f2 * 3.141592653589793d) / 360.0d) + ((f3 * 3.141592653589793d) / 21600.0d);
        float width = this.mPaintRect.width() / 6;
        float cos = ((float) Math.cos(d)) * width;
        float sin = width * ((float) Math.sin(d));
        canvas.drawLine(0.0f, 0.0f, cos, sin, this.mHourHandPaint);
        setRefreshRectCoordinates((int) cos, (int) sin);
    }

    private void drawMinuteHand(Canvas canvas, float f, float f2) {
        float width = this.mPaintRect.width() * 0.375f;
        double d = (((f - 15.0f) * 3.141592653589793d) / 30.0d) + ((f2 * 3.141592653589793d) / 1800.0d);
        float cos = width * ((float) Math.cos(d));
        float sin = width * ((float) Math.sin(d));
        canvas.drawLine(0.0f, 0.0f, cos, sin, this.mMinuteHandPaint);
        int i = (int) sin;
        setRefreshRectCoordinates(i, i);
    }

    private void drawSweepHand(Canvas canvas, int i) {
        double d = ((i - 15000) * 3.141592653589793d) / 30000.0d;
        float width = (this.mPaintRect.width() / 2) * 0.65f;
        float cos = ((float) Math.cos(d)) * width;
        float sin = width * ((float) Math.sin(d));
        canvas.save();
        canvas.rotate((int) (Math.random() * 360.0d), cos, sin);
        int i2 = this.type;
        if (i2 == 0) {
            canvas.drawCircle(cos, sin, (this.mHourHandWidth / 2.0f) - (this.mMinuteHandWidth / 2.0f), this.mSweepHandPaint);
        } else if (i2 == 1) {
            drawHexagon(canvas, cos, sin, (this.mHourHandWidth / 2.0f) - (this.mMinuteHandWidth / 2.0f), this.mSweepHandPaint);
        } else {
            drawTriangle(canvas, cos, sin, (this.mHourHandWidth / 2.0f) - (this.mMinuteHandWidth / 2.0f), this.mSweepHandPaint);
        }
        this.type = (this.type + 1) % 3;
        canvas.restore();
        setRefreshRectCoordinates((int) cos, (int) sin);
    }

    private void drawHexagon(Canvas canvas, float f, float f2, float f3, Paint paint) {
        float sqrt = (float) ((Math.sqrt(3.0d) * f3) / 2.0d);
        this.shapePath.reset();
        float f4 = f2 + f3;
        this.shapePath.moveTo(f, f4);
        float f5 = f - sqrt;
        float f6 = f3 / 2.0f;
        float f7 = f2 + f6;
        this.shapePath.lineTo(f5, f7);
        float f8 = f2 - f6;
        this.shapePath.lineTo(f5, f8);
        this.shapePath.lineTo(f, f2 - f3);
        float f9 = sqrt + f;
        this.shapePath.lineTo(f9, f8);
        this.shapePath.lineTo(f9, f7);
        this.shapePath.lineTo(f, f4);
        canvas.drawPath(this.shapePath, paint);
    }

    private void drawTriangle(Canvas canvas, float f, float f2, float f3, Paint paint) {
        float sqrt = (float) ((Math.sqrt(3.0d) * f3) / 2.0d);
        this.shapePath.reset();
        float f4 = f - sqrt;
        float f5 = (f3 / 2.0f) + f2;
        this.shapePath.moveTo(f4, f5);
        this.shapePath.lineTo(f, f2 - f3);
        this.shapePath.lineTo(f + sqrt, f5);
        this.shapePath.lineTo(f4, f5);
        canvas.drawPath(this.shapePath, paint);
    }

    private static float dipToPx(float f) {
        return TypedValue.applyDimension(1, f, Resources.getSystem().getDisplayMetrics());
    }

    private void setRefreshRectCoordinates(int i, int i2) {
        this.mRefreshRectLeft = Math.min(this.mRefreshRectLeft, i);
        this.mRefreshRectTop = Math.min(this.mRefreshRectTop, i2);
        this.mRefreshRectRight = Math.max(this.mRefreshRectRight, i);
        this.mRefreshRectBottom = Math.max(this.mRefreshRectBottom, i2);
    }

    public void setSweepHandColor(int i) {
        this.mHourHandColor = i;
        this.mHourHandPaint.setColor(i);
        invalidate();
    }

    public void setSweepHandWidth(int i) {
        float f = i;
        this.mMinuteHandWidth = f;
        this.mMinuteHandPaint.setStrokeWidth(f);
        invalidate();
    }
}
