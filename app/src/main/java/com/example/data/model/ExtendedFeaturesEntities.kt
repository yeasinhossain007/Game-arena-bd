package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

// =========================================================================
// 6. REFERRAL & INVITE SYSTEM ENTITIES
// =========================================================================

@Entity(
    tableName = "user_referral_stats",
    indices = [
        Index(value = ["referral_code"], unique = true)
    ]
)
data class UserReferralStatsEntity(
    @PrimaryKey
    val user_id: String,
    val referral_code: String,
    val total_invites: Int = 0,
    val successful_invites: Int = 0,
    val total_earnings: Double = 0.0,
    val claimed_earnings: Double = 0.0,
    val tier_level: String = "BRONZE", // BRONZE (1-3), SILVER (4-9), GOLD (10-24), DIAMOND (25+)
    val created_at: Long = System.currentTimeMillis()
) {
    val pending_rewards: Double get() = (total_earnings - claimed_earnings).coerceAtLeast(0.0)
}

@Entity(
    tableName = "referral_invites",
    indices = [
        Index(value = ["inviter_id"]),
        Index(value = ["invitee_id"], unique = true),
        Index(value = ["referral_code"])
    ]
)
data class ReferralInviteEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val inviter_id: String,
    val invitee_id: String,
    val invitee_name: String,
    val invitee_avatar: String? = null,
    val referral_code: String,
    val status: String = "COMPLETED", // PENDING, COMPLETED, REWARDED
    val reward_amount: Double = 50.0, // 50 BDT reward
    val reward_diamonds: Int = 20,
    val created_at: Long = System.currentTimeMillis(),
    val rewarded_at: Long? = System.currentTimeMillis()
)

// =========================================================================
// 7. DAILY MISSIONS & REWARDS ENTITIES
// =========================================================================

@Entity(
    tableName = "daily_missions",
    indices = [
        Index(value = ["mission_type"]),
        Index(value = ["is_active"])
    ]
)
data class DailyMissionEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val mission_type: String, // CHECK_IN, PLAY_MATCH, SHARE_APP, VIEW_LEADERBOARD, VISIT_SHOP, LIKE_MEDIA, JOIN_TOURNAMENT
    val target_count: Int = 1,
    val reward_xp: Long = 50,
    val reward_coins: Double = 10.0,
    val reward_diamonds: Int = 5,
    val icon_type: String = "STAR", // STAR, SWORD, SHARE, TROPHY, CART, CAMERA, SHIELD
    val is_active: Boolean = true,
    val order_index: Int = 0
)

@Entity(
    tableName = "user_daily_missions",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["mission_id"]),
        Index(value = ["date_key"]),
        Index(value = ["user_id", "mission_id", "date_key"], unique = true)
    ]
)
data class UserDailyMissionEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val mission_id: String,
    val date_key: String, // YYYY-MM-DD
    val current_progress: Int = 0,
    val is_completed: Boolean = false,
    val is_claimed: Boolean = false,
    val completed_at: Long? = null,
    val claimed_at: Long? = null
)

@Entity(
    tableName = "daily_streaks"
)
data class DailyStreakEntity(
    @PrimaryKey
    val user_id: String,
    val current_streak: Int = 1,
    val highest_streak: Int = 1,
    val last_check_in_date: String = "",
    val last_claim_date: String = "",
    val total_check_ins: Int = 1,
    val streak_freeze_count: Int = 1,
    val updated_at: Long = System.currentTimeMillis()
)

// =========================================================================
// 8. LIVE STREAM & MATCH HIGHLIGHTS ENTITIES
// =========================================================================

@Entity(
    tableName = "live_streams",
    indices = [
        Index(value = ["tournament_id"]),
        Index(value = ["status"]),
        Index(value = ["game_name"])
    ]
)
data class LiveStreamEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val tournament_id: String? = null,
    val title: String,
    val game_name: String, // Free Fire, PUBG Mobile, MLBB, Valorant
    val stream_url: String, // YouTube Live URL or Stream link
    val stream_type: String = "LIVE", // LIVE, HIGHLIGHT_VOD, UPCOMING
    val status: String = "LIVE", // LIVE, UPCOMING, ENDED
    val caster_name: String = "GameArena Official",
    val viewer_count: Int = 120,
    val thumbnail_url: String? = null,
    val likes_count: Int = 45,
    val is_featured: Boolean = false,
    val duration_mins: Int = 45,
    val scheduled_start: Long = System.currentTimeMillis(),
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "live_stream_messages",
    indices = [
        Index(value = ["stream_id"]),
        Index(value = ["created_at"])
    ]
)
data class LiveStreamMessageEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val stream_id: String,
    val user_id: String,
    val user_name: String,
    val user_avatar: String? = null,
    val message: String,
    val is_caster: Boolean = false,
    val badge: String? = null, // VIP, PRO, MOD, MVP
    val created_at: Long = System.currentTimeMillis()
)

// =========================================================================
// 9. PLAYER FOLLOW ENTITY
// =========================================================================

@Entity(
    tableName = "player_follows",
    indices = [
        Index(value = ["follower_id"]),
        Index(value = ["following_id"]),
        Index(value = ["follower_id", "following_id"], unique = true)
    ]
)
data class PlayerFollowEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val follower_id: String,
    val following_id: String,
    val created_at: Long = System.currentTimeMillis()
)

// =========================================================================
// 10. TOURNAMENT REMINDER ENTITY
// =========================================================================

@Entity(
    tableName = "tournament_reminders",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["tournament_id"]),
        Index(value = ["user_id", "tournament_id", "reminder_type"], unique = true)
    ]
)
data class TournamentReminderEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val tournament_id: String,
    val tournament_title: String,
    val game_name: String = "Esports",
    val reminder_type: String = "MATCH_START", // REGISTRATION_CLOSING, CHECK_IN_START, MATCH_START
    val scheduled_time: Long,
    val is_enabled: Boolean = true,
    val is_triggered: Boolean = false,
    val created_at: Long = System.currentTimeMillis()
)

// =========================================================================
// 11. SUPPORT TICKET CHAT MESSAGES ENTITY
// =========================================================================

@Entity(
    tableName = "ticket_messages",
    indices = [
        Index(value = ["ticket_id"]),
        Index(value = ["created_at"])
    ]
)
data class TicketMessageEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val ticket_id: String,
    val sender_id: String,
    val sender_name: String,
    val sender_role: String = "user", // user, admin, moderator, system
    val message: String,
    val attachment_url: String? = null,
    val created_at: Long = System.currentTimeMillis()
)

// =========================================================================
// 12. NEWS & GAMING UPDATES ENTITIES
// =========================================================================

@Entity(
    tableName = "news_articles",
    indices = [
        Index(value = ["category"]),
        Index(value = ["is_published"]),
        Index(value = ["is_pinned"]),
        Index(value = ["created_at"])
    ]
)
data class NewsArticleEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String = "",
    val content: String,
    val category: String = "ESPORTS", // ESPORTS, PATCH_NOTES, ANNOUNCEMENT, TOURNAMENTS, COMMUNITY, APP_UPDATE
    val author_name: String = "GameArena Editorial",
    val author_id: String = "admin",
    val cover_image_url: String? = null,
    val game_tag: String? = "Free Fire",
    val is_pinned: Boolean = false,
    val is_published: Boolean = true,
    val views_count: Int = 120,
    val likes_count: Int = 24,
    val read_time_mins: Int = 3,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "news_likes",
    indices = [
        Index(value = ["article_id"]),
        Index(value = ["user_id"]),
        Index(value = ["article_id", "user_id"], unique = true)
    ]
)
data class NewsLikeEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val article_id: String,
    val user_id: String,
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "news_bookmarks",
    indices = [
        Index(value = ["article_id"]),
        Index(value = ["user_id"]),
        Index(value = ["article_id", "user_id"], unique = true)
    ]
)
data class NewsBookmarkEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val article_id: String,
    val user_id: String,
    val created_at: Long = System.currentTimeMillis()
)
