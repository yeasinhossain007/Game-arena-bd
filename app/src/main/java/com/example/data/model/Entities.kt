package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["phone"], unique = false)
    ]
)
data class UserAccountEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val email: String,
    val phone: String? = null,
    val password_hash: String,
    val is_phone_verified: Boolean = false,
    val is_email_verified: Boolean = true,
    val last_sign_in: Long = System.currentTimeMillis(),
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "profiles",
    indices = [
        Index(value = ["username"], unique = true),
        Index(value = ["player_id"], unique = true)
    ]
)
data class ProfileEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val username: String,
    val display_name: String? = null,
    val avatar_url: String? = null,
    val player_id: String,
    val bio: String = "",
    val country: String = "Bangladesh",
    val status: String = "active", // active, verified, suspended, banned
    val role: String = "user", // user, admin, super_admin
    val email: String? = null,
    val phone_number: String? = null,
    val favorite_game: String? = null,
    val discord_id: String? = null,
    val social_links: String? = null,
    val is_phone_verified: Boolean = true,
    val is_email_verified: Boolean = true,
    val show_public_activity: Boolean = true,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
) {
    val phone: String? get() = phone_number
    val in_game_name: String? get() = display_name ?: username
}

@Entity(
    tableName = "games",
    indices = [
        Index(value = ["slug"], unique = true)
    ]
)
data class GameEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val slug: String,
    val description: String = "",
    val logo_url: String? = null,
    val banner_url: String? = null,
    val status: String = "active", // active, inactive
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tournaments",
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["game_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["slug"], unique = true),
        Index(value = ["game_id"]),
        Index(value = ["status"]),
        Index(value = ["start_time"])
    ]
)
data class TournamentEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val game_id: String? = null,
    val title: String,
    val slug: String,
    val description: String = "",
    val tournament_type: String = "solo", // solo, duo, squad
    val max_players: Int = 100,
    val joined_players: Int = 0,
    val start_time: Long,
    val registration_deadline: Long? = null,
    val status: String = "upcoming", // draft, upcoming, registration_open, full, live, completed, cancelled
    val prize_pool_demo: Double = 0.0,
    val entry_type: String = "free", // free, demo
    val room_id: String? = null,
    val room_password: String? = null,
    val banner_url: String? = null,
    val rules: String = "1. No emulators unless explicitly allowed.\n2. Respect organizers and referee decisions.\n3. Submit screenshots/video recording for disputes.\n4. Toxic behavior will lead to disqualification.",
    val requirements: String = "Level 25+ game account required, Bangladesh players only, stable 4G/WiFi ping.",
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tournament_participants",
    foreignKeys = [
        ForeignKey(
            entity = TournamentEntity::class,
            parentColumns = ["id"],
            childColumns = ["tournament_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tournament_id", "user_id"], unique = true),
        Index(value = ["user_id"]),
        Index(value = ["tournament_id"])
    ]
)
data class ParticipantEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val tournament_id: String,
    val user_id: String,
    val game_player_id: String? = null,
    val team_id: String? = null,
    val joined_at: Long = System.currentTimeMillis(),
    val status: String = "joined" // joined, cancelled, disqualified
)

@Entity(
    tableName = "results",
    foreignKeys = [
        ForeignKey(
            entity = TournamentEntity::class,
            parentColumns = ["id"],
            childColumns = ["tournament_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tournament_id", "user_id"], unique = true),
        Index(value = ["tournament_id"])
    ]
)
data class ResultEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val tournament_id: String,
    val user_id: String,
    val rank: Int? = null,
    val score: Double = 0.0,
    val result_status: String = "pending", // pending, verified, rejected
    val proof_note: String? = null,
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notifications",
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
data class NotificationEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val title: String,
    val message: String,
    val type: String = "general", // general, registration, match_start, result_out
    val is_read: Boolean = false,
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tournament_likes",
    foreignKeys = [
        ForeignKey(
            entity = TournamentEntity::class,
            parentColumns = ["id"],
            childColumns = ["tournament_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tournament_id", "user_id"], unique = true),
        Index(value = ["tournament_id"]),
        Index(value = ["user_id"])
    ]
)
data class TournamentLikeEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val tournament_id: String,
    val user_id: String,
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tournament_comments",
    foreignKeys = [
        ForeignKey(
            entity = TournamentEntity::class,
            parentColumns = ["id"],
            childColumns = ["tournament_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tournament_id"]),
        Index(value = ["user_id"]),
        Index(value = ["created_at"])
    ]
)
data class TournamentCommentEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val tournament_id: String,
    val user_id: String,
    val comment: String,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis(),
    val status: String = "active" // active, hidden, deleted
)

@Entity(
    tableName = "announcements",
    indices = [
        Index(value = ["priority"]),
        Index(value = ["is_active"]),
        Index(value = ["start_time"])
    ]
)
data class AnnouncementEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val image_url: String? = null,
    val priority: Int = 1, // 1: normal, 2: medium, 3: high/urgent
    val start_time: Long = System.currentTimeMillis(),
    val end_time: Long = System.currentTimeMillis() + 7 * 86400_000L,
    val is_active: Boolean = true,
    val action_url: String? = null,
    val type: String = "IMPORTANT" // INFO, IMPORTANT, WARNING, EVENT, MAINTENANCE
)

@Entity(
    tableName = "audit_logs",
    indices = [
        Index(value = ["actor_id"]),
        Index(value = ["action"]),
        Index(value = ["timestamp"])
    ]
)
data class AuditLogEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val actor_id: String,
    val actor_name: String,
    val actor_role: String,
    val action: String,
    val target: String,
    val details: String,
    val result: String = "SUCCESS", // SUCCESS, FAILED, DENIED
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "team_members",
    indices = [
        Index(value = ["display_order"]),
        Index(value = ["is_active"])
    ]
)
data class TeamMemberEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val role: String,
    val short_bio: String = "",
    val profile_image_url: String? = null,
    val social_url: String? = null,
    val display_order: Int = 0,
    val is_active: Boolean = true,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "activity_feed",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["activity_type"]),
        Index(value = ["reference_type", "reference_id"]),
        Index(value = ["is_public"]),
        Index(value = ["created_at"])
    ]
)
data class ActivityFeedEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val activity_type: String, // ORDER_PLACED, ORDER_COMPLETED, TOURNAMENT_JOINED, TOURNAMENT_COMPLETED, TOURNAMENT_WINNER, ACHIEVEMENT_UNLOCKED
    val display_name_snapshot: String,
    val title: String,
    val description: String,
    val reference_type: String = "", // "tournament", "order", "achievement"
    val reference_id: String = "",
    val is_public: Boolean = true,
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tournament_brackets",
    foreignKeys = [
        ForeignKey(
            entity = TournamentEntity::class,
            parentColumns = ["id"],
            childColumns = ["tournament_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tournament_id"]),
        Index(value = ["round_index", "match_number"]),
        Index(value = ["status"])
    ]
)
data class TournamentBracketEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val tournament_id: String,
    val round_name: String, // "Round of 16", "Quarterfinals", "Semifinals", "Grand Finals"
    val round_index: Int = 1, // 1: Round of 16, 2: Quarterfinals, 3: Semifinals, 4: Finals
    val match_number: Int = 1,
    val team_a_name: String,
    val team_a_id: String? = null,
    val team_a_score: Int = 0,
    val team_b_name: String,
    val team_b_id: String? = null,
    val team_b_score: Int = 0,
    val winner_name: String? = null,
    val winner_id: String? = null,
    val status: String = "upcoming", // upcoming, live, completed
    val scheduled_time: Long = System.currentTimeMillis(),
    val stream_url: String? = null,
    val map_name: String? = null, // "Bermuda", "Erangel", "Ascent", etc.
    val bracket_type: String = "SINGLE_ELIMINATION",
    val is_offline_cached: Boolean = true,
    val cached_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "leaderboard_cache",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["timeframe"]),
        Index(value = ["game_id"]),
        Index(value = ["rank"])
    ]
)
data class LeaderboardCacheEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(), // e.g. "lead_user_me_ALL_TIME"
    val user_id: String,
    val rank: Int,
    val username: String,
    val display_name: String,
    val avatar_url: String? = null,
    val player_id: String,
    val total_earnings: Double = 0.0,
    val total_score: Double = 0.0,
    val wins: Int = 0,
    val tournaments_played: Int = 1,
    val win_rate: Double = 0.0,
    val tier_title: String = "Challenger", // Grandmaster, Master, Diamond, Challenger
    val country: String = "Bangladesh",
    val is_verified: Boolean = true,
    val game_id: String? = null, // null for overall, or specific game slug
    val timeframe: String = "ALL_TIME", // ALL_TIME, SEASON, MONTHLY, WEEKLY
    val last_cached_at: Long = System.currentTimeMillis()
)

// =========================================================================
// 1. TEAM / CLAN SYSTEM ENTITIES
// =========================================================================

@Entity(
    tableName = "clans",
    indices = [
        Index(value = ["tag"], unique = true),
        Index(value = ["leader_id"]),
        Index(value = ["game_id"])
    ]
)
data class ClanEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val tag: String,
    val description: String = "",
    val logo_url: String? = null,
    val banner_url: String? = null,
    val game_id: String? = null,
    val game_name: String = "All Games",
    val leader_id: String,
    val leader_name: String,
    val join_policy: String = "REQUEST", // OPEN, REQUEST, INVITE_ONLY
    val max_members: Int = 15,
    val member_count: Int = 1,
    val total_matches: Int = 0,
    val total_wins: Int = 0,
    val clan_level: Int = 1,
    val clan_xp: Long = 0,
    val announcement: String? = null,
    val is_verified: Boolean = false,
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "clan_members",
    foreignKeys = [
        ForeignKey(
            entity = ClanEntity::class,
            parentColumns = ["id"],
            childColumns = ["clan_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["clan_id"]),
        Index(value = ["user_id"]),
        Index(value = ["clan_id", "user_id"], unique = true)
    ]
)
data class ClanMemberEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val clan_id: String,
    val user_id: String,
    val username: String,
    val display_name: String,
    val avatar_url: String? = null,
    val player_id: String = "",
    val role: String = "MEMBER", // LEADER, CO_LEADER, OFFICER, MEMBER
    val contribution_xp: Long = 0,
    val joined_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "clan_join_requests",
    foreignKeys = [
        ForeignKey(
            entity = ClanEntity::class,
            parentColumns = ["id"],
            childColumns = ["clan_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["clan_id"]),
        Index(value = ["user_id"]),
        Index(value = ["status"])
    ]
)
data class ClanJoinRequestEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val clan_id: String,
    val clan_name: String,
    val user_id: String,
    val username: String,
    val display_name: String,
    val avatar_url: String? = null,
    val player_id: String = "",
    val message: String = "I'd like to join this clan!",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED
    val created_at: Long = System.currentTimeMillis()
)

// =========================================================================
// 2. TOURNAMENT MATCH CHECK-IN & ROOM SECURITY ENTITIES
// =========================================================================

@Entity(
    tableName = "match_check_ins",
    indices = [
        Index(value = ["tournament_id"]),
        Index(value = ["match_id"]),
        Index(value = ["user_id"]),
        Index(value = ["tournament_id", "match_id", "user_id"], unique = true)
    ]
)
data class MatchCheckInEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val tournament_id: String,
    val match_id: String,
    val user_id: String,
    val team_name: String,
    val is_checked_in: Boolean = true,
    val checked_in_at: Long = System.currentTimeMillis()
)

// =========================================================================
// 3. XP + RANK + ACHIEVEMENT SYSTEM ENTITIES
// =========================================================================

@Entity(
    tableName = "user_progress",
    indices = [
        Index(value = ["user_id"], unique = true),
        Index(value = ["level"]),
        Index(value = ["rank_tier"])
    ]
)
data class UserProgressEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val level: Int = 1,
    val current_xp: Long = 0,
    val xp_for_next_level: Long = 500,
    val rank_tier: String = "Bronze", // Bronze, Silver, Gold, Platinum, Diamond, Master, Grandmaster, Legend
    val rank_division: Int = 1, // 1 to 5
    val rank_points: Int = 0,
    val season_id: String = "Season 1",
    val streak_days: Int = 1,
    val last_streak_claim: Long = System.currentTimeMillis(),
    val diamonds: Int = 50,
    val achievement_score: Int = 0,
    val badges_count: Int = 0,
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "achievements",
    indices = [
        Index(value = ["category"])
    ]
)
data class AchievementEntity(
    @PrimaryKey
    val id: String, // e.g. "ach_first_match"
    val title: String,
    val description: String,
    val category: String = "GENERAL", // GENERAL, MATCHES, TOURNAMENTS, CLAN, ECONOMY, STREAK
    val icon_emoji: String = "🏆",
    val badge_color: String = "#FFD700",
    val required_count: Int = 1,
    val reward_xp: Long = 100,
    val reward_diamonds: Int = 10,
    val reward_badge_title: String? = null
)

@Entity(
    tableName = "user_achievements",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["achievement_id"]),
        Index(value = ["user_id", "achievement_id"], unique = true)
    ]
)
data class UserAchievementEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val achievement_id: String,
    val current_progress: Int = 0,
    val is_unlocked: Boolean = false,
    val unlocked_at: Long? = null,
    val is_reward_claimed: Boolean = false
)

// =========================================================================
// 4. REPORT & MODERATION SYSTEM ENTITIES
// =========================================================================

@Entity(
    tableName = "reports",
    indices = [
        Index(value = ["reporter_id"]),
        Index(value = ["target_type"]),
        Index(value = ["target_id"]),
        Index(value = ["status"]),
        Index(value = ["created_at"])
    ]
)
data class ReportEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val reporter_id: String,
    val reporter_name: String,
    val target_type: String, // PLAYER, TOURNAMENT, COMMENT, CLAN, MATCH, OTHER
    val target_id: String,
    val target_name: String,
    val reason: String, // CHEATING_HACKING, TOXIC_ABUSE, FAKE_SCORE, INAPPROPRIATE_CONTENT, SCAM_FRAUD, SPAM, OTHER
    val description: String,
    val proof_image_url: String? = null,
    val status: String = "PENDING", // PENDING, INVESTIGATING, RESOLVED, DISMISSED
    val admin_notes: String? = null,
    val action_taken: String = "NONE", // NONE, WARNING_SENT, CONTENT_HIDDEN, USER_SUSPENDED, USER_BANNED
    val resolved_by: String? = null,
    val resolved_at: Long? = null,
    val created_at: Long = System.currentTimeMillis()
)

// =========================================================================
// 5. DEVICE MANAGEMENT & LOGIN SECURITY ENTITIES
// =========================================================================

@Entity(
    tableName = "device_sessions",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["device_id"]),
        Index(value = ["last_active_at"])
    ]
)
data class DeviceSessionEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val device_name: String,
    val device_id: String,
    val os_version: String = "Android",
    val app_version: String = "v1.4.0",
    val ip_address: String = "103.145.72.18",
    val location: String = "Dhaka, Bangladesh",
    val is_current_device: Boolean = false,
    val last_active_at: Long = System.currentTimeMillis(),
    val created_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "security_settings",
    indices = [
        Index(value = ["user_id"], unique = true)
    ]
)
data class SecuritySettingsEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val is_two_factor_enabled: Boolean = false,
    val two_factor_method: String = "OTP", // OTP, PIN
    val security_pin: String? = null,
    val login_alert_enabled: Boolean = true,
    val withdrawal_2fa_enabled: Boolean = true,
    val biometric_enabled: Boolean = false,
    val last_password_change: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tournament_media",
    indices = [
        Index(value = ["tournament_id"]),
        Index(value = ["uploader_id"])
    ]
)
data class TournamentMediaEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val tournament_id: String,
    val uploader_id: String,
    val uploader_name: String,
    val media_type: String = "PHOTO", // PHOTO, HIGHLIGHT_REEL, EVENT_SNAP, TROPHY_MOMENT
    val media_url: String, // local file path or image URL/drawable
    val caption: String = "",
    val tag: String = "MATCH_ACTION", // PODIUM, CLUTCH_MOMENT, MATCH_ACTION, STAGE_EVENT, TROPHY_CEREMONY, GENERAL
    val likes_count: Int = 0,
    val is_pinned: Boolean = false,
    val created_at: Long = System.currentTimeMillis()
)

// =========================================================================
// 6. BANNED USERS & SYSTEM BLOCK RECORDS
// =========================================================================

@Entity(
    tableName = "banned_records",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["player_id"]),
        Index(value = ["username"]),
        Index(value = ["email"]),
        Index(value = ["phone"])
    ]
)
data class BannedRecordEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val user_id: String,
    val player_id: String,
    val username: String,
    val display_name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val reason: String = "নিয়ম লঙ্ঘনের কারণে একাউন্ট চিরতরে ব্যান করা হয়েছে (Permanent Ban)",
    val violation_type: String = "RULE_VIOLATION", // HACKING, TOXICITY, PAYMENT_FRAUD, MULTI_ACCOUNT, RULE_VIOLATION
    val details: String? = null,
    val banned_by: String = "Admin / Moderation Desk",
    val is_permanent: Boolean = true,
    val banned_at: Long = System.currentTimeMillis()
)


