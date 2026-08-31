package com.example.data.model

import java.util.UUID

enum class TransactionType {
    PRIZE_PAYOUT,
    ENTRY_FEE,
    DEMO_DEPOSIT,
    DEMO_WITHDRAWAL,
    BONUS_REWARD
}

data class WalletTransaction(
    val id: String = "tx_" + UUID.randomUUID().toString().take(8),
    val title: String,
    val description: String,
    val type: TransactionType,
    val amount: Double,
    val paymentMethod: String,
    val referenceId: String,
    val status: String = "Verified", // Verified, Pending, Processing
    val timestamp: Long = System.currentTimeMillis()
)

data class PaymentMethodOption(
    val id: String,
    val name: String,
    val provider: String,
    val iconName: String,
    val feePercent: Double = 0.0,
    val minLimit: Double = 100.0,
    val maxLimit: Double = 25000.0,
    val instructions: String,
    val isEnabled: Boolean = true,
    val isDemoOnly: Boolean = true
)
