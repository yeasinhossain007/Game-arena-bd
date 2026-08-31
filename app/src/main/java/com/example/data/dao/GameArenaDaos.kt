package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.GameEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.ParticipantEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.ResultEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.UserAccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserAccountEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserAccountEntity?

    @Query("SELECT * FROM users WHERE email = :identifier OR phone = :identifier LIMIT 1")
    suspend fun getUserByIdentifier(identifier: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserAccountEntity>)

    @Update
    suspend fun updateUser(user: UserAccountEntity)

    @Query("UPDATE users SET password_hash = :newPassword WHERE id = :userId")
    suspend fun updatePassword(userId: String, newPassword: String)

    @Query("UPDATE users SET is_phone_verified = 1 WHERE phone = :phone")
    suspend fun markPhoneVerified(phone: String)
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY display_name ASC")
    fun getAllProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles ORDER BY display_name ASC")
    suspend fun getAllProfilesDirect(): List<ProfileEntity>

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    fun getProfileById(id: String): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileByIdDirect(id: String): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE username = :username LIMIT 1")
    suspend fun getProfileByUsername(username: String): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE player_id = :playerId LIMIT 1")
    suspend fun getProfileByPlayerId(playerId: String): ProfileEntity?

    @Query("SELECT COUNT(*) FROM profiles WHERE LOWER(username) = LOWER(:username)")
    suspend fun countByUsername(username: String): Int

    @Query("SELECT COUNT(*) FROM profiles WHERE player_id = :playerId")
    suspend fun countByPlayerId(playerId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<ProfileEntity>)

    @Update
    suspend fun updateProfile(profile: ProfileEntity)

    @Query("UPDATE profiles SET avatar_url = :avatarUrl, updated_at = :now WHERE id = :userId")
    suspend fun updateAvatar(userId: String, avatarUrl: String?, now: Long = System.currentTimeMillis())

    @Query("UPDATE profiles SET display_name = :displayName, username = :username, bio = :bio, country = :country, favorite_game = :favoriteGame, discord_id = :discordId, social_links = :socialLinks, updated_at = :now WHERE id = :userId")
    suspend fun updateProfileDetails(
        userId: String,
        displayName: String,
        username: String,
        bio: String,
        country: String,
        favoriteGame: String?,
        discordId: String?,
        socialLinks: String?,
        now: Long = System.currentTimeMillis()
    )
}

@Dao
interface GameDao {
    @Query("SELECT * FROM games WHERE status = 'active' ORDER BY name ASC")
    fun getAllActiveGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games ORDER BY name ASC")
    fun getAllGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE id = :id LIMIT 1")
    fun getGameById(id: String): Flow<GameEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: GameEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<GameEntity>)

    @Query("UPDATE games SET status = :status WHERE id = :id")
    suspend fun updateGameStatus(id: String, status: String)
}

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY start_time ASC")
    fun getAllTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE game_id = :gameId ORDER BY start_time ASC")
    fun getTournamentsByGame(gameId: String): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE status = :status ORDER BY start_time ASC")
    fun getTournamentsByStatus(status: String): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    fun getTournamentById(id: String): Flow<TournamentEntity?>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournamentByIdDirect(id: String): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: TournamentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournaments(tournaments: List<TournamentEntity>)

    @Update
    suspend fun updateTournament(tournament: TournamentEntity)

    @Query("DELETE FROM tournaments WHERE id = :id")
    suspend fun deleteTournament(id: String)

    @Query("UPDATE tournaments SET joined_players = joined_players + 1 WHERE id = :tournamentId")
    suspend fun incrementJoinedPlayers(tournamentId: String)

    @Query("UPDATE tournaments SET joined_players = CASE WHEN joined_players > 0 THEN joined_players - 1 ELSE 0 END WHERE id = :tournamentId")
    suspend fun decrementJoinedPlayers(tournamentId: String)
}

@Dao
interface ParticipantDao {
    @Query("SELECT * FROM tournament_participants WHERE tournament_id = :tournamentId ORDER BY joined_at ASC")
    fun getParticipantsForTournament(tournamentId: String): Flow<List<ParticipantEntity>>

    @Query("SELECT * FROM tournament_participants WHERE user_id = :userId ORDER BY joined_at DESC")
    fun getParticipationsForUser(userId: String): Flow<List<ParticipantEntity>>

    @Query("SELECT * FROM tournament_participants WHERE tournament_id = :tournamentId AND user_id = :userId LIMIT 1")
    fun getParticipant(tournamentId: String, userId: String): Flow<ParticipantEntity?>

    @Query("SELECT * FROM tournament_participants WHERE tournament_id = :tournamentId AND user_id = :userId LIMIT 1")
    suspend fun getParticipantDirect(tournamentId: String, userId: String): ParticipantEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipant(participant: ParticipantEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipants(participants: List<ParticipantEntity>)

    @Query("DELETE FROM tournament_participants WHERE tournament_id = :tournamentId AND user_id = :userId")
    suspend fun deleteParticipant(tournamentId: String, userId: String)

    @Query("UPDATE tournament_participants SET status = :status WHERE id = :id")
    suspend fun updateParticipantStatus(id: String, status: String)
}

@Dao
interface ResultDao {
    @Query("SELECT * FROM results WHERE tournament_id = :tournamentId ORDER BY rank ASC, score DESC")
    fun getResultsForTournament(tournamentId: String): Flow<List<ResultEntity>>

    @Query("SELECT * FROM results WHERE user_id = :userId ORDER BY created_at DESC")
    fun getResultsForUser(userId: String): Flow<List<ResultEntity>>

    @Query("SELECT * FROM results ORDER BY score DESC, created_at DESC")
    fun getAllResults(): Flow<List<ResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: ResultEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResults(results: List<ResultEntity>)

    @Update
    suspend fun updateResult(result: ResultEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE user_id = :userId ORDER BY created_at DESC")
    fun getNotificationsForUser(userId: String): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE user_id = :userId AND is_read = 0")
    fun getUnreadCount(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET is_read = 1 WHERE id = :notificationId")
    suspend fun markAsRead(notificationId: String)

    @Query("UPDATE notifications SET is_read = 1 WHERE user_id = :userId")
    suspend fun markAllAsRead(userId: String)

    @Query("DELETE FROM notifications WHERE id = :notificationId")
    suspend fun deleteNotification(notificationId: String)
}

@Dao
interface TournamentLikeDao {
    @Query("SELECT * FROM tournament_likes WHERE tournament_id = :tournamentId")
    fun getLikesForTournament(tournamentId: String): Flow<List<com.example.data.model.TournamentLikeEntity>>

    @Query("SELECT COUNT(*) FROM tournament_likes WHERE tournament_id = :tournamentId")
    fun getLikeCountForTournament(tournamentId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM tournament_likes WHERE tournament_id = :tournamentId AND user_id = :userId")
    fun hasUserLiked(tournamentId: String, userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM tournament_likes WHERE tournament_id = :tournamentId AND user_id = :userId")
    suspend fun hasUserLikedDirect(tournamentId: String, userId: String): Int

    @Query("SELECT * FROM tournament_likes")
    fun getAllLikes(): Flow<List<com.example.data.model.TournamentLikeEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLike(like: com.example.data.model.TournamentLikeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLikes(likes: List<com.example.data.model.TournamentLikeEntity>)

    @Query("DELETE FROM tournament_likes WHERE tournament_id = :tournamentId AND user_id = :userId")
    suspend fun deleteLike(tournamentId: String, userId: String)
}

@Dao
interface TournamentCommentDao {
    @Query("SELECT * FROM tournament_comments WHERE tournament_id = :tournamentId AND status != 'deleted' ORDER BY created_at DESC")
    fun getCommentsForTournament(tournamentId: String): Flow<List<com.example.data.model.TournamentCommentEntity>>

    @Query("SELECT COUNT(*) FROM tournament_comments WHERE tournament_id = :tournamentId AND status != 'deleted'")
    fun getCommentCountForTournament(tournamentId: String): Flow<Int>

    @Query("SELECT * FROM tournament_comments ORDER BY created_at DESC")
    fun getAllComments(): Flow<List<com.example.data.model.TournamentCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: com.example.data.model.TournamentCommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<com.example.data.model.TournamentCommentEntity>)

    @Query("UPDATE tournament_comments SET comment = :newText, updated_at = :now WHERE id = :commentId AND user_id = :userId")
    suspend fun updateOwnComment(commentId: String, userId: String, newText: String, now: Long = System.currentTimeMillis())

    @Query("UPDATE tournament_comments SET status = :status, updated_at = :now WHERE id = :commentId")
    suspend fun updateCommentStatus(commentId: String, status: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM tournament_comments WHERE id = :commentId AND user_id = :userId")
    suspend fun deleteOwnComment(commentId: String, userId: String)

    @Query("DELETE FROM tournament_comments WHERE id = :commentId")
    suspend fun adminDeleteComment(commentId: String)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements WHERE is_active = 1 AND start_time <= :currentTime AND end_time >= :currentTime ORDER BY priority DESC, start_time DESC")
    fun getActiveAnnouncements(currentTime: Long = System.currentTimeMillis()): Flow<List<com.example.data.model.AnnouncementEntity>>

    @Query("SELECT * FROM announcements ORDER BY priority DESC, start_time DESC")
    fun getAllAnnouncements(): Flow<List<com.example.data.model.AnnouncementEntity>>

    @Query("SELECT * FROM announcements WHERE id = :id LIMIT 1")
    suspend fun getAnnouncementById(id: String): com.example.data.model.AnnouncementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: com.example.data.model.AnnouncementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(announcements: List<com.example.data.model.AnnouncementEntity>)

    @Update
    suspend fun updateAnnouncement(announcement: com.example.data.model.AnnouncementEntity)

    @Query("UPDATE announcements SET is_active = :isActive WHERE id = :id")
    suspend fun updateActiveStatus(id: String, isActive: Boolean)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteAnnouncement(id: String)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<com.example.data.model.AuditLogEntity>>

    @Query("SELECT * FROM audit_logs WHERE actor_id = :actorId ORDER BY timestamp DESC")
    fun getLogsByActor(actorId: String): Flow<List<com.example.data.model.AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: com.example.data.model.AuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<com.example.data.model.AuditLogEntity>)
}

@Dao
interface TeamMemberDao {
    @Query("SELECT * FROM team_members ORDER BY display_order ASC, created_at ASC")
    fun getAllTeamMembers(): Flow<List<com.example.data.model.TeamMemberEntity>>

    @Query("SELECT * FROM team_members WHERE is_active = 1 ORDER BY display_order ASC, created_at ASC")
    fun getActiveTeamMembers(): Flow<List<com.example.data.model.TeamMemberEntity>>

    @Query("SELECT * FROM team_members WHERE id = :id LIMIT 1")
    suspend fun getTeamMemberById(id: String): com.example.data.model.TeamMemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeamMember(member: com.example.data.model.TeamMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeamMembers(members: List<com.example.data.model.TeamMemberEntity>)

    @Update
    suspend fun updateTeamMember(member: com.example.data.model.TeamMemberEntity)

    @Query("UPDATE team_members SET is_active = :isActive, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateActiveStatus(id: String, isActive: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM team_members WHERE id = :id")
    suspend fun deleteTeamMember(id: String)
}

@Dao
interface ActivityFeedDao {
    @Query("SELECT * FROM activity_feed WHERE is_public = 1 ORDER BY created_at DESC LIMIT :limit")
    fun getRecentPublicActivities(limit: Int = 20): Flow<List<com.example.data.model.ActivityFeedEntity>>

    @Query("SELECT * FROM activity_feed ORDER BY created_at DESC")
    fun getAllActivities(): Flow<List<com.example.data.model.ActivityFeedEntity>>

    @Query("SELECT * FROM activity_feed WHERE activity_type = :type AND is_public = 1 ORDER BY created_at DESC LIMIT :limit")
    fun getPublicActivitiesByType(type: String, limit: Int = 20): Flow<List<com.example.data.model.ActivityFeedEntity>>

    @Query("SELECT * FROM activity_feed WHERE reference_type = :refType AND reference_id = :refId AND activity_type = :actType LIMIT 1")
    suspend fun findExistingActivity(refType: String, refId: String, actType: String): com.example.data.model.ActivityFeedEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: com.example.data.model.ActivityFeedEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(activities: List<com.example.data.model.ActivityFeedEntity>)

    @Query("UPDATE activity_feed SET is_public = :isPublic WHERE id = :id")
    suspend fun updatePublicStatus(id: String, isPublic: Boolean)

    @Query("DELETE FROM activity_feed WHERE id = :id")
    suspend fun deleteActivity(id: String)
}

@Dao
interface TournamentBracketDao {
    @Query("SELECT * FROM tournament_brackets WHERE tournament_id = :tournamentId ORDER BY round_index ASC, match_number ASC")
    fun getBracketsByTournament(tournamentId: String): Flow<List<com.example.data.model.TournamentBracketEntity>>

    @Query("SELECT * FROM tournament_brackets WHERE tournament_id = :tournamentId ORDER BY round_index ASC, match_number ASC")
    suspend fun getBracketsByTournamentDirect(tournamentId: String): List<com.example.data.model.TournamentBracketEntity>

    @Query("SELECT * FROM tournament_brackets WHERE id = :id LIMIT 1")
    suspend fun getBracketById(id: String): com.example.data.model.TournamentBracketEntity?

    @Query("SELECT * FROM tournament_brackets ORDER BY scheduled_time ASC")
    fun getAllBrackets(): Flow<List<com.example.data.model.TournamentBracketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBracket(bracket: com.example.data.model.TournamentBracketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrackets(brackets: List<com.example.data.model.TournamentBracketEntity>)

    @Update
    suspend fun updateBracket(bracket: com.example.data.model.TournamentBracketEntity)

    @Query("UPDATE tournament_brackets SET team_a_score = :teamAScore, team_b_score = :teamBScore, winner_name = :winnerName, winner_id = :winnerId, status = :status, cached_at = :now WHERE id = :id")
    suspend fun updateMatchResult(
        id: String,
        teamAScore: Int,
        teamBScore: Int,
        winnerName: String?,
        winnerId: String?,
        status: String,
        now: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM tournament_brackets WHERE tournament_id = :tournamentId")
    suspend fun deleteBracketsForTournament(tournamentId: String)

    @Query("DELETE FROM tournament_brackets")
    suspend fun clearAllBrackets()
}

@Dao
interface LeaderboardCacheDao {
    @Query("SELECT * FROM leaderboard_cache WHERE (:gameId IS NULL OR game_id = :gameId) AND timeframe = :timeframe ORDER BY rank ASC")
    fun getCachedLeaderboard(gameId: String? = null, timeframe: String = "ALL_TIME"): Flow<List<com.example.data.model.LeaderboardCacheEntity>>

    @Query("SELECT * FROM leaderboard_cache ORDER BY rank ASC")
    fun getAllCachedLeaderboard(): Flow<List<com.example.data.model.LeaderboardCacheEntity>>

    @Query("SELECT * FROM leaderboard_cache WHERE user_id = :userId LIMIT 1")
    suspend fun getCachedPlayerRank(userId: String): com.example.data.model.LeaderboardCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboardEntry(entry: com.example.data.model.LeaderboardCacheEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboardEntries(entries: List<com.example.data.model.LeaderboardCacheEntity>)

    @Query("DELETE FROM leaderboard_cache WHERE timeframe = :timeframe AND (:gameId IS NULL OR game_id = :gameId)")
    suspend fun clearLeaderboardByFilter(timeframe: String, gameId: String?)

    @Query("DELETE FROM leaderboard_cache")
    suspend fun clearAllLeaderboardCache()
}

// =========================================================================
// 1. TEAM / CLAN DAOS
// =========================================================================

@Dao
interface ClanDao {
    @Query("SELECT * FROM clans ORDER BY total_wins DESC, clan_xp DESC")
    fun getAllClans(): Flow<List<com.example.data.model.ClanEntity>>

    @Query("SELECT * FROM clans WHERE id = :id LIMIT 1")
    fun getClanById(id: String): Flow<com.example.data.model.ClanEntity?>

    @Query("SELECT * FROM clans WHERE id = :id LIMIT 1")
    suspend fun getClanByIdDirect(id: String): com.example.data.model.ClanEntity?

    @Query("SELECT * FROM clans WHERE tag = :tag LIMIT 1")
    suspend fun getClanByTag(tag: String): com.example.data.model.ClanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClan(clan: com.example.data.model.ClanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClans(clans: List<com.example.data.model.ClanEntity>)

    @Update
    suspend fun updateClan(clan: com.example.data.model.ClanEntity)

    @Query("UPDATE clans SET member_count = :count WHERE id = :clanId")
    suspend fun updateMemberCount(clanId: String, count: Int)

    @Query("UPDATE clans SET announcement = :announcement WHERE id = :clanId")
    suspend fun updateAnnouncement(clanId: String, announcement: String?)

    @Query("DELETE FROM clans WHERE id = :clanId")
    suspend fun deleteClan(clanId: String)
}

@Dao
interface ClanMemberDao {
    @Query("SELECT * FROM clan_members WHERE clan_id = :clanId ORDER BY CASE role WHEN 'LEADER' THEN 1 WHEN 'CO_LEADER' THEN 2 WHEN 'OFFICER' THEN 3 ELSE 4 END, joined_at ASC")
    fun getMembersForClan(clanId: String): Flow<List<com.example.data.model.ClanMemberEntity>>

    @Query("SELECT * FROM clan_members WHERE clan_id = :clanId")
    suspend fun getMembersForClanDirect(clanId: String): List<com.example.data.model.ClanMemberEntity>

    @Query("SELECT * FROM clan_members WHERE user_id = :userId LIMIT 1")
    fun getUserClanMembership(userId: String): Flow<com.example.data.model.ClanMemberEntity?>

    @Query("SELECT * FROM clan_members WHERE user_id = :userId LIMIT 1")
    suspend fun getUserClanMembershipDirect(userId: String): com.example.data.model.ClanMemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: com.example.data.model.ClanMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<com.example.data.model.ClanMemberEntity>)

    @Query("UPDATE clan_members SET role = :newRole WHERE id = :memberId")
    suspend fun updateMemberRole(memberId: String, newRole: String)

    @Query("DELETE FROM clan_members WHERE clan_id = :clanId AND user_id = :userId")
    suspend fun removeMember(clanId: String, userId: String)

    @Query("DELETE FROM clan_members WHERE clan_id = :clanId")
    suspend fun deleteAllMembersForClan(clanId: String)
}

@Dao
interface ClanJoinRequestDao {
    @Query("SELECT * FROM clan_join_requests WHERE clan_id = :clanId AND status = 'PENDING' ORDER BY created_at DESC")
    fun getPendingRequestsForClan(clanId: String): Flow<List<com.example.data.model.ClanJoinRequestEntity>>

    @Query("SELECT * FROM clan_join_requests WHERE user_id = :userId ORDER BY created_at DESC")
    fun getUserJoinRequests(userId: String): Flow<List<com.example.data.model.ClanJoinRequestEntity>>

    @Query("SELECT * FROM clan_join_requests WHERE clan_id = :clanId AND user_id = :userId AND status = 'PENDING' LIMIT 1")
    suspend fun getPendingRequest(clanId: String, userId: String): com.example.data.model.ClanJoinRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: com.example.data.model.ClanJoinRequestEntity)

    @Query("UPDATE clan_join_requests SET status = :status WHERE id = :requestId")
    suspend fun updateRequestStatus(requestId: String, status: String)

    @Query("DELETE FROM clan_join_requests WHERE id = :requestId")
    suspend fun deleteRequest(requestId: String)
}

// =========================================================================
// 2. MATCH CHECK-IN DAO
// =========================================================================

@Dao
interface MatchCheckInDao {
    @Query("SELECT * FROM match_check_ins WHERE tournament_id = :tournamentId")
    fun getCheckInsForTournament(tournamentId: String): Flow<List<com.example.data.model.MatchCheckInEntity>>

    @Query("SELECT * FROM match_check_ins WHERE match_id = :matchId")
    fun getCheckInsForMatch(matchId: String): Flow<List<com.example.data.model.MatchCheckInEntity>>

    @Query("SELECT * FROM match_check_ins WHERE tournament_id = :tournamentId AND user_id = :userId LIMIT 1")
    suspend fun getUserCheckIn(tournamentId: String, userId: String): com.example.data.model.MatchCheckInEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: com.example.data.model.MatchCheckInEntity)

    @Query("DELETE FROM match_check_ins WHERE tournament_id = :tournamentId AND user_id = :userId")
    suspend fun deleteCheckIn(tournamentId: String, userId: String)
}

// =========================================================================
// 3. XP + RANK + ACHIEVEMENT DAOS
// =========================================================================

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE user_id = :userId LIMIT 1")
    fun getUserProgress(userId: String): Flow<com.example.data.model.UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE user_id = :userId LIMIT 1")
    suspend fun getUserProgressDirect(userId: String): com.example.data.model.UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: com.example.data.model.UserProgressEntity)

    @Query("UPDATE user_progress SET current_xp = current_xp + :xp WHERE user_id = :userId")
    suspend fun addXp(userId: String, xp: Long)

    @Query("UPDATE user_progress SET diamonds = diamonds + :amount WHERE user_id = :userId")
    suspend fun addDiamonds(userId: String, amount: Int)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY category ASC, required_count ASC")
    fun getAllAchievements(): Flow<List<com.example.data.model.AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE category = :category ORDER BY required_count ASC")
    fun getAchievementsByCategory(category: String): Flow<List<com.example.data.model.AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<com.example.data.model.AchievementEntity>)
}

@Dao
interface UserAchievementDao {
    @Query("SELECT * FROM user_achievements WHERE user_id = :userId")
    fun getUserAchievements(userId: String): Flow<List<com.example.data.model.UserAchievementEntity>>

    @Query("SELECT * FROM user_achievements WHERE user_id = :userId AND achievement_id = :achievementId LIMIT 1")
    suspend fun getUserAchievementDirect(userId: String, achievementId: String): com.example.data.model.UserAchievementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserAchievement(userAchievement: com.example.data.model.UserAchievementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAchievements(userAchievements: List<com.example.data.model.UserAchievementEntity>)

    @Query("UPDATE user_achievements SET is_reward_claimed = 1 WHERE user_id = :userId AND achievement_id = :achievementId")
    suspend fun claimReward(userId: String, achievementId: String)
}

// =========================================================================
// 4. REPORT & MODERATION DAO
// =========================================================================

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports ORDER BY created_at DESC")
    fun getAllReports(): Flow<List<com.example.data.model.ReportEntity>>

    @Query("SELECT * FROM reports WHERE status = :status ORDER BY created_at DESC")
    fun getReportsByStatus(status: String): Flow<List<com.example.data.model.ReportEntity>>

    @Query("SELECT * FROM reports WHERE reporter_id = :reporterId ORDER BY created_at DESC")
    fun getReportsByReporter(reporterId: String): Flow<List<com.example.data.model.ReportEntity>>

    @Query("SELECT * FROM reports WHERE id = :reportId LIMIT 1")
    suspend fun getReportById(reportId: String): com.example.data.model.ReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: com.example.data.model.ReportEntity)

    @Query("UPDATE reports SET status = :status, action_taken = :actionTaken, admin_notes = :adminNotes, resolved_by = :resolvedBy, resolved_at = :resolvedAt WHERE id = :reportId")
    suspend fun resolveReport(
        reportId: String,
        status: String,
        actionTaken: String,
        adminNotes: String?,
        resolvedBy: String?,
        resolvedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM reports WHERE id = :reportId")
    suspend fun deleteReport(reportId: String)
}

// =========================================================================
// 5. DEVICE MANAGEMENT & LOGIN SECURITY DAOS
// =========================================================================

@Dao
interface DeviceSessionDao {
    @Query("SELECT * FROM device_sessions WHERE user_id = :userId ORDER BY is_current_device DESC, last_active_at DESC")
    fun getSessionsForUser(userId: String): Flow<List<com.example.data.model.DeviceSessionEntity>>

    @Query("SELECT * FROM device_sessions WHERE user_id = :userId")
    suspend fun getSessionsForUserDirect(userId: String): List<com.example.data.model.DeviceSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: com.example.data.model.DeviceSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<com.example.data.model.DeviceSessionEntity>)

    @Query("UPDATE device_sessions SET last_active_at = :now WHERE id = :sessionId")
    suspend fun updateLastActive(sessionId: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM device_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("DELETE FROM device_sessions WHERE user_id = :userId")
    suspend fun deleteSessionsForUser(userId: String)

    @Query("DELETE FROM device_sessions WHERE user_id = :userId AND is_current_device = 0")
    suspend fun deleteOtherSessions(userId: String)
}

@Dao
interface SecuritySettingsDao {
    @Query("SELECT * FROM security_settings WHERE user_id = :userId LIMIT 1")
    fun getSecuritySettings(userId: String): Flow<com.example.data.model.SecuritySettingsEntity?>

    @Query("SELECT * FROM security_settings WHERE user_id = :userId LIMIT 1")
    suspend fun getSecuritySettingsDirect(userId: String): com.example.data.model.SecuritySettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSecuritySettings(settings: com.example.data.model.SecuritySettingsEntity)

    @Query("UPDATE security_settings SET is_two_factor_enabled = :enabled, two_factor_method = :method, updated_at = :now WHERE user_id = :userId")
    suspend fun update2FA(userId: String, enabled: Boolean, method: String, now: Long = System.currentTimeMillis())

    @Query("UPDATE security_settings SET security_pin = :pin, updated_at = :now WHERE user_id = :userId")
    suspend fun updatePin(userId: String, pin: String?, now: Long = System.currentTimeMillis())
}

// =========================================================================
// 6. TOURNAMENT MEDIA & HIGHLIGHT REELS DAO
// =========================================================================

@Dao
interface TournamentMediaDao {
    @Query("SELECT * FROM tournament_media WHERE tournament_id = :tournamentId ORDER BY is_pinned DESC, created_at DESC")
    fun getMediaForTournament(tournamentId: String): Flow<List<com.example.data.model.TournamentMediaEntity>>

    @Query("SELECT * FROM tournament_media ORDER BY created_at DESC")
    fun getAllMedia(): Flow<List<com.example.data.model.TournamentMediaEntity>>

    @Query("SELECT * FROM tournament_media WHERE id = :id LIMIT 1")
    suspend fun getMediaById(id: String): com.example.data.model.TournamentMediaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: com.example.data.model.TournamentMediaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedias(medias: List<com.example.data.model.TournamentMediaEntity>)

    @Query("DELETE FROM tournament_media WHERE id = :id")
    suspend fun deleteMedia(id: String)

    @Query("UPDATE tournament_media SET likes_count = likes_count + 1 WHERE id = :id")
    suspend fun likeMedia(id: String)

    @Query("UPDATE tournament_media SET is_pinned = :pinned WHERE id = :id")
    suspend fun togglePin(id: String, pinned: Boolean)
}

// =========================================================================
// 6. BANNED USERS & SYSTEM BLOCK DAO
// =========================================================================

@Dao
interface BannedRecordDao {
    @Query("SELECT * FROM banned_records ORDER BY banned_at DESC")
    fun getAllBannedRecords(): Flow<List<com.example.data.model.BannedRecordEntity>>

    @Query("SELECT * FROM banned_records ORDER BY banned_at DESC")
    suspend fun getAllBannedRecordsDirect(): List<com.example.data.model.BannedRecordEntity>

    @Query("SELECT * FROM banned_records WHERE user_id = :userId LIMIT 1")
    suspend fun getBanRecordByUserId(userId: String): com.example.data.model.BannedRecordEntity?

    @Query("SELECT * FROM banned_records WHERE user_id = :userId LIMIT 1")
    fun getBanRecordFlow(userId: String): Flow<com.example.data.model.BannedRecordEntity?>

    @Query("SELECT COUNT(*) FROM banned_records WHERE user_id = :userId")
    suspend fun isUserBanned(userId: String): Int

    @Query("SELECT COUNT(*) FROM banned_records WHERE (email IS NOT NULL AND LOWER(email) = LOWER(:identifier)) OR (phone IS NOT NULL AND phone = :identifier) OR (player_id = :identifier) OR (LOWER(username) = LOWER(:identifier))")
    suspend fun isIdentifierBanned(identifier: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanRecord(record: com.example.data.model.BannedRecordEntity)

    @Query("DELETE FROM banned_records WHERE user_id = :userId")
    suspend fun deleteBanRecordByUserId(userId: String)
}


