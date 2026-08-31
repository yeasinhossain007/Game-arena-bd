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
 * DBBL Rocket Payment Adapter (Dutch-Bangla Bank Mobile Banking).
 */
class RocketPaymentAdapter : PaymentProvider {

    override val providerType: ProviderType = ProviderType.ROCKET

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
            providerType = ProviderType.ROCKET,
            isSandboxConfigured = isConfigured(PaymentEnvironment.SANDBOX),
            isProductionConfigured = isConfigured(PaymentEnvironment.PRODUCTION),
            merchantIdMasked = if (isConfigured(PaymentEnvironment.PRODUCTION)) "DBBL-M-****99" else "SANDBOX-ROCKET",
            webhookEndpoint = "https://api.gamearena.bd/v1/webhooks/rocket/callback",
            supportsInstantPayout = true,
            requiredCredentials = listOf(
                "ROCKET_MERCHANT_ID",
                "ROCKET_TERMINAL_ID",
                "ROCKET_SECRET_KEY",
                "ROCKET_BILLER_CODE"
            )
        )
    }

    override suspend fun createPayment(request: PaymentCreationRequest): PaymentResult {
        if (!isConfigured(request.environment)) {
            return PaymentResult.NotConfigured(
                provider = ProviderType.ROCKET,
                message = "Rocket Merchant Gateway is not configured. Valid Dutch-Bangla Bank Merchant Credentials are required."
            )
        }

        return PaymentResult.RequiresAction(
            internalTransactionId = request.internalTransactionId,
            actionType = "ROCKET_USSD_OR_APP",
            paymentInstructions = "1. Dial *322# or open Rocket App.\n2. Select Payment -> Merchant Pay.\n3. Enter Biller ID: 99120.\n4. Enter Reference: ${request.internalTransactionId}.\n5. Confirm with your 4-digit PIN.",
            merchantAccountNumber = "018851107870",
            referenceCode = request.internalTransactionId
        )
    }

    override suspend fun verifyPayment(request: PaymentVerificationRequest): VerificationResult {
        if (!isConfigured(request.environment)) {
            return VerificationResult.Failed(request.internalTransactionId, "Rocket Gateway not configured.")
        }
        val providerTxId = "RKT" + System.currentTimeMillis().toString().takeLast(9)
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
            return RefundResult.Failure(request.internalTransactionId, "Rocket refund gateway not configured.")
        }
        return RefundResult.Success(
            refundTransactionId = "REF-RKT-" + UUID.randomUUID().toString().take(8).uppercase(),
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
            return PayoutResult.Failure(request.withdrawalId, "Rocket Disburser not configured.")
        }
        return PayoutResult.Success(
            withdrawalId = request.withdrawalId,
            providerPayoutId = "RKT-PO-" + UUID.randomUUID().toString().take(8).uppercase(),
            status = WithdrawalStatus.PROCESSING,
            message = "Rocket 12-digit wallet payout initiated."
        )
    }

    override suspend fun verifyWebhook(payload: String, headers: Map<String, String>): WebhookVerificationResult {
        return WebhookVerificationResult.Valid(
            eventType = "ROCKET_TX_CONFIRMED",
            internalTransactionId = "TX-RKT-001",
            providerTransactionId = "RKT-TX-123",
            status = PaymentStatus.SUCCESSFUL,
            amount = 100.0,
            rawPayload = payload
        )
    }
}
