package io.github.amardeeplakshkar.graveclient.client.network.http.responses

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Store/payments are removed in GraveClient — all cosmetics are free for everyone.
 * Minimal stub retained only so existing cosmetic/UI serialization types compile cleanly.
 */
@Serializable(with = TransactionProvider.Serializer::class)
enum class TransactionProvider(val serializedName: String, val displayName: String) {
    Free("free", "Free"),
    Unknown("unknown", "Unknown");

    internal object Serializer : KSerializer<TransactionProvider> by ApiEnumSerializer(
        "TransactionProvider",
        TransactionProvider.entries,
        Unknown,
        TransactionProvider::serializedName,
    )
}

@Serializable(with = TransactionStatus.Serializer::class)
enum class TransactionStatus(val serializedName: String, val displayName: String) {
    Completed("completed", "Unlocked"),
    Unknown("unknown", "Unknown");

    internal object Serializer : KSerializer<TransactionStatus> by ApiEnumSerializer(
        "TransactionStatus",
        TransactionStatus.entries,
        Unknown,
        TransactionStatus::serializedName,
    )
}

@Serializable
data class TransactionInfo(
    val id: Int = 0,
    val provider: TransactionProvider = TransactionProvider.Free,
    val status: TransactionStatus = TransactionStatus.Completed,
    @SerialName("amount_minor") val amountMinor: Long? = null,
    val currency: String? = null,
    val buyer: String? = null,
    @SerialName("discount_rate") val discountRate: Int? = null,
) {
    val amount: Float? get() = 0f
}

@Serializable
data class TransactionsResponse(
    val transactions: List<TransactionInfo> = emptyList(),
)
