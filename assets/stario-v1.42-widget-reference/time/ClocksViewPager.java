package com.stario.launcher.p001ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.viewpager.widget.ViewPager;
import com.stario.launcher.p001ui.RxBus;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;

/* loaded from: classes2.dex */
public class ClocksViewPager extends ViewPager {
    CustomScrollView coordinator;
    float initX;
    float initY;
    int[] location;
    private boolean swipe;

    public ClocksViewPager(Context context) {
        super(context);
        this.coordinator = null;
        this.location = new int[2];
        this.initY = -1.0f;
        this.initX = -1.0f;
        this.swipe = false;
        init();
    }

    public ClocksViewPager(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.coordinator = null;
        this.location = new int[2];
        this.initY = -1.0f;
        this.initX = -1.0f;
        this.swipe = false;
        init();
    }

    public void init() {
        RxBus.getInstance().toObservable().subscribe(new Observer<RxBus.Event>() { // from class: com.stario.launcher.ui.ClocksViewPager.1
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
                ClocksViewPager.this.onTouchEvent(event.event);
                ClocksViewPager.this.coordinator = event.parent;
            }
        });
    }

    @Override // androidx.viewpager.widget.ViewPager, android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        getLocationOnScreen(this.location);
        if (motionEvent.getAction() == 0 && this.location[0] > motionEvent.getRawX() && this.location[0] - getWidth() < motionEvent.getRawX() && this.location[1] > motionEvent.getRawY() && this.location[1] - getHeight() < motionEvent.getRawY()) {
            this.initY = motionEvent.getRawY();
            this.initX = motionEvent.getRawX();
            this.swipe = true;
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
        if (motionEvent.getAction() == 1 || motionEvent.getAction() == 3) {
            super.onTouchEvent(motionEvent);
            this.swipe = false;
        }
        return this.swipe && super.onTouchEvent(motionEvent);
    }
}
