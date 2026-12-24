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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.spotube.millennium.composables.MillenniumBottomNavigationBar
import org.spotube.millennium.composables.MillenniumBottomNavigationItem
import org.spotube.spotube.core.ui.theming.AppIcon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.spotube.spotube.NavigationItem
import org.jetbrains.compose.resources.stringResource
import org.spotube.spotube.bottombarTabs
import org.spotube.spotube.core.navigation.NavigationState
import org.spotube.spotube.core.navigation.Navigator
import org.spotube.spotube.core.navigation.Routes
import org.spotube.spotube.modules.downloads.DownloadBadgeIndicator

@Composable
fun AppBottombar(
    navigator: Navigator,
    navigationState: NavigationState,
    modifier: Modifier = Modifier,
    libraryBadge: @Composable () -> Unit = { DownloadBadgeIndicator() }
) {
    Column(modifier.fillMaxWidth().background(Color.Black).navigationBarsPadding()) {
        Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(Color(0xFF1C1C1C)))
        Row(Modifier.fillMaxWidth().height(67.dp).selectableGroup()) {
            bottombarTabs.filterIsInstance<NavigationItem.Tab<*>>().forEach { tab ->
                val selected = navigationState.topLevelRoute == tab.route
                Box(Modifier.weight(1f).fillMaxHeight().selectable(selected, role = Role.Tab) {
                    navigator.navigate(tab.route)
                }, contentAlignment = Alignment.Center) {
                    Box {
                        AppIcon(tab.icon, stringResource(tab.title), size = 26.dp,
                            tint = if (selected) Color.White else Color(0xFF969696))
                        if (tab.route == Routes.Library) Box(Modifier.align(Alignment.TopEnd)) { libraryBadge() }
                    }
                }
            }
        }
    }
}
