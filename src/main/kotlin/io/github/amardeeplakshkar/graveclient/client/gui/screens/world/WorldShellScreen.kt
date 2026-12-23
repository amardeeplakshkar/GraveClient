@file:OptIn(ExperimentalOneConfigUiApi::class)

package io.github.amardeeplakshkar.graveclient.client.gui.screens.world

import com.mojang.blaze3d.platform.InputConstants
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import io.github.amardeeplakshkar.graveclient.client.gui.screens.ScreenShell
import io.github.amardeeplakshkar.graveclient.client.gui.screens.ShellScreen

abstract class WorldShellScreen(shell: ScreenShell) : ShellScreen(shell, null) {
    override val closeOnEscape: Boolean get() = false

    //? if >= 1.21.10 {
    override fun canInterruptWithAnotherScreen(): Boolean = true

    override fun onClose() = back()
    //?}

    override fun handleKeyPressed(key: Int, modifiers: Int): Boolean {
        if (key != InputConstants.KEY_ESCAPE) return super.handleKeyPressed(key, modifiers)
        back()
        return true
    }
}
