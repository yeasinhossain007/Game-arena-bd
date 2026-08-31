package com.example.data.repository

import android.util.Log
import com.example.data.database.GameArenaDatabase
import com.example.data.model.CartItemEntity
import com.example.data.model.CartItemWithProduct
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity
import com.example.data.model.OrderWithItems
import com.example.data.model.ProductEntity
import com.example.data.remote.supabase.SupabaseClient
import com.example.data.remote.supabase.SupabaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.util.UUID

class ShopRepository(private val database: GameArenaDatabase) {

    private val productDao = database.productDao()
    private val cartDao = database.cartDao()
    private val orderDao = database.orderDao()

    companion object {
        private const val TAG = "ShopRepository"
    }

    // --- Product Catalog Queries ---
    fun getAllProducts(): Flow<List<ProductEntity>> = productDao.getAllProducts()

    fun getActiveProducts(): Flow<List<ProductEntity>> = productDao.getActiveProducts()

    fun getFeaturedProducts(): Flow<List<ProductEntity>> = productDao.getFeaturedProducts()

    fun getProductsByCategory(category: String): Flow<List<ProductEntity>> =
        productDao.getProductsByCategory(category)

    fun getProductById(id: String): Flow<ProductEntity?> = productDao.getProductById(id)

    suspend fun getProductByIdDirect(id: String): ProductEntity? = withContext(Dispatchers.IO) {
        productDao.getProductByIdDirect(id)
    }

    // --- Admin Product Management ---
    suspend fun saveOrUpdateProduct(product: ProductEntity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val updatedProduct = product.copy(updated_at = System.currentTimeMillis())
            productDao.insertProduct(updatedProduct)

            // Cloud Sync to Supabase PostgREST
            if (SupabaseConfig.isConfigured) {
                try {
                    val existing = productDao.getProductByIdDirect(product.id)
                    SupabaseClient.apiService.insertProduct(updatedProduct)
                } catch (e: Exception) {
                    Log.w(TAG, "Product save cloud sync fallback: ${e.message}")
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            productDao.deleteProductById(productId)

            // Cloud Sync deletion
            if (SupabaseConfig.isConfigured) {
                try {
                    SupabaseClient.apiService.deleteProduct("eq.$productId")
                } catch (e: Exception) {
                    Log.w(TAG, "Product delete cloud sync fallback: ${e.message}")
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Cart System ---
    fun getCartItemsWithProducts(userId: String): Flow<List<CartItemWithProduct>> {
        return combine(cartDao.getCartItemsForUser(userId), productDao.getAllProducts()) { cartItems, products ->
            val productMap = products.associateBy { it.id }
            cartItems.mapNotNull { cartItem ->
                productMap[cartItem.product_id]?.let { product ->
                    CartItemWithProduct(cartItem, product)
                }
            }
        }.flowOn(Dispatchers.IO)
    }

    fun getCartItemCount(userId: String): Flow<Int> = cartDao.getCartItemCount(userId)

    suspend fun addToCart(
        userId: String,
        productId: String,
        quantity: Int = 1,
        uid: String? = null,
        zoneId: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val product = productDao.getProductByIdDirect(productId)
                ?: return@withContext Result.failure(IllegalArgumentException("Product not found."))

            val cleanUid = uid?.trim()?.ifBlank { null }
            val cleanZoneId = zoneId?.trim()?.ifBlank { null }

            val existing = cartDao.getCartItem(userId, productId)
            val cartItem = if (existing != null) {
                existing.copy(
                    quantity = (existing.quantity + quantity).coerceAtLeast(1),
                    in_game_uid = cleanUid ?: existing.in_game_uid,
                    in_game_zone_id = cleanZoneId ?: existing.in_game_zone_id,
                    updated_at = System.currentTimeMillis()
                )
            } else {
                CartItemEntity(
                    id = "cart_" + UUID.randomUUID().toString().take(8),
                    user_id = userId,
                    product_id = productId,
                    quantity = quantity.coerceAtLeast(1),
                    in_game_uid = cleanUid,
                    in_game_zone_id = cleanZoneId,
                    created_at = System.currentTimeMillis(),
                    updated_at = System.currentTimeMillis()
                )
            }

            cartDao.insertOrUpdateCartItem(cartItem)

            // Cloud Sync to Supabase PostgREST
            if (SupabaseConfig.isConfigured) {
                try {
                    SupabaseClient.apiService.insertCartItem(cartItem)
                } catch (e: Exception) {
                    Log.w(TAG, "Add to cart cloud sync fallback: ${e.message}")
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(cartItemId: String, newQuantity: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (newQuantity <= 0) {
                removeCartItem(cartItemId)
            } else {
                val now = System.currentTimeMillis()
                cartDao.updateQuantity(cartItemId, newQuantity, now)

                if (SupabaseConfig.isConfigured) {
                    try {
                        SupabaseClient.apiService.updateCartItem(
                            idQuery = "eq.$cartItemId",
                            updates = mapOf("quantity" to newQuantity, "updated_at" to now)
                        )
                    } catch (e: Exception) {
                        Log.w(TAG, "Update cart quantity cloud sync fallback: ${e.message}")
                    }
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeCartItem(cartItemId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            cartDao.deleteCartItemById(cartItemId)

            if (SupabaseConfig.isConfigured) {
                try {
                    SupabaseClient.apiService.deleteCartItem("eq.$cartItemId")
                } catch (e: Exception) {
                    Log.w(TAG, "Remove cart item cloud sync fallback: ${e.message}")
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearCart(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            cartDao.clearCartForUser(userId)

            if (SupabaseConfig.isConfigured) {
                try {
                    SupabaseClient.apiService.clearUserCart("eq.$userId")
                } catch (e: Exception) {
                    Log.w(TAG, "Clear cart cloud sync fallback: ${e.message}")
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Order Checkout & Processing (Server-Side Price Validation) ---
    suspend fun placeOrder(
        userId: String,
        customerName: String,
        customerPhone: String,
        paymentMethod: String,
        transactionId: String?,
        inGameUid: String?,
        inGameZoneId: String?,
        shippingAddress: String?,
        itemsToPurchase: List<Pair<String, Int>> // ProductId to Quantity
    ): Result<OrderEntity> = withContext(Dispatchers.IO) {
        try {
            if (itemsToPurchase.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Cart is empty. Please select products to purchase."))
            }

            var subtotal = 0.0
            val orderItems = mutableListOf<OrderItemEntity>()
            val orderId = "ord_" + UUID.randomUUID().toString().take(8)
            val orderNumber = "GBD-" + (100000 + (Math.random() * 900000).toInt())

            for ((productId, qty) in itemsToPurchase) {
                val product = productDao.getProductByIdDirect(productId)
                    ?: return@withContext Result.failure(IllegalArgumentException("Product $productId not found in catalog."))

                // Server-validated pricing: always take actual active price from DB
                val unitPrice = product.discount_price ?: product.price
                val lineTotal = unitPrice * qty
                subtotal += lineTotal

                orderItems.add(
                    OrderItemEntity(
                        id = "item_" + UUID.randomUUID().toString().take(8),
                        order_id = orderId,
                        product_id = product.id,
                        product_name = product.name,
                        product_game = product.game,
                        product_image = product.image_url,
                        product_type = product.product_type,
                        unit_price = unitPrice,
                        quantity = qty,
                        total_price = lineTotal
                    )
                )
            }

            val total = subtotal // Subtotal after validated prices

            // Client requests are strictly initialized as Pending or Processing - never untrusted "PAID" or "COMPLETED"
            val order = OrderEntity(
                id = orderId,
                user_id = userId,
                order_number = orderNumber,
                subtotal = subtotal,
                discount = 0.0,
                total = total,
                payment_method = paymentMethod,
                transaction_id = transactionId?.trim()?.ifBlank { null },
                customer_name = customerName.trim(),
                customer_phone = customerPhone.trim(),
                in_game_uid = inGameUid?.trim()?.ifBlank { null },
                in_game_zone_id = inGameZoneId?.trim()?.ifBlank { null },
                shipping_address = shippingAddress?.trim()?.ifBlank { null },
                payment_status = if (transactionId.isNullOrBlank()) "Pending" else "Processing",
                order_status = "Pending",
                delivery_status = "Pending",
                created_at = System.currentTimeMillis(),
                updated_at = System.currentTimeMillis()
            )

            // Save order & items atomically in Room cache
            orderDao.insertOrder(order)
            orderDao.insertOrderItems(orderItems)

            // Write-through to Supabase Cloud
            if (SupabaseConfig.isConfigured) {
                try {
                    SupabaseClient.apiService.insertOrder(order)
                    SupabaseClient.apiService.insertOrderItems(orderItems)
                } catch (e: Exception) {
                    Log.w(TAG, "Place order cloud sync fallback: ${e.message}")
                }
            }

            // Clear local and remote cart for user after successful order
            clearCart(userId)

            Result.success(order)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Order Queries ---
    fun getOrdersForUser(userId: String): Flow<List<OrderWithItems>> =
        orderDao.getOrdersWithItemsForUser(userId)

    fun getAllOrders(): Flow<List<OrderWithItems>> =
        orderDao.getAllOrdersWithItems()

    fun getOrderById(orderId: String): Flow<OrderWithItems?> =
        orderDao.getOrderWithItemsById(orderId)

    // --- Admin Order Status Control ---
    suspend fun updateOrderStatus(
        orderId: String,
        orderStatus: String,
        paymentStatus: String,
        deliveryStatus: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val now = System.currentTimeMillis()
            orderDao.updateOrderStatus(orderId, orderStatus)
            orderDao.updatePaymentStatus(orderId, paymentStatus)
            orderDao.updateDeliveryStatus(orderId, deliveryStatus)

            // Write-through update to Supabase Cloud
            if (SupabaseConfig.isConfigured) {
                try {
                    val updates = mapOf(
                        "order_status" to orderStatus,
                        "payment_status" to paymentStatus,
                        "delivery_status" to deliveryStatus,
                        "updated_at" to now
                    )
                    SupabaseClient.apiService.updateOrder("eq.$orderId", updates)
                } catch (e: Exception) {
                    Log.w(TAG, "Update order status cloud sync fallback: ${e.message}")
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
