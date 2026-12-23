package io.github.amardeeplakshkar.graveclient.client.cosmetics.signals

interface PlayerSignalsRenderAccess {
    fun `graveclient$signals`(): PlayerSignalRecord?

    fun `graveclient$setSignals`(record: PlayerSignalRecord?)
}
