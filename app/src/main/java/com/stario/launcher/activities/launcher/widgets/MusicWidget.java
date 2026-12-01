/*
 * Copyright (C) 2026 Răzvan Albu (original Stario code this file is derived from)
 *
 * Standalone home-screen music widget for the Stario fork. Presentation follows the
 * v1.42 music card (album art behind the text, title, artist, round play/pause button,
 * expandable transport row); session handling is adapted from v2's Media glance extension.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>
 */

package com.stario.launcher.activities.launcher.widgets;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.media.AudioAttributes;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.MultiTransformation;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.transition.DrawableCrossFadeFactory;
import com.stario.launcher.BuildConfig;
import com.stario.launcher.R;
import com.stario.launcher.activities.launcher.widgets.glance.extensions.media.Media;
import com.stario.launcher.preferences.Vibrations;
import com.stario.launcher.services.NotificationService;
import com.stario.launcher.sheet.SheetsFocusController;
import com.stario.launcher.themes.ThemedActivity;
import com.stario.launcher.ui.Measurements;
import com.stario.launcher.ui.common.glance.GlanceConstraintLayout;
import com.stario.launcher.ui.common.grid.DraggableGridItem;
import com.stario.launcher.ui.common.grid.DynamicGridLayout;
import com.stario.launcher.ui.common.media.SliderComposeView;
import com.stario.launcher.ui.utils.UiUtils;
import com.stario.launcher.ui.utils.animation.Animation;
import com.stario.launcher.utils.Utils;
import com.stario.launcher.utils.media.AccentBitmapTransformation;
import com.stario.launcher.utils.media.BlurBitmapTransformation;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.wasabeef.glide.transformations.CropSquareTransformation;

/**
 * A grid widget that exists on the home screen only while a media session is active.
 * <p>
 * Visibility rules:
 * - the widget is added to the grid when a session starts playing;
 * - it stays while that session is paused;
 * - it is removed when the session ends, when no session is active, or when the prerequisites
 * (notification listener access and the Media preference) are not met.
 * <p>
 * Its saved grid position is kept by the grid between appearances.
 */
public class MusicWidget {
    private static final String MUSIC_TAG = "MusicWidget";
    private static final String TAG = "com.stario.launcher.musicwidget";
    private static final long SEEK_TIME = 5000;
    private static final long SLIDER_POLL_MS = 200;
    private static final float MIN_BITMAP_SIZE = 256;
    // widget height at or above which the transport row (rewind, slider, skip, forward) shows
    private static final float EXPANDED_MIN_HEIGHT_DP = 140;
    private static final Integer PLAYING = 1;
    private static final Integer PAUSED = 0;

    private final Map<MediaController, MediaController.Callback> controllerCallbacks;
    private final MediaSessionManager.OnActiveSessionsChangedListener sessionsChangedListener;
    private final SharedPreferences.OnSharedPreferenceChangeListener preferenceListener;
    private final SharedPreferences preferences;
    private final ThemedActivity activity;
    private final Handler handler;

    private DynamicGridLayout.ItemLayoutData layoutData;
    private DynamicGridLayout container;
    private MediaSessionManager mediaSessionManager;
    private boolean sessionsListenerRegistered;
    private GlanceConstraintLayout root;
    private DraggableGridItem gridItem;
    private BroadcastReceiver receiver;
    private MediaController session;
    private boolean skipUpdate;
    private SliderComposeView slider;
    private ImageView playPause;
    private ImageView forward;
    private ImageView rewind;
    private ImageView cover;
    private ImageView skip;
    private TextView artist;
    private TextView song;
    private View buttons;
    private Bitmap lastCover;
    private String lastArtist;
    private String lastSong;

    public MusicWidget(ThemedActivity activity) {
        this.activity = activity;
        this.preferences = activity.getApplicationContext().getSettings();
        this.handler = new Handler(Looper.getMainLooper());
        this.controllerCallbacks = new HashMap<>();

        this.sessionsListenerRegistered = false;
        this.skipUpdate = false;
        this.session = null;
        this.lastArtist = "";
        this.lastSong = "";

        this.sessionsChangedListener = controllers -> handler.post(this::update);
        this.preferenceListener = (sharedPreferences, key) -> {
            if (Media.PREFERENCE_ENTRY.equals(key)) {
                handler.post(this::update);
            }
        };
    }

    public void attach(DynamicGridLayout container) {
        if (gridItem != null) {
            return;
        }

        this.container = container;

        mediaSessionManager = (MediaSessionManager)
                activity.getSystemService(Context.MEDIA_SESSION_SERVICE);

        gridItem = new DraggableGridItem(activity);
        gridItem.itemId = MUSIC_TAG;

        layoutData = new DynamicGridLayout.ItemLayoutData(MUSIC_TAG, 0, 3, 4, 1);
        layoutData.minColSpan = 2;
        layoutData.minRowSpan = 1;
        layoutData.maxRowSpan = 2;

        root = (GlanceConstraintLayout) activity.getLayoutInflater()
                .inflate(R.layout.home_music, gridItem, false);
        // v1.42 used a fixed 30dp corner radius on its cards
        root.setMaxRadius(Measurements.dpToPx(30));
        root.setHapticFeedbackEnabled(false);

        cover = root.findViewById(R.id.music_cover);
        song = root.findViewById(R.id.music_song);
        artist = root.findViewById(R.id.music_artist);
        playPause = root.findViewById(R.id.music_play_pause);
        buttons = root.findViewById(R.id.music_buttons);
        rewind = root.findViewById(R.id.music_rewind);
        skip = root.findViewById(R.id.music_skip);
        forward = root.findViewById(R.id.music_forward);
        slider = root.findViewById(R.id.music_slider);

        playPause.setTag(PAUSED);

        bindControls();
        bindExpansion();

        gridItem.addView(root);

        preferences.registerOnSharedPreferenceChangeListener(preferenceListener);
        registerNotificationReceiver();
        registerLifecycle();
    }

    public void detach() {
        preferences.unregisterOnSharedPreferenceChangeListener(preferenceListener);
        unregisterSessionListener();
        clearControllerCallbacks();
        handler.removeCallbacksAndMessages(null);

        if (receiver != null) {
            try {
                activity.unregisterReceiver(receiver);
            } catch (Exception exception) {
                Log.e(TAG, "Receiver not registered");
            }

            receiver = null;
        }

        if (container != null && gridItem != null && gridItem.getParent() == container) {
            container.removeItem(gridItem);
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private void registerNotificationReceiver() {
        receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                update();
            }
        };

        if (Utils.isMinimumSDK(Build.VERSION_CODES.TIRAMISU)) {
            activity.registerReceiver(receiver,
                    new IntentFilter(NotificationService.UPDATE_NOTIFICATIONS),
                    Context.RECEIVER_NOT_EXPORTED);
        } else {
            activity.registerReceiver(receiver,
                    new IntentFilter(NotificationService.UPDATE_NOTIFICATIONS));
        }
    }

    private void registerLifecycle() {
        Lifecycle lifecycle = activity.getLifecycle();
        lifecycle.addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onStart(@NonNull LifecycleOwner owner) {
                registerSessionListener();
                update();
            }

            @Override
            public void onStop(@NonNull LifecycleOwner owner) {
                // no point in polling or listening while the launcher is not visible
                unregisterSessionListener();
                clearControllerCallbacks();
                handler.removeCallbacksAndMessages(null);
            }

            @Override
            public void onDestroy(@NonNull LifecycleOwner owner) {
                detach();

                lifecycle.removeObserver(this);
            }
        });
    }

    private void registerSessionListener() {
        if (mediaSessionManager == null || sessionsListenerRegistered) {
            return;
        }

        try {
            mediaSessionManager.addOnActiveSessionsChangedListener(sessionsChangedListener,
                    new ComponentName(activity, NotificationService.class));

            sessionsListenerRegistered = true;
        } catch (SecurityException exception) {
            Log.e(TAG, "Cannot register media session listener");
        }
    }

    private void unregisterSessionListener() {
        if (mediaSessionManager != null && sessionsListenerRegistered) {
            mediaSessionManager.removeOnActiveSessionsChangedListener(sessionsChangedListener);
            sessionsListenerRegistered = false;
        }
    }

    private void clearControllerCallbacks() {
        for (Map.Entry<MediaController, MediaController.Callback> entry :
                controllerCallbacks.entrySet()) {
            entry.getKey().unregisterCallback(entry.getValue());
        }

        controllerCallbacks.clear();
    }

    // ------------------------------------------------------------------ interaction

    @SuppressLint("ClickableViewAccessibility")
    private void bindControls() {
        gridItem.setHapticFeedbackEnabled(false);

        // tap anywhere on the card: open the app that owns the session
        root.setOnTouchListener(SheetsFocusController.createClickTouchListener(view -> {
            if (session == null) {
                return;
            }

            PackageManager packageManager = activity.getPackageManager();
            Intent intent = packageManager.getLaunchIntentForPackage(session.getPackageName());

            if (intent != null) {
                Vibrations.getInstance().vibrate();

                activity.startActivity(intent,
                        ActivityOptions.makeScaleUpAnimation(root, 0, 0,
                                root.getWidth(), root.getHeight()).toBundle());
            }
        }));

        playPause.setOnClickListener(view -> {
            if (session == null) {
                return;
            }

            Vibrations.getInstance().vibrate();

            PlaybackState state = session.getPlaybackState();
            if (state != null) {
                if (state.getState() == PlaybackState.STATE_PLAYING) {
                    session.getTransportControls().pause();
                } else {
                    session.getTransportControls().play();
                }

                view.startAnimation(AnimationUtils.loadAnimation(activity, R.anim.bounce));
            }
        });

        rewind.setOnClickListener(view -> {
            if (session == null) {
                return;
            }

            Vibrations.getInstance().vibrate();

            session.getTransportControls().skipToPrevious();
            skipUpdate = true;

            view.startAnimation(AnimationUtils.loadAnimation(activity, R.anim.bounce_left));
        });

        skip.setOnClickListener(view -> {
            if (session == null) {
                return;
            }

            Vibrations.getInstance().vibrate();

            session.getTransportControls().skipToNext();
            skipUpdate = true;

            view.startAnimation(AnimationUtils.loadAnimation(activity, R.anim.bounce_right));
        });

        forward.setOnClickListener(view -> {
            if (session == null) {
                return;
            }

            Vibrations.getInstance().vibrate();

            PlaybackState state = session.getPlaybackState();
            MediaMetadata metadata = session.getMetadata();

            if (state != null && metadata != null) {
                long position = state.getPosition() + SEEK_TIME;

                if (position < metadata.getLong(MediaMetadata.METADATA_KEY_DURATION)) {
                    session.getTransportControls().seekTo(position);
                } else {
                    session.getTransportControls().skipToNext();
                }
            } else {
                session.getTransportControls().skipToNext();
            }

            skipUpdate = true;

            view.startAnimation(AnimationUtils.loadAnimation(activity, R.anim.rotate_small));
        });

        slider.setListener(new SliderComposeView.OnProgressChanged() {
            @Override
            public void changing() {
                skipUpdate = true;
            }

            @Override
            public void progressChanged(float progress) {
                if (session == null) {
                    return;
                }

                MediaMetadata metadata = session.getMetadata();
                if (metadata != null) {
                    long position = (long) (progress *
                            metadata.getLong(MediaMetadata.METADATA_KEY_DURATION));

                    session.getTransportControls().seekTo(position);
                }
            }
        });
    }

    // transport row only shows when the user has made the widget tall enough
    private void bindExpansion() {
        buttons.setVisibility(View.GONE);

        root.addOnLayoutChangeListener((view, left, top, right, bottom,
                                        oldLeft, oldTop, oldRight, oldBottom) -> {
            boolean expanded = (bottom - top) >= Measurements.dpToPx(EXPANDED_MIN_HEIGHT_DP);
            int wanted = expanded ? View.VISIBLE : View.GONE;

            if (buttons.getVisibility() != wanted) {
                buttons.setVisibility(wanted);
            }
        });
    }

    // ------------------------------------------------------------------ session handling

    private boolean prerequisitesMet() {
        return mediaSessionManager != null &&
                NotificationManagerCompat.getEnabledListenerPackages(activity)
                        .contains(BuildConfig.APPLICATION_ID) &&
                preferences.getBoolean(Media.PREFERENCE_ENTRY, false);
    }

    public void update() {
        if (!prerequisitesMet()) {
            disable();

            return;
        }

        List<MediaController> activeSessions;
        try {
            activeSessions = mediaSessionManager.getActiveSessions(
                    new ComponentName(activity, NotificationService.class));
        } catch (SecurityException exception) {
            Log.e(TAG, "Cannot get active media sessions");

            disable();

            return;
        }

        syncControllerCallbacks(activeSessions);
        updateActiveSession(activeSessions);
    }

    private void syncControllerCallbacks(List<MediaController> activeSessions) {
        List<MediaController> inactive = new ArrayList<>();

        for (MediaController tracked : controllerCallbacks.keySet()) {
            boolean stillActive = false;

            for (MediaController active : activeSessions) {
                if (active.getSessionToken().equals(tracked.getSessionToken())) {
                    stillActive = true;
                    break;
                }
            }

            if (!stillActive) {
                inactive.add(tracked);
            }
        }

        for (MediaController controller : inactive) {
            MediaController.Callback callback = controllerCallbacks.remove(controller);

            if (callback != null) {
                controller.unregisterCallback(callback);
            }
        }

        for (MediaController controller : activeSessions) {
            boolean isNew = true;

            for (MediaController tracked : controllerCallbacks.keySet()) {
                if (tracked.getSessionToken().equals(controller.getSessionToken())) {
                    isNew = false;
                    break;
                }
            }

            if (isNew) {
                MediaControllerCallback callback = new MediaControllerCallback(controller);
                controller.registerCallback(callback);

                controllerCallbacks.put(controller, callback);
            }
        }
    }

    private void updateActiveSession(List<MediaController> controllers) {
        MediaController candidate = null;

        // 1. a session that is playing right now
        for (MediaController controller : controllers) {
            PlaybackState state = controller.getPlaybackState();

            if (isMediaUsage(controller) &&
                    state != null && state.getState() == PlaybackState.STATE_PLAYING &&
                    validateMetadata(controller.getMetadata())) {
                candidate = controller;
                break;
            }
        }

        // 2. otherwise keep the session already on screen (paused) so the card does not
        //    vanish the moment the user pauses. A session that was never played is not picked.
        if (candidate == null && session != null) {
            for (MediaController controller : controllers) {
                if (isMediaUsage(controller) &&
                        controller.getSessionToken().equals(session.getSessionToken()) &&
                        validateMetadata(controller.getMetadata())) {
                    candidate = controller;
                    break;
                }
            }
        }

        if (candidate == null) {
            disable();

            return;
        }

        if (session != candidate) {
            session = candidate;
            handler.removeCallbacksAndMessages(null);
        }

        updateSession();
    }

    private boolean isMediaUsage(MediaController controller) {
        MediaController.PlaybackInfo info = controller.getPlaybackInfo();
        AudioAttributes attributes = info != null ? info.getAudioAttributes() : null;

        return attributes != null && attributes.getUsage() == AudioAttributes.USAGE_MEDIA;
    }

    private boolean validateMetadata(@Nullable MediaMetadata metadata) {
        if (metadata == null) {
            return false;
        }

        String title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);

        return title != null && !title.isEmpty();
    }

    // ------------------------------------------------------------------ rendering

    private void updateSession() {
        if (session == null) {
            disable();

            return;
        }

        MediaMetadata metadata = session.getMetadata();
        if (metadata == null) {
            return;
        }

        String title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
        title = title == null ? "" : title.trim();

        if (!title.contentEquals(lastSong)) {
            lastSong = title;

            swapText(song, title, 1f);
        }

        String artistName = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
        if (artistName == null || artistName.isEmpty()) {
            artistName = activity.getResources().getString(R.string.unknown_artist);
        } else {
            artistName = artistName.trim();
        }

        if (!artistName.contentEquals(lastArtist)) {
            lastArtist = artistName;

            swapText(artist, artistName, 0.85f);
        }

        handler.removeCallbacksAndMessages(null);
        updateSlider(metadata);

        String coverUri = metadata.getString(MediaMetadata.METADATA_KEY_ART_URI);

        if (coverUri == null || coverUri.isBlank()) {
            coverUri = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI);
        }

        if (coverUri == null || coverUri.isBlank()) {
            coverUri = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI);
        }

        boolean result = false;
        if (coverUri != null && !coverUri.isBlank()) {
            result = updateCover(coverUri);
        }

        if (!result) {
            Bitmap bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);

            if (bitmap == null || bitmap.getWidth() < MIN_BITMAP_SIZE ||
                    bitmap.getHeight() < MIN_BITMAP_SIZE) {
                bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            }

            if (bitmap == null || bitmap.getWidth() < MIN_BITMAP_SIZE ||
                    bitmap.getHeight() < MIN_BITMAP_SIZE) {
                bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
            }

            updateCover(bitmap);
        }

        updatePlaybackState();
        setWidgetVisible(true);
    }

    // first text is set instantly; later changes cross-fade
    private void swapText(TextView view, String text, float targetAlpha) {
        view.animate().cancel();

        if (view.getText() == null || view.getText().length() == 0) {
            view.setText(text);
            view.setAlpha(targetAlpha);

            return;
        }

        view.animate().alpha(0)
                .setDuration(Animation.MEDIUM.getDuration())
                .withEndAction(() -> {
                    view.setText(text);
                    view.post(() -> view.animate()
                            .alpha(targetAlpha)
                            .setDuration(Animation.MEDIUM.getDuration()));
                });
    }

    private boolean updateCover(String stringUri) {
        if (stringUri == null) {
            return false;
        }

        Uri uri = Uri.parse(stringUri);
        try (InputStream inputStream = uri != null && "content".equals(uri.getScheme())
                ? activity.getContentResolver().openInputStream(uri)
                : new FileInputStream(stringUri)) {
            if (inputStream == null) {
                return false;
            }

            Bitmap decoded = BitmapFactory.decodeStream(inputStream);
            if (decoded == null) {
                return false;
            }

            updateCover(decoded);
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    @SuppressLint("WrongThread")
    private void updateCover(@Nullable Bitmap bitmap) {
        if (bitmap == null && lastCover == null) {
            return;
        }

        if (bitmap != null && lastCover != null &&
                !lastCover.isRecycled() && bitmap.sameAs(lastCover)) {
            return;
        }

        if (bitmap != null) {
            Bitmap.Config config = bitmap.getConfig();
            if (config == null) {
                config = Bitmap.Config.ARGB_8888;
            }

            Bitmap copy = bitmap.copy(config, false);

            DrawableCrossFadeFactory factory = new DrawableCrossFadeFactory.Builder()
                    .setCrossFadeEnabled(true).build();

            if (!activity.isDestroyed() && !activity.isFinishing()) {
                Glide.with(activity)
                        .load(copy)
                        .apply(RequestOptions.bitmapTransform(
                                new MultiTransformation<>(
                                        new CropSquareTransformation(),
                                        new BlurBitmapTransformation(5),
                                        new AccentBitmapTransformation())))
                        .placeholder(cover.getDrawable())
                        .transition(DrawableTransitionOptions.withCrossFade(factory))
                        .into(cover);
            }

            lastCover = copy;
        } else {
            lastCover = null;
            cover.post(() -> {
                if (!activity.isDestroyed() && !activity.isFinishing()) {
                    Glide.with(activity).clear(cover);
                }
                cover.setImageDrawable(null);
            });
        }
    }

    private void updateSlider(MediaMetadata metadata) {
        if (session == null) {
            return;
        }

        PlaybackState state = session.getPlaybackState();

        if (state != null && !skipUpdate) {
            long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
            float progress = duration > 0 ? (float) state.getPosition() / duration : 0;

            if (Float.isNaN(progress) || Float.isInfinite(progress)) {
                progress = 0;
            }

            slider.getProgress().setValue(progress);
        }

        handler.postDelayed(() -> updateSlider(metadata), SLIDER_POLL_MS);
    }

    private void updatePlaybackState() {
        if (session == null) {
            return;
        }

        PlaybackState state = session.getPlaybackState();
        if (state == null) {
            return;
        }

        if (state.getState() == PlaybackState.STATE_PLAYING) {
            if (PAUSED.equals(playPause.getTag())) {
                animatePlayPause(R.drawable.ic_play_pause);

                playPause.setTag(PLAYING);
                slider.isPlaying().setValue(true);
            }
        } else if (PLAYING.equals(playPause.getTag())) {
            animatePlayPause(R.drawable.ic_pause_play);

            playPause.setTag(PAUSED);
            slider.isPlaying().setValue(false);
        }
    }

    private void animatePlayPause(int drawableId) {
        AnimatedVectorDrawable drawable = (AnimatedVectorDrawable)
                ResourcesCompat.getDrawable(activity.getResources(), drawableId,
                        activity.getTheme());

        if (drawable != null) {
            playPause.setImageDrawable(drawable);
            drawable.start();
        }
    }

    // ------------------------------------------------------------------ visibility

    private void setWidgetVisible(boolean visible) {
        UiUtils.post(() -> {
            if (container == null || gridItem == null) {
                return;
            }

            if (visible && gridItem.getParent() == null) {
                container.addItem(gridItem, layoutData);
            } else if (!visible && gridItem.getParent() == container) {
                container.removeItem(gridItem);
            }
        });
    }

    private void disable() {
        session = null;
        handler.removeCallbacksAndMessages(null);

        setWidgetVisible(false);
        resetUi();
    }

    private void resetUi() {
        lastArtist = "";
        lastSong = "";
        lastCover = null;
        skipUpdate = false;

        if (song != null) {
            song.animate().cancel();
            song.setText(null);
        }

        if (artist != null) {
            artist.animate().cancel();
            artist.setText(null);
        }

        if (cover != null) {
            if (!activity.isDestroyed() && !activity.isFinishing()) {
                Glide.with(activity).clear(cover);
            }
            cover.setImageDrawable(null);
        }

        if (playPause != null) {
            playPause.setTag(PAUSED);
            playPause.setImageResource(R.drawable.ic_play_pause);
        }

        if (slider != null) {
            slider.isPlaying().setValue(false);
            slider.getProgress().setValue(0f);
        }
    }

    private class MediaControllerCallback extends MediaController.Callback {
        private final MediaController controller;

        MediaControllerCallback(MediaController controller) {
            this.controller = controller;
        }

        @Override
        public void onSessionDestroyed() {
            update();

            super.onSessionDestroyed();
        }

        @Override
        public void onPlaybackStateChanged(@Nullable PlaybackState state) {
            skipUpdate = false;

            if (state == null) {
                return;
            }

            boolean isCurrentSession = session != null &&
                    session.getSessionToken().equals(controller.getSessionToken());

            if (state.getState() == PlaybackState.STATE_PLAYING && !isCurrentSession) {
                update();
            } else if (isCurrentSession) {
                updatePlaybackState();
            }

            super.onPlaybackStateChanged(state);
        }

        @Override
        public void onMetadataChanged(@Nullable MediaMetadata metadata) {
            if (session != null &&
                    session.getSessionToken().equals(controller.getSessionToken())) {
                updateSession();
            } else if (session == null && validateMetadata(metadata)) {
                update();
            }

            super.onMetadataChanged(metadata);
        }
    }
}
