package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Payment Methods Table
 */
@Entity(
    tableName = "payment_methods",
    indices = [
        Index(value = ["slug"], unique = true)
    ]
)
data class PaymentMethodEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val slug: String,
    val provider_type: String, // BKASH, NAGAD, ROCKET, UPAY, CELLFIN, BANK_TRANSFER, CARD_GATEWAY, SANDBOX
    val is_enabled: Boolean = true,
    val is_configured: Boolean = false,
    val fee_percent: Double = 0.0,
    val min_amount: Double = 50.0,
    val max_amount: Double = 50000.0,
    val instructions: String = "",
    val currency: String = "BDT",
    val supported_features: String = "DEPOSIT,PAYOUT", // Comma-separated: DEPOSIT, PAYOUT, REFUND
    val icon_name: String = "ic_payment",
    val updated_at: Long = System.currentTimeMillis()
)

/**
 * Wallets Table - Master account balance record
 */
@Entity(
    tableName = "wallets",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_id"], unique = true)
    ]
)
data class WalletEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val balance: Double = 0.0,
    val pending_balance: Double = 0.0,
    val currency: String = "BDT",
    val is_frozen: Boolean = false,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

/**
 * Wallet Transactions Table - Immutable financial ledger
 */
@Entity(
    tableName = "wallet_transactions",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["wallet_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["wallet_id"]),
        Index(value = ["user_id"]),
        Index(value = ["idempotency_key"], unique = true),
        Index(value = ["created_at"])
    ]
)
data class WalletTransactionEntity(
    @PrimaryKey
    val id: String = "wtx_" + UUID.randomUUID().toString().take(10),
    val wallet_id: String,
    val user_id: String,
    val type: String, // DEPOSIT, WITHDRAWAL, TOURNAMENT_ENTRY, PRIZE_PAYOUT, REFUND, BONUS
    val amount: Double,
    val balance_before: Double,
    val balance_after: Double,
    val idempotency_key: String,
    val reference_id: String, // Internal Tx ID or Match ID
    val status: String = "SUCCESSFUL", // PENDING, PROCESSING, SUCCESSFUL, FAILED, CANCELLED, REFUNDED
    val description: String = "",
    val is_sandbox: Boolean = false,
    val created_at: Long = System.currentTimeMillis()
)

/**
 * Payment Requests / Transactions Table
 */
@Entity(
    tableName = "payment_requests",
    indices = [
        Index(value = ["internal_transaction_id"], unique = true),
        Index(value = ["idempotency_key"], unique = true),
        Index(value = ["user_id"]),
        Index(value = ["status"])
    ]
)
data class PaymentRequestEntity(
    @PrimaryKey
    val id: String = "pr_" + UUID.randomUUID().toString().take(10),
    val user_id: String,
    val payment_method_id: String,
    val payment_method_slug: String,
    val internal_transaction_id: String,
    val provider_transaction_id: String? = null,
    val amount: Double,
    val fee_amount: Double = 0.0,
    val currency: String = "BDT",
    val idempotency_key: String,
    val status: String = "pending", // pending, processing, successful, failed, cancelled, refunded
    val failure_reason: String? = null,
    val is_sandbox: Boolean = false,
    val customer_phone: String? = null,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis(),
    val completed_at: Long? = null
)

/**
 * Payment Proofs Table for Manual Verification (Bank Transfer, MFS Send-Money)
 */
@Entity(
    tableName = "payment_proofs",
    foreignKeys = [
        ForeignKey(
            entity = PaymentRequestEntity::class,
            parentColumns = ["id"],
            childColumns = ["payment_request_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["payment_request_id"]),
        Index(value = ["user_id"]),
        Index(value = ["verification_status"])
    ]
)
data class PaymentProofEntity(
    @PrimaryKey
    val id: String = "proof_" + UUID.randomUUID().toString().take(10),
    val payment_request_id: String,
    val user_id: String,
    val proof_image_url: String? = null,
    val sender_account: String,
    val transaction_reference: String,
    val notes: String? = null,
    val verification_status: String = "pending", // pending, approved, rejected
    val verified_by: String? = null,
    val rejection_reason: String? = null,
    val created_at: Long = System.currentTimeMillis()
)

/**
 * Bank Accounts Table for Verified Player Payouts
 */
@Entity(
    tableName = "bank_accounts",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_id"])
    ]
)
data class BankAccountEntity(
    @PrimaryKey
    val id: String = "bank_" + UUID.randomUUID().toString().take(10),
    val user_id: String,
    val bank_name: String,
    val account_holder_name: String,
    val account_number: String,
    val routing_number: String,
    val branch_name: String,
    val is_verified: Boolean = true,
    val is_default: Boolean = false,
    val created_at: Long = System.currentTimeMillis()
)

/**
 * Withdrawal Requests Table
 */
@Entity(
    tableName = "withdrawal_requests",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["status"]),
        Index(value = ["created_at"])
    ]
)
data class WithdrawalRequestEntity(
    @PrimaryKey
    val id: String = "wdr_" + UUID.randomUUID().toString().take(10),
    val user_id: String,
    val wallet_id: String,
    val amount: Double,
    val fee_amount: Double = 0.0,
    val net_amount: Double,
    val payout_method: String, // bKash, Nagad, Rocket, Upay, CellFin, Bank Transfer
    val destination_account: String,
    val account_holder_name: String? = null,
    val status: String = "pending", // pending, reviewing, approved, processing, completed, rejected, failed
    val rejection_reason: String? = null,
    val provider_reference: String? = null,
    val is_sandbox: Boolean = false,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

/**
 * Payment Gateway Audit Logs Table
 */
@Entity(
    tableName = "payment_gateway_logs",
    indices = [
        Index(value = ["provider"]),
        Index(value = ["timestamp"])
    ]
)
data class PaymentGatewayLogEntity(
    @PrimaryKey
    val id: String = "log_" + UUID.randomUUID().toString().take(10),
    val provider: String,
    val action: String, // CREATE_PAYMENT, VERIFY_PAYMENT, WEBHOOK, PAYOUT, REFUND
    val request_payload_sanitized: String,
    val response_payload_sanitized: String,
    val http_status: Int = 200,
    val idempotency_key: String? = null,
    val status: String, // SUCCESS, FAILURE
    val error_message: String? = null,
    val is_sandbox: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
