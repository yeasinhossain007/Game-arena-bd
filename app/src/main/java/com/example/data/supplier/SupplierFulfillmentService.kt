package com.example.data.supplier

import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity

/**
 * Clean pluggable architecture for 3rd-party supplier/aggregator API integrations
 * (e.g., SmileOne, UniPin, Garena, Codashop, or official game partner APIs).
 *
 * Pluggable drivers can be registered into [SupplierRegistry] without altering the core shop logic.
 */
interface SupplierFulfillmentService {
    val providerId: String
    val providerName: String
    val isEnabled: Boolean

    suspend fun checkStock(productId: String, sku: String?): Result<SupplierStockInfo>

    suspend fun fulfillDigitalOrder(
        order: OrderEntity,
        item: OrderItemEntity,
        inGameUid: String,
        inGameZoneId: String?
    ): Result<SupplierFulfillmentResult>

    suspend fun queryOrderStatus(externalReference: String): Result<SupplierOrderStatus>
}

data class SupplierStockInfo(
    val productId: String,
    val isAvailable: Boolean,
    val availableUnits: Int,
    val estimatedDeliverySeconds: Long = 300L
)

enum class SupplierFulfillmentStatus {
    PENDING,
    PROCESSING,
    SUCCESS,
    FAILED,
    RETRYABLE
}

data class SupplierFulfillmentResult(
    val success: Boolean,
    val status: SupplierFulfillmentStatus,
    val externalReference: String?,
    val serialOrCode: String? = null,
    val message: String,
    val rawResponse: String? = null
)

data class SupplierOrderStatus(
    val externalReference: String,
    val status: SupplierFulfillmentStatus,
    val message: String,
    val updatedTimestamp: Long = System.currentTimeMillis()
)

/**
 * Default manual fulfillment driver when external API is not configured or for direct admin dispatch.
 */
class ManualStaffFulfillmentService : SupplierFulfillmentService {
    override val providerId: String = "manual_staff"
    override val providerName: String = "GameArena BD Manual Admin Fulfillment"
    override val isEnabled: Boolean = true

    override suspend fun checkStock(productId: String, sku: String?): Result<SupplierStockInfo> {
        return Result.success(
            SupplierStockInfo(
                productId = productId,
                isAvailable = true,
                availableUnits = 999,
                estimatedDeliverySeconds = 600L
            )
        )
    }

    override suspend fun fulfillDigitalOrder(
        order: OrderEntity,
        item: OrderItemEntity,
        inGameUid: String,
        inGameZoneId: String?
    ): Result<SupplierFulfillmentResult> {
        return Result.success(
            SupplierFulfillmentResult(
                success = true,
                status = SupplierFulfillmentStatus.PENDING,
                externalReference = "MANUAL-${order.order_number}",
                serialOrCode = null,
                message = "Queued for authorized staff verification & top-up delivery."
            )
        )
    }

    override suspend fun queryOrderStatus(externalReference: String): Result<SupplierOrderStatus> {
        return Result.success(
            SupplierOrderStatus(
                externalReference = externalReference,
                status = SupplierFulfillmentStatus.PENDING,
                message = "Awaiting staff manual dispatch"
            )
        )
    }
}

/**
 * Registry to plug in and manage authorized 3rd-party supplier fulfillment adapters.
 */
object SupplierRegistry {
    private val providers = mutableMapOf<String, SupplierFulfillmentService>()
    private var defaultProvider: SupplierFulfillmentService = ManualStaffFulfillmentService()

    init {
        register(defaultProvider)
    }

    fun register(service: SupplierFulfillmentService) {
        providers[service.providerId] = service
    }

    fun get(providerId: String): SupplierFulfillmentService? = providers[providerId]

    fun getDefault(): SupplierFulfillmentService = defaultProvider

    fun setDefault(providerId: String) {
        providers[providerId]?.let {
            defaultProvider = it
        }
    }

    fun getAllAvailable(): List<SupplierFulfillmentService> = providers.values.toList()
}
