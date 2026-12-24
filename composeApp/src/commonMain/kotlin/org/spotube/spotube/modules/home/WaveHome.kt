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

package org.spotube.spotube.modules.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.composeunstyled.Text
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import org.spotube.spotube.core.audioplayer.*
import org.spotube.spotube.core.jam.JamRole
import org.spotube.spotube.core.jam.JamRoomService
import org.spotube.spotube.core.navigation.NavigationCommands
import org.spotube.spotube.core.navigation.Routes
import org.spotube.spotube.core.ui.theming.AppIcon
import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.modules.blacklist.BlacklistRepository
import org.spotube.spotube.modules.plugin.PluginProvider
import org.spotube.spotube.modules.saved_tracks.SavedTracksRepository
import org.spotube.spotube.modules.shell.LocalAppShellBottomInset
import org.spotube.spotube.resources.iconsax.*
import spotube.composeapp.generated.resources.Res
import spotube.composeapp.generated.resources.wave_art

@Composable
internal fun WaveHome(onBrowse: () -> Unit) {
    val nav = koinInject<NavigationCommands>()
    val player = koinInject<AudioPlayerInterface>()
    val queue = koinInject<AudioPlayerQueue>()
    val saved = koinInject<SavedTracksRepository>()
    val plugins = koinInject<PluginProvider>()
    val blacklist = koinInject<BlacklistRepository>()
    val jam = koinInject<JamRoomService>()
    val scope = rememberCoroutineScope()
    val current by queue.currentQueueEntryFlow.collectAsState()
    val playback by player.playerStateFlow.collectAsState()
    var radioIds by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var mode by rememberSaveable { mutableStateOf(2) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val active = (current as? QueueEntry.StreamingTrack)?.track?.id?.let { it in radioIds } == true
    val playing = active && playback == PlayerState.PLAYING

    fun toggle() {
        if (loading) return
        loading = true
        error = null
        scope.launch {
            try {
                if (jam.role.value == JamRole.Guest) {
                    error = "Воспроизведением управляет ведущий"
                    return@launch
                }
                if (active) {
                    if (playing) player.pause() else player.play()
                    return@launch
                }
                val excluded = blacklist.getTracksSnapshot().map { it.id }.toSet()
                val artists = blacklist.getArtistsSnapshot().map { it.id }.toSet()
                val liked = try {
                    saved.getSavedTracks()?.items.orEmpty()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (queue.queueFlow.value.isEmpty()) throw e
                    emptyList()
                }
                val recent = queue.queueFlow.value.filterIsInstance<QueueEntry.StreamingTrack>().map { it.track }
                val seeds = (liked + recent).distinctBy { it.id }.filter { track ->
                    track.id !in excluded && track.artists.none { it.id in artists }
                }.shuffled()
                if (seeds.isEmpty()) {
                    error = "Добавьте треки в любимые или включите музыку"
                    return@launch
                }
                val ids = seeds.take(5).map { it.id }
                val recommendations = if (mode == 0) emptyList() else try {
                    plugins.selectedMetadataPlugin.value?.use {
                        metadataTrackAPI.recommendationsBasedOnTracks(ids, limit = 30)
                    }.orEmpty()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (mode == 1) throw e
                    emptyList()
                }
                val known = seeds.map { it.id }.toSet()
                val fresh = recommendations.filter { track ->
                    track.id !in known && track.id !in excluded && track.artists.none { it.id in artists }
                }
                val tracks = when (mode) {
                    0 -> seeds
                    1 -> fresh
                    else -> (fresh + seeds.take(maxOf(5, fresh.size))).shuffled()
                }.distinctBy { it.id }
                if (tracks.isEmpty()) {
                    error = "Нет новых рекомендаций. Попробуйте режим «Всё»"
                    return@launch
                }
                queue.load(tracks.map { QueueEntry.StreamingTrack(track = it, url = "") })
                radioIds = ArrayList(tracks.map { it.id })
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error = "Не удалось запустить радио. Проверьте источник"
            } finally {
                loading = false
            }
        }
    }

    Column(Modifier.fillMaxSize().background(Color.Black).statusBarsPadding()
        .padding(bottom = LocalAppShellBottomInset.current)) {
        if (editing) {
            NavigationBackHandler(state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
                isBackEnabled = true, onBackCompleted = { editing = false })
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Настроить радио", style = AppTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text("Что слушаем?", style = AppTheme.typography.titleLarge, color = Color.White)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Знакомое", "Новое", "Всё").forEachIndexed { index, label ->
                        MusicChip(label, mode == index) { mode = index; radioIds = arrayListOf() }
                    }
                }
                Text("Знакомые треки берутся из любимых и очереди. Новые подбирает подключённый источник.",
                    style = AppTheme.typography.bodyMedium, color = Color(0xFFA5A5A5))
                Text("Обзор музыки", modifier = Modifier.clickable(onClick = onBrowse).padding(vertical = 12.dp),
                    style = AppTheme.typography.titleMedium, color = Color.White)
                Box(Modifier.fillMaxWidth().height(48.dp).clip(CircleShape).background(Color.White)
                    .clickable { editing = false; if (!active) toggle() }, contentAlignment = Alignment.Center) {
                    Text("Применить", style = AppTheme.typography.titleMedium, color = Color.Black)
                }
            }
        } else {
            WaveLanding(playing, loading, error, ::toggle, { editing = true }, onBrowse,
                { nav.navigateTo(Routes.Settings) }, { nav.navigateTo(Routes.Search) })
        }
    }
}

@Composable
internal fun ColumnScope.WaveLanding(
    playing: Boolean, loading: Boolean, error: String?,
    toggle: () -> Unit, onEdit: () -> Unit, onBrowse: () -> Unit,
    onSettings: () -> Unit, onSearch: () -> Unit
) {
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp).height(60.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text("Spotube", modifier = Modifier.weight(1f), color = Color.White,
            style = AppTheme.typography.headlineSmall, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        WaveIcon(Iconsax.IconsaxSetting2, "Настройки") { onSettings() }
        WaveIcon(Iconsax.IconsaxSearch, "Поиск") { onSearch() }
    }
    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        Image(painterResource(Res.drawable.wave_art), null,
            Modifier.fillMaxHeight().widthIn(max = 540.dp).fillMaxWidth(), contentScale = ContentScale.Fit)
        Box(Modifier.fillMaxWidth().height(140.dp).background(Color.Black.copy(alpha = 0.25f)))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.height(60.dp).clip(CircleShape).clickable(enabled = !loading) { toggle() }
                .padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppIcon(if (playing) Iconsax.IconsaxPause else Iconsax.IconsaxPlay,
                    if (playing) "Пауза" else "Запустить радио", size = 29.dp, tint = Color.White)
                Text(if (loading) "Подбираем…" else "Моя волна", fontSize = 31.sp, lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold, color = Color.White, style = AppTheme.typography.headlineLarge)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.clip(CircleShape).background(Color(0xFF29252A)).clickable { onEdit() }
                .padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                AppIcon(Iconsax.IconsaxVerticalSetting, null, tint = Color.White, size = 19.dp)
                Text("Настроить", style = AppTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        error?.let { message ->
            Text(message, modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
                .background(Color(0xEE151515), RoundedCornerShape(12.dp)).clickable(onClick = onBrowse).padding(12.dp),
                style = AppTheme.typography.bodyMedium, color = Color.White)
        }
    }
}

@Composable
private fun WaveIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        AppIcon(icon, label, size = 24.dp, tint = Color.White)
    }
}

@Composable
internal fun MusicChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(Modifier.clip(CircleShape).background(if (selected) Color.White else Color(0xFF282828))
        .clickable(onClick = onClick).heightIn(min = 34.dp).padding(horizontal = 16.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center) {
        Text(label, style = AppTheme.typography.labelMedium, fontSize = 13.sp, lineHeight = 16.sp,
            color = if (selected) Color.Black else Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
