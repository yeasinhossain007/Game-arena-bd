package com.example.data.payment

import java.util.UUID

/**
 * Standard Payment Statuses across all providers.
 */
enum class PaymentStatus(val displayName: String) {
    PENDING("Pending"),
    PROCESSING("Processing"),
    SUCCESSFUL("Successful"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
    REFUNDED("Refunded");

    companion object {
        fun fromString(value: String): PaymentStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: PENDING
        }
    }
}

/**
 * Standard Withdrawal Statuses across all providers.
 */
enum class WithdrawalStatus(val displayName: String) {
    PENDING("Pending Review"),
    REVIEWING("Under Review"),
    APPROVED("Approved"),
    PROCESSING("Processing Payout"),
    COMPLETED("Completed"),
    REJECTED("Rejected"),
    FAILED("Failed");

    companion object {
        fun fromString(value: String): WithdrawalStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: PENDING
        }
    }
}

/**
 * Provider Types supported by GameArena BD.
 */
enum class ProviderType(val displayName: String, val slug: String) {
    BKASH("bKash", "bkash"),
    NAGAD("Nagad", "nagad"),
    ROCKET("Rocket", "rocket"),
    UPAY("Upay", "upay"),
    CELLFIN("CellFin", "cellfin"),
    BANK_TRANSFER("Bank Transfer", "bank_transfer"),
    CARD_GATEWAY("Cards & Gateways (SSLCommerz)", "card_gateway"),
    SANDBOX("Developer Sandbox (Test Mode)", "sandbox")
}

/**
 * Execution Environment.
 */
enum class PaymentEnvironment {
    SANDBOX,
    PRODUCTION
}

// --- Request and Result Data Models ---

data class PaymentCreationRequest(
    val internalTransactionId: String = "TX-" + UUID.randomUUID().toString().take(10).uppercase(),
    val userId: String,
    val amount: Double,
    val currency: String = "BDT",
    val paymentMethodSlug: String,
    val idempotencyKey: String = UUID.randomUUID().toString(),
    val customerPhone: String? = null,
    val customerEmail: String? = null,
    val customerName: String? = null,
    val description: String = "Tournament wallet deposit",
    val redirectUrl: String? = null,
    val environment: PaymentEnvironment = PaymentEnvironment.SANDBOX
)

sealed class PaymentResult {
    data class Success(
        val internalTransactionId: String,
        val providerTransactionId: String,
        val amount: Double,
        val currency: String,
        val redirectCheckoutUrl: String? = null,
        val metadata: Map<String, String> = emptyMap()
    ) : PaymentResult()

    data class RequiresAction(
        val internalTransactionId: String,
        val actionType: String, // e.g., "REDIRECT", "SUBMIT_OTP", "MANUAL_TRANSFER_PROOF"
        val checkoutUrl: String? = null,
        val paymentInstructions: String? = null,
        val merchantAccountNumber: String? = null,
        val referenceCode: String? = null
    ) : PaymentResult()

    data class Failure(
        val internalTransactionId: String,
        val errorCode: String,
        val errorMessage: String,
        val isRetryable: Boolean = true
    ) : PaymentResult()

    data class NotConfigured(
        val provider: ProviderType,
        val message: String = "Payment gateway not configured. Valid merchant credentials and provider setup are required."
    ) : PaymentResult()
}

data class PaymentVerificationRequest(
    val internalTransactionId: String,
    val providerTransactionId: String? = null,
    val paymentId: String? = null,
    val paymentMethodSlug: String,
    val environment: PaymentEnvironment = PaymentEnvironment.SANDBOX
)

sealed class VerificationResult {
    data class Verified(
        val internalTransactionId: String,
        val providerTransactionId: String,
        val amount: Double,
        val currency: String,
        val status: PaymentStatus = PaymentStatus.SUCCESSFUL,
        val verificationTimestamp: Long = System.currentTimeMillis()
    ) : VerificationResult()

    data class Pending(
        val internalTransactionId: String,
        val message: String = "Payment is still being processed by the provider."
    ) : VerificationResult()

    data class Failed(
        val internalTransactionId: String,
        val reason: String,
        val errorCode: String? = null
    ) : VerificationResult()
}

data class RefundRequest(
    val internalTransactionId: String,
    val providerTransactionId: String,
    val amount: Double,
    val reason: String,
    val idempotencyKey: String = UUID.randomUUID().toString(),
    val environment: PaymentEnvironment = PaymentEnvironment.SANDBOX
)

sealed class RefundResult {
    data class Success(
        val refundTransactionId: String,
        val internalTransactionId: String,
        val amountRefunded: Double,
        val status: PaymentStatus = PaymentStatus.REFUNDED
    ) : RefundResult()

    data class Failure(
        val internalTransactionId: String,
        val reason: String,
        val errorCode: String? = null
    ) : RefundResult()
}

data class TransactionStatusResult(
    val internalTransactionId: String,
    val providerTransactionId: String?,
    val status: PaymentStatus,
    val amount: Double,
    val failureReason: String? = null,
    val timestamp: Long
)

data class PayoutRequest(
    val withdrawalId: String,
    val userId: String,
    val amount: Double,
    val netAmount: Double,
    val destinationAccount: String,
    val accountHolderName: String? = null,
    val bankRoutingNumber: String? = null,
    val providerType: ProviderType,
    val idempotencyKey: String = UUID.randomUUID().toString(),
    val environment: PaymentEnvironment = PaymentEnvironment.SANDBOX
)

sealed class PayoutResult {
    data class Success(
        val withdrawalId: String,
        val providerPayoutId: String,
        val status: WithdrawalStatus = WithdrawalStatus.PROCESSING,
        val message: String = "Payout dispatched to provider successfully."
    ) : PayoutResult()

    data class ManualApprovalRequired(
        val withdrawalId: String,
        val message: String = "Payout queued for manual merchant verification."
    ) : PayoutResult()

    data class Failure(
        val withdrawalId: String,
        val reason: String,
        val errorCode: String? = null
    ) : PayoutResult()
}

sealed class WebhookVerificationResult {
    data class Valid(
        val eventType: String,
        val internalTransactionId: String,
        val providerTransactionId: String,
        val status: PaymentStatus,
        val amount: Double,
        val rawPayload: String
    ) : WebhookVerificationResult()

    data class InvalidSignature(
        val reason: String = "Webhook signature verification failed."
    ) : WebhookVerificationResult()

    data class Ignored(
        val reason: String
    ) : WebhookVerificationResult()
}

/**
 * Core Provider Abstraction Interface.
 * Every payment adapter (bKash, Nagad, Rocket, Upay, CellFin, Bank Transfer, Card Gateway, Sandbox)
 * must implement this contract.
 */
interface PaymentProvider {
    val providerType: ProviderType
    fun isConfigured(environment: PaymentEnvironment): Boolean
    fun getConfigurationDetails(): ProviderConfigInfo

    suspend fun createPayment(request: PaymentCreationRequest): PaymentResult
    suspend fun verifyPayment(request: PaymentVerificationRequest): VerificationResult
    suspend fun refundPayment(request: RefundRequest): RefundResult
    suspend fun getTransactionStatus(internalTransactionId: String, environment: PaymentEnvironment): TransactionStatusResult
    suspend fun payout(request: PayoutRequest): PayoutResult
    suspend fun verifyWebhook(payload: String, headers: Map<String, String>): WebhookVerificationResult
}

data class ProviderConfigInfo(
    val providerType: ProviderType,
    val isSandboxConfigured: Boolean,
    val isProductionConfigured: Boolean,
    val merchantIdMasked: String?,
    val webhookEndpoint: String,
    val supportedCurrencies: List<String> = listOf("BDT"),
    val supportsInstantPayout: Boolean,
    val requiredCredentials: List<String>
)
