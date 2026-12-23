package io.github.amardeeplakshkar.graveclient.client.cosmetics.capes

import io.github.amardeeplakshkar.graveclient.compat.capes.CeraCapeSource
import io.github.amardeeplakshkar.graveclient.compat.capes.CosmeticaCapeSource
import io.github.amardeeplakshkar.graveclient.compat.capes.MinecraftCapesSource
import io.github.amardeeplakshkar.graveclient.compat.capes.OtherCapeModsSource
import io.github.amardeeplakshkar.graveclient.compat.capes.WynntilsCapeSource

object CapeSources {
    private val sources: Array<CapeSource?> = arrayOfNulls<CapeSource>(CapeProvider.entries.size).also { table ->
        listOf(PolyPlusCapeSource, MojangCapeSource, CeraCapeSource, MinecraftCapesSource, CosmeticaCapeSource, OtherCapeModsSource, WynntilsCapeSource)
            .forEach { table[it.provider.ordinal] = it }
    }

    fun of(provider: CapeProvider): CapeSource? = sources[provider.ordinal]

    fun managed(provider: CapeProvider): ManagedCapeSource? = of(provider) as? ManagedCapeSource

    fun all(): List<CapeSource> = sources.filterNotNull()

    fun available(): List<CapeSource> = CapeOrder.order().mapNotNull { provider -> of(provider)?.takeIf { it.available() } }
}
