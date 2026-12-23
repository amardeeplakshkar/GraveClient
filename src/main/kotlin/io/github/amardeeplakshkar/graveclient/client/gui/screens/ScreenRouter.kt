package io.github.amardeeplakshkar.graveclient.client.gui.screens

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.Screen
//?} else {
/*import net.minecraft.client.gui.screens.Screen
*///?}
import io.github.amardeeplakshkar.graveclient.client.PolyPlusScreensConfig
import io.github.amardeeplakshkar.graveclient.client.MainMenuChoice
import io.github.amardeeplakshkar.graveclient.client.gui.MainMenuReplacement
import io.github.amardeeplakshkar.graveclient.client.gui.PolyPlusLobbyScreen
import io.github.amardeeplakshkar.graveclient.client.gui.PolyPlusMainMenuScreen
import io.github.amardeeplakshkar.graveclient.client.gui.pausescreen.OneClientPauseScreen
import io.github.amardeeplakshkar.graveclient.client.gui.screens.connection.ConnectionRoutes
import io.github.amardeeplakshkar.graveclient.client.gui.screens.packs.PackRoutes
import io.github.amardeeplakshkar.graveclient.client.gui.screens.realms.RealmsRoutes
import io.github.amardeeplakshkar.graveclient.client.gui.screens.settings.SettingsRoutes
import io.github.amardeeplakshkar.graveclient.client.gui.screens.world.WorldRoutes
import io.github.amardeeplakshkar.graveclient.client.gui.screens.worldoptions.WorldOptionsRoutes
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyScene
import io.github.amardeeplakshkar.graveclient.client.utils.ClientPlatform

enum class ScreenShell { Lobby, Menu, InGame }

class Routed(val screen: Screen?, val consumed: Boolean) {
    companion object {
        fun show(screen: Screen?) = Routed(screen, false)
        val Consumed = Routed(null, true)
    }
}

object ScreenRouter {
    @JvmStatic
    fun route(screen: Screen?): Routed {
        if (screen == null) WorldRoutes.forget()
        if (screen == null || screen is ShellScreen) return Routed.show(screen)
        WorldRoutes.wrapperOf(screen)?.let { return it }
        RealmsRoutes.wrapperOf(screen)?.let { return it }
        val current = ClientPlatform.currentScreen()
        val origin = originOf(current)
        val inLobby = origin == ScreenShell.Lobby
        val config = PolyPlusScreensConfig
        return (if (config.customSettings) SettingsRoutes.route(screen, origin) else null)
            ?: (if (config.customWorlds || inLobby) WorldRoutes.route(screen, origin) else null)
            ?: (if (config.customConnecting) ConnectionRoutes.route(screen, origin) else null)
            ?: (if (config.customSettings) PackRoutes.route(screen, origin) else null)
            ?: (if (config.customSettings) WorldOptionsRoutes.route(screen, origin) else null)
            ?: (if (config.customRealms) RealmsRoutes.route(screen, origin) else null)
            ?: Routed.show(screen)
    }

    fun originOf(current: Screen?): ScreenShell? = when (current) {
        is PolyPlusLobbyScreen -> ScreenShell.Lobby
        is PolyPlusMainMenuScreen -> ScreenShell.Menu
        is OneClientPauseScreen -> ScreenShell.InGame
        is ShellScreen -> current.shell
        else -> null
    }

    fun contextShell(): ScreenShell =
        if (!inGame() && MainMenuReplacement.choice() == MainMenuChoice.LOBBY) ScreenShell.Lobby else fallbackShell()

    fun fallbackShell(): ScreenShell = if (inGame()) ScreenShell.InGame else ScreenShell.Menu

    private fun inGame(): Boolean = ClientPlatform.inWorld() && !LobbyScene.terrainActive()

    fun lobby(): PolyPlusLobbyScreen? = ClientPlatform.currentScreen() as? PolyPlusLobbyScreen
}
