package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "ai_conversations",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["updated_at"])
    ]
)
data class AiConversationEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val title: String = "AI Support Chat",
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "ai_messages",
    foreignKeys = [
        ForeignKey(
            entity = AiConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversation_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["conversation_id"]),
        Index(value = ["created_at"])
    ]
)
data class AiMessageEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val conversation_id: String,
    val role: String, // "user", "assistant", "system"
    val content: String,
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "support_tickets",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["status"]),
        Index(value = ["created_at"])
    ]
)
data class SupportTicketEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val user_name: String,
    val user_email: String,
    val subject: String,
    val category: String, // Account, Tournament, Technical Problem, Payment, Report, Other
    val message: String,
    val attachment_url: String? = null,
    val status: String = "Open", // Open, In Progress, Resolved, Closed
    val admin_reply: String? = null,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "faqs",
    indices = [
        Index(value = ["category"]),
        Index(value = ["order_num"])
    ]
)
data class FaqEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val category: String, // Account, Tournament, Games, Ranking, Profile, Payment, Technical
    val question: String,
    val answer: String,
    val order_num: Int = 0,
    val is_active: Boolean = true
)

@Entity(
    tableName = "contact_settings"
)
data class ContactSettingsEntity(
    @PrimaryKey
    val id: String = "default_contact",
    val support_email: String = "support@gamearenabd.com",
    val facebook_url: String = "https://facebook.com/gamearenabd",
    val youtube_url: String = "https://youtube.com/@gamearenabd",
    val discord_url: String = "https://discord.gg/gamearenabd",
    val whatsapp_url: String = "https://wa.me/8801700000000",
    val messenger_url: String = "https://m.me/gamearenabd",
    val support_phone: String = "+880 1700-000000",
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "ai_support_settings"
)
data class AiSupportSettingsEntity(
    @PrimaryKey
    val id: String = "default_ai_settings",
    val is_ai_enabled: Boolean = true,
    val welcome_message: String = "👋 Hello! I'm GameArena AI Support.\n\nHow can I help you today?\n\nYou can ask me about tournaments, your profile, rankings, games, account problems or general GameArena BD questions.",
    val system_instruction: String = "",
    val model_name: String = "gemini-3.5-flash",
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "brand_settings"
)
data class BrandSettingsEntity(
    @PrimaryKey
    val id: String = "default_brand",
    val brand_name: String = "GAMEARENA BD",
    val brand_image_url: String = "",
    val banner_text: String = "BANGLADESH'S PREMIER ESPORTS & GAMING ECOSYSTEM",
    val main_caption: String = "GameArena BD — যেখানে গেমিং শুধু বিনোদন নয়,\nএটি প্রতিযোগিতা, দক্ষতা এবং একটি শক্তিশালী কমিউনিটি।",
    val description: String = "আমরা গেমারদের জন্য টুর্নামেন্ট, প্রতিযোগিতা,\nর্যাঙ্কিং এবং একটি সুন্দর gaming community\nএক জায়গায় নিয়ে আসার চেষ্টা করছি।",
    val tagline: String = "PLAY • COMPETE • WIN • CONNECT",
    val facebook_url: String = "https://facebook.com/gamearenabd",
    val youtube_url: String = "https://youtube.com/@gamearenabd",
    val discord_url: String = "https://discord.gg/gamearenabd",
    val whatsapp_url: String = "https://wa.me/8801700000000",
    val other_social_name: String = "Telegram",
    val other_social_url: String = "",
    val footer_copyright: String = "© 2026 GameArena BD. All rights reserved.",
    val updated_at: Long = System.currentTimeMillis()
)

