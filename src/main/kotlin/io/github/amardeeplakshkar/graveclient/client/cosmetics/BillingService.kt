package io.github.amardeeplakshkar.graveclient.client.cosmetics

import io.github.amardeeplakshkar.graveclient.client.network.http.responses.CreateCheckoutResponse
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.TransactionInfo

/**
 * Store and billing are completely removed in GraveClient.
 * All cosmetics are free and unlocked for everyone.
 */
object BillingService {
    class AlreadyOwnedException(message: String) : Exception(message)

    enum class CheckoutOutcome { Opened, Completed }

    suspend fun createCheckout(@Suppress("UNUSED_PARAMETER") productIds: List<String>): Result<CreateCheckoutResponse> =
        Result.failure(AlreadyOwnedException("All cosmetics are free in GraveClient."))

    suspend fun checkoutAndOpen(@Suppress("UNUSED_PARAMETER") productIds: List<String>): Result<CheckoutOutcome> =
        Result.success(CheckoutOutcome.Completed)

    suspend fun fetchTransactions(): Result<List<TransactionInfo>> =
        Result.success(emptyList())
}
