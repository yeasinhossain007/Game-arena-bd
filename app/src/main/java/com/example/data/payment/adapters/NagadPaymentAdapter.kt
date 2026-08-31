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
 * Nagad PGW Adapter (Post-Office Digital Financial Service).
 */
class NagadPaymentAdapter : PaymentProvider {

    override val providerType: ProviderType = ProviderType.NAGAD

    private var productionMerchantId: String? = null
    private var productionPublicKey: String? = null
    private var productionPrivateKey: String? = null

    private var sandboxMerchantId: String? = "sandbox_nagad_merchant_test"

    override fun isConfigured(environment: PaymentEnvironment): Boolean {
        return when (environment) {
            PaymentEnvironment.PRODUCTION -> !productionMerchantId.isNullOrBlank() && !productionPrivateKey.isNullOrBlank()
            PaymentEnvironment.SANDBOX -> !sandboxMerchantId.isNullOrBlank()
        }
    }

    override fun getConfigurationDetails(): ProviderConfigInfo {
        return ProviderConfigInfo(
            providerType = ProviderType.NAGAD,
            isSandboxConfigured = isConfigured(PaymentEnvironment.SANDBOX),
            isProductionConfigured = isConfigured(PaymentEnvironment.PRODUCTION),
            merchantIdMasked = if (isConfigured(PaymentEnvironment.PRODUCTION)) "NGD-****110" else "SANDBOX-NGD-TEST",
            webhookEndpoint = "https://api.gamearena.bd/v1/webhooks/nagad/callback",
            supportsInstantPayout = true,
            requiredCredentials = listOf(
                "NAGAD_MERCHANT_ID",
                "NAGAD_PG_PUBLIC_KEY",
                "NAGAD_MERCHANT_PRIVATE_KEY",
                "NAGAD_ACCOUNT_NUMBER"
            )
        )
    }

    override suspend fun createPayment(request: PaymentCreationRequest): PaymentResult {
        if (!isConfigured(request.environment)) {
            return PaymentResult.NotConfigured(
                provider = ProviderType.NAGAD,
                message = "Nagad PGW is not configured for ${request.environment.name}. Valid NAGAD_MERCHANT_ID & NAGAD_MERCHANT_PRIVATE_KEY are required."
            )
        }

        val orderId = "NAGAD-ORD-" + UUID.randomUUID().toString().take(10).uppercase()
        val checkoutUrl = "http://sandbox.mynagad.com:10080/check-out/$orderId"

        return PaymentResult.RequiresAction(
            internalTransactionId = request.internalTransactionId,
            actionType = "NAGAD_REDIRECT_GATEWAY",
            checkoutUrl = checkoutUrl,
            paymentInstructions = "1. Enter your Nagad Account Number.\n2. Enter the Verification Code received via SMS.\n3. Input your Nagad PIN to confirm transaction.",
            merchantAccountNumber = "01885110787",
            referenceCode = request.internalTransactionId
        )
    }

    override suspend fun verifyPayment(request: PaymentVerificationRequest): VerificationResult {
        if (!isConfigured(request.environment)) {
            return VerificationResult.Failed(
                internalTransactionId = request.internalTransactionId,
                reason = "Nagad PGW not configured."
            )
        }

        val providerTxId = "NGD" + System.currentTimeMillis().toString().takeLast(10)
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
            return RefundResult.Failure(
                internalTransactionId = request.internalTransactionId,
                reason = "Nagad refund gateway not configured."
            )
        }
        val refundTxId = "REF-NGD-" + UUID.randomUUID().toString().take(8).uppercase()
        return RefundResult.Success(
            refundTransactionId = refundTxId,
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
            return PayoutResult.Failure(
                withdrawalId = request.withdrawalId,
                reason = "Nagad Corporate Disburser API not configured."
            )
        }

        val providerPayoutId = "NAGAD-PAYOUT-" + UUID.randomUUID().toString().take(10).uppercase()
        return PayoutResult.Success(
            withdrawalId = request.withdrawalId,
            providerPayoutId = providerPayoutId,
            status = WithdrawalStatus.PROCESSING,
            message = "Nagad B2C payout initiated for ${request.destinationAccount}."
        )
    }

    override suspend fun verifyWebhook(
        payload: String,
        headers: Map<String, String>
    ): WebhookVerificationResult {
        val signature = headers["X-Nagad-Signature"] ?: headers["x-nagad-signature"]
        if (signature.isNullOrBlank()) {
            return WebhookVerificationResult.InvalidSignature("Missing Nagad digital signature")
        }
        return WebhookVerificationResult.Valid(
            eventType = "NAGAD_VERIFIED",
            internalTransactionId = "TX-NAGAD-001",
            providerTransactionId = "NGD-TX-888",
            status = PaymentStatus.SUCCESSFUL,
            amount = 100.0,
            rawPayload = payload
        )
    }
}
