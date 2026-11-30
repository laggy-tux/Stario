/*
 * Copyright (C) 2026 Răzvan Albu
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

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.ColorUtils;
import androidx.palette.graphics.Palette;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.material.color.MaterialColors;
import com.stario.launcher.R;
import com.stario.launcher.activities.launcher.widgets.glance.extensions.media.Media;

import java.io.File;

public final class MusicWidgetView extends FrameLayout {
    private final ImageView backgroundArtwork;
    private final View backgroundScrim;
    private final TextView status;
    private final TextView title;
    private final TextView artist;
    private final ImageView playPause;
    private CustomTarget<Bitmap> backgroundTarget;
    private Object loadedArtworkSource;
    private int artworkRequestId;
    private Media.WidgetTrack track;
    private Boolean displayedPlayingState;

    public MusicWidgetView(@NonNull Context context) {
        super(context);

        backgroundArtwork = new ImageView(context);
        backgroundArtwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        addView(backgroundArtwork, new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        backgroundScrim = new View(context);
        addView(backgroundScrim, new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        int textSpacing = getResources().getDimensionPixelSize(
                R.dimen.home_widget_music_art_text_spacing);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        content.setPadding(textSpacing, textSpacing, textSpacing, textSpacing);
        addView(content, new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout textContent = new LinearLayout(context);
        textContent.setOrientation(LinearLayout.VERTICAL);
        textContent.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, LayoutParams.WRAP_CONTENT, 1f);
        content.addView(textContent, textParams);

        status = createText(context, R.dimen.home_widget_music_status_text_size,
                MaterialColors.getColor(this,
                        com.google.android.material.R.attr.colorOnSurfaceVariant), Typeface.DEFAULT);
        title = createText(context, R.dimen.home_widget_music_title_text_size,
                MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface),
                Typeface.DEFAULT_BOLD);
        artist = createText(context, R.dimen.home_widget_music_artist_text_size,
                MaterialColors.getColor(this,
                        com.google.android.material.R.attr.colorOnSurfaceVariant),
                WidgetFonts.googleSans(context, 400));

        status.setTypeface(WidgetFonts.googleSans(context, 500));
        title.setTypeface(WidgetFonts.googleSans(context, 700));
        textContent.addView(status);
        textContent.addView(title);
        textContent.addView(artist);

        int playPauseSize = getResources().getDimensionPixelSize(R.dimen.home_widget_music_play_pause_size);
        LinearLayout.LayoutParams playPauseParams = new LinearLayout.LayoutParams(
                playPauseSize, playPauseSize);
        playPauseParams.setMarginStart(textSpacing);
        playPause = new ImageView(context);
        playPause.setScaleType(ImageView.ScaleType.FIT_CENTER);
        playPause.setColorFilter(MaterialColors.getColor(
                playPause, com.google.android.material.R.attr.colorOnSurface));
        content.addView(playPause, playPauseParams);
        playPause.setOnClickListener(view ->
                view.startAnimation(AnimationUtils.loadAnimation(context, R.anim.bounce)));
        setTrack(null);
    }

    private TextView createText(Context context, int sizeResource, int color, Typeface typeface) {
        TextView text = new TextView(context);
        text.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(sizeResource));
        text.setTextColor(color);
        text.setTypeface(typeface);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        return text;
    }

    public void setTrack(@Nullable Media.WidgetTrack track) {
        this.track = track;
        if (track == null) {
            status.setText(null);
            title.setText(null);
            artist.setText(null);
            playPause.setImageDrawable(null);
            playPause.setContentDescription(null);
            displayedPlayingState = null;
            clearBackgroundArtwork();
            setContentDescription(null);
            return;
        }

        status.setText(track.playing ? R.string.home_widget_music_playing
                : R.string.home_widget_music_paused);
        title.setText(track.title);
        artist.setText(track.artist);
        if (displayedPlayingState == null || displayedPlayingState != track.playing) {
            int iconResource = track.playing
                    ? R.drawable.ic_play_pause : R.drawable.ic_pause_play;
            Drawable icon = ResourcesCompat.getDrawable(
                    getResources(), iconResource, getContext().getTheme());
            playPause.setImageDrawable(icon);
            if (icon instanceof AnimatedVectorDrawable) {
                ((AnimatedVectorDrawable) icon).start();
            }
            displayedPlayingState = track.playing;
        }
        playPause.setContentDescription(getResources().getString(track.playing
                ? R.string.home_widget_music_pause_action
                : R.string.home_widget_music_play_action));
        setContentDescription(getResources().getString(track.playing
                ? R.string.home_widget_music_playing : R.string.home_widget_music_paused)
                + ", " + track.title + ", " + track.artist);

        Object artworkSource = null;
        if (track.artworkUri != null && !track.artworkUri.isBlank()) {
            Uri uri = Uri.parse(track.artworkUri);
            artworkSource = uri.getScheme() == null ? new File(track.artworkUri) : uri;
        } else if (track.artwork != null) {
            artworkSource = track.artwork;
        }

        Object fallback = track.artwork == null ? R.drawable.ic_music : track.artwork;
        if (artworkSource == null) {
            clearBackgroundArtwork();
            return;
        }

        if (!artworkSource.equals(loadedArtworkSource)) {
            loadedArtworkSource = artworkSource;
            loadBackgroundArtwork(artworkSource, fallback);
        }
    }

    private void loadBackgroundArtwork(Object source, Object fallback) {
        artworkRequestId++;
        int requestId = artworkRequestId;
        if (backgroundTarget != null) {
            Glide.with(this).clear(backgroundTarget);
        }
        backgroundTarget = new CustomTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource,
                                        @Nullable Transition<? super Bitmap> transition) {
                backgroundArtwork.setImageBitmap(resource);
                Palette.from(resource).generate(palette -> {
                    if (requestId == artworkRequestId) {
                        int dominantColor = palette.getDominantColor(MaterialColors.getColor(
                                MusicWidgetView.this,
                                com.google.android.material.R.attr.colorSurface));
                        int textColor = ColorUtils.calculateLuminance(dominantColor) > 0.5
                                ? Color.BLACK : Color.WHITE;
                        applyArtworkTextColor(textColor);
                        int scrimColor = textColor == Color.BLACK ? Color.WHITE : Color.BLACK;
                        backgroundScrim.setBackgroundColor(
                                ColorUtils.setAlphaComponent(scrimColor, 36));
                    }
                });
            }

            @Override
            public void onLoadCleared(@Nullable Drawable placeholder) {
                backgroundArtwork.setImageDrawable(placeholder);
            }

            @Override
            public void onLoadFailed(@Nullable Drawable errorDrawable) {
                if (requestId == artworkRequestId) {
                    backgroundArtwork.setImageDrawable(errorDrawable);
                    applyThemeTextColors();
                }
            }
        };
        Glide.with(this).asBitmap().load(source).error(fallback).into(backgroundTarget);
    }

    private void clearBackgroundArtwork() {
        artworkRequestId++;
        loadedArtworkSource = null;
        if (backgroundTarget != null) {
            Glide.with(this).clear(backgroundTarget);
            backgroundTarget = null;
        }
        backgroundArtwork.setImageDrawable(null);
        backgroundScrim.setBackgroundColor(Color.TRANSPARENT);
        applyThemeTextColors();
    }

    private void applyArtworkTextColor(int color) {
        status.setTextColor(color);
        title.setTextColor(color);
        artist.setTextColor(color);
        playPause.setColorFilter(color);
    }

    private void applyThemeTextColors() {
        status.setTextColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurfaceVariant));
        title.setTextColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurface));
        artist.setTextColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurfaceVariant));
        playPause.setColorFilter(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurface));
    }

    public void setPlaybackAction(@NonNull Runnable action) {
        playPause.setOnClickListener(view -> {
            action.run();
            view.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.bounce));
        });
    }

    public boolean hasTrack() {
        return track != null;
    }
}
