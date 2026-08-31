package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.AnnouncementDao
import com.example.data.dao.AuditLogDao
import com.example.data.dao.TournamentCommentDao
import com.example.data.dao.TournamentLikeDao
import com.example.data.dao.TeamMemberDao
import com.example.data.dao.ActivityFeedDao
import com.example.data.dao.BankAccountDao
import com.example.data.dao.GameDao
import com.example.data.dao.NotificationDao
import com.example.data.dao.ParticipantDao
import com.example.data.dao.PaymentGatewayLogDao
import com.example.data.dao.PaymentMethodDao
import com.example.data.dao.PaymentProofDao
import com.example.data.dao.PaymentRequestDao
import com.example.data.dao.ProfileDao
import com.example.data.dao.ResultDao
import com.example.data.dao.TournamentDao
import com.example.data.dao.UserDao
import com.example.data.dao.WalletDao
import com.example.data.dao.WalletTransactionDao
import com.example.data.dao.WithdrawalRequestDao
import com.example.data.dao.AiConversationDao
import com.example.data.dao.AiMessageDao
import com.example.data.dao.AiSupportSettingsDao
import com.example.data.dao.BrandSettingsDao
import com.example.data.dao.CartDao
import com.example.data.dao.ContactSettingsDao
import com.example.data.dao.FaqDao
import com.example.data.dao.OrderDao
import com.example.data.dao.ProductDao
import com.example.data.dao.SupportTicketDao
import com.example.data.model.AiConversationEntity
import com.example.data.model.AiMessageEntity
import com.example.data.model.AiSupportSettingsEntity
import com.example.data.model.AnnouncementEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.BankAccountEntity
import com.example.data.model.BrandSettingsEntity
import com.example.data.model.CartItemEntity
import com.example.data.model.ContactSettingsEntity
import com.example.data.model.FaqEntity
import com.example.data.model.GameEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity
import com.example.data.model.ParticipantEntity
import com.example.data.model.PaymentGatewayLogEntity
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.PaymentProofEntity
import com.example.data.model.PaymentRequestEntity
import com.example.data.model.ProductEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.ResultEntity
import com.example.data.model.SupportTicketEntity
import com.example.data.model.TeamMemberEntity
import com.example.data.model.ActivityFeedEntity
import com.example.data.model.TournamentCommentEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentLikeEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.WalletEntity
import com.example.data.model.WalletTransactionEntity
import com.example.data.dao.TournamentBracketDao
import com.example.data.dao.LeaderboardCacheDao
import com.example.data.dao.ClanDao
import com.example.data.dao.ClanMemberDao
import com.example.data.dao.ClanJoinRequestDao
import com.example.data.dao.MatchCheckInDao
import com.example.data.dao.UserProgressDao
import com.example.data.dao.AchievementDao
import com.example.data.dao.UserAchievementDao
import com.example.data.dao.ReportDao
import com.example.data.dao.DeviceSessionDao
import com.example.data.dao.SecuritySettingsDao
import com.example.data.dao.TournamentMediaDao
import com.example.data.dao.ReferralDao
import com.example.data.dao.DailyMissionDao
import com.example.data.dao.LiveStreamDao
import com.example.data.dao.PlayerFollowDao
import com.example.data.dao.TournamentReminderDao
import com.example.data.dao.TicketMessageDao
import com.example.data.dao.NewsArticleDao
import com.example.data.model.TournamentBracketEntity
import com.example.data.model.LeaderboardCacheEntity
import com.example.data.model.ClanEntity
import com.example.data.model.ClanMemberEntity
import com.example.data.model.ClanJoinRequestEntity
import com.example.data.model.MatchCheckInEntity
import com.example.data.model.UserProgressEntity
import com.example.data.model.AchievementEntity
import com.example.data.model.UserAchievementEntity
import com.example.data.model.ReportEntity
import com.example.data.model.DeviceSessionEntity
import com.example.data.model.SecuritySettingsEntity
import com.example.data.model.TournamentMediaEntity
import com.example.data.model.UserReferralStatsEntity
import com.example.data.model.ReferralInviteEntity
import com.example.data.model.DailyMissionEntity
import com.example.data.model.UserDailyMissionEntity
import com.example.data.model.DailyStreakEntity
import com.example.data.model.LiveStreamEntity
import com.example.data.model.LiveStreamMessageEntity
import com.example.data.model.PlayerFollowEntity
import com.example.data.model.TournamentReminderEntity
import com.example.data.model.TicketMessageEntity
import com.example.data.model.NewsArticleEntity
import com.example.data.model.NewsLikeEntity
import com.example.data.model.NewsBookmarkEntity
import com.example.data.model.WithdrawalRequestEntity
import com.example.data.model.BannedRecordEntity
import com.example.data.dao.BannedRecordDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

@Database(
    entities = [
        UserAccountEntity::class,
        ProfileEntity::class,
        GameEntity::class,
        TournamentEntity::class,
        ParticipantEntity::class,
        ResultEntity::class,
        NotificationEntity::class,
        TournamentLikeEntity::class,
        TournamentCommentEntity::class,
        AnnouncementEntity::class,
        AuditLogEntity::class,
        PaymentMethodEntity::class,
        WalletEntity::class,
        WalletTransactionEntity::class,
        PaymentRequestEntity::class,
        PaymentProofEntity::class,
        BankAccountEntity::class,
        WithdrawalRequestEntity::class,
        PaymentGatewayLogEntity::class,
        AiConversationEntity::class,
        AiMessageEntity::class,
        SupportTicketEntity::class,
        FaqEntity::class,
        ContactSettingsEntity::class,
        AiSupportSettingsEntity::class,
        BrandSettingsEntity::class,
        ProductEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        TeamMemberEntity::class,
        ActivityFeedEntity::class,
        TournamentBracketEntity::class,
        LeaderboardCacheEntity::class,
        ClanEntity::class,
        ClanMemberEntity::class,
        ClanJoinRequestEntity::class,
        MatchCheckInEntity::class,
        UserProgressEntity::class,
        AchievementEntity::class,
        UserAchievementEntity::class,
        ReportEntity::class,
        DeviceSessionEntity::class,
        SecuritySettingsEntity::class,
        TournamentMediaEntity::class,
        UserReferralStatsEntity::class,
        ReferralInviteEntity::class,
        DailyMissionEntity::class,
        UserDailyMissionEntity::class,
        DailyStreakEntity::class,
        LiveStreamEntity::class,
        LiveStreamMessageEntity::class,
        PlayerFollowEntity::class,
        TournamentReminderEntity::class,
        TicketMessageEntity::class,
        NewsArticleEntity::class,
        NewsLikeEntity::class,
        NewsBookmarkEntity::class,
        BannedRecordEntity::class
    ],
    version = 14,
    exportSchema = false
)
abstract class GameArenaDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun profileDao(): ProfileDao
    abstract fun bannedRecordDao(): BannedRecordDao
    abstract fun gameDao(): GameDao
    abstract fun tournamentDao(): TournamentDao
    abstract fun participantDao(): ParticipantDao
    abstract fun resultDao(): ResultDao
    abstract fun notificationDao(): NotificationDao
    abstract fun tournamentLikeDao(): TournamentLikeDao
    abstract fun tournamentCommentDao(): TournamentCommentDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun teamMemberDao(): TeamMemberDao
    abstract fun activityFeedDao(): ActivityFeedDao
    abstract fun tournamentBracketDao(): TournamentBracketDao
    abstract fun leaderboardCacheDao(): LeaderboardCacheDao

    // Feature 1: Team & Clan DAOs
    abstract fun clanDao(): ClanDao
    abstract fun clanMemberDao(): ClanMemberDao
    abstract fun clanJoinRequestDao(): ClanJoinRequestDao

    // Feature 2: Match Check-In DAO
    abstract fun matchCheckInDao(): MatchCheckInDao

    // Feature 3: XP, Rank & Achievements DAOs
    abstract fun userProgressDao(): UserProgressDao
    abstract fun achievementDao(): AchievementDao
    abstract fun userAchievementDao(): UserAchievementDao

    // Feature 4: Report & Moderation DAO
    abstract fun reportDao(): ReportDao

    // Feature 5: Device Management & Security DAOs
    abstract fun deviceSessionDao(): DeviceSessionDao
    abstract fun securitySettingsDao(): SecuritySettingsDao

    // Feature 6: Tournament Media & Highlight Reels DAO
    abstract fun tournamentMediaDao(): TournamentMediaDao

    // Extended Features DAOs (6 to 12)
    abstract fun referralDao(): ReferralDao
    abstract fun dailyMissionDao(): DailyMissionDao
    abstract fun liveStreamDao(): LiveStreamDao
    abstract fun playerFollowDao(): PlayerFollowDao
    abstract fun tournamentReminderDao(): TournamentReminderDao
    abstract fun ticketMessageDao(): TicketMessageDao
    abstract fun newsArticleDao(): NewsArticleDao

    // Payment & Ledger DAOs
    abstract fun paymentMethodDao(): PaymentMethodDao
    abstract fun walletDao(): WalletDao
    abstract fun walletTransactionDao(): WalletTransactionDao
    abstract fun paymentRequestDao(): PaymentRequestDao
    abstract fun paymentProofDao(): PaymentProofDao
    abstract fun bankAccountDao(): BankAccountDao
    abstract fun withdrawalRequestDao(): WithdrawalRequestDao
    abstract fun paymentGatewayLogDao(): PaymentGatewayLogDao

    // Help Center & AI DAOs
    abstract fun aiConversationDao(): AiConversationDao
    abstract fun aiMessageDao(): AiMessageDao
    abstract fun supportTicketDao(): SupportTicketDao
    abstract fun faqDao(): FaqDao
    abstract fun contactSettingsDao(): ContactSettingsDao
    abstract fun aiSupportSettingsDao(): AiSupportSettingsDao
    abstract fun brandSettingsDao(): BrandSettingsDao

    // Shop DAOs
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: GameArenaDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope? = null): GameArenaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameArenaDatabase::class.java,
                    "gamearena_bd_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            val executionScope = scope ?: CoroutineScope(Dispatchers.IO)
                            executionScope.launch(Dispatchers.IO) {
                                INSTANCE?.let { database ->
                                    populateInitialData(database)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun populateInitialData(db: GameArenaDatabase) {
            kotlinx.coroutines.withContext(Dispatchers.IO) {
                try {
                val now = System.currentTimeMillis()
                val hourMs = 3600_000L
                val dayMs = 86400_000L

                // 1. Users (Auth Accounts)
                val authUserMe = UserAccountEntity(
                    id = "user_me",
                    email = "mdyeasinarafathossain11@gmail.com",
                    phone = "+8801885110787",
                    password_hash = "123456",
                    is_phone_verified = true,
                    is_email_verified = true,
                    created_at = now - 30 * dayMs
                )
                val authUserTanvir = UserAccountEntity(
                    id = "user_tanvir",
                    email = "tanvir@gamearena.bd",
                    phone = "+8801811223344",
                    password_hash = "123456",
                    is_phone_verified = true,
                    is_email_verified = true,
                    created_at = now - 25 * dayMs
                )
                val authUserSiam = UserAccountEntity(
                    id = "user_siam",
                    email = "siam@gamearena.bd",
                    phone = "+8801911223344",
                    password_hash = "123456",
                    is_phone_verified = true,
                    is_email_verified = true,
                    created_at = now - 20 * dayMs
                )
                val authUserSadia = UserAccountEntity(
                    id = "user_sadia",
                    email = "sadia@gamearena.bd",
                    phone = "+8801611223344",
                    password_hash = "123456",
                    is_phone_verified = true,
                    is_email_verified = true,
                    created_at = now - 15 * dayMs
                )
                val authUserRahim = UserAccountEntity(
                    id = "user_rahim",
                    email = "rahim@gamearena.bd",
                    phone = "+8801511223344",
                    password_hash = "123456",
                    is_phone_verified = true,
                    is_email_verified = true,
                    created_at = now - 10 * dayMs
                )
                db.userDao().insertUsers(listOf(authUserMe, authUserTanvir, authUserSiam, authUserSadia, authUserRahim))

            // 2. Profiles
            val userMe = ProfileEntity(
                id = "user_me",
                username = "yeasin_arafat",
                display_name = "Md Yeasin Arafat Hossain",
                player_id = "GA-BD787",
                bio = "Dhaka Esports Captain & Competitive Gamer 🇧🇩 Free Fire & PUBG Mobile Pro",
                country = "Bangladesh",
                status = "active",
                email = "mdyeasinarafathossain11@gmail.com",
                phone_number = "+8801885110787",
                is_phone_verified = true,
                is_email_verified = true,
                created_at = now - 30 * dayMs
            )
            val userTanvir = ProfileEntity(
                id = "user_tanvir",
                username = "tanvir_sniper",
                display_name = "Tanvir Ahmed",
                player_id = "GA-BD002",
                bio = "Valorant Radiant Duelist | BD Tigers Esports",
                country = "Bangladesh",
                status = "active",
                email = "tanvir@gamearena.bd",
                phone_number = "+8801811223344",
                is_phone_verified = true,
                is_email_verified = true,
                created_at = now - 25 * dayMs
            )
            val userSiam = ProfileEntity(
                id = "user_siam",
                username = "siam_rush",
                display_name = "Siam Chowdhury",
                player_id = "GA-BD003",
                bio = "MLBB Mythical Glory | Top 10 Chittagong",
                country = "Bangladesh",
                status = "active",
                email = "siam@gamearena.bd",
                phone_number = "+8801911223344",
                is_phone_verified = true,
                is_email_verified = true,
                created_at = now - 20 * dayMs
            )
            val userSadia = ProfileEntity(
                id = "user_sadia",
                username = "sadia_valkyrie",
                display_name = "Sadia Noor",
                player_id = "GA-BD004",
                bio = "Female Esports BD Champion 2026 | CODM Specialist",
                country = "Bangladesh",
                status = "active",
                email = "sadia@gamearena.bd",
                phone_number = "+8801611223344",
                is_phone_verified = true,
                is_email_verified = true,
                created_at = now - 15 * dayMs
            )
            val userRahim = ProfileEntity(
                id = "user_rahim",
                username = "rahim_ghost",
                display_name = "Rahim Gaming",
                player_id = "GA-BD005",
                bio = "PUBG Mobile Conqueror & Content Creator",
                country = "Bangladesh",
                status = "active",
                email = "rahim@gamearena.bd",
                phone_number = "+8801511223344",
                is_phone_verified = true,
                is_email_verified = true,
                created_at = now - 10 * dayMs
            )
            db.profileDao().insertProfiles(listOf(userMe, userTanvir, userSiam, userSadia, userRahim))

            // 3. Games
            val gameFF = GameEntity(
                id = "game_ff",
                name = "Free Fire MAX",
                slug = "free-fire",
                description = "Fast-paced 50-player battle royale with dynamic character skills and intense clash squads.",
                logo_url = "freefire_logo",
                status = "active",
                created_at = now - 60 * dayMs
            )
            val gamePUBG = GameEntity(
                id = "game_pubg",
                name = "PUBG Mobile",
                slug = "pubg-mobile",
                description = "100-player tactical military battle royale on Erangel, Miramar and Sanhok maps.",
                logo_url = "pubg_logo",
                status = "active",
                created_at = now - 60 * dayMs
            )
            val gameVal = GameEntity(
                id = "game_val",
                name = "Valorant",
                slug = "valorant",
                description = "5v5 character-based tactical shooter with high-precision gunplay and unique agent abilities.",
                logo_url = "valorant_logo",
                status = "active",
                created_at = now - 60 * dayMs
            )
            val gameCODM = GameEntity(
                id = "game_codm",
                name = "Call of Duty: Mobile",
                slug = "cod-mobile",
                description = "Iconic franchise FPS featuring Battle Royale, Search & Destroy, and Hardpoint modes.",
                logo_url = "codm_logo",
                status = "active",
                created_at = now - 60 * dayMs
            )
            val gameMLBB = GameEntity(
                id = "game_mlbb",
                name = "Mobile Legends: Bang Bang",
                slug = "mlbb",
                description = "Action-packed 5v5 MOBA showdown on the Land of Dawn with quick 10-minute matches.",
                logo_url = "mlbb_logo",
                status = "active",
                created_at = now - 60 * dayMs
            )
            db.gameDao().insertGames(listOf(gameFF, gamePUBG, gameVal, gameCODM, gameMLBB))

            // 4. Tournaments
            val tourney1 = TournamentEntity(
                id = "t_ff_pro",
                game_id = "game_ff",
                title = "Free Fire Bangladesh Pro League S2",
                slug = "free-fire-bd-pro-s2",
                description = "The premier Free Fire battle royale championship in Bangladesh. Battle across Bermuda and Purgatory to claim the crown!",
                tournament_type = "squad",
                max_players = 48,
                joined_players = 36,
                start_time = now + 4 * hourMs,
                registration_deadline = now + 3 * hourMs,
                status = "registration_open",
                prize_pool_demo = 50000.00,
                entry_type = "free",
                created_at = now - 2 * dayMs
            )

            val tourney2 = TournamentEntity(
                id = "t_pubg_dhaka",
                game_id = "game_pubg",
                title = "PUBG Mobile Dhaka Blitz Cup",
                slug = "pubg-mobile-dhaka-blitz",
                description = "Live tournament featuring top squads in Dhaka and Chittagong. Erangel map with 1.5x loot multiplier.",
                tournament_type = "squad",
                max_players = 100,
                joined_players = 100,
                start_time = now - 20 * 60_000L,
                registration_deadline = now - 40 * 60_000L,
                status = "live",
                prize_pool_demo = 75000.00,
                entry_type = "free",
                room_id = "ROOM#BD-9041",
                room_password = "ga888",
                created_at = now - 1 * dayMs
            )

            val tourney3 = TournamentEntity(
                id = "t_val_masters",
                game_id = "game_val",
                title = "Valorant BD Masters Season 3",
                slug = "valorant-bd-masters-s3",
                description = "Single-elimination 5v5 tactical tournament. Standard competitive ruleset on Haven, Ascent and Bind.",
                tournament_type = "squad",
                max_players = 64,
                joined_players = 40,
                start_time = now + 28 * hourMs,
                registration_deadline = now + 24 * hourMs,
                status = "registration_open",
                prize_pool_demo = 100000.00,
                entry_type = "free",
                created_at = now - 3 * dayMs
            )

            val tourney4 = TournamentEntity(
                id = "t_codm_solo",
                game_id = "game_codm",
                title = "CODM Solo Sniper Showdown",
                slug = "codm-solo-sniper-showdown",
                description = "Isolated BR Solo match for the deadliest sharpshooters in Bangladesh. Sniper rifles only!",
                tournament_type = "solo",
                max_players = 50,
                joined_players = 28,
                start_time = now + 48 * hourMs,
                registration_deadline = now + 40 * hourMs,
                status = "upcoming",
                prize_pool_demo = 15000.00,
                entry_type = "free",
                created_at = now - 1 * dayMs
            )

            val tourney5 = TournamentEntity(
                id = "t_mlbb_inv",
                game_id = "game_mlbb",
                title = "MLBB Bangladesh National Cup",
                slug = "mlbb-bangladesh-national-cup",
                description = "Completed regional showdown. Finalists competed in Best of 5 series on the official esports server.",
                tournament_type = "squad",
                max_players = 32,
                joined_players = 32,
                start_time = now - 36 * hourMs,
                registration_deadline = now - 40 * hourMs,
                status = "completed",
                prize_pool_demo = 35000.00,
                entry_type = "free",
                created_at = now - 5 * dayMs
            )

            val tourney6 = TournamentEntity(
                id = "t_ff_solo_clash",
                game_id = "game_ff",
                title = "Free Fire Solo Rush Cup #14",
                slug = "free-fire-solo-rush-14",
                description = "High octane solo clash. Winner takes the ultimate booyah bonus!",
                tournament_type = "solo",
                max_players = 48,
                joined_players = 48,
                start_time = now - 50 * hourMs,
                registration_deadline = now - 52 * hourMs,
                status = "completed",
                prize_pool_demo = 20000.00,
                entry_type = "free",
                created_at = now - 6 * dayMs
            )

            db.tournamentDao().insertTournaments(listOf(tourney1, tourney2, tourney3, tourney4, tourney5, tourney6))

            // 5. Participants
            val participants = listOf(
                ParticipantEntity(
                    id = "part_1",
                    tournament_id = "t_ff_pro",
                    user_id = "user_me",
                    game_player_id = "ARAFAT#9910",
                    team_id = "Red Tigers BD",
                    joined_at = now - 5 * hourMs,
                    status = "joined"
                ),
                ParticipantEntity(
                    id = "part_2",
                    tournament_id = "t_ff_pro",
                    user_id = "user_tanvir",
                    game_player_id = "TANVIR_X",
                    team_id = "Red Tigers BD",
                    joined_at = now - 5 * hourMs,
                    status = "joined"
                ),
                ParticipantEntity(
                    id = "part_3",
                    tournament_id = "t_pubg_dhaka",
                    user_id = "user_me",
                    game_player_id = "519283749",
                    team_id = "Dhaka Vipers",
                    joined_at = now - 10 * hourMs,
                    status = "joined"
                ),
                ParticipantEntity(
                    id = "part_4",
                    tournament_id = "t_pubg_dhaka",
                    user_id = "user_rahim",
                    game_player_id = "528391024",
                    team_id = "Ghost Squad",
                    joined_at = now - 12 * hourMs,
                    status = "joined"
                ),
                ParticipantEntity(
                    id = "part_5",
                    tournament_id = "t_mlbb_inv",
                    user_id = "user_siam",
                    game_player_id = "SIAM_ROAM_77",
                    team_id = "Apex Bengal",
                    joined_at = now - 40 * hourMs,
                    status = "joined"
                ),
                ParticipantEntity(
                    id = "part_6",
                    tournament_id = "t_mlbb_inv",
                    user_id = "user_me",
                    game_player_id = "ARAFAT_MAGE",
                    team_id = "Dhaka Titans",
                    joined_at = now - 42 * hourMs,
                    status = "joined"
                ),
                ParticipantEntity(
                    id = "part_7",
                    tournament_id = "t_ff_solo_clash",
                    user_id = "user_me",
                    game_player_id = "ARAFAT#9910",
                    team_id = null,
                    joined_at = now - 55 * hourMs,
                    status = "joined"
                ),
                ParticipantEntity(
                    id = "part_8",
                    tournament_id = "t_ff_solo_clash",
                    user_id = "user_sadia",
                    game_player_id = "VALKYRIE_99",
                    team_id = null,
                    joined_at = now - 54 * hourMs,
                    status = "joined"
                )
            )
            db.participantDao().insertParticipants(participants)

            // 6. Results
            val results = listOf(
                ResultEntity(
                    id = "res_1",
                    tournament_id = "t_mlbb_inv",
                    user_id = "user_siam",
                    rank = 1,
                    score = 98.5,
                    result_status = "verified",
                    proof_note = "MVP Finals Score 14/1/12",
                    created_at = now - 34 * hourMs
                ),
                ResultEntity(
                    id = "res_2",
                    tournament_id = "t_mlbb_inv",
                    user_id = "user_me",
                    rank = 2,
                    score = 88.0,
                    result_status = "verified",
                    proof_note = "Runner up score 10/4/8",
                    created_at = now - 34 * hourMs
                ),
                ResultEntity(
                    id = "res_3",
                    tournament_id = "t_ff_solo_clash",
                    user_id = "user_me",
                    rank = 1,
                    score = 125.0,
                    result_status = "verified",
                    proof_note = "1st Place 14 Kills Booyah!",
                    created_at = now - 48 * hourMs
                ),
                ResultEntity(
                    id = "res_4",
                    tournament_id = "t_ff_solo_clash",
                    user_id = "user_sadia",
                    rank = 2,
                    score = 95.0,
                    result_status = "verified",
                    proof_note = "2nd Place 8 Kills",
                    created_at = now - 48 * hourMs
                ),
                ResultEntity(
                    id = "res_5",
                    tournament_id = "t_pubg_dhaka",
                    user_id = "user_me",
                    rank = null,
                    score = 42.0,
                    result_status = "pending",
                    proof_note = "Match currently in progress",
                    created_at = now - 5 * 60_000L
                )
            )
            db.resultDao().insertResults(results)

            // 7. Notifications
            val notifications = listOf(
                NotificationEntity(
                    id = "notif_1",
                    user_id = "user_me",
                    title = "🔥 Match Live: Room ID Released",
                    message = "PUBG Mobile Dhaka Blitz Cup is LIVE! Room ID: ROOM#BD-9041, Password: ga888. Join your slot immediately.",
                    type = "match_start",
                    is_read = false,
                    created_at = now - 15 * 60_000L
                ),
                NotificationEntity(
                    id = "notif_2",
                    user_id = "user_me",
                    title = "✅ Registration Confirmed",
                    message = "You have registered for Free Fire BD Pro League S2 with team 'Red Tigers BD'. Match starts at 4:00 PM.",
                    type = "registration",
                    is_read = false,
                    created_at = now - 2 * hourMs
                ),
                NotificationEntity(
                    id = "notif_3",
                    user_id = "user_me",
                    title = "🏆 Champion Verified: ৳12,000 Awarded",
                    message = "Congratulations! Your Rank #1 in Free Fire Solo Rush Cup #14 has been verified. Prize added to your wallet.",
                    type = "result_out",
                    is_read = true,
                    created_at = now - 47 * hourMs
                ),
                NotificationEntity(
                    id = "notif_4",
                    user_id = "user_me",
                    title = "🇧🇩 Welcome to GameArena BD",
                    message = "Explore top esports tournaments in Bangladesh, track rankings, join squads, and compete for prize pools.",
                    type = "general",
                    is_read = true,
                    created_at = now - 3 * dayMs
                )
            )
            db.notificationDao().insertNotifications(notifications)

            // ==========================================
            // 8. PRODUCTION-READY PAYMENT INFRASTRUCTURE
            // ==========================================

            // Seed Payment Methods
            val pmBkash = PaymentMethodEntity(
                id = "pm_bkash",
                name = "bKash",
                slug = "bkash",
                provider_type = "BKASH",
                is_enabled = true,
                is_configured = false, // Live merchant credentials required
                fee_percent = 1.5,
                min_amount = 50.0,
                max_amount = 25000.0,
                instructions = "Instant deposit via official bKash Merchant Gateway or Tokenized Checkout.",
                currency = "BDT",
                supported_features = "DEPOSIT,PAYOUT,REFUND",
                icon_name = "bkash"
            )
            val pmNagad = PaymentMethodEntity(
                id = "pm_nagad",
                name = "Nagad",
                slug = "nagad",
                provider_type = "NAGAD",
                is_enabled = true,
                is_configured = false, // Live merchant credentials required
                fee_percent = 1.2,
                min_amount = 50.0,
                max_amount = 30000.0,
                instructions = "Instant deposit via official Nagad PGW Gateway with SMS verification.",
                currency = "BDT",
                supported_features = "DEPOSIT,PAYOUT,REFUND",
                icon_name = "nagad"
            )
            val pmRocket = PaymentMethodEntity(
                id = "pm_rocket",
                name = "DBBL Rocket",
                slug = "rocket",
                provider_type = "ROCKET",
                is_enabled = true,
                is_configured = false,
                fee_percent = 1.0,
                min_amount = 100.0,
                max_amount = 25000.0,
                instructions = "Dutch-Bangla Bank Rocket mobile banking merchant pay.",
                currency = "BDT",
                supported_features = "DEPOSIT,PAYOUT",
                icon_name = "rocket"
            )
            val pmUpay = PaymentMethodEntity(
                id = "pm_upay",
                name = "Upay (UCB)",
                slug = "upay",
                provider_type = "UPAY",
                is_enabled = true,
                is_configured = false,
                fee_percent = 1.0,
                min_amount = 50.0,
                max_amount = 20000.0,
                instructions = "UCB Upay digital financial payment service.",
                currency = "BDT",
                supported_features = "DEPOSIT,PAYOUT",
                icon_name = "upay"
            )
            val pmCellFin = PaymentMethodEntity(
                id = "pm_cellfin",
                name = "CellFin (IBBL)",
                slug = "cellfin",
                provider_type = "CELLFIN",
                is_enabled = true,
                is_configured = false,
                fee_percent = 0.5,
                min_amount = 100.0,
                max_amount = 50000.0,
                instructions = "Islami Bank Bangladesh Limited CellFin instant fund transfer.",
                currency = "BDT",
                supported_features = "DEPOSIT,PAYOUT",
                icon_name = "cellfin"
            )
            val pmBank = PaymentMethodEntity(
                id = "pm_bank",
                name = "Bank Transfer",
                slug = "bank_transfer",
                provider_type = "BANK_TRANSFER",
                is_enabled = true,
                is_configured = true, // Configured for direct account deposit & verification
                fee_percent = 0.0,
                min_amount = 500.0,
                max_amount = 100000.0,
                instructions = "Direct bank deposit (City Bank, BRAC Bank, Dutch-Bangla, Eastern Bank) with deposit slip verification.",
                currency = "BDT",
                supported_features = "DEPOSIT,PAYOUT",
                icon_name = "bank"
            )
            val pmCard = PaymentMethodEntity(
                id = "pm_card",
                name = "Cards / SSLCommerz",
                slug = "card_gateway",
                provider_type = "CARD_GATEWAY",
                is_enabled = true,
                is_configured = false,
                fee_percent = 2.0,
                min_amount = 100.0,
                max_amount = 50000.0,
                instructions = "Visa, MasterCard, UnionPay, American Express & Internet Banking.",
                currency = "BDT",
                supported_features = "DEPOSIT,REFUND",
                icon_name = "card"
            )
            db.paymentMethodDao().insertPaymentMethods(listOf(pmBkash, pmNagad, pmRocket, pmUpay, pmCellFin, pmBank, pmCard))

            // Seed Initial Wallets
            val walletMe = WalletEntity(
                id = "w_user_me",
                user_id = "user_me",
                balance = 4750.0,
                pending_balance = 0.0,
                currency = "BDT",
                is_frozen = false,
                created_at = now - 30 * dayMs,
                updated_at = now - 47 * hourMs
            )
            val walletTanvir = WalletEntity(
                id = "w_user_tanvir",
                user_id = "user_tanvir",
                balance = 2500.0,
                pending_balance = 0.0,
                currency = "BDT",
                is_frozen = false,
                created_at = now - 25 * dayMs
            )
            val walletSiam = WalletEntity(
                id = "w_user_siam",
                user_id = "user_siam",
                balance = 12000.0,
                pending_balance = 0.0,
                currency = "BDT",
                is_frozen = false,
                created_at = now - 20 * dayMs
            )
            db.walletDao().insertWallets(listOf(walletMe, walletTanvir, walletSiam))

            // Seed Initial Wallet Ledger Entries (Strict Ledger Integrity)
            val initialLedger = listOf(
                WalletTransactionEntity(
                    id = "wtx_init_1",
                    wallet_id = "w_user_me",
                    user_id = "user_me",
                    type = "PRIZE_PAYOUT",
                    amount = 12000.0,
                    balance_before = 0.0,
                    balance_after = 12000.0,
                    idempotency_key = "init_booyah_prize_me",
                    reference_id = "t_ff_solo_clash",
                    status = "SUCCESSFUL",
                    description = "1st Place Prize - Free Fire Solo Rush Cup #14",
                    is_sandbox = false,
                    created_at = now - 47 * hourMs
                ),
                WalletTransactionEntity(
                    id = "wtx_init_2",
                    wallet_id = "w_user_me",
                    user_id = "user_me",
                    type = "WITHDRAWAL",
                    amount = -8000.0,
                    balance_before = 12000.0,
                    balance_after = 4000.0,
                    idempotency_key = "init_wdr_bkash_me",
                    reference_id = "BKASH-WD-99102",
                    status = "SUCCESSFUL",
                    description = "Withdrawal payout to bKash (01885110787)",
                    is_sandbox = false,
                    created_at = now - 36 * hourMs
                ),
                WalletTransactionEntity(
                    id = "wtx_init_3",
                    wallet_id = "w_user_me",
                    user_id = "user_me",
                    type = "DEPOSIT",
                    amount = 1000.0,
                    balance_before = 4000.0,
                    balance_after = 5000.0,
                    idempotency_key = "init_dep_nagad_me",
                    reference_id = "TX-NGD-44192",
                    status = "SUCCESSFUL",
                    description = "Deposit via Nagad (01885110787)",
                    is_sandbox = false,
                    created_at = now - 18 * hourMs
                ),
                WalletTransactionEntity(
                    id = "wtx_init_4",
                    wallet_id = "w_user_me",
                    user_id = "user_me",
                    type = "TOURNAMENT_ENTRY",
                    amount = -250.0,
                    balance_before = 5000.0,
                    balance_after = 4750.0,
                    idempotency_key = "init_entry_ff_me",
                    reference_id = "t_ff_pro",
                    status = "SUCCESSFUL",
                    description = "Entry slot fee - Free Fire BD Pro League S2",
                    is_sandbox = false,
                    created_at = now - 5 * hourMs
                )
            )
            db.walletTransactionDao().insertTransactions(initialLedger)

            // Seed Bank Accounts
            val defaultBank = BankAccountEntity(
                id = "bank_me_1",
                user_id = "user_me",
                bank_name = "The City Bank Limited",
                account_holder_name = "Md Yeasin Arafat Hossain",
                account_number = "1502938475001",
                routing_number = "225261895",
                branch_name = "Gulshan 2, Dhaka",
                is_verified = true,
                is_default = true,
                created_at = now - 20 * dayMs
            )
            db.bankAccountDao().insertBankAccount(defaultBank)

            // 9. Community Announcements (Admin Broadcasts)
            val announcements = listOf(
                AnnouncementEntity(
                    id = "ann_1",
                    title = "🔥 Dhaka Night Blitz Championship S3",
                    message = "Tonight's Free Fire Squad Registration closes strictly at 7:30 PM (BST). Check room ID in the tournament hub 15 mins before match start!",
                    image_url = null,
                    priority = 3,
                    start_time = now - 2 * hourMs,
                    end_time = now + 48 * hourMs,
                    is_active = true,
                    action_url = "t_ff_pro",
                    type = "IMPORTANT"
                ),
                AnnouncementEntity(
                    id = "ann_2",
                    title = "⚡ Instant BDT Payouts & bKash / Nagad Direct",
                    message = "Tournament prize pools are now credited immediately to player wallets upon match verification. Verified withdrawals processed 24/7.",
                    image_url = null,
                    priority = 2,
                    start_time = now - 24 * hourMs,
                    end_time = now + 5 * dayMs,
                    is_active = true,
                    action_url = "wallet",
                    type = "EVENT"
                ),
                AnnouncementEntity(
                    id = "ann_3",
                    title = "🛡️ Fair Play & Device Guidelines",
                    message = "Emulator detection is enforced across PUBG Mobile & MLBB Dhaka Invitational. All players must record POV for playoff matches.",
                    image_url = null,
                    priority = 1,
                    start_time = now - 48 * hourMs,
                    end_time = now + 10 * dayMs,
                    is_active = true,
                    action_url = "rules",
                    type = "INFO"
                )
            )
            db.announcementDao().insertAnnouncements(announcements)

            // 10. Community Tournament Likes
            val initialLikes = listOf(
                TournamentLikeEntity(id = "like_1", tournament_id = "t_pubg_dhaka", user_id = "user_me", created_at = now - 5 * hourMs),
                TournamentLikeEntity(id = "like_2", tournament_id = "t_pubg_dhaka", user_id = "user_tanvir", created_at = now - 4 * hourMs),
                TournamentLikeEntity(id = "like_3", tournament_id = "t_pubg_dhaka", user_id = "user_siam", created_at = now - 3 * hourMs),
                TournamentLikeEntity(id = "like_4", tournament_id = "t_pubg_dhaka", user_id = "user_sadia", created_at = now - 2 * hourMs),
                TournamentLikeEntity(id = "like_5", tournament_id = "t_ff_pro", user_id = "user_me", created_at = now - 6 * hourMs),
                TournamentLikeEntity(id = "like_6", tournament_id = "t_ff_pro", user_id = "user_tanvir", created_at = now - 5 * hourMs),
                TournamentLikeEntity(id = "like_7", tournament_id = "t_ff_pro", user_id = "user_rahim", created_at = now - 1 * hourMs),
                TournamentLikeEntity(id = "like_8", tournament_id = "t_mlbb_inv", user_id = "user_siam", created_at = now - 10 * hourMs),
                TournamentLikeEntity(id = "like_9", tournament_id = "t_mlbb_inv", user_id = "user_me", created_at = now - 8 * hourMs),
                TournamentLikeEntity(id = "like_10", tournament_id = "t_ff_solo_clash", user_id = "user_me", created_at = now - 12 * hourMs)
            )
            db.tournamentLikeDao().insertLikes(initialLikes)

            // 11. Community Tournament Comments
            val initialComments = listOf(
                TournamentCommentEntity(
                    id = "comm_1",
                    tournament_id = "t_pubg_dhaka",
                    user_id = "user_tanvir",
                    comment = "আমাদের স্কোয়াড প্রস্তুত! Room ID কখন দেওয়া হবে?",
                    created_at = now - 35 * 60_000L,
                    updated_at = now - 35 * 60_000L,
                    status = "active"
                ),
                TournamentCommentEntity(
                    id = "comm_2",
                    tournament_id = "t_pubg_dhaka",
                    user_id = "user_me",
                    comment = "Match starts at 8:00 PM BST. Room ID will be released 15 mins before match time on this page and notification!",
                    created_at = now - 20 * 60_000L,
                    updated_at = now - 20 * 60_000L,
                    status = "active"
                ),
                TournamentCommentEntity(
                    id = "comm_3",
                    tournament_id = "t_pubg_dhaka",
                    user_id = "user_siam",
                    comment = "Prize pool distribution BDT 15,000 for 1st place looks awesome! 🔥🇧🇩",
                    created_at = now - 10 * 60_000L,
                    updated_at = now - 10 * 60_000L,
                    status = "active"
                ),
                TournamentCommentEntity(
                    id = "comm_4",
                    tournament_id = "t_ff_pro",
                    user_id = "user_sadia",
                    comment = "Best of luck to all squads in BD Pro League Season 2!",
                    created_at = now - 2 * hourMs,
                    updated_at = now - 2 * hourMs,
                    status = "active"
                )
            )
            db.tournamentCommentDao().insertComments(initialComments)

            // 12. FAQ Initial Knowledge Base
            val initialFaqs = listOf(
                FaqEntity(
                    id = "faq_1",
                    category = "Tournament",
                    question = "How do I join a tournament? (টুর্নামেন্টে কিভাবে জয়েন করব?)",
                    answer = "Go to the Tournaments tab, select your preferred game (Free Fire, PUBG, MLBB), click 'Join Tournament', and enter your correct In-Game UID. Free tournaments join immediately, while paid cups deduct entry fee from your wallet.",
                    order_num = 1,
                    is_active = true
                ),
                FaqEntity(
                    id = "faq_2",
                    category = "Tournament",
                    question = "When and where do I get the Custom Room ID & Password?",
                    answer = "Room ID and Password are automatically published on the Tournament Details screen and sent via Notification exactly 10 to 15 minutes before the match start time.",
                    order_num = 2,
                    is_active = true
                ),
                FaqEntity(
                    id = "faq_3",
                    category = "Payment",
                    question = "How do I deposit money with bKash, Nagad, or Rocket?",
                    answer = "Navigate to Wallet > Deposit, select your payment method (bKash/Nagad/Rocket), copy the official merchant number, send money via your mobile banking app, and submit your Transaction ID (TrxID) and screenshot proof.",
                    order_num = 3,
                    is_active = true
                ),
                FaqEntity(
                    id = "faq_4",
                    category = "Payment",
                    question = "What is the minimum withdrawal limit and processing time?",
                    answer = "Minimum withdrawal is ৳50. Withdrawals are processed by admin verification within 1 to 6 hours directly to your verified bKash or Nagad personal number.",
                    order_num = 4,
                    is_active = true
                ),
                FaqEntity(
                    id = "faq_5",
                    category = "Account",
                    question = "How do I link or update my In-Game Player ID (UID)?",
                    answer = "Go to Profile > Edit Profile > In-Game UID. Make sure your UID matches your actual game account to avoid match disqualification.",
                    order_num = 5,
                    is_active = true
                ),
                FaqEntity(
                    id = "faq_6",
                    category = "Ranking",
                    question = "How are Leaderboard rankings calculated?",
                    answer = "Rankings are based on verified match placement points, total tournament victories, and registered kill points across seasonal competitive brackets.",
                    order_num = 6,
                    is_active = true
                ),
                FaqEntity(
                    id = "faq_7",
                    category = "Technical",
                    question = "What should I do if my game crashes during a match?",
                    answer = "Rejoin the in-game custom room immediately if possible. For connection disputes, record your gameplay screen and submit a ticket under Support Ticket with proof.",
                    order_num = 7,
                    is_active = true
                )
            )
            db.faqDao().insertFaqs(initialFaqs)

            // 13. Contact Settings
            val initialContact = ContactSettingsEntity(
                id = "default_contact",
                support_email = "support@gamearenabd.com",
                facebook_url = "https://facebook.com/gamearenabd",
                youtube_url = "https://youtube.com/@gamearenabd",
                discord_url = "https://discord.gg/gamearenabd",
                whatsapp_url = "https://wa.me/8801700000000",
                messenger_url = "https://m.me/gamearenabd",
                support_phone = "+880 1700-000000",
                updated_at = now
            )
            db.contactSettingsDao().insertOrUpdate(initialContact)

            // 14. AI Support Settings
            val initialAiSettings = AiSupportSettingsEntity(
                id = "default_ai_settings",
                is_ai_enabled = true,
                welcome_message = "👋 Hello! I'm GameArena AI Support.\n\nHow can I help you today?\n\nYou can ask me about tournaments, your profile, rankings, games, account problems or general GameArena BD questions.",
                system_instruction = "",
                model_name = "gemini-3.5-flash",
                updated_at = now
            )
            db.aiSupportSettingsDao().insertOrUpdate(initialAiSettings)

            // 15. Initial Sample Support Ticket
            val initialTicket = SupportTicketEntity(
                id = "ticket_sample_1",
                user_id = "user_me",
                user_name = "Rafiqul Islam",
                user_email = "rafiqul@gamearenabd.com",
                subject = "UID verification for BD Pro League",
                category = "Tournament",
                message = "Hello, I updated my Free Fire UID to 5892104921. Can you confirm it's verified for the Pro League Cup?",
                status = "Resolved",
                admin_reply = "Your UID 5892104921 has been verified and registered for BD Pro League Season 2. Good luck!",
                created_at = now - 24 * hourMs,
                updated_at = now - 18 * hourMs
            )
            db.supportTicketDao().insertTicket(initialTicket)

            // 16. Official Brand & Footer Settings
            val initialBrandSettings = BrandSettingsEntity(
                id = "default_brand",
                brand_name = "GAMEARENA BD",
                brand_image_url = "",
                main_caption = "GameArena BD — যেখানে গেমিং শুধু বিনোদন নয়,\nএটি প্রতিযোগিতা, দক্ষতা এবং একটি শক্তিশালী কমিউনিটি।",
                description = "আমরা গেমারদের জন্য টুর্নামেন্ট, প্রতিযোগিতা,\nর্যাঙ্কিং এবং একটি সুন্দর gaming community\nএক জায়গায় নিয়ে আসার চেষ্টা করছি।",
                tagline = "PLAY • COMPETE • WIN • CONNECT",
                facebook_url = "https://facebook.com/gamearenabd",
                youtube_url = "https://youtube.com/@gamearenabd",
                discord_url = "https://discord.gg/gamearenabd",
                other_social_name = "Telegram",
                other_social_url = "https://t.me/gamearenabd",
                footer_copyright = "© 2026 GameArena BD. All rights reserved.",
                updated_at = now
            )
            db.brandSettingsDao().insertOrUpdate(initialBrandSettings)

            // 17. Initial Gaming Shop Products
            val initialProducts = listOf(
                ProductEntity(
                    id = "prod_ff_115",
                    name = "Free Fire 115 Diamonds",
                    slug = "free-fire-115-diamonds",
                    description = "Instant in-game Free Fire top-up delivered directly to your Player UID.",
                    category = "Diamonds",
                    game = "Free Fire",
                    image_url = "shop_ff_diamonds",
                    price = 95.0,
                    discount_price = 85.0,
                    stock = 9999,
                    product_type = "Digital",
                    status = "Active",
                    is_featured = true,
                    delivery_info = "Instant Delivery via Free Fire Player UID (5-15 minutes)",
                    created_at = now - 7 * dayMs,
                    updated_at = now
                ),
                ProductEntity(
                    id = "prod_ff_240",
                    name = "Free Fire 240 Diamonds",
                    slug = "free-fire-240-diamonds",
                    description = "Popular top-up pack for Free Fire BD gamers. UID verified delivery.",
                    category = "Diamonds",
                    game = "Free Fire",
                    image_url = "shop_ff_diamonds",
                    price = 190.0,
                    discount_price = 175.0,
                    stock = 9999,
                    product_type = "Digital",
                    status = "Active",
                    is_featured = true,
                    delivery_info = "Instant Delivery via Free Fire Player UID (5-15 minutes)",
                    created_at = now - 6 * dayMs,
                    updated_at = now
                ),
                ProductEntity(
                    id = "prod_ff_610",
                    name = "Free Fire 610 Diamonds (Weekly Bonus)",
                    slug = "free-fire-610-diamonds",
                    description = "High value mega diamond bundle with elite pass top-up benefits.",
                    category = "Diamonds",
                    game = "Free Fire",
                    image_url = "shop_ff_diamonds",
                    price = 475.0,
                    discount_price = 430.0,
                    stock = 9999,
                    product_type = "Digital",
                    status = "Active",
                    is_featured = false,
                    delivery_info = "Instant Delivery via Free Fire Player UID (5-15 minutes)",
                    created_at = now - 5 * dayMs,
                    updated_at = now
                ),
                ProductEntity(
                    id = "prod_pubg_60uc",
                    name = "PUBG Mobile 60 UC",
                    slug = "pubg-mobile-60-uc",
                    description = "Official PUBG Mobile Unknown Cash top-up via Character ID.",
                    category = "Diamonds",
                    game = "PUBG Mobile",
                    image_url = "shop_pubg_uc",
                    price = 115.0,
                    discount_price = 105.0,
                    stock = 9999,
                    product_type = "Digital",
                    status = "Active",
                    is_featured = true,
                    delivery_info = "Global & BD Server UID Top-up (5-20 minutes)",
                    created_at = now - 4 * dayMs,
                    updated_at = now
                ),
                ProductEntity(
                    id = "prod_pubg_325uc",
                    name = "PUBG Mobile 325 UC Bundle",
                    slug = "pubg-mobile-325-uc",
                    description = "Royale Pass tier top-up pack for PUBG Mobile players.",
                    category = "Diamonds",
                    game = "PUBG Mobile",
                    image_url = "shop_pubg_uc",
                    price = 520.0,
                    discount_price = 475.0,
                    stock = 9999,
                    product_type = "Digital",
                    status = "Active",
                    is_featured = true,
                    delivery_info = "Global & BD Server UID Top-up (5-20 minutes)",
                    created_at = now - 3 * dayMs,
                    updated_at = now
                ),
                ProductEntity(
                    id = "prod_gear_headset",
                    name = "GameArena CyberPulse Pro RGB Headset",
                    slug = "gamearena-cyberpulse-pro-headset",
                    description = "7.1 Surround Sound gaming headset with noise-canceling mic, memory foam ear cups, and glowing neon RGB.",
                    category = "Gaming Products",
                    game = "Hardware",
                    image_url = "shop_gaming_gear",
                    price = 2200.0,
                    discount_price = 1850.0,
                    stock = 45,
                    product_type = "Physical",
                    status = "Active",
                    is_featured = true,
                    delivery_info = "Home Delivery across Bangladesh via RedX / Steadfast (2-4 days)",
                    created_at = now - 2 * dayMs,
                    updated_at = now
                ),
                ProductEntity(
                    id = "prod_gear_sleeves",
                    name = "GameArena Pro Carbon Fiber Finger Sleeves (4-Pack)",
                    slug = "gamearena-pro-finger-sleeves",
                    description = "Ultra-sensitive 24-needle silver fiber gaming finger sleeves for seamless Free Fire & PUBG recoil control.",
                    category = "Gaming Products",
                    game = "Hardware",
                    image_url = "shop_gaming_gear",
                    price = 320.0,
                    discount_price = 240.0,
                    stock = 120,
                    product_type = "Physical",
                    status = "Active",
                    is_featured = false,
                    delivery_info = "Express courier delivery across Bangladesh",
                    created_at = now - 1 * dayMs,
                    updated_at = now
                )
            )
            db.productDao().insertProducts(initialProducts)

            // 15. Team Members (Configurable in Admin Panel)
            val initialTeam = listOf(
                TeamMemberEntity(
                    id = "team_yeasin",
                    name = "Md Yeasin Arafat",
                    role = "Founder & Esports Director",
                    short_bio = "Pioneering competitive mobile gaming and fair-play tournaments across Bangladesh.",
                    profile_image_url = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200&auto=format&fit=crop&q=80",
                    social_url = "https://facebook.com/gamearenabd",
                    display_order = 1,
                    is_active = true,
                    created_at = now - 30 * dayMs,
                    updated_at = now
                ),
                TeamMemberEntity(
                    id = "team_tanvir",
                    name = "Tanvir Ahmed",
                    role = "Tournament Manager",
                    short_bio = "Veteran tournament administrator managing bracket logic and rulebook compliance.",
                    profile_image_url = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=200&auto=format&fit=crop&q=80",
                    social_url = "https://discord.gg/gamearenabd",
                    display_order = 2,
                    is_active = true,
                    created_at = now - 25 * dayMs,
                    updated_at = now
                ),
                TeamMemberEntity(
                    id = "team_siam",
                    name = "Siam Chowdhury",
                    role = "Lead Platform Developer",
                    short_bio = "Building high-performance esports engine, automated payments, and AI bot services.",
                    profile_image_url = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200&auto=format&fit=crop&q=80",
                    social_url = "https://github.com/gamearenabd",
                    display_order = 3,
                    is_active = true,
                    created_at = now - 20 * dayMs,
                    updated_at = now
                ),
                TeamMemberEntity(
                    id = "team_sadia",
                    name = "Sadia Afrin",
                    role = "Community & Support Lead",
                    short_bio = "Empowering female gamers, handling player verification, and community engagement.",
                    profile_image_url = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop&q=80",
                    social_url = "https://instagram.com/gamearenabd",
                    display_order = 4,
                    is_active = true,
                    created_at = now - 15 * dayMs,
                    updated_at = now
                )
            )
            db.teamMemberDao().insertTeamMembers(initialTeam)

            // 16. Live Community Activity Feed (Safe & Public)
            val initialActivities = listOf(
                ActivityFeedEntity(
                    id = "act_1",
                    user_id = "user_me",
                    activity_type = "TOURNAMENT_JOINED",
                    display_name_snapshot = "Yeasin Arafat",
                    title = "Joined Tournament",
                    description = "Yeasin Arafat joined Dhaka Free Fire Championship Season 4",
                    reference_type = "tournament",
                    reference_id = "tourney_ff_1",
                    is_public = true,
                    created_at = now - 12 * 60_000L // 12 mins ago
                ),
                ActivityFeedEntity(
                    id = "act_2",
                    user_id = "user_tanvir",
                    activity_type = "ORDER_PLACED",
                    display_name_snapshot = "Tanvir Ahmed",
                    title = "Store Order Placed",
                    description = "Tanvir Ahmed placed an order for Free Fire Diamonds Top-Up",
                    reference_type = "order",
                    reference_id = "ord_demo_1",
                    is_public = true,
                    created_at = now - 35 * 60_000L // 35 mins ago
                ),
                ActivityFeedEntity(
                    id = "act_3",
                    user_id = "user_siam",
                    activity_type = "TOURNAMENT_WINNER",
                    display_name_snapshot = "Siam Chowdhury",
                    title = "Tournament Winner",
                    description = "🏆 Siam Chowdhury emerged Champion in Valorant BD Showdown",
                    reference_type = "tournament",
                    reference_id = "tourney_val_1",
                    is_public = true,
                    created_at = now - 2 * hourMs
                ),
                ActivityFeedEntity(
                    id = "act_4",
                    user_id = "user_sadia",
                    activity_type = "ORDER_COMPLETED",
                    display_name_snapshot = "Sadia Afrin",
                    title = "Order Delivered",
                    description = "Sadia Afrin's digital gaming order was completed",
                    reference_type = "order",
                    reference_id = "ord_demo_2",
                    is_public = true,
                    created_at = now - 4 * hourMs
                ),
                ActivityFeedEntity(
                    id = "act_5",
                    user_id = "user_rahim",
                    activity_type = "TOURNAMENT_JOINED",
                    display_name_snapshot = "Rahimul Islam",
                    title = "Joined Tournament",
                    description = "Rahimul Islam registered for PUBG Mobile Squad Wars BD",
                    reference_type = "tournament",
                    reference_id = "tourney_pubg_1",
                    is_public = true,
                    created_at = now - 6 * hourMs
                )
            )
            db.activityFeedDao().insertActivities(initialActivities)

            // 17. Seed Tournament Brackets (Offline Bracket Cache)
            val initialBrackets = listOf(
                // Free Fire Pro League S2 Brackets (t_ff_pro)
                TournamentBracketEntity(
                    id = "brk_ff_qf1",
                    tournament_id = "t_ff_pro",
                    round_name = "Quarterfinals (QF1)",
                    round_index = 1,
                    match_number = 1,
                    team_a_name = "Red Tigers BD",
                    team_a_id = "team_rt",
                    team_a_score = 2,
                    team_b_name = "Dhaka Vipers",
                    team_b_id = "team_dv",
                    team_b_score = 0,
                    winner_name = "Red Tigers BD",
                    winner_id = "team_rt",
                    status = "completed",
                    map_name = "Bermuda",
                    scheduled_time = now - 2 * hourMs,
                    is_offline_cached = true
                ),
                TournamentBracketEntity(
                    id = "brk_ff_qf2",
                    tournament_id = "t_ff_pro",
                    round_name = "Quarterfinals (QF2)",
                    round_index = 1,
                    match_number = 2,
                    team_a_name = "Ghost Squad",
                    team_a_id = "team_gs",
                    team_a_score = 2,
                    team_b_name = "Bengal Esports",
                    team_b_id = "team_be",
                    team_b_score = 1,
                    winner_name = "Ghost Squad",
                    winner_id = "team_gs",
                    status = "completed",
                    map_name = "Purgatory",
                    scheduled_time = now - 90 * 60_000L,
                    is_offline_cached = true
                ),
                TournamentBracketEntity(
                    id = "brk_ff_sf1",
                    tournament_id = "t_ff_pro",
                    round_name = "Semifinals (SF1)",
                    round_index = 2,
                    match_number = 1,
                    team_a_name = "Red Tigers BD",
                    team_a_id = "team_rt",
                    team_a_score = 1,
                    team_b_name = "Ghost Squad",
                    team_b_id = "team_gs",
                    team_b_score = 1,
                    winner_name = null,
                    winner_id = null,
                    status = "live",
                    map_name = "Kalahari",
                    scheduled_time = now + 30 * 60_000L,
                    is_offline_cached = true
                ),
                TournamentBracketEntity(
                    id = "brk_ff_gf",
                    tournament_id = "t_ff_pro",
                    round_name = "Grand Finals 🏆",
                    round_index = 3,
                    match_number = 1,
                    team_a_name = "TBD (SF1 Winner)",
                    team_a_score = 0,
                    team_b_name = "Apex Bengal",
                    team_b_score = 0,
                    winner_name = null,
                    status = "upcoming",
                    map_name = "Alpine",
                    scheduled_time = now + 4 * hourMs,
                    is_offline_cached = true
                ),

                // PUBG Mobile Dhaka Blitz Brackets (t_pubg_dhaka)
                TournamentBracketEntity(
                    id = "brk_pubg_r1",
                    tournament_id = "t_pubg_dhaka",
                    round_name = "Group Stage (Lobby A)",
                    round_index = 1,
                    match_number = 1,
                    team_a_name = "Dhaka Warriors",
                    team_a_score = 42,
                    team_b_name = "Chittagong Blitz",
                    team_b_score = 38,
                    winner_name = "Dhaka Warriors",
                    status = "completed",
                    map_name = "Erangel",
                    scheduled_time = now - 30 * 60_000L,
                    is_offline_cached = true
                ),
                TournamentBracketEntity(
                    id = "brk_pubg_finals",
                    tournament_id = "t_pubg_dhaka",
                    round_name = "Championship Finals 🔥",
                    round_index = 2,
                    match_number = 1,
                    team_a_name = "Dhaka Warriors",
                    team_a_score = 0,
                    team_b_name = "Sylhet Predators",
                    team_b_score = 0,
                    winner_name = null,
                    status = "live",
                    map_name = "Miramar",
                    scheduled_time = now + 15 * 60_000L,
                    is_offline_cached = true
                )
            )
            db.tournamentBracketDao().insertBrackets(initialBrackets)

            // 18. Seed Leaderboard Cache (Offline Leaderboard Standings)
            val initialLeaderboardCache = listOf(
                LeaderboardCacheEntity(
                    id = "lead_me",
                    user_id = "user_me",
                    rank = 1,
                    username = "yeasin_arafat",
                    display_name = "Md Yeasin Arafat Hossain",
                    player_id = "GA-BD787",
                    total_earnings = 50000.0,
                    total_score = 1250.0,
                    wins = 12,
                    tournaments_played = 15,
                    win_rate = 80.0,
                    tier_title = "Grandmaster 🏆",
                    country = "Bangladesh",
                    is_verified = true,
                    timeframe = "ALL_TIME"
                ),
                LeaderboardCacheEntity(
                    id = "lead_siam",
                    user_id = "user_siam",
                    rank = 2,
                    username = "siam_rush",
                    display_name = "Siam Chowdhury",
                    player_id = "GA-BD003",
                    total_earnings = 35000.0,
                    total_score = 980.0,
                    wins = 8,
                    tournaments_played = 11,
                    win_rate = 72.7,
                    tier_title = "Master ⭐",
                    country = "Bangladesh",
                    is_verified = true,
                    timeframe = "ALL_TIME"
                ),
                LeaderboardCacheEntity(
                    id = "lead_tanvir",
                    user_id = "user_tanvir",
                    rank = 3,
                    username = "tanvir_sniper",
                    display_name = "Tanvir Ahmed",
                    player_id = "GA-BD002",
                    total_earnings = 22000.0,
                    total_score = 820.0,
                    wins = 5,
                    tournaments_played = 9,
                    win_rate = 55.5,
                    tier_title = "Diamond 💎",
                    country = "Bangladesh",
                    is_verified = true,
                    timeframe = "ALL_TIME"
                ),
                LeaderboardCacheEntity(
                    id = "lead_sadia",
                    user_id = "user_sadia",
                    rank = 4,
                    username = "sadia_valkyrie",
                    display_name = "Sadia Noor",
                    player_id = "GA-BD004",
                    total_earnings = 18000.0,
                    total_score = 710.0,
                    wins = 4,
                    tournaments_played = 8,
                    win_rate = 50.0,
                    tier_title = "Platinum ⚔️",
                    country = "Bangladesh",
                    is_verified = true,
                    timeframe = "ALL_TIME"
                ),
                LeaderboardCacheEntity(
                    id = "lead_rahim",
                    user_id = "user_rahim",
                    rank = 5,
                    username = "rahim_ghost",
                    display_name = "Rahim Gaming",
                    player_id = "GA-BD005",
                    total_earnings = 12500.0,
                    total_score = 590.0,
                    wins = 3,
                    tournaments_played = 7,
                    win_rate = 42.8,
                    tier_title = "Gold 🛡️",
                    country = "Bangladesh",
                    is_verified = true,
                    timeframe = "ALL_TIME"
                )
            )
            db.leaderboardCacheDao().insertLeaderboardEntries(initialLeaderboardCache)

            // =========================================================================
            // 1. Initial Clans & Members (Feature 1)
            // =========================================================================
            val clanApex = ClanEntity(
                id = "clan_apex",
                name = "Apex Predators",
                tag = "APX",
                description = "Top tier competitive squad dominating Bangladesh esports leagues.",
                game_id = "free-fire",
                game_name = "Free Fire MAX",
                leader_id = "user_me",
                leader_name = "Md Yeasin Arafat Hossain",
                join_policy = "REQUEST",
                max_members = 15,
                member_count = 3,
                total_matches = 28,
                total_wins = 19,
                clan_level = 4,
                clan_xp = 4250,
                announcement = "Weekly scrims every Friday at 9:00 PM BST. Discord voice required!",
                is_verified = true,
                created_at = now - 20 * dayMs
            )
            val clanVipers = ClanEntity(
                id = "clan_vipers",
                name = "Dhaka Vipers",
                tag = "VIP",
                description = "Official PUBG Mobile tactical squad. Aim sharp, stay calm.",
                game_id = "pubg-mobile",
                game_name = "PUBG Mobile",
                leader_id = "user_siam",
                leader_name = "Siam Chowdhury",
                join_policy = "OPEN",
                max_members = 20,
                member_count = 4,
                total_matches = 35,
                total_wins = 22,
                clan_level = 5,
                clan_xp = 6800,
                announcement = "Recruiting tier 1 rushers for upcoming championship!",
                is_verified = true,
                created_at = now - 25 * dayMs
            )
            val clanPhoenix = ClanEntity(
                id = "clan_phoenix",
                name = "Cyber Phoenix",
                tag = "CPX",
                description = "Valorant & MLBB esports division. Passion and team synergy.",
                game_id = "valorant",
                game_name = "Valorant",
                leader_id = "user_tanvir",
                leader_name = "Tanvir Ahmed",
                join_policy = "REQUEST",
                max_members = 12,
                member_count = 2,
                total_matches = 14,
                total_wins = 8,
                clan_level = 2,
                clan_xp = 1900,
                announcement = "New season practices start this weekend.",
                is_verified = false,
                created_at = now - 10 * dayMs
            )
            db.clanDao().insertClans(listOf(clanApex, clanVipers, clanPhoenix))

            val initialClanMembers = listOf(
                ClanMemberEntity(
                    id = "cm_01",
                    clan_id = "clan_apex",
                    user_id = "user_me",
                    username = "yeasin_arafat",
                    display_name = "Md Yeasin Arafat Hossain",
                    player_id = "GA-BD787",
                    role = "LEADER",
                    contribution_xp = 2100,
                    joined_at = now - 20 * dayMs
                ),
                ClanMemberEntity(
                    id = "cm_02",
                    clan_id = "clan_apex",
                    user_id = "user_tanvir",
                    username = "tanvir_sniper",
                    display_name = "Tanvir Ahmed",
                    player_id = "GA-BD002",
                    role = "CO_LEADER",
                    contribution_xp = 1350,
                    joined_at = now - 18 * dayMs
                ),
                ClanMemberEntity(
                    id = "cm_03",
                    clan_id = "clan_apex",
                    user_id = "user_sadia",
                    username = "sadia_valkyrie",
                    display_name = "Sadia Noor",
                    player_id = "GA-BD004",
                    role = "MEMBER",
                    contribution_xp = 800,
                    joined_at = now - 12 * dayMs
                ),
                ClanMemberEntity(
                    id = "cm_04",
                    clan_id = "clan_vipers",
                    user_id = "user_siam",
                    username = "siam_rush",
                    display_name = "Siam Chowdhury",
                    player_id = "GA-BD003",
                    role = "LEADER",
                    contribution_xp = 3500,
                    joined_at = now - 25 * dayMs
                )
            )
            db.clanMemberDao().insertMembers(initialClanMembers)

            // Initial Join Request
            val initialRequest = ClanJoinRequestEntity(
                id = "req_rahim_apex",
                clan_id = "clan_apex",
                clan_name = "Apex Predators",
                user_id = "user_rahim",
                username = "rahim_ghost",
                display_name = "Rahim Gaming",
                player_id = "GA-BD005",
                message = "KD 4.5 in Free Fire. Active every evening for tournament matches.",
                status = "PENDING",
                created_at = now - 2 * hourMs
            )
            db.clanJoinRequestDao().insertRequest(initialRequest)

            // =========================================================================
            // 2. Initial Match Check-Ins (Feature 2)
            // =========================================================================
            val checkIn1 = MatchCheckInEntity(
                id = "chk_me_01",
                tournament_id = "tour_ff_01",
                match_id = "match_ff_01",
                user_id = "user_me",
                team_name = "Apex Predators",
                is_checked_in = true,
                checked_in_at = now - 15 * 60_000L
            )
            db.matchCheckInDao().insertCheckIn(checkIn1)

            // =========================================================================
            // 3. XP + Rank + Achievements (Feature 3)
            // =========================================================================
            val defaultAchievements = listOf(
                AchievementEntity(
                    id = "ach_first_match",
                    title = "First Blood",
                    description = "Join and complete your first tournament match on GameArena BD.",
                    category = "MATCHES",
                    icon_emoji = "⚔️",
                    badge_color = "#FF9800",
                    required_count = 1,
                    reward_xp = 150,
                    reward_diamonds = 15,
                    reward_badge_title = "Rookie Combatant"
                ),
                AchievementEntity(
                    id = "ach_first_win",
                    title = "Victory Royale",
                    description = "Win 1st place in any official tournament.",
                    category = "TOURNAMENTS",
                    icon_emoji = "🏆",
                    badge_color = "#FFD700",
                    required_count = 1,
                    reward_xp = 500,
                    reward_diamonds = 50,
                    reward_badge_title = "Arena Champion"
                ),
                AchievementEntity(
                    id = "ach_clan_leader",
                    title = "Clan Commander",
                    description = "Create or become a leader of an esports clan.",
                    category = "CLAN",
                    icon_emoji = "🛡️",
                    badge_color = "#00E5FF",
                    required_count = 1,
                    reward_xp = 300,
                    reward_diamonds = 30,
                    reward_badge_title = "Squad Leader"
                ),
                AchievementEntity(
                    id = "ach_streak_7",
                    title = "Daily Warrior",
                    description = "Maintain a 7-day daily login streak.",
                    category = "STREAK",
                    icon_emoji = "🔥",
                    badge_color = "#FF5722",
                    required_count = 7,
                    reward_xp = 350,
                    reward_diamonds = 35,
                    reward_badge_title = "Unstoppable"
                ),
                AchievementEntity(
                    id = "ach_five_wins",
                    title = "Dominator",
                    description = "Achieve 5 tournament victories.",
                    category = "TOURNAMENTS",
                    icon_emoji = "👑",
                    badge_color = "#E040FB",
                    required_count = 5,
                    reward_xp = 1000,
                    reward_diamonds = 100,
                    reward_badge_title = "Grand Champion"
                ),
                AchievementEntity(
                    id = "ach_shop_spender",
                    title = "High Roller",
                    description = "Purchase game credits or voucher from the official shop.",
                    category = "ECONOMY",
                    icon_emoji = "💎",
                    badge_color = "#00E676",
                    required_count = 1,
                    reward_xp = 200,
                    reward_diamonds = 20,
                    reward_badge_title = "VIP Supporter"
                ),
                AchievementEntity(
                    id = "ach_safe_guardian",
                    title = "Security Sentinel",
                    description = "Enable Two-Factor Authentication (2FA) on your account.",
                    category = "GENERAL",
                    icon_emoji = "🔒",
                    badge_color = "#3D5AFE",
                    required_count = 1,
                    reward_xp = 250,
                    reward_diamonds = 25,
                    reward_badge_title = "Ironclad"
                )
            )
            db.achievementDao().insertAchievements(defaultAchievements)

            val initialUserProgress = UserProgressEntity(
                id = "prog_user_me",
                user_id = "user_me",
                level = 8,
                current_xp = 3850,
                xp_for_next_level = 5000,
                rank_tier = "Diamond",
                rank_division = 2,
                rank_points = 2450,
                season_id = "Season 1",
                streak_days = 5,
                last_streak_claim = now - 4 * hourMs,
                diamonds = 180,
                achievement_score = 420,
                badges_count = 4,
                updated_at = now
            )
            db.userProgressDao().insertOrUpdateProgress(initialUserProgress)

            val initialUserAchievements = listOf(
                UserAchievementEntity(
                    id = "uach_01",
                    user_id = "user_me",
                    achievement_id = "ach_first_match",
                    current_progress = 1,
                    is_unlocked = true,
                    unlocked_at = now - 15 * dayMs,
                    is_reward_claimed = true
                ),
                UserAchievementEntity(
                    id = "uach_02",
                    user_id = "user_me",
                    achievement_id = "ach_first_win",
                    current_progress = 1,
                    is_unlocked = true,
                    unlocked_at = now - 10 * dayMs,
                    is_reward_claimed = true
                ),
                UserAchievementEntity(
                    id = "uach_03",
                    user_id = "user_me",
                    achievement_id = "ach_clan_leader",
                    current_progress = 1,
                    is_unlocked = true,
                    unlocked_at = now - 8 * dayMs,
                    is_reward_claimed = true
                ),
                UserAchievementEntity(
                    id = "uach_04",
                    user_id = "user_me",
                    achievement_id = "ach_streak_7",
                    current_progress = 5,
                    is_unlocked = false,
                    unlocked_at = null,
                    is_reward_claimed = false
                ),
                UserAchievementEntity(
                    id = "uach_05",
                    user_id = "user_me",
                    achievement_id = "ach_five_wins",
                    current_progress = 3,
                    is_unlocked = false,
                    unlocked_at = null,
                    is_reward_claimed = false
                )
            )
            db.userAchievementDao().insertUserAchievements(initialUserAchievements)

            // =========================================================================
            // 4. Initial Reports (Feature 4 - Moderation)
            // =========================================================================
            val report1 = ReportEntity(
                id = "rep_01",
                reporter_id = "user_tanvir",
                reporter_name = "Tanvir Ahmed",
                target_type = "PLAYER",
                target_id = "user_rahim",
                target_name = "Rahim Gaming",
                reason = "CHEATING_HACKING",
                description = "Suspected auto-aim script used in Round 3 of Free Fire qualifiers. Please inspect replay footage.",
                proof_image_url = null,
                status = "PENDING",
                admin_notes = null,
                action_taken = "NONE",
                created_at = now - 5 * hourMs
            )
            val report2 = ReportEntity(
                id = "rep_02",
                reporter_id = "user_sadia",
                reporter_name = "Sadia Noor",
                target_type = "COMMENT",
                target_id = "comm_09",
                target_name = "Tournament Discussion #4",
                reason = "TOXIC_ABUSE",
                description = "Abusive and offensive slurs used in tournament chat section.",
                proof_image_url = null,
                status = "RESOLVED",
                admin_notes = "Comment hidden and user sent first warning notice.",
                action_taken = "WARNING_SENT",
                resolved_by = "Md Yeasin Arafat Hossain (Admin)",
                resolved_at = now - 1 * hourMs,
                created_at = now - 12 * hourMs
            )
            db.reportDao().insertReport(report1)
            db.reportDao().insertReport(report2)

            // =========================================================================
            // 5. Device Sessions & Security Settings (Feature 5)
            // =========================================================================
            val session1 = DeviceSessionEntity(
                id = "sess_current_01",
                user_id = "user_me",
                device_name = "Samsung Galaxy S24 Ultra",
                device_id = "dev_samsung_s24u_bd",
                os_version = "Android 14 (OneUI 6.1)",
                app_version = "v1.4.0 PRO",
                ip_address = "103.145.72.18",
                location = "Dhaka, Bangladesh",
                is_current_device = true,
                last_active_at = now,
                created_at = now - 14 * dayMs
            )
            val session2 = DeviceSessionEntity(
                id = "sess_web_02",
                user_id = "user_me",
                device_name = "Chrome on Windows PC",
                device_id = "dev_chrome_win11_bd",
                os_version = "Windows 11 64-bit",
                app_version = "Web Portal v1.2",
                ip_address = "103.145.72.22",
                location = "Chittagong, Bangladesh",
                is_current_device = false,
                last_active_at = now - 3 * hourMs,
                created_at = now - 5 * dayMs
            )
            db.deviceSessionDao().insertSessions(listOf(session1, session2))

            val initialSecurity = SecuritySettingsEntity(
                id = "sec_user_me",
                user_id = "user_me",
                is_two_factor_enabled = true,
                two_factor_method = "OTP",
                security_pin = "7878",
                login_alert_enabled = true,
                withdrawal_2fa_enabled = true,
                biometric_enabled = true,
                last_password_change = now - 15 * dayMs,
                updated_at = now
            )
            db.securitySettingsDao().insertOrUpdateSecuritySettings(initialSecurity)

            // =========================================================================
            // 6. Tournament Media Highlights & Match Event Photos (Feature 6)
            // =========================================================================
            val mediaList = listOf(
                TournamentMediaEntity(
                    id = "med_ff_01",
                    tournament_id = "t_ff_pro",
                    uploader_id = "user_me",
                    uploader_name = "Md Yeasin Arafat Hossain (Admin)",
                    media_type = "PHOTO",
                    media_url = "freefire_logo",
                    caption = "🏆 Red Tigers BD squad securing the Round 2 Booyah with 14 clutch squad eliminations!",
                    tag = "CLUTCH_MOMENT",
                    likes_count = 38,
                    is_pinned = true,
                    created_at = now - 3 * hourMs
                ),
                TournamentMediaEntity(
                    id = "med_ff_02",
                    tournament_id = "t_ff_pro",
                    uploader_id = "user_tanvir",
                    uploader_name = "Tanvir Ahmed (Referee)",
                    media_type = "HIGHLIGHT_REEL",
                    media_url = "freefire_logo",
                    caption = "🔥 Official Bermuda Finals stage setup & player booth inspection completed.",
                    tag = "STAGE_EVENT",
                    likes_count = 24,
                    is_pinned = false,
                    created_at = now - 2 * hourMs
                ),
                TournamentMediaEntity(
                    id = "med_pubg_01",
                    tournament_id = "t_pubg_dhaka",
                    uploader_id = "user_me",
                    uploader_name = "Md Yeasin Arafat Hossain (Admin)",
                    media_type = "PHOTO",
                    media_url = "pubg_logo",
                    caption = "⚡ Erangel Zone 5 Air-drop Showdown! Epic 1v3 wipe by Dhaka Vipers.",
                    tag = "MATCH_ACTION",
                    likes_count = 52,
                    is_pinned = true,
                    created_at = now - 15 * 60_000L
                ),
                TournamentMediaEntity(
                    id = "med_pubg_02",
                    tournament_id = "t_pubg_dhaka",
                    uploader_id = "user_rahim",
                    uploader_name = "Rahim Gaming (Staff)",
                    media_type = "PHOTO",
                    media_url = "pubg_logo",
                    caption = "🎖️ Match official stream desk & caster live monitor in Dhaka esports arena.",
                    tag = "STAGE_EVENT",
                    likes_count = 19,
                    is_pinned = false,
                    created_at = now - 8 * 60_000L
                ),
                TournamentMediaEntity(
                    id = "med_mlbb_01",
                    tournament_id = "t_mlbb_inv",
                    uploader_id = "user_me",
                    uploader_name = "Md Yeasin Arafat Hossain (Admin)",
                    media_type = "PHOTO",
                    media_url = "mlbb_logo",
                    caption = "👑 Champions Trophy Presentation: Apex Bengal lifting the ৳35,000 Grand Trophy!",
                    tag = "TROPHY_CEREMONY",
                    likes_count = 87,
                    is_pinned = true,
                    created_at = now - 30 * hourMs
                ),
                TournamentMediaEntity(
                    id = "med_mlbb_02",
                    tournament_id = "t_mlbb_inv",
                    uploader_id = "user_siam",
                    uploader_name = "Siam Chowdhury",
                    media_type = "HIGHLIGHT_REEL",
                    media_url = "mlbb_logo",
                    caption = "🎯 5-Man Lord Steal & Final Push replay clip snapshot!",
                    tag = "CLUTCH_MOMENT",
                    likes_count = 64,
                    is_pinned = false,
                    created_at = now - 32 * hourMs
                ),
                TournamentMediaEntity(
                    id = "med_ff_solo_01",
                    tournament_id = "t_ff_solo_clash",
                    uploader_id = "user_me",
                    uploader_name = "Md Yeasin Arafat Hossain (Admin)",
                    media_type = "PHOTO",
                    media_url = "freefire_logo",
                    caption = "🥇 1st Place Podium: Yeasin Arafat holding the Solo Champion Crest!",
                    tag = "PODIUM",
                    likes_count = 95,
                    is_pinned = true,
                    created_at = now - 46 * hourMs
                )
            )
            db.tournamentMediaDao().insertMedias(mediaList)

            // Seed Feature 6: Referral & Invites
            val myReferralStats = UserReferralStatsEntity(
                user_id = "user_me",
                referral_code = "YEASIN777",
                total_invites = 6,
                successful_invites = 5,
                total_earnings = 250.0,
                claimed_earnings = 150.0,
                tier_level = "SILVER",
                created_at = now - 14 * 86400000L
            )
            db.referralDao().insertReferralStats(myReferralStats)

            val referralInvites = listOf(
                ReferralInviteEntity(
                    id = "ref_01",
                    inviter_id = "user_me",
                    invitee_id = "user_siam",
                    invitee_name = "Siam Chowdhury",
                    referral_code = "YEASIN777",
                    status = "REWARDED",
                    reward_amount = 50.0,
                    reward_diamonds = 20,
                    created_at = now - 10 * 86400000L,
                    rewarded_at = now - 9 * 86400000L
                ),
                ReferralInviteEntity(
                    id = "ref_02",
                    inviter_id = "user_me",
                    invitee_id = "user_tanvir",
                    invitee_name = "Tanvir Hasan",
                    referral_code = "YEASIN777",
                    status = "REWARDED",
                    reward_amount = 50.0,
                    reward_diamonds = 20,
                    created_at = now - 7 * 86400000L,
                    rewarded_at = now - 6 * 86400000L
                ),
                ReferralInviteEntity(
                    id = "ref_03",
                    inviter_id = "user_me",
                    invitee_id = "user_rahim",
                    invitee_name = "Rahim Gaming",
                    referral_code = "YEASIN777",
                    status = "REWARDED",
                    reward_amount = 50.0,
                    reward_diamonds = 20,
                    created_at = now - 5 * 86400000L,
                    rewarded_at = now - 4 * 86400000L
                ),
                ReferralInviteEntity(
                    id = "ref_04",
                    inviter_id = "user_me",
                    invitee_id = "user_player4",
                    invitee_name = "Karim Ahmed",
                    referral_code = "YEASIN777",
                    status = "COMPLETED",
                    reward_amount = 50.0,
                    reward_diamonds = 20,
                    created_at = now - 2 * 86400000L,
                    rewarded_at = now - 1 * 86400000L
                ),
                ReferralInviteEntity(
                    id = "ref_05",
                    inviter_id = "user_me",
                    invitee_id = "user_player5",
                    invitee_name = "Nafis Iqbal",
                    referral_code = "YEASIN777",
                    status = "COMPLETED",
                    reward_amount = 50.0,
                    reward_diamonds = 20,
                    created_at = now - 18 * hourMs,
                    rewarded_at = now - 12 * hourMs
                )
            )
            referralInvites.forEach { db.referralDao().insertReferralInvite(it) }

            // Seed Feature 7: Daily Missions & Streaks
            val defaultMissions = listOf(
                DailyMissionEntity(
                    id = "ms_checkin",
                    title = "Daily Check-In",
                    description = "Log in to GameArena BD and claim your daily battle pass points",
                    mission_type = "CHECK_IN",
                    target_count = 1,
                    reward_xp = 40,
                    reward_coins = 5.0,
                    reward_diamonds = 2,
                    icon_type = "STAR",
                    order_index = 1
                ),
                DailyMissionEntity(
                    id = "ms_play_match",
                    title = "Battlefield Warrior",
                    description = "Participate in or complete 1 tournament battle room",
                    mission_type = "PLAY_MATCH",
                    target_count = 1,
                    reward_xp = 120,
                    reward_coins = 20.0,
                    reward_diamonds = 5,
                    icon_type = "SWORD",
                    order_index = 2
                ),
                DailyMissionEntity(
                    id = "ms_share_tourney",
                    title = "Esports Ambassador",
                    description = "Share any active tournament lobby link with your squad",
                    mission_type = "SHARE_APP",
                    target_count = 1,
                    reward_xp = 60,
                    reward_coins = 10.0,
                    reward_diamonds = 3,
                    icon_type = "SHARE",
                    order_index = 3
                ),
                DailyMissionEntity(
                    id = "ms_visit_shop",
                    title = "Armory Inspector",
                    description = "Browse the GameArena Shop gaming gear or currency top-ups",
                    mission_type = "VISIT_SHOP",
                    target_count = 1,
                    reward_xp = 35,
                    reward_coins = 5.0,
                    reward_diamonds = 2,
                    icon_type = "CART",
                    order_index = 4
                ),
                DailyMissionEntity(
                    id = "ms_like_highlight",
                    title = "Highlight Cheers",
                    description = "Like 1 clutch moment or podium photo in Tournament Media",
                    mission_type = "LIKE_MEDIA",
                    target_count = 1,
                    reward_xp = 45,
                    reward_coins = 8.0,
                    reward_diamonds = 2,
                    icon_type = "CAMERA",
                    order_index = 5
                )
            )
            db.dailyMissionDao().insertMissions(defaultMissions)

            val myStreak = DailyStreakEntity(
                user_id = "user_me",
                current_streak = 5,
                highest_streak = 14,
                last_check_in_date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(now)),
                last_claim_date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(now - 86400000L)),
                total_check_ins = 28,
                streak_freeze_count = 2,
                updated_at = now
            )
            db.dailyMissionDao().insertDailyStreak(myStreak)

            // Seed Feature 8: Live Streams & Match VODs
            val liveStreamsList = listOf(
                LiveStreamEntity(
                    id = "live_ff_01",
                    tournament_id = "t_ff_dhaka",
                    title = "🔴 Free Fire BD Championship — Grand Finals Map 4 Bermuda",
                    game_name = "Free Fire",
                    stream_url = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                    stream_type = "LIVE",
                    status = "LIVE",
                    caster_name = "Caster Tanvir & Yeasin BD",
                    viewer_count = 1450,
                    thumbnail_url = "freefire_logo",
                    likes_count = 320,
                    is_featured = true,
                    duration_mins = 90,
                    scheduled_start = now - 20 * 60_000L,
                    created_at = now - 30 * 60_000L
                ),
                LiveStreamEntity(
                    id = "live_pubg_01",
                    tournament_id = "t_pubg_dhaka",
                    title = "🔥 PUBG Mobile Dhaka Pro League — Erangel Squad Showdown",
                    game_name = "PUBG Mobile",
                    stream_url = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                    stream_type = "LIVE",
                    status = "LIVE",
                    caster_name = "Official Arena Caster Desk",
                    viewer_count = 890,
                    thumbnail_url = "pubg_logo",
                    likes_count = 195,
                    is_featured = false,
                    duration_mins = 60,
                    scheduled_start = now - 45 * 60_000L,
                    created_at = now - 50 * 60_000L
                ),
                LiveStreamEntity(
                    id = "vod_mlbb_01",
                    tournament_id = "t_mlbb_inv",
                    title = "🎬 MLBB Bangladesh Invitational Finals — Best of 5 Epic Highlights",
                    game_name = "Mobile Legends",
                    stream_url = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                    stream_type = "HIGHLIGHT_VOD",
                    status = "ENDED",
                    caster_name = "Apex Esports Stream",
                    viewer_count = 4200,
                    thumbnail_url = "mlbb_logo",
                    likes_count = 460,
                    is_featured = true,
                    duration_mins = 42,
                    scheduled_start = now - 2 * 86400000L,
                    created_at = now - 2 * 86400000L
                ),
                LiveStreamEntity(
                    id = "vod_ff_clutch",
                    tournament_id = "t_ff_solo_clash",
                    title = "⚡ Top 10 Insane Clutch Moments — Free Fire Solo Clash BD 2026",
                    game_name = "Free Fire",
                    stream_url = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                    stream_type = "HIGHLIGHT_VOD",
                    status = "ENDED",
                    caster_name = "GameArena Highlights Studio",
                    viewer_count = 6800,
                    thumbnail_url = "freefire_logo",
                    likes_count = 810,
                    is_featured = false,
                    duration_mins = 18,
                    scheduled_start = now - 3 * 86400000L,
                    created_at = now - 3 * 86400000L
                )
            )
            db.liveStreamDao().insertStreams(liveStreamsList)

            val streamChatSeed = listOf(
                LiveStreamMessageEntity(
                    id = "msg_01",
                    stream_id = "live_ff_01",
                    user_id = "user_siam",
                    user_name = "Siam Chowdhury",
                    message = "Dhaka Vipers rotation is insane this round! 🔥",
                    badge = "PRO",
                    created_at = now - 15 * 60_000L
                ),
                LiveStreamMessageEntity(
                    id = "msg_02",
                    stream_id = "live_ff_01",
                    user_id = "user_rahim",
                    user_name = "Rahim Gaming",
                    message = "That AWM headshot through the smoke was clutch 🎯",
                    badge = "MVP",
                    created_at = now - 10 * 60_000L
                ),
                LiveStreamMessageEntity(
                    id = "msg_03",
                    stream_id = "live_ff_01",
                    user_id = "user_me",
                    user_name = "Md Yeasin Arafat Hossain",
                    message = "Welcome everyone to GameArena BD Official Stream! Room credentials have been verified.",
                    is_caster = true,
                    badge = "VIP",
                    created_at = now - 5 * 60_000L
                )
            )
            db.liveStreamDao().insertStreamMessages(streamChatSeed)

            // Seed Feature 9: Player Follows
            val followsSeed = listOf(
                PlayerFollowEntity(id = "fl_01", follower_id = "user_me", following_id = "user_siam", created_at = now - 5 * 86400000L),
                PlayerFollowEntity(id = "fl_02", follower_id = "user_me", following_id = "user_rahim", created_at = now - 4 * 86400000L),
                PlayerFollowEntity(id = "fl_03", follower_id = "user_tanvir", following_id = "user_me", created_at = now - 3 * 86400000L),
                PlayerFollowEntity(id = "fl_04", follower_id = "user_siam", following_id = "user_me", created_at = now - 2 * 86400000L),
                PlayerFollowEntity(id = "fl_05", follower_id = "user_rahim", following_id = "user_me", created_at = now - 1 * 86400000L)
            )
            followsSeed.forEach { db.playerFollowDao().insertFollow(it) }

            // Seed Feature 10: Tournament Reminders
            val remindersSeed = listOf(
                TournamentReminderEntity(
                    id = "rem_01",
                    user_id = "user_me",
                    tournament_id = "t_ff_dhaka",
                    tournament_title = "Free Fire Bermuda Championship 2026",
                    game_name = "Free Fire",
                    reminder_type = "CHECK_IN_START",
                    scheduled_time = now + 45 * 60_000L,
                    is_enabled = true,
                    created_at = now
                ),
                TournamentReminderEntity(
                    id = "rem_02",
                    user_id = "user_me",
                    tournament_id = "t_pubg_dhaka",
                    tournament_title = "PUBG Mobile Dhaka Pro League",
                    game_name = "PUBG Mobile",
                    reminder_type = "MATCH_START",
                    scheduled_time = now + 120 * 60_000L,
                    is_enabled = true,
                    created_at = now
                )
            )
            remindersSeed.forEach { db.tournamentReminderDao().insertReminder(it) }

            // Seed Feature 11: Support Ticket Chat Messages
            val ticketMessagesSeed = listOf(
                TicketMessageEntity(
                    id = "tm_01",
                    ticket_id = "ticket-001",
                    sender_id = "user_siam",
                    sender_name = "Siam Chowdhury",
                    sender_role = "user",
                    message = "Hi Admin, I completed my bKash deposit of ৳500 for the tournament entry fee but my wallet balance hasn't updated yet. TrxID is 9K8L7M6N5P.",
                    created_at = now - 2 * hourMs
                ),
                TicketMessageEntity(
                    id = "tm_02",
                    ticket_id = "ticket-001",
                    sender_id = "user_me",
                    sender_name = "Md Yeasin Arafat Hossain",
                    sender_role = "admin",
                    message = "Hello Siam, thank you for reaching out! We verified your bKash transaction 9K8L7M6N5P. Your wallet balance has been manually credited with ৳500 + ৳25 deposit bonus. Good luck in your match!",
                    created_at = now - 1 * hourMs
                ),
                TicketMessageEntity(
                    id = "tm_03",
                    ticket_id = "ticket-001",
                    sender_id = "user_siam",
                    sender_name = "Siam Chowdhury",
                    sender_role = "user",
                    message = "Received! Thanks a lot for the quick support 🙌",
                    created_at = now - 30 * 60_000L
                )
            )
            db.ticketMessageDao().insertTicketMessages(ticketMessagesSeed)

            // Seed Feature 12: News & Gaming Updates
            val newsArticlesList = listOf(
                NewsArticleEntity(
                    id = "news_01",
                    title = "Free Fire OB45 Esports Season 2026: Prize Pool & Rule Updates",
                    subtitle = "Everything you need to know about the upcoming tournament roadmap across Bangladesh.",
                    content = """GameArena BD is excited to officially announce the Free Fire OB45 Esports Summer Championship! 

With an expanded total prize pool of ৳250,000, players across Dhaka, Chittagong, Sylhet, and Rajshahi can compete in official Squad and Solo brackets.

Key Highlights:
• All matches will feature automated anti-cheat spectator telemetry.
• Room IDs and Passwords will unlock 15 minutes before match start directly inside the GameArena Lobby.
• Top 3 squads from each regional tier qualify for the National LAN Finals at the Dhaka Esports Stadium.
• Instant bKash & Nagad withdrawal guarantees for all tournament winners within 15 minutes of result verification.

Make sure your squad members are verified and registered in the Clan Hub to secure your tier placement!""",
                    category = "ESPORTS",
                    author_name = "Yeasin Arafat (Head of Esports)",
                    author_id = "user_me",
                    cover_image_url = "freefire_logo",
                    game_tag = "Free Fire",
                    is_pinned = true,
                    is_published = true,
                    views_count = 3420,
                    likes_count = 285,
                    read_time_mins = 4,
                    created_at = now - 2 * 86400000L,
                    updated_at = now - 2 * 86400000L
                ),
                NewsArticleEntity(
                    id = "news_02",
                    title = "GameArena BD v2.0 Released: Daily Missions, Streaks & Referral Rewards",
                    subtitle = "Earn free wallet cash and diamonds every day by completing daily missions and inviting squad mates.",
                    content = """We are proud to introduce our biggest platform update yet! 

What's New in v2.0:
1. Referral System: Invite your friends and earn ৳50 + 20 Diamonds for every active player who joins using your code.
2. Daily Missions & Login Streaks: Complete daily tactical objectives to level up your player battle pass and earn XP.
3. Tournament Live Stream Hub: Watch matches live with real-time community chat and highlights.
4. Player Follow & Public Profiles: Follow your favorite pro players and inspect their match history, stats, and achievements.
5. In-App Match Reminders: Never miss a check-in window or room password unlock with automated push reminders.
6. Support Ticket Live Chat: Get real-time instant support from verified GameArena referees and staff.

Update your app now and claim your Day 1 login rewards in the Daily Missions tab!""",
                    category = "ANNOUNCEMENT",
                    author_name = "GameArena Development Team",
                    author_id = "user_me",
                    cover_image_url = "pubg_logo",
                    game_tag = "General",
                    is_pinned = true,
                    is_published = true,
                    views_count = 5120,
                    likes_count = 490,
                    read_time_mins = 3,
                    created_at = now - 1 * 86400000L,
                    updated_at = now - 1 * 86400000L
                ),
                NewsArticleEntity(
                    id = "news_03",
                    title = "PUBG Mobile Dhaka Pro League Season 4 Schedule Announced",
                    subtitle = "64 Squads, 4 Maps, One Champion. Battle starts this Friday on Erangel & Miramar.",
                    content = """Registration for the PUBG Mobile Dhaka Pro League Season 4 is now officially open!

Tournament Format:
• Group Stage: 4 Groups of 16 Squads competing over 6 match days.
• Maps: Erangel (Matches 1 & 2), Miramar (Match 3), Sanhok (Match 4).
• Point System: Official PMGC 10-point scale per placement + 1 point per confirmed elimination.

Admin Rules:
All team captains must complete check-in 20 minutes prior to room launch. Unregistered substitutes will not be permitted in custom rooms.

Prizes:
🥇 1st Place: ৳40,000 + Champion Trophy
🥈 2nd Place: ৳20,000
🥉 3rd Place: ৳10,000
🎖️ MVP of the Tournament: ৳5,000 + Golden AWM Badge.""",
                    category = "TOURNAMENTS",
                    author_name = "Rahim Gaming (Tournament Director)",
                    author_id = "user_rahim",
                    cover_image_url = "pubg_logo",
                    game_tag = "PUBG Mobile",
                    is_pinned = false,
                    is_published = true,
                    views_count = 2190,
                    likes_count = 175,
                    read_time_mins = 3,
                    created_at = now - 12 * hourMs,
                    updated_at = now - 12 * hourMs
                ),
                NewsArticleEntity(
                    id = "news_04",
                    title = "Community Spotlight: Top 5 Clutch Plays of the Week",
                    subtitle = "Check out the most incredible 1v4 wipes, sniper headshots, and base steals submitted by players.",
                    content = """This week saw some of the most jaw-dropping gameplay in GameArena BD history!

Play of the Week #1:
Dhaka Vipers player @SiamChowdhury clutching a 1v3 squad wipe with just 12 HP remaining in Zone 5 to secure the Bermuda Victory!

Play of the Week #2:
Apex Bengal pulling off a 5-man Lord steal in MLBB Invitational Game 3, reversing a 10k gold deficit in under 45 seconds!

Have an epic match clip? Upload it directly using the Tournament Media & Camera tab on any tournament profile for a chance to be featured on the official stream and win 100 Diamonds!""",
                    category = "COMMUNITY",
                    author_name = "Community Moderator Desk",
                    author_id = "user_me",
                    cover_image_url = "mlbb_logo",
                    game_tag = "Community",
                    is_pinned = false,
                    is_published = true,
                    views_count = 1840,
                    likes_count = 210,
                    read_time_mins = 2,
                    created_at = now - 6 * hourMs,
                    updated_at = now - 6 * hourMs
                )
            )
            db.newsArticleDao().insertArticles(newsArticlesList)
            db.newsArticleDao().insertLike(NewsLikeEntity(id = "nlike_01", article_id = "news_01", user_id = "user_me"))
            db.newsArticleDao().insertLike(NewsLikeEntity(id = "nlike_02", article_id = "news_02", user_id = "user_me"))
            db.newsArticleDao().insertBookmark(NewsBookmarkEntity(id = "nbm_01", article_id = "news_01", user_id = "user_me"))

            } catch (e: Exception) {
                android.util.Log.e("GameArenaDatabase", "Error initializing demo data: ${e.message}", e)
            }
            }
        }
    }
}
