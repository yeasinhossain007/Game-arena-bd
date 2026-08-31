package com.example.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "products",
    indices = [
        Index(value = ["slug"], unique = true),
        Index(value = ["category"]),
        Index(value = ["is_featured"]),
        Index(value = ["status"])
    ]
)
data class ProductEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val slug: String,
    val description: String,
    val category: String, // "Diamonds", "Game Items", "Gaming Products", "Offers", "UC"
    val game: String, // "Free Fire", "PUBG Mobile", "Call of Duty", "eFootball", "Hardware"
    val image_url: String = "",
    val price: Double,
    val discount_price: Double? = null,
    val stock: Int = 999,
    val product_type: String = "Digital", // "Digital" or "Physical"
    val status: String = "Active", // "Active", "Out of Stock", "Draft", "Disabled"
    val is_featured: Boolean = false,
    val delivery_info: String = "Instant Delivery via Player UID (5-15 minutes)",
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "cart_items",
    indices = [
        Index(value = ["user_id", "product_id"], unique = true),
        Index(value = ["user_id"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CartItemEntity(
    @PrimaryKey
    val id: String,
    val user_id: String,
    val product_id: String,
    val quantity: Int = 1,
    val in_game_uid: String? = null,
    val in_game_zone_id: String? = null,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

data class CartItemWithProduct(
    val cartItem: CartItemEntity,
    val product: ProductEntity
)

@Entity(
    tableName = "orders",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["order_number"], unique = true),
        Index(value = ["order_status"]),
        Index(value = ["payment_status"]),
        Index(value = ["created_at"])
    ]
)
data class OrderEntity(
    @PrimaryKey
    val id: String,
    val user_id: String,
    val order_number: String,
    val subtotal: Double,
    val discount: Double = 0.0,
    val total: Double,
    val payment_method: String = "bKash", // bKash, Nagad, Rocket, Upay, Wallet
    val transaction_id: String? = null,
    val customer_name: String,
    val customer_phone: String,
    val in_game_uid: String? = null,
    val in_game_zone_id: String? = null,
    val shipping_address: String? = null,
    val payment_status: String = "Pending", // Pending, Processing, Paid, Failed, Refunded
    val order_status: String = "Pending", // Pending, Confirmed, Processing, Completed, Cancelled, Refunded
    val delivery_status: String = "Pending", // Pending, Processing, Delivered, Failed
    val notes: String? = null,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "order_items",
    indices = [
        Index(value = ["order_id"]),
        Index(value = ["product_id"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["order_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class OrderItemEntity(
    @PrimaryKey
    val id: String,
    val order_id: String,
    val product_id: String,
    val product_name: String,
    val product_game: String,
    val product_image: String = "",
    val product_type: String = "Digital",
    val unit_price: Double,
    val quantity: Int = 1,
    val total_price: Double
)

data class OrderWithItems(
    @Embedded
    val order: OrderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "order_id"
    )
    val items: List<OrderItemEntity>
)
