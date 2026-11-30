package com.stario.launcher.p001ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Shader;
import android.util.AttributeSet;
import androidx.core.view.ViewCompat;
import carbon.widget.ImageView;

/* loaded from: classes2.dex */
public class RecyclerImageView extends ImageView {
    private static final int DIRTY_FLAG_LEFT = 4;
    private static final int DIRTY_FLAG_RIGHT = 8;
    private static final int[] FADE_COLORS = {Color.argb(0.3f, 0.0f, 0.0f, 0.0f), Color.argb(0.65f, 0.0f, 0.0f, 0.0f), Color.argb(0.88f, 0.0f, 0.0f, 0.0f), ViewCompat.MEASURED_STATE_MASK};
    private static final int[] FADE_COLORS_REVERSE = {ViewCompat.MEASURED_STATE_MASK, Color.argb(0.88f, 0.0f, 0.0f, 0.0f), Color.argb(0.5f, 0.0f, 0.0f, 0.0f), Color.argb(0.3f, 0.0f, 0.0f, 0.0f)};
    private int gradientDirtyFlags;
    private Paint gradientPaintLeft;
    private Paint gradientPaintRight;
    private Rect gradientRectLeft;
    private Rect gradientRectRight;

    public RecyclerImageView(Context context) {
        super(context);
        init();
    }

    public RecyclerImageView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        init();
    }

    public RecyclerImageView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        init();
    }

    private void init() {
        PorterDuffXfermode porterDuffXfermode = new PorterDuffXfermode(PorterDuff.Mode.DST_IN);
        Paint paint = new Paint(1);
        this.gradientPaintLeft = paint;
        paint.setXfermode(porterDuffXfermode);
        Paint paint2 = new Paint(1);
        this.gradientPaintRight = paint2;
        paint2.setXfermode(porterDuffXfermode);
        this.gradientDirtyFlags = 12;
        this.gradientRectLeft = new Rect();
        this.gradientRectRight = new Rect();
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        if (i != i3) {
            this.gradientDirtyFlags = this.gradientDirtyFlags | 4 | 8;
        }
    }

    @Override // carbon.widget.ImageView, android.view.View
    public void draw(Canvas canvas) {
        try {
            int width = getWidth();
            int height = getHeight();
            if (getVisibility() != 8 && width != 0 && height != 0) {
                int i = this.gradientDirtyFlags;
                if ((i & 4) == 4) {
                    this.gradientDirtyFlags = i & (-5);
                    initLeftGradient();
                }
                int i2 = this.gradientDirtyFlags;
                if ((i2 & 8) == 8) {
                    this.gradientDirtyFlags = i2 & (-9);
                    initRightGradient();
                }
                int saveLayer = canvas.saveLayer(0.0f, 0.0f, getWidth(), getHeight(), null, 31);
                super.draw(canvas);
                canvas.drawRect(this.gradientRectLeft, this.gradientPaintLeft);
                canvas.drawRect(this.gradientRectRight, this.gradientPaintRight);
                canvas.restoreToCount(saveLayer);
                return;
            }
            super.draw(canvas);
        } catch (Exception unused) {
            invalidate();
        }
    }

    @Override // android.widget.ImageView, android.view.View
    public void onDraw(Canvas canvas) {
        try {
            super.onDraw(canvas);
        } catch (Exception unused) {
            invalidate();
        }
    }

    private void initLeftGradient() {
        int min = Math.min(getWidth() / 2, (getWidth() - getPaddingLeft()) - getPaddingRight());
        int paddingLeft = getPaddingLeft();
        int paddingTop = getPaddingTop();
        int i = min + paddingLeft;
        this.gradientRectLeft.set(paddingLeft, paddingTop, i, getHeight() - getPaddingBottom());
        float f = paddingTop;
        this.gradientPaintLeft.setShader(new LinearGradient(paddingLeft, f, i, f, FADE_COLORS, (float[]) null, Shader.TileMode.CLAMP));
    }

    private void initRightGradient() {
        int width = (getWidth() - getPaddingLeft()) - getPaddingRight();
        int min = Math.min(getWidth() / 2, width);
        int paddingLeft = (getPaddingLeft() + width) - min;
        int paddingTop = getPaddingTop();
        int i = min + paddingLeft;
        this.gradientRectRight.set(paddingLeft, paddingTop, i, getHeight() - getPaddingBottom());
        float f = paddingTop;
        this.gradientPaintRight.setShader(new LinearGradient(paddingLeft, f, i, f, FADE_COLORS_REVERSE, (float[]) null, Shader.TileMode.CLAMP));
    }
}
