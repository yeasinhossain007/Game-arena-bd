package com.example.data.payment

import com.example.data.payment.adapters.BankTransferAdapter
import com.example.data.payment.adapters.BkashPaymentAdapter
import com.example.data.payment.adapters.CardGatewayAdapter
import com.example.data.payment.adapters.CellFinPaymentAdapter
import com.example.data.payment.adapters.NagadPaymentAdapter
import com.example.data.payment.adapters.RocketPaymentAdapter
import com.example.data.payment.adapters.SandboxPaymentAdapter
import com.example.data.payment.adapters.UpayPaymentAdapter

/**
 * Central registry for all Payment Adapters.
 * Allows adding, configuring, and resolving providers without modifying core wallet logic.
 */
class PaymentProviderRegistry {

    private val adapters: Map<ProviderType, PaymentProvider> = mapOf(
        ProviderType.BKASH to BkashPaymentAdapter(),
        ProviderType.NAGAD to NagadPaymentAdapter(),
        ProviderType.ROCKET to RocketPaymentAdapter(),
        ProviderType.UPAY to UpayPaymentAdapter(),
        ProviderType.CELLFIN to CellFinPaymentAdapter(),
        ProviderType.BANK_TRANSFER to BankTransferAdapter(),
        ProviderType.CARD_GATEWAY to CardGatewayAdapter(),
        ProviderType.SANDBOX to SandboxPaymentAdapter()
    )

    fun getProvider(providerType: ProviderType): PaymentProvider {
        return adapters[providerType] ?: adapters[ProviderType.SANDBOX]!!
    }

    fun getProviderBySlug(slug: String): PaymentProvider? {
        val type = when (slug.lowercase()) {
            "bkash" -> ProviderType.BKASH
            "nagad" -> ProviderType.NAGAD
            "rocket" -> ProviderType.ROCKET
            "upay" -> ProviderType.UPAY
            "cellfin" -> ProviderType.CELLFIN
            "bank_transfer", "bank" -> ProviderType.BANK_TRANSFER
            "card_gateway", "cards", "sslcommerz" -> ProviderType.CARD_GATEWAY
            "sandbox" -> ProviderType.SANDBOX
            else -> null
        }
        return type?.let { getProvider(it) }
    }

    fun getAllConfigurations(): List<ProviderConfigInfo> {
        return adapters.values.map { it.getConfigurationDetails() }
    }
}
