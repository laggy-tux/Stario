package com.stario.launcher.p001ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import com.stario.launcher.p001ui.RxBus;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;

/* loaded from: classes2.dex */
public class CustomImageButton extends CustomImageView {
    private float initX;
    private float initY;
    private long lastAction;
    private final int[] location;
    private long time;
    private boolean touch;

    public CustomImageButton(Context context) {
        super(context);
        this.location = new int[2];
        this.initY = -1.0f;
        this.initX = -1.0f;
        this.touch = false;
        this.time = 0L;
        this.lastAction = 0L;
        init();
    }

    public CustomImageButton(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.location = new int[2];
        this.initY = -1.0f;
        this.initX = -1.0f;
        this.touch = false;
        this.time = 0L;
        this.lastAction = 0L;
        init();
    }

    public CustomImageButton(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.location = new int[2];
        this.initY = -1.0f;
        this.initX = -1.0f;
        this.touch = false;
        this.time = 0L;
        this.lastAction = 0L;
        init();
    }

    public void init() {
        RxBus.getInstance().toObservable().subscribe(new Observer<RxBus.Event>() { // from class: com.stario.launcher.ui.CustomImageButton.1
            @Override // io.reactivex.rxjava3.core.Observer
            public void onComplete() {
            }

            @Override // io.reactivex.rxjava3.core.Observer
            public void onError(Throwable th) {
            }

            @Override // io.reactivex.rxjava3.core.Observer
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.rxjava3.core.Observer
            public void onNext(RxBus.Event event) {
                CustomImageButton.this.onTouchEvent(event.event);
            }
        });
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        getLocationOnScreen(this.location);
        if (motionEvent.getAction() == 0) {
            this.time = System.currentTimeMillis();
            if (this.location[0] - 30 < motionEvent.getRawX() && this.location[0] + getWidth() + 30 > motionEvent.getRawX() && this.location[1] - 30 < motionEvent.getRawY() && this.location[1] + getHeight() + 30 > motionEvent.getRawY()) {
                this.initY = motionEvent.getRawY();
                this.initX = motionEvent.getRawX();
                this.touch = true;
                setClickable(true);
            } else {
                this.initY = Float.POSITIVE_INFINITY;
                this.initX = Float.POSITIVE_INFINITY;
                this.touch = false;
                setClickable(false);
            }
        }
        if (this.touch && motionEvent.getAction() == 2 && (Math.abs(motionEvent.getRawX() - this.initX) > 20.0f || Math.abs(motionEvent.getRawY() - this.initY) > 20.0f)) {
            this.touch = false;
            setClickable(false);
        }
        if (motionEvent.getAction() == 1) {
            super.onTouchEvent(motionEvent);
            if (this.touch && System.currentTimeMillis() - this.time <= 100) {
                performClick();
            }
            this.lastAction = System.currentTimeMillis();
            this.touch = false;
            setClickable(false);
        }
        return this.touch && super.onTouchEvent(motionEvent);
    }

    @Override // android.view.View
    public boolean performClick() {
        if (System.currentTimeMillis() - this.lastAction < 10) {
            return false;
        }
        this.lastAction = System.currentTimeMillis();
        return super.performClick();
    }
}
