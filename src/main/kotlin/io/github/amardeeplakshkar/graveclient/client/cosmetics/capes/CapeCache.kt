package io.github.amardeeplakshkar.graveclient.client.cosmetics.capes

import io.github.amardeeplakshkar.graveclient.client.cosmetics.CapeResolver
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.VanillaCapeLookup
import java.util.UUID

class CapeCache {
    private val target = CapeTarget()
    private var namespace: String? = null
    private var generation = -1

    @Volatile
    var look: CapeLook = CapeLook.Below
        private set

    @Volatile
    var winner: CapeProvider? = null
        private set

    @Volatile
    var resolved = false
        private set

    fun resolve(id: UUID, name: String?, belowNamespace: String?, vanilla: VanillaCapeLookup): CapeLook {
        if (resolved && generation == CapeResolver.generation && belowNamespace == namespace && id == target.id) return look
        target.id = id
        target.name = name
        target.local = CapeResolver.isLocal(id)
        target.below = CapeResolver.providerOf(belowNamespace)
        target.belowCape = belowNamespace != null
        namespace = belowNamespace
        generation = CapeResolver.generation
        CapeResolver.decide(target, vanilla, this)
        resolved = true
        return look
    }

    internal fun settle(provider: CapeProvider?, result: CapeLook) {
        winner = provider
        look = result
    }
}
