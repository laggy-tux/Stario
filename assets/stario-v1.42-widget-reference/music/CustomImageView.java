package com.stario.launcher.p001ui;

import android.content.Context;
import android.util.AttributeSet;
import carbon.widget.ImageView;

/* loaded from: classes2.dex */
public class CustomImageView extends ImageView {
    float cornerRadius;

    public CustomImageView(Context context) {
        super(context);
        this.cornerRadius = 0.0f;
        this.cornerRadius = context.getResources().getDisplayMetrics().density * 15.0f;
    }

    public CustomImageView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.cornerRadius = 0.0f;
        this.cornerRadius = context.getResources().getDisplayMetrics().density * 15.0f;
    }

    public CustomImageView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.cornerRadius = 0.0f;
        this.cornerRadius = context.getResources().getDisplayMetrics().density * 15.0f;
    }

    @Override // carbon.widget.ImageView, carbon.view.ShapeModelView
    public void setCornerRadius(float f) {
        this.cornerRadius = f;
        super.setCornerRadius(f);
    }

    public float getCornerRadius() {
        return this.cornerRadius;
    }
}
