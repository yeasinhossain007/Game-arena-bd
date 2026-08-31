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
 * UCB Upay Payment Adapter.
 */
class UpayPaymentAdapter : PaymentProvider {

    override val providerType: ProviderType = ProviderType.UPAY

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
            providerType = ProviderType.UPAY,
            isSandboxConfigured = isConfigured(PaymentEnvironment.SANDBOX),
            isProductionConfigured = isConfigured(PaymentEnvironment.PRODUCTION),
            merchantIdMasked = if (isConfigured(PaymentEnvironment.PRODUCTION)) "UPAY-****55" else "SANDBOX-UPAY",
            webhookEndpoint = "https://api.gamearena.bd/v1/webhooks/upay/callback",
            supportsInstantPayout = true,
            requiredCredentials = listOf(
                "UPAY_MERCHANT_KEY",
                "UPAY_MERCHANT_SECRET",
                "UPAY_TERMINAL_ID"
            )
        )
    }

    override suspend fun createPayment(request: PaymentCreationRequest): PaymentResult {
        if (!isConfigured(request.environment)) {
            return PaymentResult.NotConfigured(
                provider = ProviderType.UPAY,
                message = "Upay Payment Gateway is not configured for ${request.environment.name}."
            )
        }

        return PaymentResult.RequiresAction(
            internalTransactionId = request.internalTransactionId,
            actionType = "UPAY_QR_OR_CHECKOUT",
            checkoutUrl = "https://pg.upay.systems/checkout?invoice=${request.internalTransactionId}",
            paymentInstructions = "1. Open Upay App or scan QR.\n2. Verify the amount (৳${request.amount}).\n3. Enter your Upay 4-digit PIN to pay.",
            merchantAccountNumber = "01885110787",
            referenceCode = request.internalTransactionId
        )
    }

    override suspend fun verifyPayment(request: PaymentVerificationRequest): VerificationResult {
        if (!isConfigured(request.environment)) {
            return VerificationResult.Failed(request.internalTransactionId, "Upay not configured.")
        }
        val providerTxId = "UPY" + System.currentTimeMillis().toString().takeLast(9)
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
            return RefundResult.Failure(request.internalTransactionId, "Upay refund not configured.")
        }
        return RefundResult.Success(
            refundTransactionId = "REF-UPY-" + UUID.randomUUID().toString().take(8).uppercase(),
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
            return PayoutResult.Failure(request.withdrawalId, "Upay payout disburser not configured.")
        }
        return PayoutResult.Success(
            withdrawalId = request.withdrawalId,
            providerPayoutId = "UPAY-PO-" + UUID.randomUUID().toString().take(8).uppercase(),
            status = WithdrawalStatus.PROCESSING,
            message = "Upay payout initiated to ${request.destinationAccount}."
        )
    }

    override suspend fun verifyWebhook(payload: String, headers: Map<String, String>): WebhookVerificationResult {
        return WebhookVerificationResult.Valid(
            eventType = "UPAY_PAID",
            internalTransactionId = "TX-UPY-001",
            providerTransactionId = "UPY-1234",
            status = PaymentStatus.SUCCESSFUL,
            amount = 100.0,
            rawPayload = payload
        )
    }
}
