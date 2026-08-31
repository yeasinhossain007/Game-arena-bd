package com.example.data.remote.supabase

import android.util.Log
import com.example.data.database.GameArenaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CloudSyncManager(
    private val database: GameArenaDatabase
) {
    companion object {
        private const val TAG = "CloudSyncManager"
    }

    /**
     * Synchronizes public content (Games, Announcements, Team Members, FAQs, Products, Tournaments)
     * from Supabase Cloud PostgREST into Room cache.
     * Fails silently and preserves local Room cache if network is offline or unconfigured.
     */
    suspend fun syncPublicContent(): Result<String> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) {
            Log.i(TAG, "Supabase cloud endpoint not configured; operating in high-performance local cache mode.")
            return@withContext Result.success("Local mode active")
        }

        try {
            val api = SupabaseClient.apiService

            // 1. Sync Games
            val gamesResponse = api.getGames()
            if (gamesResponse.isSuccessful) {
                gamesResponse.body()?.let { games ->
                    if (games.isNotEmpty()) {
                        database.gameDao().insertGames(games)
                        Log.d(TAG, "Synced ${games.size} games from cloud.")
                    }
                }
            }

            // 2. Sync Announcements
            val announcementsResponse = api.getAnnouncements()
            if (announcementsResponse.isSuccessful) {
                announcementsResponse.body()?.let { announcements ->
                    if (announcements.isNotEmpty()) {
                        database.announcementDao().insertAnnouncements(announcements)
                        Log.d(TAG, "Synced ${announcements.size} announcements from cloud.")
                    }
                }
            }

            // 3. Sync Team Members
            val teamResponse = api.getTeamMembers()
            if (teamResponse.isSuccessful) {
                teamResponse.body()?.let { members ->
                    if (members.isNotEmpty()) {
                        database.teamMemberDao().insertTeamMembers(members)
                        Log.d(TAG, "Synced ${members.size} team members from cloud.")
                    }
                }
            }

            // 4. Sync FAQs
            val faqResponse = api.getFaqs()
            if (faqResponse.isSuccessful) {
                faqResponse.body()?.let { faqs ->
                    if (faqs.isNotEmpty()) {
                        database.faqDao().insertFaqs(faqs)
                        Log.d(TAG, "Synced ${faqs.size} FAQs from cloud.")
                    }
                }
            }

            // 5. Sync Tournaments
            val tournamentsResponse = api.getTournaments()
            if (tournamentsResponse.isSuccessful) {
                tournamentsResponse.body()?.let { tournaments ->
                    if (tournaments.isNotEmpty()) {
                        database.tournamentDao().insertTournaments(tournaments)
                        Log.d(TAG, "Synced ${tournaments.size} tournaments from cloud.")
                    }
                }
            }

            // 6. Sync Products
            val productsResponse = api.getProducts()
            if (productsResponse.isSuccessful) {
                productsResponse.body()?.let { products ->
                    if (products.isNotEmpty()) {
                        database.productDao().insertProducts(products)
                        Log.d(TAG, "Synced ${products.size} products from cloud.")
                    }
                }
            }

            Result.success("Cloud sync completed successfully")
        } catch (e: Exception) {
            Log.w(TAG, "Cloud sync fallback to local cache: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Deep syncs a specific tournament and its associated participants, likes, comments, and verified results.
     */
    suspend fun syncTournamentDeep(tournamentId: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) return@withContext Result.success(Unit)

        try {
            val api = SupabaseClient.apiService

            // 1. Refresh Tournament Entity
            val tourRes = api.getTournamentById("eq.$tournamentId")
            if (tourRes.isSuccessful && !tourRes.body().isNullOrEmpty()) {
                val tour = tourRes.body()!!.first()
                database.tournamentDao().insertTournament(tour)
            }

            // 2. Refresh Participants
            val partRes = api.getParticipants("eq.$tournamentId")
            if (partRes.isSuccessful && partRes.body() != null) {
                val parts = partRes.body()!!
                if (parts.isNotEmpty()) {
                    database.participantDao().insertParticipants(parts)
                }
            }

            // 3. Refresh Likes
            val likeRes = api.getTournamentLikes("eq.$tournamentId")
            if (likeRes.isSuccessful && likeRes.body() != null) {
                val likes = likeRes.body()!!
                if (likes.isNotEmpty()) {
                    database.tournamentLikeDao().insertLikes(likes)
                }
            }

            // 4. Refresh Comments
            val commRes = api.getTournamentComments("eq.$tournamentId")
            if (commRes.isSuccessful && commRes.body() != null) {
                val comms = commRes.body()!!
                if (comms.isNotEmpty()) {
                    database.tournamentCommentDao().insertComments(comms)
                }
            }

            // 5. Refresh Results
            val resRes = api.getResults("eq.$tournamentId")
            if (resRes.isSuccessful && resRes.body() != null) {
                val results = resRes.body()!!
                if (results.isNotEmpty()) {
                    database.resultDao().insertResults(results)
                }
            }

            // 6. Refresh Brackets
            val brkRes = api.getBrackets("eq.$tournamentId")
            if (brkRes.isSuccessful && brkRes.body() != null) {
                val brackets = brkRes.body()!!
                if (brackets.isNotEmpty()) {
                    database.tournamentBracketDao().insertBrackets(brackets)
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "syncTournamentDeep fallback: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Synchronizes a specific user's cart items from Supabase cloud into Room cache.
     */
    suspend fun syncUserCart(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured || userId.isBlank()) return@withContext Result.success(Unit)

        try {
            val api = SupabaseClient.apiService
            val cartRes = api.getCartItemsForUser("eq.$userId")
            if (cartRes.isSuccessful && cartRes.body() != null) {
                val items = cartRes.body()!!
                database.cartDao().clearCartForUser(userId)
                for (item in items) {
                    database.cartDao().insertOrUpdateCartItem(item)
                }
                Log.d(TAG, "Synced ${items.size} cart items for user $userId.")
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "syncUserCart fallback to local cache: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Synchronizes user's orders and their respective line items from Supabase cloud into Room cache.
     */
    suspend fun syncUserOrders(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured || userId.isBlank()) return@withContext Result.success(Unit)

        try {
            val api = SupabaseClient.apiService
            val ordersRes = api.getOrdersForUser("eq.$userId")
            if (ordersRes.isSuccessful && ordersRes.body() != null) {
                val orders = ordersRes.body()!!
                for (order in orders) {
                    database.orderDao().insertOrder(order)
                    try {
                        val itemsRes = api.getOrderItems("eq.${order.id}")
                        if (itemsRes.isSuccessful && !itemsRes.body().isNullOrEmpty()) {
                            database.orderDao().insertOrderItems(itemsRes.body()!!)
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Sync order items fallback for ${order.id}: ${e.message}")
                    }
                }
                Log.d(TAG, "Synced ${orders.size} orders for user $userId.")
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "syncUserOrders fallback to local cache: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Admin/Staff sync of all system orders from Supabase cloud into Room cache.
     */
    suspend fun syncAllOrdersAdmin(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) return@withContext Result.success(Unit)

        try {
            val api = SupabaseClient.apiService
            val ordersRes = api.getAllOrdersAdmin()
            if (ordersRes.isSuccessful && ordersRes.body() != null) {
                val orders = ordersRes.body()!!
                for (order in orders) {
                    database.orderDao().insertOrder(order)
                    try {
                        val itemsRes = api.getOrderItems("eq.${order.id}")
                        if (itemsRes.isSuccessful && !itemsRes.body().isNullOrEmpty()) {
                            database.orderDao().insertOrderItems(itemsRes.body()!!)
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Admin sync order items fallback for ${order.id}: ${e.message}")
                    }
                }
                Log.d(TAG, "Admin synced ${orders.size} orders from cloud.")
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "syncAllOrdersAdmin fallback to local cache: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Admin/Staff sync of all catalog products (including Draft / Disabled / Out of Stock).
     */
    suspend fun syncAllProductsAdmin(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) return@withContext Result.success(Unit)

        try {
            val api = SupabaseClient.apiService
            val productsRes = api.getAllProductsAdmin()
            if (productsRes.isSuccessful && productsRes.body() != null) {
                val products = productsRes.body()!!
                if (products.isNotEmpty()) {
                    database.productDao().insertProducts(products)
                    Log.d(TAG, "Admin synced ${products.size} products from cloud.")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "syncAllProductsAdmin fallback to local cache: ${e.message}")
            Result.failure(e)
        }
    }
}
