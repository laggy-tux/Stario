package com.stario.launcher.p001ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.appcompat.widget.AppCompatSeekBar;
import com.stario.launcher.p001ui.RxBus;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;

/* loaded from: classes2.dex */
public class WaveSlider extends AppCompatSeekBar {
    CustomScrollView coordinator;
    float initX;
    float initY;
    int[] location;
    private boolean swipe;

    public WaveSlider(Context context) {
        super(context);
        this.location = new int[2];
        this.initY = -1.0f;
        this.initX = -1.0f;
        this.swipe = false;
        this.coordinator = null;
        init();
    }

    public WaveSlider(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.location = new int[2];
        this.initY = -1.0f;
        this.initX = -1.0f;
        this.swipe = false;
        this.coordinator = null;
        init();
    }

    public WaveSlider(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.location = new int[2];
        this.initY = -1.0f;
        this.initX = -1.0f;
        this.swipe = false;
        this.coordinator = null;
        init();
    }

    public void init() {
        RxBus.getInstance().toObservable().subscribe(new Observer<RxBus.Event>() { // from class: com.stario.launcher.ui.WaveSlider.1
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
                WaveSlider.this.onTouchEvent(event.event);
                WaveSlider.this.coordinator = event.parent;
            }
        });
    }

    @Override // android.widget.AbsSeekBar, android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            getLocationOnScreen(this.location);
            if (this.location[0] < motionEvent.getRawX() && this.location[0] + getWidth() > motionEvent.getRawX() && this.location[1] < motionEvent.getRawY() && this.location[1] + getHeight() > motionEvent.getRawY()) {
                this.initY = motionEvent.getRawY();
                this.initX = motionEvent.getRawX();
                this.swipe = true;
            }
        }
        if (this.swipe && this.initX > 0.0f && this.initY > 0.0f && motionEvent.getAction() == 2 && (this.initX != motionEvent.getRawX() || this.initY != motionEvent.getRawY())) {
            if (Math.abs(motionEvent.getRawX() - this.initX) > Math.abs(motionEvent.getRawY() - this.initY)) {
                CustomScrollView customScrollView = this.coordinator;
                if (customScrollView != null) {
                    customScrollView.disableScroll();
                }
            } else {
                this.swipe = false;
            }
            this.initY = -1.0f;
        }
        motionEvent.setLocation(motionEvent.getRawX() - this.location[0], motionEvent.getRawY());
        if (motionEvent.getAction() == 1 || motionEvent.getAction() == 3) {
            if (this.swipe) {
                super.onTouchEvent(motionEvent);
            }
            this.swipe = false;
        }
        return this.swipe && super.onTouchEvent(motionEvent);
    }
}
