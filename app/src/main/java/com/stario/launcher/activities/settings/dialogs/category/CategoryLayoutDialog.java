/*
 * Copyright (C) 2025 Răzvan Albu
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

package com.stario.launcher.activities.settings.dialogs.category;

import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.stario.launcher.R;
import com.stario.launcher.themes.ThemedActivity;
import com.stario.launcher.ui.dialogs.ActionDialog;

public class CategoryLayoutDialog extends ActionDialog {

    public interface OnClickListener {
        void onLoadLayout();
        void onExportLayout();
    }

    private final OnClickListener listener;

    public CategoryLayoutDialog(@NonNull ThemedActivity activity, OnClickListener listener) {
        super(activity);
        this.listener = listener;
    }

    @NonNull
    @Override
    protected View inflateContent(LayoutInflater inflater) {
        View root = inflater.inflate(R.layout.pop_up_category_layout, null);

        root.findViewById(R.id.load_layout).setOnClickListener(v -> {
            dismiss();
            if (listener != null) {
                listener.onLoadLayout();
            }
        });

        root.findViewById(R.id.export_layout).setOnClickListener(v -> {
            dismiss();
            if (listener != null) {
                listener.onExportLayout();
            }
        });

        return root;
    }

    @Override
    protected boolean blurBehind() {
        return true;
    }

    @Override
    protected int getDesiredInitialState() {
        return BottomSheetBehavior.STATE_EXPANDED;
    }
}
