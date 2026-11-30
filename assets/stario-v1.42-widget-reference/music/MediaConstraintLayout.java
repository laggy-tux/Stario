package com.stario.launcher.p001ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.util.AttributeSet;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.stario.launcher.irshulx.utilities.Utilities;

/* loaded from: classes2.dex */
public class MediaConstraintLayout extends ConstraintLayout {
    private final Path path;

    public MediaConstraintLayout(Context context) {
        super(context);
        this.path = new Path();
        setLayerType(2, null);
    }

    public MediaConstraintLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.path = new Path();
        setLayerType(2, null);
    }

    public MediaConstraintLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.path = new Path();
        setLayerType(2, null);
    }

    @Override // android.view.View
    public void setScaleY(float f) {
        super.setScaleY(f);
        invalidate();
    }

    @Override // androidx.constraintlayout.widget.ConstraintLayout, android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(clip(canvas));
    }

    @Override // android.view.View
    public void draw(Canvas canvas) {
        super.draw(clip(canvas));
    }

    public Canvas clip(Canvas canvas) {
        this.path.reset();
        this.path.moveTo(0.0f, 0.0f);
        this.path.addArc(0.0f, 0.0f, Utilities.dpToPx(getContext(), 60.0f), Utilities.dpToPx(getContext(), 60.0f) / getScaleY(), 180.0f, 90.0f);
        this.path.lineTo(getWidth() - Utilities.dpToPx(getContext(), 30.0f), 0.0f);
        this.path.addArc(getWidth() - Utilities.dpToPx(getContext(), 60.0f), 0.0f, getWidth(), Utilities.dpToPx(getContext(), 60.0f) / getScaleY(), 270.0f, 90.0f);
        this.path.lineTo(getWidth(), getHeight() - (Utilities.dpToPx(getContext(), 30.0f) / getScaleY()));
        this.path.addArc(getWidth() - Utilities.dpToPx(getContext(), 60.0f), getHeight() - (Utilities.dpToPx(getContext(), 60.0f) / getScaleY()), getWidth(), getHeight(), 0.0f, 90.0f);
        this.path.lineTo(Utilities.dpToPx(getContext(), 30.0f), getHeight());
        this.path.lineTo(getWidth() - Utilities.dpToPx(getContext(), 30.0f), 0.0f);
        this.path.addArc(0.0f, getHeight() - (Utilities.dpToPx(getContext(), 60.0f) / getScaleY()), Utilities.dpToPx(getContext(), 60.0f), getHeight(), 90.0f, 90.0f);
        this.path.lineTo(0.0f, Utilities.dpToPx(getContext(), 30.0f) / getScaleY());
        this.path.lineTo(getWidth() - Utilities.dpToPx(getContext(), 30.0f), 0.0f);
        canvas.clipPath(this.path);
        return canvas;
    }
}
