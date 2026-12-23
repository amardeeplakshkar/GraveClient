package io.github.amardeeplakshkar.graveclient.client.gui.screens.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.amardeeplakshkar.graveclient.client.gui.lobbyshell.LobbyLayout
import io.github.amardeeplakshkar.graveclient.client.gui.lobbyshell.LobbyPage
import io.github.amardeeplakshkar.graveclient.client.gui.lobbyshell.LobbyShell
import io.github.amardeeplakshkar.graveclient.client.gui.lobbyshell.PageScrim
import io.github.amardeeplakshkar.graveclient.client.gui.screens.ScreenShell
import io.github.amardeeplakshkar.graveclient.client.gui.screens.ShellPanel
import io.github.amardeeplakshkar.graveclient.client.utils.ClientPlatform

@Composable
internal fun SettingsLobbyPage(lobby: LobbyShell) {
    Box(Modifier.fillMaxSize()) {
        PageScrim()
        ShellPanel(
            "Settings",
            { lobby.show(LobbyPage.Home) },
            ScreenShell.Lobby,
            Modifier
                .padding(start = LobbyLayout.Margin, end = LobbyLayout.Margin, top = LobbyLayout.Top, bottom = LobbyLayout.PageBottom)
                .fillMaxSize(),
        ) {
            SettingsBody({ ClientPlatform.currentScreen() })
        }
    }
}
