/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.modules.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.use
import org.spotube.spotube.core.ui.theming.SpotubeTheme
import org.spotube.spotube.core.navigation.Navigator
import org.spotube.spotube.core.navigation.Routes
import org.spotube.spotube.core.navigation.TOP_LEVEL_ROUTES
import org.spotube.spotube.core.navigation.rememberNavigationState
import org.spotube.spotube.modules.settings.Theme
import org.spotube.spotube.modules.settings.UserSettings
import org.spotube.spotube.modules.shell.AppBottombar
import org.spotube.millennium.theme.MillenniumTheme
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class WaveLayoutTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun renderHome() {
        val output = File("build/reports/wave").apply { mkdirs() }
        for (width in listOf(320, 360, 412, 920)) {
            var dockTop = Float.NaN
            ImageComposeScene(width, 780) {
                SpotubeTheme(UserSettings(theme = Theme.DARK)) {
                    Column(Modifier.fillMaxSize().background(MillenniumTheme.colors.background)) {
                        Column(Modifier.weight(1f).fillMaxWidth()) {
                            WaveLanding(false, false, null, {}, {}, {}, {}, {})
                        }
                        val navigation = rememberNavigationState(Routes.Home, TOP_LEVEL_ROUTES)
                        AppBottombar(remember { Navigator(navigation) }, navigation,
                            Modifier.onGloballyPositioned { dockTop = it.boundsInRoot().top }, libraryBadge = {})
                    }
                }
            }.use { scene ->
                repeat(8) { scene.render().close() }
                assertEquals(712f, dockTop)
                scene.render().use { image ->
                    assertNotNull(image.encodeToData()).use { File(output, "$width.png").writeBytes(it.bytes) }
                }
            }
        }
    }
}
