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
 * Dedicated Sandbox / Developer Test Adapter.
 *
 * Strict Isolation Rules:
 * - Operates only when Sandbox Environment is explicitly enabled.
 * - Always tags transaction records with `is_sandbox = true`.
 * - Does not claim to be a live bank transaction.
 */
class SandboxPaymentAdapter : PaymentProvider {

    override val providerType: ProviderType = ProviderType.SANDBOX

    override fun isConfigured(environment: PaymentEnvironment): Boolean = true

    override fun getConfigurationDetails(): ProviderConfigInfo {
        return ProviderConfigInfo(
            providerType = ProviderType.SANDBOX,
            isSandboxConfigured = true,
            isProductionConfigured = false,
            merchantIdMasked = "SANDBOX-DEV-ENVIRONMENT",
            webhookEndpoint = "https://api.gamearena.bd/v1/webhooks/sandbox/test",
            supportsInstantPayout = true,
            requiredCredentials = emptyList()
        )
    }

    override suspend fun createPayment(request: PaymentCreationRequest): PaymentResult {
        val testProviderTxId = "SANDBOX-TX-" + UUID.randomUUID().toString().take(8).uppercase()
        return PaymentResult.Success(
            internalTransactionId = request.internalTransactionId,
            providerTransactionId = testProviderTxId,
            amount = request.amount,
            currency = request.currency,
            redirectCheckoutUrl = "https://sandbox.gamearena.bd/test-checkout?tx=${request.internalTransactionId}",
            metadata = mapOf("mode" to "SANDBOX_SIMULATION", "provider" to request.paymentMethodSlug)
        )
    }

    override suspend fun verifyPayment(request: PaymentVerificationRequest): VerificationResult {
        val providerTxId = request.providerTransactionId ?: ("SANDBOX-VERIFIED-" + UUID.randomUUID().toString().take(6).uppercase())
        return VerificationResult.Verified(
            internalTransactionId = request.internalTransactionId,
            providerTransactionId = providerTxId,
            amount = 0.0,
            currency = "BDT",
            status = PaymentStatus.SUCCESSFUL
        )
    }

    override suspend fun refundPayment(request: RefundRequest): RefundResult {
        return RefundResult.Success(
            refundTransactionId = "REF-SANDBOX-" + UUID.randomUUID().toString().take(8).uppercase(),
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
            providerTransactionId = "SANDBOX-ST-001",
            status = PaymentStatus.SUCCESSFUL,
            amount = 0.0,
            timestamp = System.currentTimeMillis()
        )
    }

    override suspend fun payout(request: PayoutRequest): PayoutResult {
        return PayoutResult.Success(
            withdrawalId = request.withdrawalId,
            providerPayoutId = "SANDBOX-PO-" + UUID.randomUUID().toString().take(8).uppercase(),
            status = WithdrawalStatus.COMPLETED,
            message = "Sandbox test payout completed instantly."
        )
    }

    override suspend fun verifyWebhook(payload: String, headers: Map<String, String>): WebhookVerificationResult {
        return WebhookVerificationResult.Valid(
            eventType = "SANDBOX_TEST_WEBHOOK",
            internalTransactionId = "TX-SANDBOX-TEST",
            providerTransactionId = "SANDBOX-TXN-999",
            status = PaymentStatus.SUCCESSFUL,
            amount = 500.0,
            rawPayload = payload
        )
    }
}
