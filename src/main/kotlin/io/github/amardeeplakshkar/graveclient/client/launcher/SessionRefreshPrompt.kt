package io.github.amardeeplakshkar.graveclient.client.launcher

//? if > 1.8.9
import net.minecraft.client.gui.components.Button
//? if = 1.8.9
//import net.minecraft.client.gui.widget.ButtonWidget as Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import io.github.amardeeplakshkar.graveclient.client.PolyPlusClient
import io.github.amardeeplakshkar.graveclient.client.utils.ClientPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SessionRefreshPrompt internal constructor(private val attempt: SessionRefresh.ConnectionAttempt) {
    private enum class Stage { IDLE, REFRESHING, RECONNECTING, FAILED }

    private var stage = Stage.IDLE
    private var button: Button? = null
    private var screen: Screen? = null

    fun attach(button: Button, screen: Screen) {
        this.button = button
        this.screen = screen
        update()
    }

    fun label(): Component = Component.translatable(
        when (stage) {
            Stage.IDLE -> "graveclient.session.refresh"
            Stage.REFRESHING -> "graveclient.session.refreshing"
            Stage.RECONNECTING -> "graveclient.session.reconnecting"
            Stage.FAILED -> "graveclient.session.refreshFailed"
        },
    )

    fun onPress() {
        if (stage == Stage.IDLE || stage == Stage.FAILED) start()
    }

    private fun start() {
        stage = Stage.REFRESHING
        update()
        PolyPlusClient.SCOPE.launch(Dispatchers.IO) {
            val result = SessionRefresh.refreshActiveSession()
            ClientPlatform.runOnMain { finish(result.isSuccess) }
        }
    }

    private fun finish(refreshed: Boolean) {
        if (ClientPlatform.currentScreen() !== screen) return
        stage = if (refreshed) Stage.RECONNECTING else Stage.FAILED
        update()
        if (refreshed && !SessionRefresh.reconnect(attempt)) {
            stage = Stage.FAILED
            update()
        }
    }

    private fun update() {
        val button = button ?: return
        //? if > 1.8.9 {
        button.message = label()
        //?} else {
        /*button.message = label().string
        *///?}
        button.active = stage == Stage.IDLE || stage == Stage.FAILED
    }
}
