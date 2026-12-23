package io.github.amardeeplakshkar.graveclient.client.network.eos

/**
 * EOS SDK is completely removed in GraveClient.
 * All product/sandbox/deployment/client credentials have been stripped.
 */
object EosConstants {
    const val PRODUCT_NAME: String = "GraveClient"
    const val PRODUCT_VERSION: String = "1.0"
}

enum class EosMode(
    val productId: String = "",
    val sandboxId: String = "",
    val deploymentId: String = "",
    val clientId: String = "",
    val clientSecret: String = "",
) {
    DISABLED;

    companion object {
        val current: EosMode get() = DISABLED
    }
}
