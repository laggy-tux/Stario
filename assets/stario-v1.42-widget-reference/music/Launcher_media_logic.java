// ===== Media widget logic extracted from Launcher.java (jadx). Line numbers refer to the full decompiled file.
// ----- updateMediaPlayer / checkSession / updateSession + click handlers (1994-2330)
    public void updateMediaPlayer() {
        if (this.sharedPreferences.getBoolean("isMAon", false) && this.displayMetrics.heightPixels / this.displayMetrics.widthPixels >= 1.3f) {
            this.isUpdating = true;
            try {
                List<MediaController> activeSessions = ((MediaSessionManager) getSystemService("media_session")).getActiveSessions(new ComponentName(this, (Class<?>) NotificationsService.class));
                if (activeSessions.size() != 0) {
                    Iterator<MediaController> it = activeSessions.iterator();
                    while (it.hasNext()) {
                        it.next().registerCallback(new MediaController.Callback() { // from class: com.stario.launcher.Launcher.17
                            @Override // android.media.session.MediaController.Callback
                            public void onSessionDestroyed() {
                                Launcher.this.updateMediaPlayer();
                                super.onSessionDestroyed();
                            }

                            @Override // android.media.session.MediaController.Callback
                            public void onPlaybackStateChanged(PlaybackState playbackState) {
                                Launcher.this.checkSession();
                                Launcher.this.updatePlaybackState();
                                super.onPlaybackStateChanged(playbackState);
                            }

                            @Override // android.media.session.MediaController.Callback
                            public void onMetadataChanged(MediaMetadata mediaMetadata) {
                                Launcher.this.updateSession();
                                super.onMetadataChanged(mediaMetadata);
                            }
                        });
                    }
                    MediaController mediaController = activeSessions.get(0);
                    this.session = mediaController;
                    if (mediaController == null) {
                        disableMusicWidget();
                        return;
                    }
                    updateSession();
                } else {
                    disableMusicWidget();
                }
            } catch (Exception unused) {
                disableMusicWidget();
            }
            this.isUpdating = this.schedule.size() != 0;
        } else {
            disableMusicWidget();
        }
        this.aboutArtist.setOnTouchListener(new View.OnTouchListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda22
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return Launcher.lambda$updateMediaPlayer$19(view, motionEvent);
            }
        });
        this.aboutSong.setOnTouchListener(new View.OnTouchListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda33
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return Launcher.lambda$updateMediaPlayer$20(view, motionEvent);
            }
        });
        Map<String, ?> all = this.widgetState.getAll();
        if (this.widgets.getChildCount() == 0) {
            handleRestoreWidgets(new ArrayList<>(all.values()));
        } else {
            updatePaddings();
        }
    }

    private void updatePaddings() {
        int childCount = this.widgets.getChildCount();
        for (int i = 0; i < childCount; i++) {
            LauncherAppWidgetHostView findWidgetHostView = findWidgetHostView((ViewGroup) this.widgets.getChildAt(i));
            if (findWidgetHostView != null) {
                findWidgetHostView.setPadding(0, 0, 0, 0);
            }
        }
    }

    public void checkSession() {
        try {
            List<MediaController> activeSessions = ((MediaSessionManager) getSystemService("media_session")).getActiveSessions(new ComponentName(this, (Class<?>) NotificationsService.class));
            if (activeSessions.get(0) == null || activeSessions.get(0).getPackageName().equals(this.session.getPackageName())) {
                return;
            }
            updateMediaPlayer();
        } catch (Exception unused) {
            disableMusicWidget();
        }
    }

    public void updateSession() {
        MediaMetadata metadata = this.session.getMetadata();
        if (metadata != null) {
            String string = metadata.getString("android.media.metadata.TITLE");
            String string2 = metadata.getString("android.media.metadata.ARTIST");
            Bitmap bitmap = metadata.getBitmap("android.media.metadata.ART");
            String string3 = metadata.getString("android.media.metadata.ART_URI");
            if (string == null) {
                string = "";
            }
            if (string2 == null) {
                string2 = getResources().getString(C1486R.string.unknown_artist);
            }
            if (bitmap == null || bitmap.getWidth() <= 10 || bitmap.getHeight() <= 10) {
                bitmap = metadata.getBitmap("android.media.metadata.ALBUM_ART");
            }
            if (bitmap == null || bitmap.getWidth() <= 10 || bitmap.getHeight() <= 10) {
                bitmap = metadata.getBitmap("android.media.metadata.DISPLAY_ICON");
            }
            if (string3 == null || string3.equals("")) {
                string3 = metadata.getString("android.media.metadata.ALBUM_ART_URI");
            }
            if (string3 == null || string3.equals("")) {
                string3 = metadata.getString("android.media.metadata.DISPLAY_ICON_URI");
            }
            if (string.length() > 0) {
                this.playPause.setOnClickListener(new View.OnClickListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda10
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        Launcher.this.m610lambda$updateSession$21$comstariolauncherLauncher(view);
                    }
                });
                this.rewind.setOnClickListener(new View.OnClickListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda12
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        Launcher.this.m611lambda$updateSession$22$comstariolauncherLauncher(view);
                    }
                });
                this.forward.setOnClickListener(new View.OnClickListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda13
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        Launcher.this.m612lambda$updateSession$23$comstariolauncherLauncher(view);
                    }
                });
                this.media.setOnClickListener(new View.OnClickListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda14
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        Launcher.this.m616lambda$updateSession$27$comstariolauncherLauncher(view);
                    }
                });
                final String trim = string.trim();
                final String trim2 = string2.trim();
                if (!this.aboutSong.getText().equals(trim)) {
                    this.schedule.add(true);
                    this.aboutSong.animate().alpha(0.0f).setDuration(150L).withEndAction(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda15
                        @Override // java.lang.Runnable
                        public final void run() {
                            Launcher.this.m621lambda$updateSession$32$comstariolauncherLauncher(trim);
                        }
                    });
                }
                if (trim2.length() > 0) {
                    if (!this.aboutArtist.getText().equals(trim2)) {
                        this.schedule.add(true);
                        this.aboutArtist.animate().alpha(0.0f).setDuration(150L).withEndAction(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda16
                            @Override // java.lang.Runnable
                            public final void run() {
                                Launcher.this.m626lambda$updateSession$37$comstariolauncherLauncher(trim2);
                            }
                        });
                    }
                } else {
                    this.aboutArtist.setText("");
                    this.aboutArtist.setVisibility(4);
                }
                this.mediaHandler.removeCallbacksAndMessages(null);
                m633lambda$updateSlider$40$comstariolauncherLauncher(metadata);
                this.slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.stario.launcher.Launcher.18
                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
                    }

                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onStopTrackingTouch(SeekBar seekBar) {
                        if (Launcher.this.session.getTransportControls() != null) {
                            Launcher.this.session.getTransportControls().seekTo(seekBar.getProgress() * 1000);
                            Launcher.this.skipUpdate = 2;
                        }
                    }
                });
                if (string3 != null && !string3.equals("")) {
                    updateAlbumArt(bitmap, string3);
                } else {
                    updateAlbumArt(bitmap, null);
                }
                updatePlaybackState();
                this.media.setVisibility(0);
                this.mediaPreview.setVisibility(4);
                if (this.media.getAlpha() < 1.0f && this.viewPager.getCurrentItem() == 1 && this.behavior.getState() == 4) {
                    this.schedule.add(true);
                    this.media.animate().alpha(1.0f).setDuration(150L).withEndAction(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda17
                        @Override // java.lang.Runnable
                        public final void run() {
                            Launcher.this.m628lambda$updateSession$39$comstariolauncherLauncher();
                        }
                    });
                    return;
                }
                return;
            }
            disableMusicWidget();
            return;
        }
        disableMusicWidget();
    }

    /* renamed from: lambda$updateSession$21$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m610lambda$updateSession$21$comstariolauncherLauncher(View view) {
        this.clicked = true;
        if (this.sharedPreferences.getBoolean("vibrations", true)) {
            ((Vibrator) getSystemService("vibrator")).vibrate(VibrationEffect.createOneShot(1L, 255));
        }
        try {
            if (this.session.getPlaybackState().getState() == 3) {
                this.session.getTransportControls().pause();
            } else {
                this.session.getTransportControls().play();
            }
            view.startAnimation(AnimationUtils.loadAnimation(view.getContext(), C1486R.anim.bounce));
        } catch (Exception unused) {
            Log.w(TAG, "updateMediaPlayer: Unable to change play state!");
        }
    }

    /* renamed from: lambda$updateSession$22$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m611lambda$updateSession$22$comstariolauncherLauncher(View view) {
        this.clicked = true;
        if (this.sharedPreferences.getBoolean("vibrations", true)) {
            ((Vibrator) getSystemService("vibrator")).vibrate(VibrationEffect.createOneShot(1L, 255));
        }
        try {
            this.session.getTransportControls().skipToPrevious();
            this.skipUpdate = 2;
            view.startAnimation(AnimationUtils.loadAnimation(view.getContext(), C1486R.anim.bounce_left));
        } catch (Exception unused) {
            Log.w(TAG, "updateMediaPlayer: Unable to rewind song!");
        }
    }

    /* renamed from: lambda$updateSession$23$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m612lambda$updateSession$23$comstariolauncherLauncher(View view) {
        this.clicked = true;
        if (this.sharedPreferences.getBoolean("vibrations", true)) {
            ((Vibrator) getSystemService("vibrator")).vibrate(VibrationEffect.createOneShot(1L, 255));
        }
        try {
            this.session.getTransportControls().skipToNext();
            this.skipUpdate = 2;
            view.startAnimation(AnimationUtils.loadAnimation(view.getContext(), C1486R.anim.bounce_right));
        } catch (Exception unused) {
            Log.w(TAG, "updateMediaPlayer: Unable to skip song!");
        }
    }

    /* renamed from: lambda$updateSession$27$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m616lambda$updateSession$27$comstariolauncherLauncher(final View view) {
        new Thread(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda34
            @Override // java.lang.Runnable
            public final void run() {
                Launcher.this.m615lambda$updateSession$26$comstariolauncherLauncher(view);
            }
        }).start();
    }

    /* renamed from: lambda$updateSession$26$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m615lambda$updateSession$26$comstariolauncherLauncher(final View view) {
        try {
            Thread.sleep(1L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        runOnUiThread(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda66
            @Override // java.lang.Runnable
            public final void run() {
                Launcher.this.m614lambda$updateSession$25$comstariolauncherLauncher(view);
            }
        });
    }

    /* renamed from: lambda$updateSession$25$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m614lambda$updateSession$25$comstariolauncherLauncher(View view) {
        try {
            if (!this.clicked) {
                if (this.sharedPreferences.getBoolean("vibrations", true)) {
                    ((Vibrator) getSystemService("vibrator")).vibrate(VibrationEffect.createOneShot(1L, 255));
                }
                view.startAnimation(AnimationUtils.loadAnimation(view.getContext(), C1486R.anim.bounce_small));
                startActivity(view.getContext().getPackageManager().getLaunchIntentForPackage(this.session.getPackageName()), ActivityOptions.makeBasic().toBundle());
            }
            view.postDelayed(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    Launcher.this.m613lambda$updateSession$24$comstariolauncherLauncher();
                }
            }, 10L);
        } catch (Exception unused) {
            Log.w(TAG, "updateMediaPlayer: Unable to open package!");
            this.clicked = false;
        }
    }

    /* renamed from: lambda$updateSession$24$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m613lambda$updateSession$24$comstariolauncherLauncher() {
        this.clicked = false;
    }

    /* renamed from: lambda$updateSession$32$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m621lambda$updateSession$32$comstariolauncherLauncher(final String str) {
        runOnUiThread(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                Launcher.this.m620lambda$updateSession$31$comstariolauncherLauncher(str);
            }
        });
    }

    /* renamed from: lambda$updateSession$31$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m620lambda$updateSession$31$comstariolauncherLauncher(String str) {
        this.aboutSong.setText(str);
        this.aboutSong.post(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda31
            @Override // java.lang.Runnable
            public final void run() {
                Launcher.this.m619lambda$updateSession$30$comstariolauncherLauncher();
            }
        });
    }

    /* renamed from: lambda$updateSession$29$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m618lambda$updateSession$29$comstariolauncherLauncher() {
        runOnUiThread(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda41
            @Override // java.lang.Runnable
            public final void run() {
                Launcher.this.m617lambda$updateSession$28$comstariolauncherLauncher();
            }
        });

// ----- updateAlbumArt / updateSlider / updatePlayerColors (2419-2552)
    public void updateAlbumArt(Bitmap bitmap, String str) {
        InputStream fileInputStream;
        if (str != null) {
            try {
                if (Uri.parse(str).getScheme().equals("content")) {
                    fileInputStream = getContentResolver().openInputStream(Uri.parse(str));
                } else {
                    fileInputStream = new FileInputStream(str);
                }
                bitmap = BitmapFactory.decodeStream(fileInputStream);
            } catch (Exception unused) {
                updateAlbumArt(bitmap, null);
                return;
            }
        }
        if (bitmap == null || bitmap.sameAs(this.currentUri) || System.currentTimeMillis() - this.time <= 150) {
            return;
        }
        this.currentUri = bitmap;
        ImageView imageView = this.albumCover;
        imageView.setBackground(imageView.getDrawable());
        if (this.currentUri.isRecycled()) {
            return;
        }
        Glide.with(getBaseContext()).load(this.currentUri).transition(DrawableTransitionOptions.withCrossFade(150)).listener(new RequestListener<Drawable>() { // from class: com.stario.launcher.Launcher.19
            @Override // com.bumptech.glide.request.RequestListener
            public boolean onLoadFailed(GlideException glideException, Object obj, Target<Drawable> target, boolean z) {
                return false;
            }

            @Override // com.bumptech.glide.request.RequestListener
            public boolean onResourceReady(Drawable drawable, Object obj, Target<Drawable> target, DataSource dataSource, boolean z) {
                Launcher.this.updatePlayerColors(drawable);
                Launcher.this.time = System.currentTimeMillis();
                return false;
            }
        }).into(this.albumCover);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: updateSlider, reason: merged with bridge method [inline-methods] */
    public void m633lambda$updateSlider$40$comstariolauncherLauncher(final MediaMetadata mediaMetadata) {
        PlaybackState playbackState = this.session.getPlaybackState();
        if (playbackState != null) {
            if (this.skipUpdate == 0) {
                int position = (int) (playbackState.getPosition() / 1000);
                this.slider.setMax((int) (mediaMetadata.getLong("android.media.metadata.DURATION") / 1000));
                this.slider.setProgress(position, true);
            }
            this.mediaHandler.postDelayed(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda38
                @Override // java.lang.Runnable
                public final void run() {
                    Launcher.this.m633lambda$updateSlider$40$comstariolauncherLauncher(mediaMetadata);
                }
            }, 1000L);
        }
        this.skipUpdate = Math.max(0, this.skipUpdate - 1);
    }

    public void updatePlayerColors(Drawable drawable) {
        new Palette.Builder(BitmapManipulations.drawableToBitmap(drawable)).generate(new Palette.PaletteAsyncListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda3
            @Override // androidx.palette.graphics.Palette.PaletteAsyncListener
            public final void onGenerated(Palette palette) {
                Launcher.this.m609lambda$updatePlayerColors$43$comstariolauncherLauncher(palette);
            }
        });
    }

    /* renamed from: lambda$updatePlayerColors$43$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m609lambda$updatePlayerColors$43$comstariolauncherLauncher(Palette palette) {
        if (palette != null) {
            Palette.Swatch dominantSwatch = palette.getDominantSwatch();
            if (dominantSwatch == null) {
                dominantSwatch = palette.getMutedSwatch();
            }
            if (dominantSwatch == null) {
                dominantSwatch = palette.getVibrantSwatch();
            }
            if (dominantSwatch != null) {
                int rgb = dominantSwatch.getRgb();
                int titleTextColor = dominantSwatch.getTitleTextColor();
                int argb = Color.argb(255, Color.red(titleTextColor), Color.green(titleTextColor), Color.blue(titleTextColor));
                int color = ((ColorDrawable) this.media.getBackground()).getColor();
                ValueAnimator valueAnimator = this.colorAnimation;
                if (valueAnimator != null) {
                    valueAnimator.cancel();
                }
                ValueAnimator ofObject = ValueAnimator.ofObject(new ArgbEvaluator(), Integer.valueOf(color), Integer.valueOf(rgb));
                this.colorAnimation = ofObject;
                ofObject.setDuration(200L);
                this.colorAnimation.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda20
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public final void onAnimationUpdate(ValueAnimator valueAnimator2) {
                        Launcher.this.m607lambda$updatePlayerColors$41$comstariolauncherLauncher(valueAnimator2);
                    }
                });
                this.colorAnimation.start();
                int currentTextColor = this.aboutSong.getCurrentTextColor();
                ValueAnimator valueAnimator2 = this.textAnimation;
                if (valueAnimator2 != null) {
                    valueAnimator2.cancel();
                }
                ValueAnimator ofObject2 = ValueAnimator.ofObject(new ArgbEvaluator(), Integer.valueOf(currentTextColor), Integer.valueOf(argb));
                this.textAnimation = ofObject2;
                ofObject2.setDuration(200L);
                this.textAnimation.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda21
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public final void onAnimationUpdate(ValueAnimator valueAnimator3) {
                        Launcher.this.m608lambda$updatePlayerColors$42$comstariolauncherLauncher(valueAnimator3);
                    }
                });
                this.textAnimation.start();
            }
        }
    }

    /* renamed from: lambda$updatePlayerColors$41$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m607lambda$updatePlayerColors$41$comstariolauncherLauncher(ValueAnimator valueAnimator) {
        this.media.setBackgroundColor(((Integer) valueAnimator.getAnimatedValue()).intValue());
        this.playPause.setTint(((Integer) valueAnimator.getAnimatedValue()).intValue());
    }

    /* renamed from: lambda$updatePlayerColors$42$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m608lambda$updatePlayerColors$42$comstariolauncherLauncher(ValueAnimator valueAnimator) {
        this.aboutSong.setTextColor(((Integer) valueAnimator.getAnimatedValue()).intValue());
        this.aboutArtist.setTextColor(((Integer) valueAnimator.getAnimatedValue()).intValue());
        this.playPause.setBackgroundColor(((Integer) valueAnimator.getAnimatedValue()).intValue());
        this.forward.setTint(((Integer) valueAnimator.getAnimatedValue()).intValue());
        this.rewind.setTint(((Integer) valueAnimator.getAnimatedValue()).intValue());
        this.slider.setProgressTintList(ColorStateList.valueOf(((Integer) valueAnimator.getAnimatedValue()).intValue()));
        this.slider.setThumbTintList(ColorStateList.valueOf(((Integer) valueAnimator.getAnimatedValue()).intValue()));
        this.slider.setProgressBackgroundTintList(ColorStateList.valueOf(((Integer) valueAnimator.getAnimatedValue()).intValue()));
    }


// ----- updatePlaybackState (2553-2612)
    public void updatePlaybackState() {
        try {
            MediaController mediaController = this.session;
            if (mediaController == null || mediaController.getPlaybackState() == null) {
                return;
            }
            if (this.session.getPlaybackState().getState() == 3) {
                if (((Integer) this.playPause.getTag()).intValue() == C1486R.drawable.ic_play) {
                    ValueAnimator valueAnimator = this.animator;
                    if (valueAnimator != null) {
                        valueAnimator.cancel();
                    }
                    ValueAnimator ofFloat = ValueAnimator.ofFloat(this.playPause.getCornerRadius(), this.f355dp * 15.0f);
                    this.animator = ofFloat;
                    ofFloat.setDuration(200L).addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda47
                        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                        public final void onAnimationUpdate(ValueAnimator valueAnimator2) {
                            Launcher.this.m603lambda$updatePlaybackState$44$comstariolauncherLauncher(valueAnimator2);
                        }
                    });
                    this.animator.setInterpolator(new AccelerateDecelerateInterpolator());
                    this.animator.start();
                    runOnUiThread(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda48
                        @Override // java.lang.Runnable
                        public final void run() {
                            Launcher.this.m604lambda$updatePlaybackState$45$comstariolauncherLauncher();
                        }
                    });
                    this.playPause.setTag(Integer.valueOf(C1486R.drawable.ic_pause));
                    return;
                }
                return;
            }
            if (((Integer) this.playPause.getTag()).intValue() == C1486R.drawable.ic_pause) {
                ValueAnimator valueAnimator2 = this.animator;
                if (valueAnimator2 != null) {
                    valueAnimator2.cancel();
                }
                ValueAnimator ofFloat2 = ValueAnimator.ofFloat(this.playPause.getCornerRadius(), this.f355dp * 25.0f);
                this.animator = ofFloat2;
                ofFloat2.setDuration(200L).addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda49
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public final void onAnimationUpdate(ValueAnimator valueAnimator3) {
                        Launcher.this.m605lambda$updatePlaybackState$46$comstariolauncherLauncher(valueAnimator3);
                    }
                });
                this.animator.setInterpolator(new AccelerateDecelerateInterpolator());
                this.animator.start();
                runOnUiThread(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda50
                    @Override // java.lang.Runnable
                    public final void run() {
                        Launcher.this.m606lambda$updatePlaybackState$47$comstariolauncherLauncher();
                    }
                });
                this.playPause.setTag(Integer.valueOf(C1486R.drawable.ic_play));
            }
        } catch (Exception unused) {
            Log.w(TAG, "updateMediaPlayer: Unable to change play state!");
        }
    }

// ----- disableMusicWidget (2634-2663)
    public void disableMusicWidget() {
        this.media.animate().alpha(0.0f).setDuration(150L).withEndAction(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda54
            @Override // java.lang.Runnable
            public final void run() {
                Launcher.this.m579lambda$disableMusicWidget$49$comstariolauncherLauncher();
            }
        });
        this.mediaHandler.removeCallbacksAndMessages(null);
        this.slider.setOnSeekBarChangeListener(null);
        this.schedule.clear();
        this.isUpdating = false;
    }

    /* renamed from: lambda$disableMusicWidget$49$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m579lambda$disableMusicWidget$49$comstariolauncherLauncher() {
        runOnUiThread(new Runnable() { // from class: com.stario.launcher.Launcher$$ExternalSyntheticLambda46
            @Override // java.lang.Runnable
            public final void run() {
                Launcher.this.m578lambda$disableMusicWidget$48$comstariolauncherLauncher();
            }
        });
    }

    /* renamed from: lambda$disableMusicWidget$48$com-stario-launcher-Launcher, reason: not valid java name */
    /* synthetic */ void m578lambda$disableMusicWidget$48$comstariolauncherLauncher() {
        this.media.setVisibility(4);
        this.mediaPreview.setVisibility(0);
        this.media.setOnClickListener(null);
        this.playPause.setOnClickListener(null);
        this.rewind.setOnClickListener(null);
