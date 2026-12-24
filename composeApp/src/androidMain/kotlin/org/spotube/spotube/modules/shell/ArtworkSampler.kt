/*
 * Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.spotube.spotube.modules.shell

import coil3.BitmapImage

internal actual fun sampleArtwork(image: BitmapImage): IntArray {
    val source = image.bitmap
    val bitmap = if (android.os.Build.VERSION.SDK_INT >= 26 && source.config == android.graphics.Bitmap.Config.HARDWARE)
        source.copy(android.graphics.Bitmap.Config.ARGB_8888, false) ?: return intArrayOf()
    else source
    try {
        return IntArray(100) { bitmap.getPixel((it % 10 * 2 + 1) * bitmap.width / 20, (it / 10 * 2 + 1) * bitmap.height / 20) }
    } finally {
        if (bitmap !== source) bitmap.recycle()
    }
}
