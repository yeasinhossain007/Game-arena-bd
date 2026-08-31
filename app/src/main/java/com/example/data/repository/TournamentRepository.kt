package com.example.data.repository

import com.example.data.model.ParticipantEntity
import com.example.data.model.ResultEntity
import com.example.data.model.TournamentBracketEntity
import com.example.data.model.TournamentCommentEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentLikeEntity
import com.example.data.model.LeaderboardCacheEntity
import com.example.data.util.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface governing tournament operations and caching contracts.
 * Coordinates local Room persistence and remote REST endpoints following offline-first architecture.
 */
interface TournamentRepository {

    // --- Offline-First Reactive Streams with Resource State ---
    fun getTournamentsStream(forceRefresh: Boolean = false): Flow<Resource<List<TournamentEntity>>>
    fun getTournamentByIdStream(tournamentId: String, forceRefresh: Boolean = false): Flow<Resource<TournamentEntity?>>
    fun getParticipantsStream(tournamentId: String, forceRefresh: Boolean = false): Flow<Resource<List<ParticipantEntity>>>
    fun getBracketsStream(tournamentId: String, forceRefresh: Boolean = false): Flow<Resource<List<TournamentBracketEntity>>>
    fun getResultsStream(tournamentId: String, forceRefresh: Boolean = false): Flow<Resource<List<ResultEntity>>>
    fun getLeaderboardStream(gameId: String? = null, forceRefresh: Boolean = false): Flow<Resource<List<LeaderboardCacheEntity>>>

    // --- Direct Local Room Reactive Flows (Single Source of Truth) ---
    fun getTournaments(): Flow<List<TournamentEntity>>
    fun getTournamentById(tournamentId: String): Flow<TournamentEntity?>
    fun getParticipants(tournamentId: String): Flow<List<ParticipantEntity>>
    fun getBrackets(tournamentId: String): Flow<List<TournamentBracketEntity>>
    fun getAllBrackets(): Flow<List<TournamentBracketEntity>>
    fun getResults(tournamentId: String): Flow<List<ResultEntity>>
    fun getAllResults(): Flow<List<ResultEntity>>
    fun getLikes(tournamentId: String): Flow<List<TournamentLikeEntity>>
    fun getComments(tournamentId: String): Flow<List<TournamentCommentEntity>>

    // --- Offline-First Write & Synchronization Operations ---
    suspend fun insertTournament(tournament: TournamentEntity): Result<TournamentEntity>
    suspend fun updateTournament(tournament: TournamentEntity): Result<TournamentEntity>
    suspend fun deleteTournament(tournamentId: String): Result<Unit>

    suspend fun registerParticipant(participant: ParticipantEntity): Result<ParticipantEntity>
    suspend fun unregisterParticipant(tournamentId: String, userId: String): Result<Unit>
    suspend fun submitTournamentResult(result: ResultEntity): Result<ResultEntity>

    suspend fun updateBracketMatch(
        matchId: String,
        teamAScore: Int,
        teamBScore: Int,
        winnerName: String?,
        winnerId: String?,
        status: String
    ): Result<Unit>

    suspend fun saveBrackets(brackets: List<TournamentBracketEntity>): Result<Unit>

    suspend fun toggleLike(tournamentId: String, userId: String): Result<Boolean>
    suspend fun addComment(comment: TournamentCommentEntity): Result<TournamentCommentEntity>
    suspend fun deleteComment(commentId: String): Result<Unit>

    // --- Explicit Network Sync Triggers ---
    suspend fun refreshTournament(tournamentId: String): Result<Unit>
    suspend fun refreshAllTournaments(): Result<Unit>
    suspend fun syncLeaderboard(): Result<Unit>
}
