// ===== Extracted from Launcher.java (decompiled by jadx). C1486R == R. Line numbers refer to the full decompiled file.
// ----- findViewById wiring for battery + media widgets (lines 301-320)
        this.widgetsParent = (CustomScrollView) flexboxLayout.getParent().getParent();
        this.buttons = findViewById(C1486R.id.buttons);
        this.topContrast = findViewById(C1486R.id.top_contrast);
        this.bottomContrast = findViewById(C1486R.id.bottom_contrast);
        this.albumCover = (ImageView) findViewById(C1486R.id.album_cover);
        this.container = findViewById(C1486R.id.container_pill);
        this.aboutArtist = (TextView) findViewById(C1486R.id.about_artist);
        this.previewText = (TextView) findViewById(C1486R.id.preview_text);
        this.aboutSong = (TextView) findViewById(C1486R.id.about_song);
        this.media = (ConstraintLayout) findViewById(C1486R.id.container_media);
        this.mediaPreview = (ConstraintLayout) findViewById(C1486R.id.preview_media);
        this.playPause = (CustomImageView) findViewById(C1486R.id.play_pause);
        this.rewind = (CustomImageView) findViewById(C1486R.id.rewind);
        this.forward = (CustomImageView) findViewById(C1486R.id.forward);
        this.main = (ClosingAnimationConstraint) findViewById(C1486R.id.main);
        this.progressBar = (CircularProgressIndicator) findViewById(C1486R.id.progress_circular);
        ImageView imageView = (ImageView) findViewById(C1486R.id.phone);
        final ImageView imageView2 = (ImageView) findViewById(C1486R.id.bolt);
        final TextView textView = (TextView) findViewById(C1486R.id.battery_percentage);
        this.textParent = (View) this.aboutSong.getParent().getParent();

// ----- Battery receiver registration (lines 746-777)
        this.broadcastReceiverBattery = new BroadcastReceiver() { // from class: com.stario.launcher.Launcher.8
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                int intExtra = intent.getIntExtra("level", -1);
                int intExtra2 = intent.getIntExtra("scale", -1);
                int intExtra3 = intent.getIntExtra(NotificationCompat.CATEGORY_STATUS, -1);
                int i = 0;
                boolean z = intExtra3 == 2 || intExtra3 == 5;
                if (z) {
                    imageView2.setImageResource(C1486R.drawable.ic_bolt);
                } else if (intExtra <= 20) {
                    imageView2.setImageResource(C1486R.drawable.ic_warning);
                }
                ImageView imageView3 = imageView2;
                if (!z && intExtra > 20) {
                    i = 4;
                }
                imageView3.setVisibility(i);
                int i2 = (int) ((intExtra * 100) / intExtra2);
                textView.setText(i2 + "%");
                Launcher.this.progressBar.setProgress(i2, 100.0d);
            }
        };
        if (this.displayMetrics.heightPixels / this.displayMetrics.widthPixels < 1.3f) {
            this.preloadedWidgets.setVisibility(8);
        }
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(this.broadcastReceiverBattery, new IntentFilter("android.intent.action.BATTERY_CHANGED"), 2);
        } else {
            registerReceiver(this.broadcastReceiverBattery, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
        }
        this.broadcastReceiverNotifications = new BroadcastReceiver() { // from class: com.stario.launcher.Launcher.9

// ----- Unregister in onDestroy (lines 2888-2893)
        }
        try {
            unregisterReceiver(this.broadcastReceiverBattery);
        } catch (Exception unused3) {
            Log.e(TAG, "onDestroy: Battery receiver not registered");
        }
