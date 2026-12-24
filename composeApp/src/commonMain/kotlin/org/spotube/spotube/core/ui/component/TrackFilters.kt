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

package org.spotube.spotube.core.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composeunstyled.SheetDetent
import com.composeunstyled.Text
import com.composeunstyled.rememberModalBottomSheetState
import org.spotube.millennium.composables.MillenniumButton
import org.spotube.millennium.composables.MillenniumModalBottomSheet
import org.spotube.plugin_interfaces.plugin_apis.metadata.track.MetadataTrack
import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.modules.home.MusicChip

internal data class TrackFilters(
    val genres: Set<String> = emptySet(),
    val artists: Set<String> = emptySet(),
    val albums: Set<String> = emptySet()
) {
    val empty get() = genres.isEmpty() && artists.isEmpty() && albums.isEmpty()
    fun matches(track: MetadataTrack): Boolean =
        (genres.isEmpty() || track.album?.genres.orEmpty().any { it in genres }) &&
        (artists.isEmpty() || track.artists.any { it.name in artists }) &&
        (albums.isEmpty() || track.album?.title in albums)
}

@Composable
internal fun FilterChips(filters: TrackFilters, count: Int, onClear: () -> Unit, onEdit: () -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 6.dp)) {
        item { MusicChip("Все", filters.empty, onClear) }
        item { MusicChip("Жанры", filters.genres.isNotEmpty(), onEdit) }
        item { MusicChip("Исполнители", filters.artists.isNotEmpty(), onEdit) }
        item { MusicChip("Альбомы", filters.albums.isNotEmpty(), onEdit) }
        if (!filters.empty) item { MusicChip("Сбросить · $count", false, onClear) }
    }
}

@Composable
internal fun TrackFilterSheet(tracks: List<MetadataTrack>, filters: TrackFilters, query: String,
    onDismiss: () -> Unit, onApply: (TrackFilters) -> Unit) {
    var draft by remember { mutableStateOf(filters) }
    val sheet = rememberModalBottomSheetState(initialDetent = SheetDetent.FullyExpanded,
        detents = listOf(SheetDetent.Hidden, SheetDetent.FullyExpanded))
    LaunchedEffect(sheet.currentDetent) { if (sheet.currentDetent == SheetDetent.Hidden) onDismiss() }
    val count = remember(tracks, draft, query) {
        tracks.count { track ->
            draft.matches(track) && (query.isBlank() ||
                "${track.title} ${track.album?.title.orEmpty()} ${track.artists.joinToString(" ") { it.name }}".contains(query, true))
        }
    }
    MillenniumModalBottomSheet(state = sheet, modifier = Modifier.statusBarsPadding(),
        contentPadding = PaddingValues(20.dp), contentSpacing = 16.dp) {
        Text("Фильтры", style = AppTheme.typography.headlineSmall)
        Column(Modifier.fillMaxWidth().heightIn(max = 410.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Choices("Жанры", remember(tracks) { tracks.flatMap { it.album?.genres.orEmpty() }.distinct().sorted() },
                draft.genres) { draft = draft.copy(genres = it) }
            Choices("Исполнители", remember(tracks) { tracks.flatMap { t -> t.artists.map { it.name } }.distinct().sorted() },
                draft.artists) { draft = draft.copy(artists = it) }
            Choices("Альбомы", remember(tracks) { tracks.mapNotNull { it.album?.title }.distinct().sorted() },
                draft.albums) { draft = draft.copy(albums = it) }
        }
        MusicChip("Сбросить", false) { draft = TrackFilters() }
        MillenniumButton(modifier = Modifier.fillMaxWidth().navigationBarsPadding(), onClick = { onApply(draft) }) {
            Text("Показать · $count")
        }
    }
}

@Composable
private fun Choices(label: String, values: List<String>, selected: Set<String>, update: (Set<String>) -> Unit) {
    Text(label, style = AppTheme.typography.titleMedium)
    if (values.isEmpty()) Text("Источник не передал данные", color = AppTheme.colors.onSurfaceVariant)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(values.size) { i ->
            val value = values[i]
            MusicChip(value, value in selected) {
                update(if (value in selected) selected - value else selected + value)
            }
        }
    }
}
