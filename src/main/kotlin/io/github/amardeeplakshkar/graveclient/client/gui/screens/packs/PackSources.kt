package io.github.amardeeplakshkar.graveclient.client.gui.screens.packs

import java.nio.file.Path
//? if > 1.8.9 {
import net.minecraft.server.packs.FilePackResources
import net.minecraft.server.packs.PathPackResources
import net.minecraft.server.packs.repository.Pack
import io.github.amardeeplakshkar.graveclient.mixin.client.access.PackFileSupplierAccessor
import io.github.amardeeplakshkar.graveclient.mixin.client.access.PackPathSupplierAccessor
import io.github.amardeeplakshkar.graveclient.mixin.client.access.PackResourcesAccessor

internal object PackSources {
    fun pathOf(pack: Pack): Path? = runCatching {
        when (val supplier = (pack as Any as PackResourcesAccessor).`graveclient$resources`()) {
            is PathPackResources.PathResourcesSupplier -> (supplier as Any as PackPathSupplierAccessor).`graveclient$content`()
            is FilePackResources.FileResourcesSupplier -> (supplier as Any as PackFileSupplierAccessor).`graveclient$content`()?.toPath()
            else -> null
        }
    }.getOrNull()
}
//?}
