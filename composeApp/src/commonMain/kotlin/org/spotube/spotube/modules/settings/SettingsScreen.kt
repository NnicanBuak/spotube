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

package org.spotube.spotube.modules.settings


import com.composeunstyled.currentWindowWidthBreakpoint
import org.spotube.millennium.adaptive.WindowBreakpoints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import com.composeunstyled.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.spotube.spotube.PlatformType
import org.spotube.spotube.getPlatform
import org.spotube.spotube.core.discovery.rememberLocalNetworkPermissionRequester
import org.spotube.spotube.core.navigation.NavigationCommands
import org.spotube.spotube.core.navigation.Routes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import compose.icons.FeatherIcons
import compose.icons.feathericons.ChevronRight
import compose.icons.feathericons.ChevronLeft
import org.spotube.spotube.core.ui.theming.AppIcon
import org.spotube.spotube.core.ui.theming.AppTheme
import spotube.composeapp.generated.resources.*
import org.spotube.spotube.modules.settings.sections.appearanceSection
import org.spotube.spotube.modules.settings.sections.cacheSection
import org.spotube.spotube.modules.settings.sections.desktopSection
import org.spotube.spotube.modules.settings.sections.downloadsSection
import org.spotube.spotube.modules.settings.sections.jamSection
import org.spotube.spotube.modules.settings.sections.languageRegionSection
import org.spotube.spotube.modules.settings.sections.playbackSection
import org.spotube.spotube.modules.settings.sections.pluginsSection
import org.spotube.spotube.modules.settings.sections.supportSection
import org.spotube.spotube.modules.settings.sections.updatesSection
import org.spotube.spotube.modules.shell.LocalAppShellBottomInset
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/**
 * Minimum width of the settings content area required to show the settings as an
 * overlay dialog instead of a full-screen destination.
 */
private val SettingsDialogMinWidth = 720.dp

/**
 * On large screens settings is presented as a modal overlay so it does not sit next to
 * the main navigation sidebar. On smaller screens it stays a full-screen destination.
 */
@Composable
fun SettingsScreen(settingsViewModel: SettingsViewModel) {
    val navigatorCommands: NavigationCommands = koinInject()

    Box(modifier = Modifier.fillMaxSize()) {
        if (currentWindowWidthBreakpoint() isAtLeast WindowBreakpoints.Expanded) {
            SettingsDialog(
                settingsViewModel = settingsViewModel,
                onDismiss = { navigatorCommands.pop(Routes.Settings) })
        } else {
            CompactSettingsScreen(settingsViewModel = settingsViewModel)
        }
    }
}

@Composable
private fun CompactSettingsScreen(settingsViewModel: SettingsViewModel) {
    val navigatorCommands = koinInject<NavigationCommands>()
    val settingsState by settingsViewModel.settingsState.collectAsStateWithLifecycle()
    val shellBottomInset = LocalAppShellBottomInset.current
    val requestLocalNetworkPermission = rememberLocalNetworkPermissionRequester()
    val contentPadding = remember(shellBottomInset) {
        PaddingValues(top = 16.dp, bottom = 16.dp + shellBottomInset)
    }

    val sections = listOf(
        "plugins" to Res.string.settings_section_plugins,
        "playback" to Res.string.settings_section_playback,
        "downloads" to Res.string.settings_section_downloads,
        "caching" to Res.string.settings_section_caching,
        "appearance" to Res.string.settings_section_appearance,
        "language_region" to Res.string.settings_section_language_region,
        "jam" to Res.string.settings_section_jam,
        "desktop" to Res.string.settings_section_desktop,
        "updates" to Res.string.settings_section_updates,
        "support" to Res.string.settings_section_support,
    ).filter { it.first != "desktop" || getPlatform().type in listOf(PlatformType.Windows, PlatformType.Linux, PlatformType.MacOS) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val current = sections.find { it.first == selected }
    fun back() {
        if (current != null) selected = null else navigatorCommands.pop(Routes.Settings)
    }
    NavigationBackHandler(state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = current != null, onBackCompleted = ::back)
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(60.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clickable(onClick = ::back), contentAlignment = Alignment.Center) {
                AppIcon(FeatherIcons.ChevronLeft, "Назад", size = 24.dp)
            }
            Text(stringResource(current?.second ?: Res.string.settings_screen_title),
                style = AppTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        if (current == null) {
            LazyColumn(contentPadding = contentPadding) {
                sections.forEach { (key, title) ->
                    item(key) {
                        Row(Modifier.fillMaxWidth().clickable { selected = key }
                            .heightIn(min = 48.dp).padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(title), modifier = Modifier.weight(1f),
                                style = AppTheme.typography.titleMedium, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            AppIcon(FeatherIcons.ChevronRight, null, size = 20.dp)
                        }
                    }
                }
            }
        } else CompactSettingsContent(
            section = current.first,
            settings = settingsState,
            settingsViewModel = settingsViewModel,
            navigatorCommands = navigatorCommands,
            requestLocalNetworkPermission = requestLocalNetworkPermission,
            contentPadding = contentPadding,
            modifier = Modifier.weight(1f))
    }
}

@Composable
private fun CompactSettingsContent(
    section: String,
    settings: UserSettings?,
    settingsViewModel: SettingsViewModel,
    navigatorCommands: NavigationCommands,
    requestLocalNetworkPermission: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier) {
    val platformType = remember { getPlatform().type }
    val isDesktopPlatform = platformType == PlatformType.Windows ||
            platformType == PlatformType.Linux ||
            platformType == PlatformType.MacOS

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 1280.dp)
                .align(Alignment.TopCenter),
            contentPadding = contentPadding) {
            if (section == "plugins") pluginsSection(
                navigatorCommands = navigatorCommands)
            if (settings != null) {
                if (section == "language_region") languageRegionSection(
                    settings = settings,
                    settingsViewModel = settingsViewModel)
                if (section == "appearance") appearanceSection(
                    settings = settings,
                    settingsViewModel = settingsViewModel,
                    themesPageNavigation = navigatorCommands)
                if (section == "playback") playbackSection(
                    settings = settings,
                    settingsViewModel = settingsViewModel,
                    navigatorCommands = navigatorCommands,
                    requestLocalNetworkPermission = requestLocalNetworkPermission)
                if (section == "jam") jamSection(
                    settings = settings,
                    navigationCommands = navigatorCommands)
                if (section == "caching") cacheSection(
                    settings = settings,
                    settingsViewModel = settingsViewModel)
                if (section == "downloads") downloadsSection(
                    settings = settings,
                    settingsViewModel = settingsViewModel)
                if (isDesktopPlatform) {
                    if (section == "desktop") desktopSection(
                        settings = settings,
                        settingsViewModel = settingsViewModel)
                }
                if (section == "support") supportSection(
                    settings = settings,
                    settingsViewModel = settingsViewModel)
                if (section == "updates") updatesSection(
                    settings = settings,
                    settingsViewModel = settingsViewModel)
            }
        }
    }
}
