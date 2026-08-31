package com.example.data.remote.supabase

import com.example.data.model.AnnouncementEntity
import com.example.data.model.CartItemEntity
import com.example.data.model.ContactSettingsEntity
import com.example.data.model.FaqEntity
import com.example.data.model.GameEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity
import com.example.data.model.ParticipantEntity
import com.example.data.model.ProductEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.ResultEntity
import com.example.data.model.TeamMemberEntity
import com.example.data.model.TournamentCommentEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentLikeEntity
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {

    // --- Supabase Auth Endpoints ---
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Body request: SupabaseAuthRequest
    ): Response<SupabaseAuthResponse>

    @POST("auth/v1/token?grant_type=password")
    suspend fun signInWithPassword(
        @Body request: SupabaseAuthRequest
    ): Response<SupabaseAuthResponse>

    @POST("auth/v1/recover")
    suspend fun sendPasswordReset(
        @Body request: SupabasePasswordResetRequest
    ): Response<Map<String, Any>>

    @POST("auth/v1/logout")
    suspend fun logout(): Response<Unit>

    // --- Supabase PostgREST Profiles Endpoints (RLS Secured) ---
    @GET("rest/v1/profiles")
    suspend fun getProfileById(
        @Query("id") idQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<ProfileEntity>>

    @GET("rest/v1/profiles")
    suspend fun getAllProfiles(
        @Query("select") select: String = "*",
        @Query("order") order: String = "display_name.asc"
    ): Response<List<ProfileEntity>>

    @POST("rest/v1/profiles")
    suspend fun insertProfile(
        @Body profile: ProfileEntity
    ): Response<List<ProfileEntity>>

    @PATCH("rest/v1/profiles")
    suspend fun updateProfile(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<ProfileEntity>>

    // --- PostgREST Public Content Sync Endpoints ---
    @GET("rest/v1/games")
    suspend fun getGames(
        @Query("select") select: String = "*",
        @Query("status") status: String = "eq.active"
    ): Response<List<GameEntity>>

    @GET("rest/v1/announcements")
    suspend fun getAnnouncements(
        @Query("select") select: String = "*",
        @Query("is_active") isActive: String = "eq.true"
    ): Response<List<AnnouncementEntity>>

    @GET("rest/v1/team_members")
    suspend fun getTeamMembers(
        @Query("select") select: String = "*",
        @Query("is_active") isActive: String = "eq.true",
        @Query("order") order: String = "display_order.asc"
    ): Response<List<TeamMemberEntity>>

    @GET("rest/v1/faqs")
    suspend fun getFaqs(
        @Query("select") select: String = "*",
        @Query("is_active") isActive: String = "eq.true",
        @Query("order") order: String = "display_order.asc"
    ): Response<List<FaqEntity>>

    // --- PostgREST Tournament Endpoints ---
    @GET("rest/v1/tournaments")
    suspend fun getTournaments(
        @Query("select") select: String = "*",
        @Query("order") order: String = "start_time.asc"
    ): Response<List<TournamentEntity>>

    @GET("rest/v1/tournaments")
    suspend fun getTournamentById(
        @Query("id") idQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<TournamentEntity>>

    @POST("rest/v1/tournaments")
    suspend fun insertTournament(
        @Body tournament: TournamentEntity
    ): Response<List<TournamentEntity>>

    @PATCH("rest/v1/tournaments")
    suspend fun updateTournament(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<TournamentEntity>>

    @DELETE("rest/v1/tournaments")
    suspend fun deleteTournament(
        @Query("id") idQuery: String
    ): Response<Unit>

    // --- Tournament Participants Endpoints ---
    @GET("rest/v1/tournament_participants")
    suspend fun getParticipants(
        @Query("tournament_id") tournamentIdQuery: String? = null,
        @Query("select") select: String = "*"
    ): Response<List<ParticipantEntity>>

    @POST("rest/v1/tournament_participants")
    suspend fun insertParticipant(
        @Body participant: ParticipantEntity
    ): Response<List<ParticipantEntity>>

    @PATCH("rest/v1/tournament_participants")
    suspend fun updateParticipant(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<ParticipantEntity>>

    @DELETE("rest/v1/tournament_participants")
    suspend fun deleteParticipant(
        @Query("tournament_id") tournamentIdQuery: String,
        @Query("user_id") userIdQuery: String
    ): Response<Unit>

    // --- Tournament Results Endpoints ---
    @GET("rest/v1/results")
    suspend fun getResults(
        @Query("tournament_id") tournamentIdQuery: String? = null,
        @Query("select") select: String = "*"
    ): Response<List<ResultEntity>>

    @POST("rest/v1/results")
    suspend fun insertResult(
        @Body result: ResultEntity
    ): Response<List<ResultEntity>>

    @PATCH("rest/v1/results")
    suspend fun updateResult(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<ResultEntity>>

    // --- Tournament Likes Endpoints ---
    @GET("rest/v1/tournament_likes")
    suspend fun getTournamentLikes(
        @Query("tournament_id") tournamentIdQuery: String? = null,
        @Query("select") select: String = "*"
    ): Response<List<TournamentLikeEntity>>

    @POST("rest/v1/tournament_likes")
    suspend fun insertTournamentLike(
        @Body like: TournamentLikeEntity
    ): Response<List<TournamentLikeEntity>>

    @DELETE("rest/v1/tournament_likes")
    suspend fun deleteTournamentLike(
        @Query("tournament_id") tournamentIdQuery: String,
        @Query("user_id") userIdQuery: String
    ): Response<Unit>

    // --- Tournament Comments Endpoints ---
    @GET("rest/v1/tournament_comments")
    suspend fun getTournamentComments(
        @Query("tournament_id") tournamentIdQuery: String? = null,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<TournamentCommentEntity>>

    @POST("rest/v1/tournament_comments")
    suspend fun insertTournamentComment(
        @Body comment: TournamentCommentEntity
    ): Response<List<TournamentCommentEntity>>

    @PATCH("rest/v1/tournament_comments")
    suspend fun updateTournamentComment(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<TournamentCommentEntity>>

    @DELETE("rest/v1/tournament_comments")
    suspend fun deleteTournamentComment(
        @Query("id") idQuery: String
    ): Response<Unit>

    // --- Tournament Brackets Endpoints ---
    @GET("rest/v1/tournament_brackets")
    suspend fun getBrackets(
        @Query("tournament_id") tournamentIdQuery: String? = null,
        @Query("select") select: String = "*",
        @Query("order") order: String = "round_index.asc,match_number.asc"
    ): Response<List<com.example.data.model.TournamentBracketEntity>>

    @POST("rest/v1/tournament_brackets")
    suspend fun insertBracket(
        @Body bracket: com.example.data.model.TournamentBracketEntity
    ): Response<List<com.example.data.model.TournamentBracketEntity>>

    @POST("rest/v1/tournament_brackets")
    suspend fun insertBrackets(
        @Body brackets: List<com.example.data.model.TournamentBracketEntity>
    ): Response<List<com.example.data.model.TournamentBracketEntity>>

    @PATCH("rest/v1/tournament_brackets")
    suspend fun updateBracket(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<com.example.data.model.TournamentBracketEntity>>

    @DELETE("rest/v1/tournament_brackets")
    suspend fun deleteBracketsForTournament(
        @Query("tournament_id") tournamentIdQuery: String
    ): Response<Unit>

    // --- Leaderboard Cache Endpoints ---
    @GET("rest/v1/leaderboard_cache")
    suspend fun getLeaderboard(
        @Query("timeframe") timeframeQuery: String = "eq.ALL_TIME",
        @Query("select") select: String = "*",
        @Query("order") order: String = "rank.asc"
    ): Response<List<com.example.data.model.LeaderboardCacheEntity>>

    @POST("rest/v1/leaderboard_cache")
    suspend fun insertLeaderboard(
        @Body entries: List<com.example.data.model.LeaderboardCacheEntity>
    ): Response<List<com.example.data.model.LeaderboardCacheEntity>>

    // --- Products Endpoints ---
    @GET("rest/v1/products")
    suspend fun getProducts(
        @Query("select") select: String = "*",
        @Query("status") status: String = "eq.Active",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<ProductEntity>>

    @GET("rest/v1/products")
    suspend fun getAllProductsAdmin(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<ProductEntity>>

    @GET("rest/v1/products")
    suspend fun getProductById(
        @Query("id") idQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<ProductEntity>>

    @POST("rest/v1/products")
    suspend fun insertProduct(
        @Body product: ProductEntity
    ): Response<List<ProductEntity>>

    @PATCH("rest/v1/products")
    suspend fun updateProduct(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<ProductEntity>>

    @DELETE("rest/v1/products")
    suspend fun deleteProduct(
        @Query("id") idQuery: String
    ): Response<Unit>

    // --- Cart Items Endpoints ---
    @GET("rest/v1/cart_items")
    suspend fun getCartItemsForUser(
        @Query("user_id") userIdQuery: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<CartItemEntity>>

    @POST("rest/v1/cart_items")
    suspend fun insertCartItem(
        @Body item: CartItemEntity,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates"
    ): Response<List<CartItemEntity>>

    @PATCH("rest/v1/cart_items")
    suspend fun updateCartItem(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<CartItemEntity>>

    @DELETE("rest/v1/cart_items")
    suspend fun deleteCartItem(
        @Query("id") idQuery: String
    ): Response<Unit>

    @DELETE("rest/v1/cart_items")
    suspend fun clearUserCart(
        @Query("user_id") userIdQuery: String
    ): Response<Unit>

    // --- Orders Endpoints ---
    @GET("rest/v1/orders")
    suspend fun getOrdersForUser(
        @Query("user_id") userIdQuery: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<OrderEntity>>

    @GET("rest/v1/orders")
    suspend fun getAllOrdersAdmin(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<OrderEntity>>

    @GET("rest/v1/orders")
    suspend fun getOrderById(
        @Query("id") idQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<OrderEntity>>

    @POST("rest/v1/orders")
    suspend fun insertOrder(
        @Body order: OrderEntity
    ): Response<List<OrderEntity>>

    @PATCH("rest/v1/orders")
    suspend fun updateOrder(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<OrderEntity>>

    // --- Order Items Endpoints ---
    @GET("rest/v1/order_items")
    suspend fun getOrderItems(
        @Query("order_id") orderIdQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<OrderItemEntity>>

    @POST("rest/v1/order_items")
    suspend fun insertOrderItems(
        @Body items: List<OrderItemEntity>
    ): Response<List<OrderItemEntity>>

    // --- 1. Clan / Team Endpoints ---
    @GET("rest/v1/clans")
    suspend fun getClans(
        @Query("select") select: String = "*",
        @Query("order") order: String = "total_wins.desc"
    ): Response<List<com.example.data.model.ClanEntity>>

    @POST("rest/v1/clans")
    suspend fun insertClan(
        @Body clan: com.example.data.model.ClanEntity
    ): Response<List<com.example.data.model.ClanEntity>>

    @PATCH("rest/v1/clans")
    suspend fun updateClan(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<com.example.data.model.ClanEntity>>

    @DELETE("rest/v1/clans")
    suspend fun deleteClan(
        @Query("id") idQuery: String
    ): Response<Unit>

    @GET("rest/v1/clan_members")
    suspend fun getClanMembers(
        @Query("clan_id") clanIdQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<com.example.data.model.ClanMemberEntity>>

    @POST("rest/v1/clan_members")
    suspend fun insertClanMember(
        @Body member: com.example.data.model.ClanMemberEntity
    ): Response<List<com.example.data.model.ClanMemberEntity>>

    @DELETE("rest/v1/clan_members")
    suspend fun deleteClanMember(
        @Query("clan_id") clanIdQuery: String,
        @Query("user_id") userIdQuery: String
    ): Response<Unit>

    @GET("rest/v1/clan_join_requests")
    suspend fun getClanJoinRequests(
        @Query("clan_id") clanIdQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<com.example.data.model.ClanJoinRequestEntity>>

    @POST("rest/v1/clan_join_requests")
    suspend fun insertClanJoinRequest(
        @Body request: com.example.data.model.ClanJoinRequestEntity
    ): Response<List<com.example.data.model.ClanJoinRequestEntity>>

    @PATCH("rest/v1/clan_join_requests")
    suspend fun updateClanJoinRequest(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<com.example.data.model.ClanJoinRequestEntity>>

    // --- 2. Match Check-In Endpoints ---
    @GET("rest/v1/match_check_ins")
    suspend fun getMatchCheckIns(
        @Query("tournament_id") tournamentIdQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<com.example.data.model.MatchCheckInEntity>>

    @POST("rest/v1/match_check_ins")
    suspend fun insertMatchCheckIn(
        @Body checkIn: com.example.data.model.MatchCheckInEntity
    ): Response<List<com.example.data.model.MatchCheckInEntity>>

    // --- 3. XP + Rank + Achievements Endpoints ---
    @GET("rest/v1/user_progress")
    suspend fun getUserProgress(
        @Query("user_id") userIdQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<com.example.data.model.UserProgressEntity>>

    @POST("rest/v1/user_progress")
    suspend fun upsertUserProgress(
        @Body progress: com.example.data.model.UserProgressEntity,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates"
    ): Response<List<com.example.data.model.UserProgressEntity>>

    @GET("rest/v1/achievements")
    suspend fun getAchievements(
        @Query("select") select: String = "*"
    ): Response<List<com.example.data.model.AchievementEntity>>

    @GET("rest/v1/user_achievements")
    suspend fun getUserAchievements(
        @Query("user_id") userIdQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<com.example.data.model.UserAchievementEntity>>

    @POST("rest/v1/user_achievements")
    suspend fun upsertUserAchievement(
        @Body userAchievement: com.example.data.model.UserAchievementEntity,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates"
    ): Response<List<com.example.data.model.UserAchievementEntity>>

    // --- 4. Reports & Moderation Endpoints ---
    @GET("rest/v1/reports")
    suspend fun getReports(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<com.example.data.model.ReportEntity>>

    @POST("rest/v1/reports")
    suspend fun insertReport(
        @Body report: com.example.data.model.ReportEntity
    ): Response<List<com.example.data.model.ReportEntity>>

    @PATCH("rest/v1/reports")
    suspend fun updateReport(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<com.example.data.model.ReportEntity>>

    // --- 5. Device Sessions & Security Settings Endpoints ---
    @GET("rest/v1/device_sessions")
    suspend fun getDeviceSessions(
        @Query("user_id") userIdQuery: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "last_active_at.desc"
    ): Response<List<com.example.data.model.DeviceSessionEntity>>

    @POST("rest/v1/device_sessions")
    suspend fun insertDeviceSession(
        @Body session: com.example.data.model.DeviceSessionEntity,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates"
    ): Response<List<com.example.data.model.DeviceSessionEntity>>

    @DELETE("rest/v1/device_sessions")
    suspend fun deleteDeviceSession(
        @Query("id") idQuery: String
    ): Response<Unit>

    @DELETE("rest/v1/device_sessions")
    suspend fun deleteOtherDeviceSessions(
        @Query("user_id") userIdQuery: String,
        @Query("is_current_device") isCurrent: String = "eq.false"
    ): Response<Unit>

    @GET("rest/v1/security_settings")
    suspend fun getSecuritySettings(
        @Query("user_id") userIdQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<com.example.data.model.SecuritySettingsEntity>>

    @POST("rest/v1/security_settings")
    suspend fun upsertSecuritySettings(
        @Body settings: com.example.data.model.SecuritySettingsEntity,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates"
    ): Response<List<com.example.data.model.SecuritySettingsEntity>>
}
