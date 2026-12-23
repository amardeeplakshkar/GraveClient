package io.github.amardeeplakshkar.graveclient.client.lobby

import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.internal.ui.sound.UiSounds
import io.github.amardeeplakshkar.graveclient.client.PolyPlusLobbyConfig
import io.github.amardeeplakshkar.graveclient.client.media.SystemMedia
import io.github.amardeeplakshkar.graveclient.client.utils.ClientPlatform

object AmbienceQuiet {
    private const val CHECK_TICKS = 10

    private var ticks = 0
    private var watching = false

    @JvmStatic
    var quiet = false
        private set

    fun tick() {
        if (++ticks < CHECK_TICKS) return
        ticks = 0
        val watch = PolyPlusLobbyConfig.muteAmbienceDuringMedia && SystemMedia.supported() && menusOpen()
        if (watch != watching) {
            watching = watch
            if (watch) SystemMedia.acquire() else SystemMedia.release()
        }
        val now = PolyPlusLobbyConfig.lobbyMusicMuted || watching && SystemMedia.playing()
        if (now == quiet) return
        quiet = now
        runCatching { (UiSounds as Any as UiAmbienceAccess).`graveclient$setQuiet`(now) }
    }

    private fun menusOpen(): Boolean = Minecraft.getInstance().level == null || ClientPlatform.currentScreen() != null
}
