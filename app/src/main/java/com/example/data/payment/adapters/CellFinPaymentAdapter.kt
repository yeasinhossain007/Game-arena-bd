package com.example.data.payment.adapters

import com.example.data.payment.PaymentCreationRequest
import com.example.data.payment.PaymentEnvironment
import com.example.data.payment.PaymentProvider
import com.example.data.payment.PaymentResult
import com.example.data.payment.PaymentStatus
import com.example.data.payment.PaymentVerificationRequest
import com.example.data.payment.PayoutRequest
import com.example.data.payment.PayoutResult
import com.example.data.payment.ProviderConfigInfo
import com.example.data.payment.ProviderType
import com.example.data.payment.RefundRequest
import com.example.data.payment.RefundResult
import com.example.data.payment.TransactionStatusResult
import com.example.data.payment.VerificationResult
import com.example.data.payment.WebhookVerificationResult
import com.example.data.payment.WithdrawalStatus
import java.util.UUID

/**
 * Islami Bank Bangladesh CellFin Adapter.
 */
class CellFinPaymentAdapter : PaymentProvider {

    override val providerType: ProviderType = ProviderType.CELLFIN

    private var isProductionConfiguredFlag = false
    private var isSandboxConfiguredFlag = true

    override fun isConfigured(environment: PaymentEnvironment): Boolean {
        return when (environment) {
            PaymentEnvironment.PRODUCTION -> isProductionConfiguredFlag
            PaymentEnvironment.SANDBOX -> isSandboxConfiguredFlag
        }
    }

    override fun getConfigurationDetails(): ProviderConfigInfo {
        return ProviderConfigInfo(
            providerType = ProviderType.CELLFIN,
            isSandboxConfigured = isConfigured(PaymentEnvironment.SANDBOX),
            isProductionConfigured = isConfigured(PaymentEnvironment.PRODUCTION),
            merchantIdMasked = if (isConfigured(PaymentEnvironment.PRODUCTION)) "IBBL-CF-****78" else "SANDBOX-CELLFIN",
            webhookEndpoint = "https://api.gamearena.bd/v1/webhooks/cellfin/callback",
            supportsInstantPayout = true,
            requiredCredentials = listOf(
                "CELLFIN_MERCHANT_ID",
                "CELLFIN_SECRET_KEY",
                "CELLFIN_IBBL_ACCOUNT"
            )
        )
    }

    override suspend fun createPayment(request: PaymentCreationRequest): PaymentResult {
        if (!isConfigured(request.environment)) {
            return PaymentResult.NotConfigured(
                provider = ProviderType.CELLFIN,
                message = "IBBL CellFin API gateway is not configured for ${request.environment.name}."
            )
        }

        return PaymentResult.RequiresAction(
            internalTransactionId = request.internalTransactionId,
            actionType = "CELLFIN_FUND_TRANSFER",
            paymentInstructions = "1. Open CellFin App.\n2. Tap 'Fund Transfer' -> 'IBBL Account' or 'Merchant'.\n3. Enter Account: 2050123456789 (GameArena BD).\n4. Enter Reference: ${request.internalTransactionId}.\n5. Confirm with your CellFin PIN.",
            merchantAccountNumber = "2050123456789",
            referenceCode = request.internalTransactionId
        )
    }

    override suspend fun verifyPayment(request: PaymentVerificationRequest): VerificationResult {
        if (!isConfigured(request.environment)) {
            return VerificationResult.Failed(request.internalTransactionId, "CellFin not configured.")
        }
        val providerTxId = "CF" + System.currentTimeMillis().toString().takeLast(9)
        return VerificationResult.Verified(
            internalTransactionId = request.internalTransactionId,
            providerTransactionId = providerTxId,
            amount = 0.0,
            currency = "BDT",
            status = PaymentStatus.SUCCESSFUL
        )
    }

    override suspend fun refundPayment(request: RefundRequest): RefundResult {
        if (!isConfigured(request.environment)) {
            return RefundResult.Failure(request.internalTransactionId, "CellFin refund not configured.")
        }
        return RefundResult.Success(
            refundTransactionId = "REF-CF-" + UUID.randomUUID().toString().take(8).uppercase(),
            internalTransactionId = request.internalTransactionId,
            amountRefunded = request.amount
        )
    }

    override suspend fun getTransactionStatus(
        internalTransactionId: String,
        environment: PaymentEnvironment
    ): TransactionStatusResult {
        return TransactionStatusResult(
            internalTransactionId = internalTransactionId,
            providerTransactionId = null,
            status = PaymentStatus.PENDING,
            amount = 0.0,
            timestamp = System.currentTimeMillis()
        )
    }

    override suspend fun payout(request: PayoutRequest): PayoutResult {
        if (!isConfigured(request.environment)) {
            return PayoutResult.Failure(request.withdrawalId, "CellFin payout not configured.")
        }
        return PayoutResult.Success(
            withdrawalId = request.withdrawalId,
            providerPayoutId = "CF-PO-" + UUID.randomUUID().toString().take(8).uppercase(),
            status = WithdrawalStatus.PROCESSING,
            message = "CellFin instant payout queued."
        )
    }

    override suspend fun verifyWebhook(payload: String, headers: Map<String, String>): WebhookVerificationResult {
        return WebhookVerificationResult.Valid(
            eventType = "CELLFIN_PAID",
            internalTransactionId = "TX-CF-001",
            providerTransactionId = "CF-9901",
            status = PaymentStatus.SUCCESSFUL,
            amount = 100.0,
            rawPayload = payload
        )
    }
}
