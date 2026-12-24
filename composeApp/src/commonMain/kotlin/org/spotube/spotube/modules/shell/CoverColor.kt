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

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import coil3.BitmapImage
import coil3.Image
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal expect fun sampleArtwork(image: BitmapImage): IntArray

@Composable
internal fun rememberCoverColor(model: Any?, image: Image?): Color {
    var tone by remember { mutableStateOf(Color(0xFF40352B)) }
    LaunchedEffect(model, image) {
        if (model == null) tone = Color(0xFF222222)
        if (image !is BitmapImage) return@LaunchedEffect
        val sampled = withContext(Dispatchers.Default) {
            runCatching { sampleArtwork(image) }.getOrNull()
        } ?: return@LaunchedEffect
        val colors = sampled.map { Color(it) }.filter { it.alpha > 0.6f }
        if (colors.isNotEmpty()) {
            val rich = colors.sortedByDescending {
                maxOf(it.red, it.green, it.blue) - minOf(it.red, it.green, it.blue)
            }.take(32)
            val avg = Color(rich.sumOf { it.red.toDouble() }.toFloat() / rich.size,
                rich.sumOf { it.green.toDouble() }.toFloat() / rich.size,
                rich.sumOf { it.blue.toDouble() }.toFloat() / rich.size)
            tone = lerp(avg, Color.Black, 0.35f)
        }
    }
    return animateColorAsState(tone, tween(480)).value
}
