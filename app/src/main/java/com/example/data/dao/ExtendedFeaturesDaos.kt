package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DailyMissionEntity
import com.example.data.model.DailyStreakEntity
import com.example.data.model.LiveStreamEntity
import com.example.data.model.LiveStreamMessageEntity
import com.example.data.model.NewsArticleEntity
import com.example.data.model.NewsBookmarkEntity
import com.example.data.model.NewsLikeEntity
import com.example.data.model.PlayerFollowEntity
import com.example.data.model.ReferralInviteEntity
import com.example.data.model.TicketMessageEntity
import com.example.data.model.TournamentReminderEntity
import com.example.data.model.UserDailyMissionEntity
import com.example.data.model.UserReferralStatsEntity
import kotlinx.coroutines.flow.Flow

// =========================================================================
// 6. REFERRAL & INVITE DAO
// =========================================================================

@Dao
interface ReferralDao {
    @Query("SELECT * FROM user_referral_stats WHERE user_id = :userId LIMIT 1")
    fun getUserReferralStats(userId: String): Flow<UserReferralStatsEntity?>

    @Query("SELECT * FROM user_referral_stats WHERE user_id = :userId LIMIT 1")
    suspend fun getUserReferralStatsDirect(userId: String): UserReferralStatsEntity?

    @Query("SELECT * FROM user_referral_stats WHERE UPPER(referral_code) = UPPER(:code) LIMIT 1")
    suspend fun getReferralStatsByCode(code: String): UserReferralStatsEntity?

    @Query("SELECT * FROM referral_invites WHERE inviter_id = :inviterId ORDER BY created_at DESC")
    fun getInvitesForUser(inviterId: String): Flow<List<ReferralInviteEntity>>

    @Query("SELECT * FROM referral_invites WHERE invitee_id = :inviteeId LIMIT 1")
    suspend fun getInviteByInvitee(inviteeId: String): ReferralInviteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferralStats(stats: UserReferralStatsEntity)

    @Update
    suspend fun updateReferralStats(stats: UserReferralStatsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferralInvite(invite: ReferralInviteEntity)

    @Update
    suspend fun updateReferralInvite(invite: ReferralInviteEntity)

    @Query("UPDATE user_referral_stats SET claimed_earnings = total_earnings WHERE user_id = :userId")
    suspend fun claimAllPendingRewards(userId: String)
}

// =========================================================================
// 7. DAILY MISSIONS & STREAKS DAO
// =========================================================================

@Dao
interface DailyMissionDao {
    @Query("SELECT * FROM daily_missions WHERE is_active = 1 ORDER BY order_index ASC")
    fun getAllActiveMissions(): Flow<List<DailyMissionEntity>>

    @Query("SELECT * FROM daily_missions WHERE is_active = 1 ORDER BY order_index ASC")
    suspend fun getAllActiveMissionsDirect(): List<DailyMissionEntity>

    @Query("SELECT * FROM user_daily_missions WHERE user_id = :userId AND date_key = :dateKey")
    fun getUserMissionsForDate(userId: String, dateKey: String): Flow<List<UserDailyMissionEntity>>

    @Query("SELECT * FROM user_daily_missions WHERE user_id = :userId AND mission_id = :missionId AND date_key = :dateKey LIMIT 1")
    suspend fun getUserMission(userId: String, missionId: String, dateKey: String): UserDailyMissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(missions: List<DailyMissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserMission(userMission: UserDailyMissionEntity)

    @Update
    suspend fun updateUserMission(userMission: UserDailyMissionEntity)

    @Query("SELECT * FROM daily_streaks WHERE user_id = :userId LIMIT 1")
    fun getDailyStreak(userId: String): Flow<DailyStreakEntity?>

    @Query("SELECT * FROM daily_streaks WHERE user_id = :userId LIMIT 1")
    suspend fun getDailyStreakDirect(userId: String): DailyStreakEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyStreak(streak: DailyStreakEntity)

    @Update
    suspend fun updateDailyStreak(streak: DailyStreakEntity)
}

// =========================================================================
// 8. LIVE STREAM & HIGHLIGHTS DAO
// =========================================================================

@Dao
interface LiveStreamDao {
    @Query("SELECT * FROM live_streams ORDER BY is_featured DESC, status = 'LIVE' DESC, created_at DESC")
    fun getAllStreams(): Flow<List<LiveStreamEntity>>

    @Query("SELECT * FROM live_streams WHERE status = 'LIVE' ORDER BY viewer_count DESC")
    fun getActiveLiveStreams(): Flow<List<LiveStreamEntity>>

    @Query("SELECT * FROM live_streams WHERE stream_type = 'HIGHLIGHT_VOD' ORDER BY created_at DESC")
    fun getMatchHighlights(): Flow<List<LiveStreamEntity>>

    @Query("SELECT * FROM live_streams WHERE id = :id LIMIT 1")
    fun getStreamById(id: String): Flow<LiveStreamEntity?>

    @Query("SELECT * FROM live_streams WHERE id = :id LIMIT 1")
    suspend fun getStreamByIdDirect(id: String): LiveStreamEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStream(stream: LiveStreamEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreams(streams: List<LiveStreamEntity>)

    @Update
    suspend fun updateStream(stream: LiveStreamEntity)

    @Query("DELETE FROM live_streams WHERE id = :id")
    suspend fun deleteStream(id: String)

    @Query("UPDATE live_streams SET likes_count = likes_count + 1 WHERE id = :id")
    suspend fun likeStream(id: String)

    @Query("SELECT * FROM live_stream_messages WHERE stream_id = :streamId ORDER BY created_at ASC")
    fun getStreamMessages(streamId: String): Flow<List<LiveStreamMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreamMessage(message: LiveStreamMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreamMessages(messages: List<LiveStreamMessageEntity>)
}

// =========================================================================
// 9. PLAYER FOLLOW DAO
// =========================================================================

@Dao
interface PlayerFollowDao {
    @Query("SELECT * FROM player_follows WHERE follower_id = :userId")
    fun getFollowingList(userId: String): Flow<List<PlayerFollowEntity>>

    @Query("SELECT * FROM player_follows WHERE following_id = :userId")
    fun getFollowersList(userId: String): Flow<List<PlayerFollowEntity>>

    @Query("SELECT COUNT(*) FROM player_follows WHERE following_id = :userId")
    fun getFollowerCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM player_follows WHERE follower_id = :userId")
    fun getFollowingCount(userId: String): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM player_follows WHERE follower_id = :followerId AND following_id = :followingId)")
    fun isFollowing(followerId: String, followingId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM player_follows WHERE follower_id = :followerId AND following_id = :followingId)")
    suspend fun isFollowingDirect(followerId: String, followingId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFollow(follow: PlayerFollowEntity)

    @Query("DELETE FROM player_follows WHERE follower_id = :followerId AND following_id = :followingId")
    suspend fun deleteFollow(followerId: String, followingId: String)
}

// =========================================================================
// 10. TOURNAMENT REMINDER DAO
// =========================================================================

@Dao
interface TournamentReminderDao {
    @Query("SELECT * FROM tournament_reminders WHERE user_id = :userId ORDER BY scheduled_time ASC")
    fun getUserReminders(userId: String): Flow<List<TournamentReminderEntity>>

    @Query("SELECT * FROM tournament_reminders WHERE user_id = :userId AND tournament_id = :tournamentId")
    fun getRemindersForTournament(userId: String, tournamentId: String): Flow<List<TournamentReminderEntity>>

    @Query("SELECT * FROM tournament_reminders WHERE user_id = :userId AND tournament_id = :tournamentId AND reminder_type = :type LIMIT 1")
    suspend fun getReminderDirect(userId: String, tournamentId: String, type: String): TournamentReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: TournamentReminderEntity)

    @Query("UPDATE tournament_reminders SET is_enabled = :enabled WHERE id = :id")
    suspend fun toggleReminder(id: String, enabled: Boolean)

    @Query("DELETE FROM tournament_reminders WHERE id = :id")
    suspend fun deleteReminder(id: String)

    @Query("DELETE FROM tournament_reminders WHERE user_id = :userId AND tournament_id = :tournamentId")
    suspend fun deleteTournamentReminders(userId: String, tournamentId: String)
}

// =========================================================================
// 11. SUPPORT TICKET CHAT MESSAGES DAO
// =========================================================================

@Dao
interface TicketMessageDao {
    @Query("SELECT * FROM ticket_messages WHERE ticket_id = :ticketId ORDER BY created_at ASC")
    fun getMessagesForTicket(ticketId: String): Flow<List<TicketMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicketMessage(message: TicketMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicketMessages(messages: List<TicketMessageEntity>)

    @Query("DELETE FROM ticket_messages WHERE ticket_id = :ticketId")
    suspend fun deleteMessagesForTicket(ticketId: String)
}

// =========================================================================
// 12. NEWS & GAMING UPDATES DAO
// =========================================================================

@Dao
interface NewsArticleDao {
    @Query("SELECT * FROM news_articles WHERE is_published = 1 ORDER BY is_pinned DESC, created_at DESC")
    fun getAllPublishedArticles(): Flow<List<NewsArticleEntity>>

    @Query("SELECT * FROM news_articles ORDER BY created_at DESC")
    fun getAllArticlesAdmin(): Flow<List<NewsArticleEntity>>

    @Query("SELECT * FROM news_articles WHERE is_published = 1 AND category = :category ORDER BY is_pinned DESC, created_at DESC")
    fun getArticlesByCategory(category: String): Flow<List<NewsArticleEntity>>

    @Query("SELECT * FROM news_articles WHERE id = :id LIMIT 1")
    fun getArticleById(id: String): Flow<NewsArticleEntity?>

    @Query("SELECT * FROM news_articles WHERE id = :id LIMIT 1")
    suspend fun getArticleByIdDirect(id: String): NewsArticleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: NewsArticleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<NewsArticleEntity>)

    @Update
    suspend fun updateArticle(article: NewsArticleEntity)

    @Query("DELETE FROM news_articles WHERE id = :id")
    suspend fun deleteArticle(id: String)

    @Query("UPDATE news_articles SET views_count = views_count + 1 WHERE id = :id")
    suspend fun incrementViews(id: String)

    @Query("UPDATE news_articles SET likes_count = likes_count + 1 WHERE id = :id")
    suspend fun incrementLikes(id: String)

    @Query("UPDATE news_articles SET likes_count = CASE WHEN likes_count > 0 THEN likes_count - 1 ELSE 0 END WHERE id = :id")
    suspend fun decrementLikes(id: String)

    @Query("SELECT article_id FROM news_likes WHERE user_id = :userId")
    fun getUserLikedArticleIds(userId: String): Flow<List<String>>

    @Query("SELECT article_id FROM news_bookmarks WHERE user_id = :userId")
    fun getUserBookmarkedArticleIds(userId: String): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM news_likes WHERE article_id = :articleId AND user_id = :userId)")
    suspend fun isArticleLikedByUser(articleId: String, userId: String): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM news_bookmarks WHERE article_id = :articleId AND user_id = :userId)")
    suspend fun isArticleBookmarkedByUser(articleId: String, userId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(like: NewsLikeEntity)

    @Query("DELETE FROM news_likes WHERE article_id = :articleId AND user_id = :userId")
    suspend fun deleteLike(articleId: String, userId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: NewsBookmarkEntity)

    @Query("DELETE FROM news_bookmarks WHERE article_id = :articleId AND user_id = :userId")
    suspend fun deleteBookmark(articleId: String, userId: String)
}
