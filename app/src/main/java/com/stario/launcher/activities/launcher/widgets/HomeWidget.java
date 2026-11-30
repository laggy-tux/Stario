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

import androidx.annotation.NonNull;

import java.util.Objects;

public class HomeWidget {
    public enum Type {
        GREETING,
        TIME,
        BATTERY,
        MUSIC
    }

    public String id;
    public Type type;
    public Size size;
    public Position position;

    public HomeWidget(String id, Type type, Size size, Position position) {
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
        this.size = Objects.requireNonNull(size);
        this.position = Objects.requireNonNull(position);
    }

    public boolean isValid() {
        return id != null && !id.isEmpty() && type != null && size != null &&
                size.width > 0 && size.height > 0 && position != null &&
                position.column >= 0 && position.row >= 0;
    }

    public enum Size {
        SMALL(1, 1),
        MEDIUM(2, 1),
        LARGE(2, 2),
        XLARGE(2, 3),
        HEADER(4, 1),
        SQUARE(2, 2),
        WIDE(4, 2);

        public final int width;
        public final int height;

        Size(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    public static class Position {
        public int column;
        public int row;

        public Position(int column, int row) {
            this.column = column;
            this.row = row;
        }

        @NonNull
        @Override
        public String toString() {
            return "Position(" + column + ", " + row + ")";
        }
    }
}
