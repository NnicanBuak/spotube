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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.composeunstyled.SheetDetent
import com.composeunstyled.Text
import com.composeunstyled.rememberModalBottomSheetState
import org.spotube.millennium.composables.MillenniumModalBottomSheet
import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.core.ui.theming.AppIcon
import org.spotube.spotube.resources.iconsax.Iconsax
import org.spotube.spotube.resources.iconsax.IconsaxCloseSquare
import kotlin.math.*

@Composable
internal fun SleepTimerSheet(state: PlayerOptionsUiState, model: PlayerOptionsViewModel) {
    val sheet = rememberModalBottomSheetState(initialDetent = SheetDetent.FullyExpanded,
        detents = listOf(SheetDetent.Hidden, SheetDetent.FullyExpanded))
    LaunchedEffect(sheet.currentDetent) {
        if (sheet.currentDetent == SheetDetent.Hidden) model.dismissSleepTimerDialog()
    }
    val running = state.stopAfterTrack || state.sleepTimerRemainingMs != null
    var end by remember { mutableStateOf(state.stopAfterTrack) }
    var minutes by remember { mutableIntStateOf(state.sleepTimerMinutes.toIntOrNull()?.coerceIn(1, 600) ?: 30) }
    val seconds = state.sleepTimerRemainingMs?.let { (it + 999) / 1000 } ?: minutes * 60L
    val accent = Color(0xFFFFDF72)
    MillenniumModalBottomSheet(state = sheet, modifier = Modifier.statusBarsPadding(),
        contentPadding = PaddingValues(16.dp), contentSpacing = 0.dp) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Таймер сна", modifier = Modifier.weight(1f), style = AppTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, fontSize = 26.sp)
                AppIcon(Iconsax.IconsaxCloseSquare, "Закрыть", Modifier.clickable { model.dismissSleepTimerDialog() }.padding(10.dp))
            }
            Row(Modifier.fillMaxWidth().clickable(enabled = !running) { end = !end }.padding(vertical = 22.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("Конец трека или выпуска", modifier = Modifier.weight(1f), style = AppTheme.typography.titleSmall)
                Box(Modifier.size(52.dp, 30.dp).background(if (end) accent else Color(0xFF343434), CircleShape).padding(3.dp)) {
                    Box(Modifier.align(if (end) Alignment.CenterEnd else Alignment.CenterStart)
                        .size(24.dp).background(if (end) Color.Black else Color.White, CircleShape))
                }
            }
            BoxWithConstraints(Modifier.widthIn(max = 336.dp).fillMaxWidth().aspectRatio(1f),
                contentAlignment = Alignment.Center) {
                val diameter = maxWidth
                fun select(p: Offset, side: Int) {
                    val angle = atan2(p.x - side / 2f, side / 2f - p.y)
                    val value = ((angle * 30 / PI).roundToInt() + 60) % 60
                    minutes = if (value == 0) 60 else value
                }
                Canvas(Modifier.fillMaxSize()
                    .pointerInput(running, end) { if (!running && !end) detectTapGestures { select(it, size.width) } }
                    .pointerInput(running, end) {
                        if (!running && !end) detectDragGestures { change, _ ->
                            change.consume()
                            select(change.position, size.width)
                        }
                    }) {
                    val radius = size.width * 0.36f
                    val line = 5.dp.toPx()
                    drawCircle(Color(0xFF363636), radius, style = Stroke(line))
                    if (!end) {
                        val sweep = (seconds / 10f).coerceIn(0f, 360f)
                        drawArc(accent, -90f, sweep, false, topLeft = center - Offset(radius, radius),
                            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                            style = Stroke(line, cap = StrokeCap.Round))
                        val angle = sweep * PI / 180
                        drawCircle(accent, 9.dp.toPx(), center + Offset(sin(angle).toFloat(), -cos(angle).toFloat()) * radius)
                    }
                }
                repeat(12) {
                    val angle = it * PI / 6
                    Text(if (it == 0) "00" else (it * 5).toString(),
                        modifier = Modifier.offset(diameter * (0.445 * sin(angle)).toFloat(), diameter * (-0.445 * cos(angle)).toFloat()),
                        color = Color(0xFFA5A5A5), style = AppTheme.typography.bodyMedium)
                }
                Text(if (end) "До конца" else "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}",
                    style = AppTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, fontSize = 35.sp)
            }
            if (!running && !end) androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15, 30, 45, 60, 90).forEach { m -> item {
                    org.spotube.spotube.modules.home.MusicChip(m.toString(), minutes == m) { minutes = m } }
                }
            }
            Spacer(Modifier.height(32.dp))
            Box(Modifier.fillMaxWidth().height(50.dp).background(Color.White, CircleShape).clickable {
                when {
                    running -> { model.cancelSleepTimer(); model.dismissSleepTimerDialog() }
                    end -> model.stopAtTrackEnd()
                    else -> { model.updateSleepTimerMinutes(minutes.toString()); model.startSleepTimer() }
                }
            }, contentAlignment = Alignment.Center) {
                Text(if (running) "Остановить" else "Запустить", color = Color.Black, style = AppTheme.typography.titleMedium)
            }
        }
    }
}
