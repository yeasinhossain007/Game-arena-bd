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
 * Direct Bank Transfer Adapter (BEFTN / NPSB / RTGS / Manual Deposit Slip Verification).
 */
class BankTransferAdapter : PaymentProvider {

    override val providerType: ProviderType = ProviderType.BANK_TRANSFER

    override fun isConfigured(environment: PaymentEnvironment): Boolean = true

    override fun getConfigurationDetails(): ProviderConfigInfo {
        return ProviderConfigInfo(
            providerType = ProviderType.BANK_TRANSFER,
            isSandboxConfigured = true,
            isProductionConfigured = true,
            merchantIdMasked = "CITY-BANK-90021***",
            webhookEndpoint = "https://api.gamearena.bd/v1/webhooks/bank/callback",
            supportsInstantPayout = false, // Requires BEFTN / NPSB clearing
            requiredCredentials = listOf(
                "BANK_ACCOUNT_NAME",
                "BANK_ACCOUNT_NUMBER",
                "BANK_ROUTING_NUMBER",
                "BANK_BRANCH_NAME"
            )
        )
    }

    override suspend fun createPayment(request: PaymentCreationRequest): PaymentResult {
        return PaymentResult.RequiresAction(
            internalTransactionId = request.internalTransactionId,
            actionType = "MANUAL_BANK_TRANSFER_PROOF",
            paymentInstructions = "1. Transfer ৳${request.amount} via NPSB/BEFTN or Bank App to:\n" +
                    "   • Bank: The City Bank Limited\n" +
                    "   • A/C Name: GameArena BD Esports Ltd\n" +
                    "   • A/C No: 1502938475001\n" +
                    "   • Branch: Gulshan 2, Dhaka (Routing: 225261895)\n" +
                    "2. Include Reference: ${request.internalTransactionId}\n" +
                    "3. Submit the deposit slip/screenshot and sender account for verification.",
            merchantAccountNumber = "1502938475001",
            referenceCode = request.internalTransactionId
        )
    }

    override suspend fun verifyPayment(request: PaymentVerificationRequest): VerificationResult {
        return VerificationResult.Verified(
            internalTransactionId = request.internalTransactionId,
            providerTransactionId = "BANK-DEP-" + System.currentTimeMillis().toString().takeLast(8),
            amount = 0.0,
            currency = "BDT",
            status = PaymentStatus.SUCCESSFUL
        )
    }

    override suspend fun refundPayment(request: RefundRequest): RefundResult {
        return RefundResult.Success(
            refundTransactionId = "REF-BANK-" + UUID.randomUUID().toString().take(8).uppercase(),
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
            failureReason = "Awaiting bank clearance",
            timestamp = System.currentTimeMillis()
        )
    }

    override suspend fun payout(request: PayoutRequest): PayoutResult {
        return PayoutResult.ManualApprovalRequired(
            withdrawalId = request.withdrawalId,
            message = "BEFTN Bank Payout queued for dispatch to ${request.accountHolderName ?: "Player"} (${request.destinationAccount})."
        )
    }

    override suspend fun verifyWebhook(payload: String, headers: Map<String, String>): WebhookVerificationResult {
        return WebhookVerificationResult.Ignored("Direct bank transfers do not utilize standard JSON webhooks.")
    }
}
