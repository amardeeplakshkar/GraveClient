package io.github.amardeeplakshkar.graveclient.compat

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.Screen
//?} else {
/*import net.minecraft.client.gui.screens.Screen
*///?}
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OneConfigUI
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigDestination
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigPages
import io.github.amardeeplakshkar.graveclient.client.gui.screens.settings.SettingsMemory

@OptIn(ExperimentalOneConfigUiApi::class)
object SoundTweaksCompat {
    private const val CONFIG_ID = "soundtweaks.json"

    const val BUTTON_KEY = "graveclient.soundTweaks"
    const val ROW_KEY = "graveclient.soundTweaks.row"
    const val TOOLTIP_KEY = "graveclient.soundTweaks.tooltip"

    @JvmStatic
    fun available(): Boolean = Mods.soundTweaks

    @JvmStatic
    fun openFrom(host: Screen?) = SettingsMemory.openReturningTo(host, ::open)

    internal fun openFromSettings(host: Screen?) = SettingsMemory.returnOnClose(host, ::open)

    private fun open() = OneConfigUI.open(OneConfigDestination.ModConfig(OneConfigPages.modConfig(CONFIG_ID)))
}
