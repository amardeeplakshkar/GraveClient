package io.github.amardeeplakshkar.graveclient

import net.fabricmc.loader.api.FabricLoader
import java.util.Properties

object PolyPlusConstants {
    const val ID = "graveclient"
    const val NAME = "GraveClient"

    val IS_DEV_ENV: Boolean = FabricLoader.getInstance().isDevelopmentEnvironment

    val IS_TESTER: Boolean = PolyPlusConstants::class.java.getResourceAsStream("/graveclient-tester.properties")
        ?.use { stream -> Properties().apply { load(stream) }.getProperty("tester")?.trim().toBoolean() }
        ?: false

    val VERSION: String = FabricLoader.getInstance()
        .getModContainer(ID)
        .map { it.metadata.version.friendlyString }
        .orElse("unknown")

    val MINECRAFT_VERSION: String = FabricLoader.getInstance()
        .getModContainer("minecraft")
        .map { it.metadata.version.friendlyString }
        .orElse("unknown")

    //? if ornithe {
    /*const val LOADER = "ornithe"
    *///?} else {
    const val LOADER = "fabric"
    //?}

    const val DISCORD_URL = GraveClientEndpoints.DISCORD_URL
    const val WEBSITE_URL = GraveClientEndpoints.WEBSITE_URL
}
