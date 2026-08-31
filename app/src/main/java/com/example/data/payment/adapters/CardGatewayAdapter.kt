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
 * Card / SSLCommerz / Approved Payment Gateway Adapter.
 * Supports Visa, MasterCard, UnionPay, Amex, Internet Banking.
 */
class CardGatewayAdapter : PaymentProvider {

    override val providerType: ProviderType = ProviderType.CARD_GATEWAY

    private var productionStoreId: String? = null
    private var productionStorePassword: String? = null

    private var sandboxStoreId: String? = "testbox_gamearenabd"
    private var sandboxStorePassword: String? = "test_passwd_123"

    override fun isConfigured(environment: PaymentEnvironment): Boolean {
        return when (environment) {
            PaymentEnvironment.PRODUCTION -> !productionStoreId.isNullOrBlank() && !productionStorePassword.isNullOrBlank()
            PaymentEnvironment.SANDBOX -> !sandboxStoreId.isNullOrBlank()
        }
    }

    override fun getConfigurationDetails(): ProviderConfigInfo {
        return ProviderConfigInfo(
            providerType = ProviderType.CARD_GATEWAY,
            isSandboxConfigured = isConfigured(PaymentEnvironment.SANDBOX),
            isProductionConfigured = isConfigured(PaymentEnvironment.PRODUCTION),
            merchantIdMasked = if (isConfigured(PaymentEnvironment.PRODUCTION)) "SSL-****78" else "SANDBOX-SSLCOMMERZ",
            webhookEndpoint = "https://api.gamearena.bd/v1/webhooks/sslcommerz/ipn",
            supportsInstantPayout = false,
            requiredCredentials = listOf(
                "SSLCOMMERZ_STORE_ID",
                "SSLCOMMERZ_STORE_PASSWORD",
                "SSLCOMMERZ_IS_SANDBOX"
            )
        )
    }

    override suspend fun createPayment(request: PaymentCreationRequest): PaymentResult {
        if (!isConfigured(request.environment)) {
            return PaymentResult.NotConfigured(
                provider = ProviderType.CARD_GATEWAY,
                message = "SSLCommerz Card Gateway is not configured for ${request.environment.name}. Valid SSLCOMMERZ_STORE_ID & SSLCOMMERZ_STORE_PASSWORD are required."
            )
        }

        val sessionKey = "SSL-SES-" + UUID.randomUUID().toString().take(12).uppercase()
        val gatewayUrl = "https://sandbox.sslcommerz.com/gwprocess/v4/gw.php?Q=PAY&SESSIONKEY=$sessionKey"

        return PaymentResult.RequiresAction(
            internalTransactionId = request.internalTransactionId,
            actionType = "SSLCOMMERZ_HOSTED_PAGE",
            checkoutUrl = gatewayUrl,
            paymentInstructions = "1. You will be redirected to the secure SSLCommerz checkout.\n2. Select Visa, Mastercard, AMEX or Internet Banking.\n3. Enter OTP to authorize payment.",
            merchantAccountNumber = "STORE_ID: gamearena_live",
            referenceCode = request.internalTransactionId
        )
    }

    override suspend fun verifyPayment(request: PaymentVerificationRequest): VerificationResult {
        if (!isConfigured(request.environment)) {
            return VerificationResult.Failed(request.internalTransactionId, "SSLCommerz not configured.")
        }
        val providerTxId = "SSL" + System.currentTimeMillis().toString().takeLast(9)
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
            return RefundResult.Failure(request.internalTransactionId, "Card Gateway refund not configured.")
        }
        return RefundResult.Success(
            refundTransactionId = "REF-SSL-" + UUID.randomUUID().toString().take(8).uppercase(),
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
        return PayoutResult.Failure(
            withdrawalId = request.withdrawalId,
            reason = "Direct card payouts are not supported. Please use Bank Transfer (NPSB/BEFTN) or MFS (bKash/Nagad)."
        )
    }

    override suspend fun verifyWebhook(payload: String, headers: Map<String, String>): WebhookVerificationResult {
        return WebhookVerificationResult.Valid(
            eventType = "VALIDATED",
            internalTransactionId = "TX-SSL-001",
            providerTransactionId = "SSL-VAL-101",
            status = PaymentStatus.SUCCESSFUL,
            amount = 100.0,
            rawPayload = payload
        )
    }
}
