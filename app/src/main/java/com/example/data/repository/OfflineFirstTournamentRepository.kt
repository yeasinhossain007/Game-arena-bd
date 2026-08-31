package com.example.data.repository

import android.util.Log
import com.example.data.database.GameArenaDatabase
import com.example.data.model.LeaderboardCacheEntity
import com.example.data.model.ParticipantEntity
import com.example.data.model.ResultEntity
import com.example.data.model.TournamentBracketEntity
import com.example.data.model.TournamentCommentEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentLikeEntity
import com.example.data.remote.supabase.SupabaseApiService
import com.example.data.remote.supabase.SupabaseClient
import com.example.data.remote.supabase.SupabaseConfig
import com.example.data.util.Resource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * Concrete implementation of TournamentRepository providing Offline-First data flow.
 *
 * Architecture rules:
 * 1. Room Database acts as the Single Source of Truth (SSOT).
 * 2. UI consumes reactive Kotlin Flows directly from Room DAOs.
 * 3. Remote endpoints (Supabase PostgREST) fetch fresh data in the background and update Room.
 * 4. Mutations update Room immediately (optimistic UI), then push to remote endpoints.
 * 5. Network errors or offline mode gracefully falls back to local cached storage.
 */
class OfflineFirstTournamentRepository(
    private val database: GameArenaDatabase,
    private val apiService: SupabaseApiService = SupabaseClient.apiService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : TournamentRepository {

    companion object {
        private const val TAG = "TournamentRepository"
    }

    private val tournamentDao = database.tournamentDao()
    private val participantDao = database.participantDao()
    private val resultDao = database.resultDao()
    private val bracketDao = database.tournamentBracketDao()
    private val likeDao = database.tournamentLikeDao()
    private val commentDao = database.tournamentCommentDao()
    private val leaderboardDao = database.leaderboardCacheDao()
    private val profileDao = database.profileDao()

    // =========================================================================
    // REACTIVE STREAMS WITH RESOURCE STATE (OFFLINE-FIRST)
    // =========================================================================

    override fun getTournamentsStream(forceRefresh: Boolean): Flow<Resource<List<TournamentEntity>>> = flow {
        tournamentDao.getAllTournaments().collect { localList ->
            emit(Resource.Loading(localList))

            val shouldFetchFromRemote = forceRefresh || localList.isEmpty()
            if (shouldFetchFromRemote && SupabaseConfig.isConfigured) {
                try {
                    val response = apiService.getTournaments()
                    if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                        val remoteList = response.body()!!
                        tournamentDao.insertTournaments(remoteList)
                        emit(Resource.Success(remoteList, isOfflineCache = false))
                    } else {
                        emit(Resource.Success(localList, isOfflineCache = true))
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Network fetch tournaments failed; falling back to local Room cache: ${e.message}")
                    emit(Resource.Success(localList, isOfflineCache = true))
                }
            } else {
                emit(Resource.Success(localList, isOfflineCache = true))
            }
        }
    }.catch { error ->
        emit(Resource.Error(error.message ?: "Failed to stream tournaments"))
    }.flowOn(ioDispatcher)

    override fun getTournamentByIdStream(tournamentId: String, forceRefresh: Boolean): Flow<Resource<TournamentEntity?>> = flow {
        tournamentDao.getTournamentById(tournamentId).collect { localTournament ->
            emit(Resource.Loading(localTournament))

            val shouldFetch = forceRefresh || localTournament == null
            if (shouldFetch && SupabaseConfig.isConfigured) {
                try {
                    val response = apiService.getTournamentById("eq.$tournamentId")
                    if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                        val remoteTournament = response.body()!!.first()
                        tournamentDao.insertTournament(remoteTournament)
                        emit(Resource.Success(remoteTournament, isOfflineCache = false))
                    } else {
                        emit(Resource.Success(localTournament, isOfflineCache = true))
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Fetch tournament by ID failed; using cached: ${e.message}")
                    emit(Resource.Success(localTournament, isOfflineCache = true))
                }
            } else {
                emit(Resource.Success(localTournament, isOfflineCache = true))
            }
        }
    }.catch { error ->
        emit(Resource.Error(error.message ?: "Failed to stream tournament details"))
    }.flowOn(ioDispatcher)

    override fun getParticipantsStream(tournamentId: String, forceRefresh: Boolean): Flow<Resource<List<ParticipantEntity>>> = flow {
        participantDao.getParticipantsForTournament(tournamentId).collect { localParticipants ->
            emit(Resource.Loading(localParticipants))

            if (forceRefresh && SupabaseConfig.isConfigured) {
                try {
                    val response = apiService.getParticipants("eq.$tournamentId")
                    if (response.isSuccessful && response.body() != null) {
                        val remoteList = response.body()!!
                        if (remoteList.isNotEmpty()) {
                            participantDao.insertParticipants(remoteList)
                        }
                        emit(Resource.Success(remoteList, isOfflineCache = false))
                    } else {
                        emit(Resource.Success(localParticipants, isOfflineCache = true))
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Fetch participants failed; using cached: ${e.message}")
                    emit(Resource.Success(localParticipants, isOfflineCache = true))
                }
            } else {
                emit(Resource.Success(localParticipants, isOfflineCache = true))
            }
        }
    }.catch { error ->
        emit(Resource.Error(error.message ?: "Failed to stream participants"))
    }.flowOn(ioDispatcher)

    override fun getBracketsStream(tournamentId: String, forceRefresh: Boolean): Flow<Resource<List<TournamentBracketEntity>>> = flow {
        bracketDao.getBracketsByTournament(tournamentId).collect { localBrackets ->
            emit(Resource.Loading(localBrackets))

            if (forceRefresh && SupabaseConfig.isConfigured) {
                try {
                    val response = apiService.getBrackets("eq.$tournamentId")
                    if (response.isSuccessful && response.body() != null) {
                        val remoteBrackets = response.body()!!
                        if (remoteBrackets.isNotEmpty()) {
                            bracketDao.insertBrackets(remoteBrackets)
                        }
                        emit(Resource.Success(remoteBrackets, isOfflineCache = false))
                    } else {
                        emit(Resource.Success(localBrackets, isOfflineCache = true))
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Fetch brackets failed; using local Room cache: ${e.message}")
                    emit(Resource.Success(localBrackets, isOfflineCache = true))
                }
            } else {
                emit(Resource.Success(localBrackets, isOfflineCache = true))
            }
        }
    }.catch { error ->
        emit(Resource.Error(error.message ?: "Failed to stream brackets"))
    }.flowOn(ioDispatcher)

    override fun getResultsStream(tournamentId: String, forceRefresh: Boolean): Flow<Resource<List<ResultEntity>>> = flow {
        resultDao.getResultsForTournament(tournamentId).collect { localResults ->
            emit(Resource.Loading(localResults))

            if (forceRefresh && SupabaseConfig.isConfigured) {
                try {
                    val response = apiService.getResults("eq.$tournamentId")
                    if (response.isSuccessful && response.body() != null) {
                        val remoteList = response.body()!!
                        if (remoteList.isNotEmpty()) {
                            resultDao.insertResults(remoteList)
                        }
                        emit(Resource.Success(remoteList, isOfflineCache = false))
                    } else {
                        emit(Resource.Success(localResults, isOfflineCache = true))
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Fetch results failed; using cached: ${e.message}")
                    emit(Resource.Success(localResults, isOfflineCache = true))
                }
            } else {
                emit(Resource.Success(localResults, isOfflineCache = true))
            }
        }
    }.catch { error ->
        emit(Resource.Error(error.message ?: "Failed to stream results"))
    }.flowOn(ioDispatcher)

    override fun getLeaderboardStream(gameId: String?, forceRefresh: Boolean): Flow<Resource<List<LeaderboardCacheEntity>>> = flow {
        leaderboardDao.getCachedLeaderboard(gameId = gameId).collect { localCache ->
            emit(Resource.Loading(localCache))

            if (forceRefresh && SupabaseConfig.isConfigured) {
                try {
                    val response = apiService.getLeaderboard()
                    if (response.isSuccessful && response.body() != null) {
                        val remoteLeaderboard = response.body()!!
                        if (remoteLeaderboard.isNotEmpty()) {
                            leaderboardDao.insertLeaderboardEntries(remoteLeaderboard)
                        }
                        emit(Resource.Success(remoteLeaderboard, isOfflineCache = false))
                    } else {
                        emit(Resource.Success(localCache, isOfflineCache = true))
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Fetch leaderboard failed; using cached: ${e.message}")
                    emit(Resource.Success(localCache, isOfflineCache = true))
                }
            } else {
                emit(Resource.Success(localCache, isOfflineCache = true))
            }
        }
    }.catch { error ->
        emit(Resource.Error(error.message ?: "Failed to stream leaderboard"))
    }.flowOn(ioDispatcher)

    // =========================================================================
    // DIRECT LOCAL ROOM REACTIVE FLOWS (SSOT)
    // =========================================================================

    override fun getTournaments(): Flow<List<TournamentEntity>> = tournamentDao.getAllTournaments()
    override fun getTournamentById(tournamentId: String): Flow<TournamentEntity?> = tournamentDao.getTournamentById(tournamentId)
    override fun getParticipants(tournamentId: String): Flow<List<ParticipantEntity>> = participantDao.getParticipantsForTournament(tournamentId)
    override fun getBrackets(tournamentId: String): Flow<List<TournamentBracketEntity>> = bracketDao.getBracketsByTournament(tournamentId)
    override fun getAllBrackets(): Flow<List<TournamentBracketEntity>> = bracketDao.getAllBrackets()
    override fun getResults(tournamentId: String): Flow<List<ResultEntity>> = resultDao.getResultsForTournament(tournamentId)
    override fun getAllResults(): Flow<List<ResultEntity>> = resultDao.getAllResults()
    override fun getLikes(tournamentId: String): Flow<List<TournamentLikeEntity>> = likeDao.getLikesForTournament(tournamentId)
    override fun getComments(tournamentId: String): Flow<List<TournamentCommentEntity>> = commentDao.getCommentsForTournament(tournamentId)

    // =========================================================================
    // MUTATIONS WITH OPTIMISTIC ROOM PERSISTENCE & REMOTE BACKGROUND SYNC
    // =========================================================================

    override suspend fun insertTournament(tournament: TournamentEntity): Result<TournamentEntity> = withContext(ioDispatcher) {
        try {
            tournamentDao.insertTournament(tournament)

            if (SupabaseConfig.isConfigured) {
                try {
                    apiService.insertTournament(tournament)
                } catch (e: Exception) {
                    Log.w(TAG, "Remote insert tournament queued locally: ${e.message}")
                }
            }
            Result.success(tournament)
        } catch (e: Exception) {
            Log.e(TAG, "Insert tournament failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun updateTournament(tournament: TournamentEntity): Result<TournamentEntity> = withContext(ioDispatcher) {
        try {
            tournamentDao.updateTournament(tournament)

            if (SupabaseConfig.isConfigured) {
                try {
                    val map = mapOf(
                        "title" to tournament.title,
                        "description" to tournament.description,
                        "prize_pool_demo" to tournament.prize_pool_demo,
                        "status" to tournament.status,
                        "room_id" to tournament.room_id,
                        "room_password" to tournament.room_password
                    )
                    apiService.updateTournament("eq.${tournament.id}", map)
                } catch (e: Exception) {
                    Log.w(TAG, "Remote update tournament queued locally: ${e.message}")
                }
            }
            Result.success(tournament)
        } catch (e: Exception) {
            Log.e(TAG, "Update tournament failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun deleteTournament(tournamentId: String): Result<Unit> = withContext(ioDispatcher) {
        try {
            tournamentDao.deleteTournament(tournamentId)

            if (SupabaseConfig.isConfigured) {
                try {
                    apiService.deleteTournament("eq.$tournamentId")
                } catch (e: Exception) {
                    Log.w(TAG, "Remote delete tournament queued locally: ${e.message}")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Delete tournament failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun registerParticipant(participant: ParticipantEntity): Result<ParticipantEntity> = withContext(ioDispatcher) {
        try {
            val existing = participantDao.getParticipantDirect(participant.tournament_id, participant.user_id)
            if (existing != null) {
                return@withContext Result.failure(IllegalStateException("User is already registered for this tournament."))
            }

            // 1. Optimistic local Room registration
            participantDao.insertParticipant(participant)
            tournamentDao.incrementJoinedPlayers(participant.tournament_id)

            // 2. Remote Sync
            if (SupabaseConfig.isConfigured) {
                try {
                    apiService.insertParticipant(participant)
                } catch (e: Exception) {
                    Log.w(TAG, "Remote participant registration sync deferred: ${e.message}")
                }
            }

            Result.success(participant)
        } catch (e: Exception) {
            Log.e(TAG, "Register participant error: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun unregisterParticipant(tournamentId: String, userId: String): Result<Unit> = withContext(ioDispatcher) {
        try {
            participantDao.deleteParticipant(tournamentId, userId)
            tournamentDao.decrementJoinedPlayers(tournamentId)

            if (SupabaseConfig.isConfigured) {
                try {
                    apiService.deleteParticipant("eq.$tournamentId", "eq.$userId")
                } catch (e: Exception) {
                    Log.w(TAG, "Remote unregister participant sync deferred: ${e.message}")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun submitTournamentResult(result: ResultEntity): Result<ResultEntity> = withContext(ioDispatcher) {
        try {
            resultDao.insertResult(result)

            if (SupabaseConfig.isConfigured) {
                try {
                    apiService.insertResult(result)
                } catch (e: Exception) {
                    Log.w(TAG, "Remote submit result sync deferred: ${e.message}")
                }
            }
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateBracketMatch(
        matchId: String,
        teamAScore: Int,
        teamBScore: Int,
        winnerName: String?,
        winnerId: String?,
        status: String
    ): Result<Unit> = withContext(ioDispatcher) {
        try {
            bracketDao.updateMatchResult(
                id = matchId,
                teamAScore = teamAScore,
                teamBScore = teamBScore,
                winnerName = winnerName,
                winnerId = winnerId,
                status = status,
                now = System.currentTimeMillis()
            )

            if (SupabaseConfig.isConfigured) {
                try {
                    val updates = mapOf(
                        "team_a_score" to teamAScore,
                        "team_b_score" to teamBScore,
                        "winner_name" to winnerName,
                        "winner_id" to winnerId,
                        "status" to status,
                        "cached_at" to System.currentTimeMillis()
                    )
                    apiService.updateBracket("eq.$matchId", updates)
                } catch (e: Exception) {
                    Log.w(TAG, "Remote bracket update deferred: ${e.message}")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveBrackets(brackets: List<TournamentBracketEntity>): Result<Unit> = withContext(ioDispatcher) {
        try {
            bracketDao.insertBrackets(brackets)

            if (SupabaseConfig.isConfigured && brackets.isNotEmpty()) {
                try {
                    apiService.insertBrackets(brackets)
                } catch (e: Exception) {
                    Log.w(TAG, "Remote insert brackets deferred: ${e.message}")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleLike(tournamentId: String, userId: String): Result<Boolean> = withContext(ioDispatcher) {
        try {
            val hasLiked = likeDao.hasUserLikedDirect(tournamentId, userId) > 0
            if (hasLiked) {
                likeDao.deleteLike(tournamentId, userId)
                if (SupabaseConfig.isConfigured) {
                    try {
                        apiService.deleteTournamentLike("eq.$tournamentId", "eq.$userId")
                    } catch (e: Exception) {
                        Log.w(TAG, "Remote unlike sync deferred: ${e.message}")
                    }
                }
                Result.success(false)
            } else {
                val newLike = TournamentLikeEntity(
                    tournament_id = tournamentId,
                    user_id = userId
                )
                likeDao.insertLike(newLike)
                if (SupabaseConfig.isConfigured) {
                    try {
                        apiService.insertTournamentLike(newLike)
                    } catch (e: Exception) {
                        Log.w(TAG, "Remote like sync deferred: ${e.message}")
                    }
                }
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addComment(comment: TournamentCommentEntity): Result<TournamentCommentEntity> = withContext(ioDispatcher) {
        try {
            commentDao.insertComment(comment)

            if (SupabaseConfig.isConfigured) {
                try {
                    apiService.insertTournamentComment(comment)
                } catch (e: Exception) {
                    Log.w(TAG, "Remote comment sync deferred: ${e.message}")
                }
            }
            Result.success(comment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteComment(commentId: String): Result<Unit> = withContext(ioDispatcher) {
        try {
            commentDao.adminDeleteComment(commentId)

            if (SupabaseConfig.isConfigured) {
                try {
                    apiService.deleteTournamentComment("eq.$commentId")
                } catch (e: Exception) {
                    Log.w(TAG, "Remote delete comment sync deferred: ${e.message}")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // =========================================================================
    // EXPLICIT NETWORK REFRESH & SYNC
    // =========================================================================

    override suspend fun refreshTournament(tournamentId: String): Result<Unit> = withContext(ioDispatcher) {
        if (!SupabaseConfig.isConfigured) return@withContext Result.success(Unit)
        try {
            val tourRes = apiService.getTournamentById("eq.$tournamentId")
            if (tourRes.isSuccessful && !tourRes.body().isNullOrEmpty()) {
                tournamentDao.insertTournament(tourRes.body()!!.first())
            }

            val partRes = apiService.getParticipants("eq.$tournamentId")
            if (partRes.isSuccessful && !partRes.body().isNullOrEmpty()) {
                participantDao.insertParticipants(partRes.body()!!)
            }

            val brkRes = apiService.getBrackets("eq.$tournamentId")
            if (brkRes.isSuccessful && !brkRes.body().isNullOrEmpty()) {
                bracketDao.insertBrackets(brkRes.body()!!)
            }

            val resRes = apiService.getResults("eq.$tournamentId")
            if (resRes.isSuccessful && !resRes.body().isNullOrEmpty()) {
                resultDao.insertResults(resRes.body()!!)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun refreshAllTournaments(): Result<Unit> = withContext(ioDispatcher) {
        if (!SupabaseConfig.isConfigured) return@withContext Result.success(Unit)
        try {
            val response = apiService.getTournaments()
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                tournamentDao.insertTournaments(response.body()!!)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncLeaderboard(): Result<Unit> = withContext(ioDispatcher) {
        try {
            val profiles = profileDao.getAllProfiles().first()
            val results = resultDao.getAllResults().first()
            val tournaments = tournamentDao.getAllTournaments().first()

            val calculatedEntries = profiles.mapIndexed { index, profile ->
                val userRes = results.filter { it.user_id == profile.id }
                val wins = userRes.count { it.rank == 1 && it.result_status == "verified" }
                val totalScore = userRes.sumOf { it.score }
                val earnings = userRes.sumOf { res ->
                    if (res.rank == 1 && res.result_status == "verified") {
                        val t = tournaments.find { it.id == res.tournament_id }
                        t?.prize_pool_demo?.times(0.5) ?: 5000.0
                    } else if (res.rank == 2 && res.result_status == "verified") {
                        val t = tournaments.find { it.id == res.tournament_id }
                        t?.prize_pool_demo?.times(0.3) ?: 2000.0
                    } else {
                        0.0
                    }
                }
                val winRate = if (userRes.isNotEmpty()) (wins.toDouble() / userRes.size.toDouble()) * 100.0 else 0.0
                val tier = when {
                    earnings >= 40000.0 -> "Grandmaster 🏆"
                    earnings >= 25000.0 -> "Master ⭐"
                    earnings >= 15000.0 -> "Diamond 💎"
                    earnings >= 8000.0 -> "Platinum ⚔️"
                    else -> "Challenger 🛡️"
                }

                LeaderboardCacheEntity(
                    id = "lead_${profile.id}_ALL_TIME",
                    user_id = profile.id,
                    rank = index + 1,
                    username = profile.username,
                    display_name = profile.display_name ?: profile.username,
                    avatar_url = profile.avatar_url,
                    player_id = profile.player_id,
                    total_earnings = earnings,
                    total_score = totalScore,
                    wins = wins,
                    tournaments_played = userRes.size.coerceAtLeast(1),
                    win_rate = winRate,
                    tier_title = tier,
                    country = profile.country,
                    is_verified = profile.is_phone_verified || profile.is_email_verified,
                    timeframe = "ALL_TIME",
                    last_cached_at = System.currentTimeMillis()
                )
            }.sortedByDescending { it.total_earnings * 10 + it.total_score }
                .mapIndexed { idx, entity -> entity.copy(rank = idx + 1) }

            if (calculatedEntries.isNotEmpty()) {
                leaderboardDao.insertLeaderboardEntries(calculatedEntries)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
