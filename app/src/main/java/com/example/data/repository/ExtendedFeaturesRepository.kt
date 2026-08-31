package com.example.data.repository

import com.example.data.database.GameArenaDatabase
import com.example.data.model.DailyMissionEntity
import com.example.data.model.DailyStreakEntity
import com.example.data.model.LiveStreamEntity
import com.example.data.model.LiveStreamMessageEntity
import com.example.data.model.NewsArticleEntity
import com.example.data.model.NewsBookmarkEntity
import com.example.data.model.NewsLikeEntity
import com.example.data.model.PlayerFollowEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.ReferralInviteEntity
import com.example.data.model.SupportTicketEntity
import com.example.data.model.TicketMessageEntity
import com.example.data.model.TournamentReminderEntity
import com.example.data.model.UserDailyMissionEntity
import com.example.data.model.UserReferralStatsEntity
import com.example.data.model.WalletTransactionEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class ExtendedFeaturesRepository(private val database: GameArenaDatabase) {

    private val referralDao = database.referralDao()
    private val dailyMissionDao = database.dailyMissionDao()
    private val liveStreamDao = database.liveStreamDao()
    private val playerFollowDao = database.playerFollowDao()
    private val tournamentReminderDao = database.tournamentReminderDao()
    private val ticketMessageDao = database.ticketMessageDao()
    private val newsArticleDao = database.newsArticleDao()
    private val walletDao = database.walletDao()
    private val walletTxDao = database.walletTransactionDao()
    private val userProgressDao = database.userProgressDao()
    private val supportTicketDao = database.supportTicketDao()

    private fun getTodayDateKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    suspend fun getProfileById(userId: String): com.example.data.model.ProfileEntity? = database.profileDao().getProfileByIdDirect(userId)
    suspend fun getAllProfiles(): List<com.example.data.model.ProfileEntity> = database.profileDao().getAllProfilesDirect()
    suspend fun getTicketById(ticketId: String): SupportTicketEntity? = supportTicketDao.getAllTicketsDirect().find { it.id == ticketId }

    private suspend fun creditUserWallet(userId: String, amount: Double, type: String, description: String) {
        val wallet = walletDao.getWalletForUserDirect(userId) ?: return
        val before = wallet.balance
        val after = before + amount
        walletDao.adjustBalance(wallet.id, amount)
        walletTxDao.insertTransaction(
            WalletTransactionEntity(
                id = "wtx_" + UUID.randomUUID().toString().take(10),
                wallet_id = wallet.id,
                user_id = userId,
                type = type,
                amount = amount,
                balance_before = before,
                balance_after = after,
                idempotency_key = "idemp_" + UUID.randomUUID().toString().take(12),
                reference_id = "ref_" + UUID.randomUUID().toString().take(8),
                status = "SUCCESSFUL",
                description = description
            )
        )
    }

    // =========================================================================
    // 6. REFERRAL & INVITE SYSTEM
    // =========================================================================

    fun getUserReferralStats(userId: String): Flow<UserReferralStatsEntity?> {
        return referralDao.getUserReferralStats(userId)
    }

    fun getInvitesForUser(inviterId: String): Flow<List<ReferralInviteEntity>> {
        return referralDao.getInvitesForUser(inviterId)
    }

    suspend fun getOrCreateReferralStats(userId: String, username: String): UserReferralStatsEntity {
        val existing = referralDao.getUserReferralStatsDirect(userId)
        if (existing != null) return existing

        val generatedCode = username.take(6).uppercase(Locale.US) + (100..999).random()
        val newStats = UserReferralStatsEntity(
            user_id = userId,
            referral_code = generatedCode,
            total_invites = 0,
            successful_invites = 0,
            total_earnings = 0.0,
            claimed_earnings = 0.0,
            tier_level = "BRONZE"
        )
        referralDao.insertReferralStats(newStats)
        return newStats
    }

    suspend fun redeemReferralCode(
        currentUserId: String,
        currentUserName: String,
        code: String
    ): Result<String> {
        val cleanCode = code.trim().uppercase(Locale.US)
        if (cleanCode.isBlank()) {
            return Result.failure(Exception("Please enter a valid referral code"))
        }

        val myStats = referralDao.getUserReferralStatsDirect(currentUserId)
        if (myStats != null && myStats.referral_code.equals(cleanCode, ignoreCase = true)) {
            return Result.failure(Exception("You cannot use your own referral code!"))
        }

        val existingInvite = referralDao.getInviteByInvitee(currentUserId)
        if (existingInvite != null) {
            return Result.failure(Exception("You have already redeemed a referral code before!"))
        }

        val inviterStats = referralDao.getReferralStatsByCode(cleanCode)
            ?: return Result.failure(Exception("Referral code '$cleanCode' not found. Please verify with your friend."))

        val rewardCash = 50.0
        val rewardDiamonds = 20

        // Create invite record
        val inviteRecord = ReferralInviteEntity(
            id = UUID.randomUUID().toString(),
            inviter_id = inviterStats.user_id,
            invitee_id = currentUserId,
            invitee_name = currentUserName,
            referral_code = cleanCode,
            status = "COMPLETED",
            reward_amount = rewardCash,
            reward_diamonds = rewardDiamonds,
            created_at = System.currentTimeMillis(),
            rewarded_at = System.currentTimeMillis()
        )
        referralDao.insertReferralInvite(inviteRecord)

        // Update inviter stats
        val newTotalInvites = inviterStats.total_invites + 1
        val newSuccessInvites = inviterStats.successful_invites + 1
        val newTotalEarnings = inviterStats.total_earnings + rewardCash
        val newTier = when {
            newSuccessInvites >= 25 -> "DIAMOND"
            newSuccessInvites >= 10 -> "GOLD"
            newSuccessInvites >= 4 -> "SILVER"
            else -> "BRONZE"
        }
        referralDao.updateReferralStats(
            inviterStats.copy(
                total_invites = newTotalInvites,
                successful_invites = newSuccessInvites,
                total_earnings = newTotalEarnings,
                tier_level = newTier
            )
        )

        // Credit inviter wallet
        creditUserWallet(
            userId = inviterStats.user_id,
            amount = rewardCash,
            type = "REFERRAL_BONUS",
            description = "Friend Referral Bonus: $currentUserName joined with code $cleanCode"
        )

        // Credit current user welcome bonus
        creditUserWallet(
            userId = currentUserId,
            amount = 25.0,
            type = "REFERRAL_WELCOME_BONUS",
            description = "Welcome Bonus: Redeemed referral code $cleanCode (+৳25)"
        )

        return Result.success("Referral code redeemed! ৳25 Welcome Bonus added to your wallet, and your friend received ৳50!")
    }

    suspend fun claimAllReferralRewards(userId: String): Result<Double> {
        val stats = referralDao.getUserReferralStatsDirect(userId)
            ?: return Result.failure(Exception("No referral stats found"))
        val pending = stats.pending_rewards
        if (pending <= 0) {
            return Result.failure(Exception("No pending referral rewards to claim"))
        }

        referralDao.claimAllPendingRewards(userId)
        creditUserWallet(
            userId = userId,
            amount = pending,
            type = "REFERRAL_CLAIM",
            description = "Claimed Referral Milestone Rewards: ৳$pending"
        )
        return Result.success(pending)
    }

    // =========================================================================
    // 7. DAILY MISSIONS & REWARDS
    // =========================================================================

    fun getActiveMissions(): Flow<List<DailyMissionEntity>> {
        return dailyMissionDao.getAllActiveMissions()
    }

    fun getUserMissionsToday(userId: String): Flow<List<UserDailyMissionEntity>> {
        return dailyMissionDao.getUserMissionsForDate(userId, getTodayDateKey())
    }

    fun getDailyStreak(userId: String): Flow<DailyStreakEntity?> {
        return dailyMissionDao.getDailyStreak(userId)
    }

    suspend fun claimDailyCheckIn(userId: String): Result<Pair<Int, Long>> {
        val today = getTodayDateKey()
        val streak = dailyMissionDao.getDailyStreakDirect(userId) ?: DailyStreakEntity(user_id = userId)

        if (streak.last_claim_date == today) {
            return Result.failure(Exception("Daily check-in reward already claimed today! Come back tomorrow."))
        }

        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86400000L))
        val isConsecutive = streak.last_check_in_date == yesterday
        val newStreakCount = if (isConsecutive) streak.current_streak + 1 else 1
        val newHighest = maxOf(newStreakCount, streak.highest_streak)

        val updatedStreak = streak.copy(
            current_streak = newStreakCount,
            highest_streak = newHighest,
            last_check_in_date = today,
            last_claim_date = today,
            total_check_ins = streak.total_check_ins + 1,
            updated_at = System.currentTimeMillis()
        )
        dailyMissionDao.insertDailyStreak(updatedStreak)

        // Award Streak XP & Coins
        val streakMultiplier = (newStreakCount.coerceAtMost(7))
        val bonusXp = 30L * streakMultiplier
        val bonusCoins = 5.0 * streakMultiplier

        userProgressDao.addXp(userId, bonusXp)
        creditUserWallet(
            userId = userId,
            amount = bonusCoins,
            type = "DAILY_CHECKIN",
            description = "Day $newStreakCount Streak Check-in Reward (+${bonusXp} XP, +৳$bonusCoins)"
        )

        // Auto complete CHECK_IN daily mission if present
        trackMissionProgress(userId, "CHECK_IN", 1)

        return Result.success(Pair(newStreakCount, bonusXp))
    }

    suspend fun trackMissionProgress(userId: String, missionType: String, amount: Int = 1): Result<Boolean> {
        val today = getTodayDateKey()
        val allMissions = dailyMissionDao.getAllActiveMissionsDirect()
        val targetMissions = allMissions.filter { it.mission_type == missionType }

        for (mission in targetMissions) {
            var userMission = dailyMissionDao.getUserMission(userId, mission.id, today)
            if (userMission == null) {
                userMission = UserDailyMissionEntity(
                    id = UUID.randomUUID().toString(),
                    user_id = userId,
                    mission_id = mission.id,
                    date_key = today,
                    current_progress = 0,
                    is_completed = false,
                    is_claimed = false
                )
            }
            if (!userMission.is_completed) {
                val newProgress = (userMission.current_progress + amount).coerceAtMost(mission.target_count)
                val completed = newProgress >= mission.target_count
                val updated = userMission.copy(
                    current_progress = newProgress,
                    is_completed = completed,
                    completed_at = if (completed) System.currentTimeMillis() else null
                )
                dailyMissionDao.insertUserMission(updated)
            }
        }
        return Result.success(true)
    }

    suspend fun claimMissionReward(userId: String, missionId: String): Result<Pair<Long, Double>> {
        val today = getTodayDateKey()
        val userMission = dailyMissionDao.getUserMission(userId, missionId, today)
            ?: return Result.failure(Exception("Mission not started yet"))

        if (!userMission.is_completed) {
            return Result.failure(Exception("Mission requirements not completed yet"))
        }
        if (userMission.is_claimed) {
            return Result.failure(Exception("Reward already claimed"))
        }

        val allMissions = dailyMissionDao.getAllActiveMissionsDirect()
        val mission = allMissions.find { it.id == missionId }
            ?: return Result.failure(Exception("Mission definition not found"))

        val updated = userMission.copy(
            is_claimed = true,
            claimed_at = System.currentTimeMillis()
        )
        dailyMissionDao.updateUserMission(updated)

        userProgressDao.addXp(userId, mission.reward_xp)
        if (mission.reward_coins > 0) {
            creditUserWallet(
                userId = userId,
                amount = mission.reward_coins,
                type = "MISSION_REWARD",
                description = "Daily Mission Completed: ${mission.title}"
            )
        }
        return Result.success(Pair(mission.reward_xp, mission.reward_coins))
    }

    // =========================================================================
    // 8. LIVE STREAM & HIGHLIGHTS
    // =========================================================================

    fun getAllStreams(): Flow<List<LiveStreamEntity>> {
        return liveStreamDao.getAllStreams()
    }

    fun getActiveLiveStreams(): Flow<List<LiveStreamEntity>> {
        return liveStreamDao.getActiveLiveStreams()
    }

    fun getMatchHighlights(): Flow<List<LiveStreamEntity>> {
        return liveStreamDao.getMatchHighlights()
    }

    fun getStreamById(streamId: String): Flow<LiveStreamEntity?> {
        return liveStreamDao.getStreamById(streamId)
    }

    fun getStreamMessages(streamId: String): Flow<List<LiveStreamMessageEntity>> {
        return liveStreamDao.getStreamMessages(streamId)
    }

    suspend fun sendStreamMessage(
        streamId: String,
        userId: String,
        userName: String,
        message: String,
        isCaster: Boolean = false,
        badge: String? = null
    ): Result<Unit> {
        val cleanMsg = message.trim()
        if (cleanMsg.isBlank()) return Result.failure(Exception("Message cannot be empty"))

        val msgEntity = LiveStreamMessageEntity(
            stream_id = streamId,
            user_id = userId,
            user_name = userName,
            message = cleanMsg,
            is_caster = isCaster,
            badge = badge,
            created_at = System.currentTimeMillis()
        )
        liveStreamDao.insertStreamMessage(msgEntity)
        return Result.success(Unit)
    }

    suspend fun saveStream(stream: LiveStreamEntity): Result<Unit> {
        liveStreamDao.insertStream(stream)
        return Result.success(Unit)
    }

    suspend fun deleteStream(streamId: String): Result<Unit> {
        liveStreamDao.deleteStream(streamId)
        return Result.success(Unit)
    }

    suspend fun likeStream(streamId: String): Result<Unit> {
        liveStreamDao.likeStream(streamId)
        return Result.success(Unit)
    }

    // =========================================================================
    // 9. PLAYER FOLLOW
    // =========================================================================

    fun isFollowing(followerId: String, followingId: String): Flow<Boolean> {
        return playerFollowDao.isFollowing(followerId, followingId)
    }

    fun getFollowerCount(userId: String): Flow<Int> {
        return playerFollowDao.getFollowerCount(userId)
    }

    fun getFollowingCount(userId: String): Flow<Int> {
        return playerFollowDao.getFollowingCount(userId)
    }

    fun getFollowingList(userId: String): Flow<List<PlayerFollowEntity>> {
        return playerFollowDao.getFollowingList(userId)
    }

    fun getFollowersList(userId: String): Flow<List<PlayerFollowEntity>> {
        return playerFollowDao.getFollowersList(userId)
    }

    suspend fun toggleFollowPlayer(followerId: String, followingId: String): Result<Boolean> {
        if (followerId == followingId) {
            return Result.failure(Exception("You cannot follow yourself"))
        }

        val isAlreadyFollowing = playerFollowDao.isFollowingDirect(followerId, followingId)
        return if (isAlreadyFollowing) {
            playerFollowDao.deleteFollow(followerId, followingId)
            Result.success(false)
        } else {
            val follow = PlayerFollowEntity(
                id = UUID.randomUUID().toString(),
                follower_id = followerId,
                following_id = followingId,
                created_at = System.currentTimeMillis()
            )
            playerFollowDao.insertFollow(follow)
            Result.success(true)
        }
    }

    // =========================================================================
    // 10. TOURNAMENT REMINDER SYSTEM
    // =========================================================================

    fun getUserReminders(userId: String): Flow<List<TournamentReminderEntity>> {
        return tournamentReminderDao.getUserReminders(userId)
    }

    fun getRemindersForTournament(userId: String, tournamentId: String): Flow<List<TournamentReminderEntity>> {
        return tournamentReminderDao.getRemindersForTournament(userId, tournamentId)
    }

    suspend fun toggleTournamentReminder(
        userId: String,
        tournamentId: String,
        tournamentTitle: String,
        gameName: String,
        reminderType: String,
        scheduledTime: Long
    ): Result<Boolean> {
        val existing = tournamentReminderDao.getReminderDirect(userId, tournamentId, reminderType)
        return if (existing != null) {
            tournamentReminderDao.deleteReminder(existing.id)
            Result.success(false)
        } else {
            val reminder = TournamentReminderEntity(
                id = UUID.randomUUID().toString(),
                user_id = userId,
                tournament_id = tournamentId,
                tournament_title = tournamentTitle,
                game_name = gameName,
                reminder_type = reminderType,
                scheduled_time = scheduledTime,
                is_enabled = true,
                created_at = System.currentTimeMillis()
            )
            tournamentReminderDao.insertReminder(reminder)
            Result.success(true)
        }
    }

    suspend fun deleteReminder(reminderId: String): Result<Unit> {
        tournamentReminderDao.deleteReminder(reminderId)
        return Result.success(Unit)
    }

    // =========================================================================
    // 11. SUPPORT TICKET CHAT
    // =========================================================================

    fun getTicketMessages(ticketId: String): Flow<List<TicketMessageEntity>> {
        return ticketMessageDao.getMessagesForTicket(ticketId)
    }

    suspend fun sendTicketMessage(
        ticketId: String,
        senderId: String,
        senderName: String,
        senderRole: String,
        message: String,
        attachmentUrl: String? = null
    ): Result<Unit> {
        val cleanMsg = message.trim()
        if (cleanMsg.isBlank()) return Result.failure(Exception("Message cannot be empty"))

        val msg = TicketMessageEntity(
            id = UUID.randomUUID().toString(),
            ticket_id = ticketId,
            sender_id = senderId,
            sender_name = senderName,
            sender_role = senderRole,
            message = cleanMsg,
            attachment_url = attachmentUrl,
            created_at = System.currentTimeMillis()
        )
        ticketMessageDao.insertTicketMessage(msg)

        // Touch ticket updated_at and update status if admin replied
        if (senderRole.equals("admin", ignoreCase = true) || senderRole.equals("staff", ignoreCase = true)) {
            supportTicketDao.updateTicketStatus(ticketId, "IN_PROGRESS")
        }
        return Result.success(Unit)
    }

    suspend fun updateTicketStatus(ticketId: String, status: String): Result<Unit> {
        supportTicketDao.updateTicketStatus(ticketId, status)
        return Result.success(Unit)
    }

    // =========================================================================
    // 12. NEWS & GAMING UPDATES
    // =========================================================================

    fun getPublishedNews(): Flow<List<NewsArticleEntity>> {
        return newsArticleDao.getAllPublishedArticles()
    }

    fun getAllNewsAdmin(): Flow<List<NewsArticleEntity>> {
        return newsArticleDao.getAllArticlesAdmin()
    }

    fun getNewsByCategory(category: String): Flow<List<NewsArticleEntity>> {
        return newsArticleDao.getArticlesByCategory(category)
    }

    fun getNewsArticleById(articleId: String): Flow<NewsArticleEntity?> {
        return newsArticleDao.getArticleById(articleId)
    }

    fun getUserLikedArticleIds(userId: String): Flow<List<String>> {
        return newsArticleDao.getUserLikedArticleIds(userId)
    }

    fun getUserBookmarkedArticleIds(userId: String): Flow<List<String>> {
        return newsArticleDao.getUserBookmarkedArticleIds(userId)
    }

    suspend fun toggleLikeArticle(articleId: String, userId: String): Result<Boolean> {
        val isLiked = newsArticleDao.isArticleLikedByUser(articleId, userId)
        return if (isLiked) {
            newsArticleDao.deleteLike(articleId, userId)
            newsArticleDao.decrementLikes(articleId)
            Result.success(false)
        } else {
            newsArticleDao.insertLike(
                NewsLikeEntity(
                    id = UUID.randomUUID().toString(),
                    article_id = articleId,
                    user_id = userId
                )
            )
            newsArticleDao.incrementLikes(articleId)
            Result.success(true)
        }
    }

    suspend fun toggleBookmarkArticle(articleId: String, userId: String): Result<Boolean> {
        val isBookmarked = newsArticleDao.isArticleBookmarkedByUser(articleId, userId)
        return if (isBookmarked) {
            newsArticleDao.deleteBookmark(articleId, userId)
            Result.success(false)
        } else {
            newsArticleDao.insertBookmark(
                NewsBookmarkEntity(
                    id = UUID.randomUUID().toString(),
                    article_id = articleId,
                    user_id = userId
                )
            )
            Result.success(true)
        }
    }

    suspend fun recordArticleView(articleId: String): Result<Unit> {
        newsArticleDao.incrementViews(articleId)
        return Result.success(Unit)
    }

    suspend fun saveArticle(article: NewsArticleEntity): Result<Unit> {
        newsArticleDao.insertArticle(article)
        return Result.success(Unit)
    }

    suspend fun deleteArticle(articleId: String): Result<Unit> {
        newsArticleDao.deleteArticle(articleId)
        return Result.success(Unit)
    }
}
