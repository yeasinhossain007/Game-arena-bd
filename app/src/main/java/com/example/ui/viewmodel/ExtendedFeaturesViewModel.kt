package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DailyMissionEntity
import com.example.data.model.DailyStreakEntity
import com.example.data.model.LiveStreamEntity
import com.example.data.model.LiveStreamMessageEntity
import com.example.data.model.NewsArticleEntity
import com.example.data.model.PlayerFollowEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.ReferralInviteEntity
import com.example.data.model.SupportTicketEntity
import com.example.data.model.TicketMessageEntity
import com.example.data.model.TournamentReminderEntity
import com.example.data.model.UserDailyMissionEntity
import com.example.data.model.UserReferralStatsEntity
import com.example.data.repository.GameArenaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ExtendedFeaturesViewModel(
    private val repository: GameArenaRepository
) : ViewModel() {

    private val extendedRepo = repository.extendedFeaturesRepository
    private val helpRepo = repository.helpSupportRepository

    // Current User Context
    private val _currentUserId = MutableStateFlow("user_me")
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    private val _currentUserProfile = MutableStateFlow<ProfileEntity?>(null)
    val currentUserProfile: StateFlow<ProfileEntity?> = _currentUserProfile.asStateFlow()

    // Snackbar / Feedback message
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun showSnackbar(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun setCurrentUser(userId: String, profile: ProfileEntity?) {
        _currentUserId.value = userId
        _currentUserProfile.value = profile
        viewModelScope.launch {
            if (profile != null) {
                extendedRepo.getOrCreateReferralStats(userId, profile.username)
            }
        }
    }

    // =========================================================================
    // 6. REFERRAL & INVITE SYSTEM
    // =========================================================================

    val referralStats: StateFlow<UserReferralStatsEntity?> = _currentUserId
        .flatMapLatest { userId -> extendedRepo.getUserReferralStats(userId) }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val referralInvites: StateFlow<List<ReferralInviteEntity>> = _currentUserId
        .flatMapLatest { userId -> extendedRepo.getInvitesForUser(userId) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun redeemReferralCode(code: String) {
        viewModelScope.launch {
            val userId = _currentUserId.value
            val userName = _currentUserProfile.value?.in_game_name ?: "GameArena Player"
            val result = extendedRepo.redeemReferralCode(userId, userName, code)
            result.onSuccess { msg ->
                _snackbarMessage.value = msg
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Failed to redeem referral code"
            }
        }
    }

    fun claimAllReferralRewards() {
        viewModelScope.launch {
            val userId = _currentUserId.value
            val result = extendedRepo.claimAllReferralRewards(userId)
            result.onSuccess { amount ->
                _snackbarMessage.value = "Successfully claimed ৳$amount referral bonus to your wallet!"
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Failed to claim referral rewards"
            }
        }
    }

    // =========================================================================
    // 7. DAILY MISSIONS & STREAKS
    // =========================================================================

    val activeMissions: StateFlow<List<DailyMissionEntity>> = extendedRepo.getActiveMissions()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val userMissionsToday: StateFlow<List<UserDailyMissionEntity>> = _currentUserId
        .flatMapLatest { userId -> extendedRepo.getUserMissionsToday(userId) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val dailyStreak: StateFlow<DailyStreakEntity?> = _currentUserId
        .flatMapLatest { userId -> extendedRepo.getDailyStreak(userId) }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    fun claimDailyCheckIn() {
        viewModelScope.launch {
            val userId = _currentUserId.value
            val result = extendedRepo.claimDailyCheckIn(userId)
            result.onSuccess { (streak, xp) ->
                _snackbarMessage.value = "🔥 Day $streak Streak Bonus Claimed! +${xp} XP & Coins added!"
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Check-in failed"
            }
        }
    }

    fun claimMissionReward(missionId: String) {
        viewModelScope.launch {
            val userId = _currentUserId.value
            val result = extendedRepo.claimMissionReward(userId, missionId)
            result.onSuccess { (xp, coins) ->
                _snackbarMessage.value = "🎉 Mission Reward Claimed! +${xp} XP, +৳$coins"
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Failed to claim reward"
            }
        }
    }

    fun trackMission(missionType: String) {
        viewModelScope.launch {
            val userId = _currentUserId.value
            extendedRepo.trackMissionProgress(userId, missionType, 1)
        }
    }

    // =========================================================================
    // 8. LIVE STREAMS & HIGHLIGHTS
    // =========================================================================

    val allStreams: StateFlow<List<LiveStreamEntity>> = extendedRepo.getAllStreams()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val activeLiveStreams: StateFlow<List<LiveStreamEntity>> = extendedRepo.getActiveLiveStreams()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val matchHighlights: StateFlow<List<LiveStreamEntity>> = extendedRepo.getMatchHighlights()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedStreamId = MutableStateFlow<String?>(null)
    val selectedStreamId: StateFlow<String?> = _selectedStreamId.asStateFlow()

    val selectedStream: StateFlow<LiveStreamEntity?> = _selectedStreamId
        .flatMapLatest { id ->
            if (id != null) extendedRepo.getStreamById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val streamMessages: StateFlow<List<LiveStreamMessageEntity>> = _selectedStreamId
        .flatMapLatest { id ->
            if (id != null) extendedRepo.getStreamMessages(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun selectStream(streamId: String) {
        _selectedStreamId.value = streamId
    }

    fun clearSelectedStream() {
        _selectedStreamId.value = null
    }

    fun sendStreamMessage(message: String) {
        val streamId = _selectedStreamId.value ?: return
        val userId = _currentUserId.value
        val profile = _currentUserProfile.value
        val userName = profile?.in_game_name ?: "Player"
        val isAdmin = profile?.role.equals("admin", ignoreCase = true)

        viewModelScope.launch {
            extendedRepo.sendStreamMessage(
                streamId = streamId,
                userId = userId,
                userName = userName,
                message = message,
                isCaster = isAdmin,
                badge = if (isAdmin) "VIP" else "PRO"
            )
        }
    }

    fun likeStream(streamId: String) {
        viewModelScope.launch {
            extendedRepo.likeStream(streamId)
        }
    }

    fun saveStream(stream: LiveStreamEntity) {
        viewModelScope.launch {
            extendedRepo.saveStream(stream)
            _snackbarMessage.value = "Live stream stream saved!"
        }
    }

    fun deleteStream(streamId: String) {
        viewModelScope.launch {
            extendedRepo.deleteStream(streamId)
            _snackbarMessage.value = "Stream deleted"
        }
    }

    // =========================================================================
    // 9. PLAYER FOLLOW & PUBLIC PROFILE
    // =========================================================================

    private val _viewingUserId = MutableStateFlow<String?>(null)
    val viewingUserId: StateFlow<String?> = _viewingUserId.asStateFlow()

    private val _viewingProfile = MutableStateFlow<ProfileEntity?>(null)
    val viewingProfile: StateFlow<ProfileEntity?> = _viewingProfile.asStateFlow()

    val isFollowingViewingPlayer: StateFlow<Boolean> = _viewingUserId
        .flatMapLatest { targetId ->
            if (targetId != null) {
                extendedRepo.isFollowing(_currentUserId.value, targetId)
            } else flowOf(false)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    val viewingFollowersCount: StateFlow<Int> = _viewingUserId
        .flatMapLatest { targetId ->
            if (targetId != null) extendedRepo.getFollowerCount(targetId) else flowOf(0)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val viewingFollowingCount: StateFlow<Int> = _viewingUserId
        .flatMapLatest { targetId ->
            if (targetId != null) extendedRepo.getFollowingCount(targetId) else flowOf(0)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val userFollowingList: StateFlow<List<PlayerFollowEntity>> = _currentUserId
        .flatMapLatest { userId -> extendedRepo.getFollowingList(userId) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun loadPublicProfile(userId: String) {
        _viewingUserId.value = userId
        viewModelScope.launch {
            val profile = extendedRepo.getProfileById(userId)
            _viewingProfile.value = profile
        }
    }

    fun toggleFollowViewingPlayer() {
        val targetId = _viewingUserId.value ?: return
        val myId = _currentUserId.value
        viewModelScope.launch {
            val result = extendedRepo.toggleFollowPlayer(myId, targetId)
            result.onSuccess { isNowFollowing ->
                _snackbarMessage.value = if (isNowFollowing) "Following player!" else "Unfollowed player"
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Failed to update follow state"
            }
        }
    }

    fun toggleFollow(targetUserId: String) {
        val myId = _currentUserId.value
        viewModelScope.launch {
            val result = extendedRepo.toggleFollowPlayer(myId, targetUserId)
            result.onSuccess { isNowFollowing ->
                _snackbarMessage.value = if (isNowFollowing) "Following player!" else "Unfollowed player"
            }
        }
    }

    // =========================================================================
    // 10. TOURNAMENT REMINDERS
    // =========================================================================

    val userReminders: StateFlow<List<TournamentReminderEntity>> = _currentUserId
        .flatMapLatest { userId -> extendedRepo.getUserReminders(userId) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun toggleTournamentReminder(
        tournamentId: String,
        tournamentTitle: String,
        gameName: String,
        reminderType: String,
        scheduledTime: Long
    ) {
        val userId = _currentUserId.value
        viewModelScope.launch {
            val result = extendedRepo.toggleTournamentReminder(
                userId = userId,
                tournamentId = tournamentId,
                tournamentTitle = tournamentTitle,
                gameName = gameName,
                reminderType = reminderType,
                scheduledTime = scheduledTime
            )
            result.onSuccess { enabled ->
                _snackbarMessage.value = if (enabled) "⏰ Reminder set for $tournamentTitle!" else "Reminder removed"
            }
        }
    }

    fun deleteReminder(reminderId: String) {
        viewModelScope.launch {
            extendedRepo.deleteReminder(reminderId)
            _snackbarMessage.value = "Reminder removed"
        }
    }

    // =========================================================================
    // 11. SUPPORT TICKET CHAT
    // =========================================================================

    private val _activeTicketId = MutableStateFlow<String?>(null)
    val activeTicketId: StateFlow<String?> = _activeTicketId.asStateFlow()

    private val _activeTicket = MutableStateFlow<SupportTicketEntity?>(null)
    val activeTicket: StateFlow<SupportTicketEntity?> = _activeTicket.asStateFlow()

    val ticketMessages: StateFlow<List<TicketMessageEntity>> = _activeTicketId
        .flatMapLatest { ticketId ->
            if (ticketId != null) extendedRepo.getTicketMessages(ticketId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun loadTicket(ticketId: String) {
        _activeTicketId.value = ticketId
        viewModelScope.launch {
            val ticket = extendedRepo.getTicketById(ticketId)
            _activeTicket.value = ticket
        }
    }

    fun sendTicketMessage(message: String, attachmentUrl: String? = null) {
        val ticketId = _activeTicketId.value ?: return
        val userId = _currentUserId.value
        val profile = _currentUserProfile.value
        val senderName = profile?.in_game_name ?: "User"
        val senderRole = if (profile?.role.equals("admin", ignoreCase = true)) "admin" else "user"

        viewModelScope.launch {
            val result = extendedRepo.sendTicketMessage(
                ticketId = ticketId,
                senderId = userId,
                senderName = senderName,
                senderRole = senderRole,
                message = message,
                attachmentUrl = attachmentUrl
            )
            result.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Failed to send message"
            }
        }
    }

    fun updateTicketStatus(ticketId: String, status: String) {
        viewModelScope.launch {
            extendedRepo.updateTicketStatus(ticketId, status)
            loadTicket(ticketId)
            _snackbarMessage.value = "Ticket status updated to $status"
        }
    }

    // =========================================================================
    // 12. NEWS & GAMING UPDATES
    // =========================================================================

    val publishedNews: StateFlow<List<NewsArticleEntity>> = extendedRepo.getPublishedNews()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allNewsAdmin: StateFlow<List<NewsArticleEntity>> = extendedRepo.getAllNewsAdmin()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val userLikedArticleIds: StateFlow<List<String>> = _currentUserId
        .flatMapLatest { userId -> extendedRepo.getUserLikedArticleIds(userId) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val userBookmarkedArticleIds: StateFlow<List<String>> = _currentUserId
        .flatMapLatest { userId -> extendedRepo.getUserBookmarkedArticleIds(userId) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedNewsArticleId = MutableStateFlow<String?>(null)
    val selectedNewsArticleId: StateFlow<String?> = _selectedNewsArticleId.asStateFlow()

    val selectedArticle: StateFlow<NewsArticleEntity?> = _selectedNewsArticleId
        .flatMapLatest { id ->
            if (id != null) extendedRepo.getNewsArticleById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    fun selectArticle(articleId: String) {
        _selectedNewsArticleId.value = articleId
        viewModelScope.launch {
            extendedRepo.recordArticleView(articleId)
        }
    }

    fun toggleLikeArticle(articleId: String) {
        val userId = _currentUserId.value
        viewModelScope.launch {
            extendedRepo.toggleLikeArticle(articleId, userId)
        }
    }

    fun toggleBookmarkArticle(articleId: String) {
        val userId = _currentUserId.value
        viewModelScope.launch {
            val result = extendedRepo.toggleBookmarkArticle(articleId, userId)
            result.onSuccess { bookmarked ->
                _snackbarMessage.value = if (bookmarked) "Article saved to bookmarks" else "Article removed from bookmarks"
            }
        }
    }

    fun saveNewsArticle(article: NewsArticleEntity) {
        viewModelScope.launch {
            extendedRepo.saveArticle(article)
            _snackbarMessage.value = "Article published successfully!"
        }
    }

    fun deleteNewsArticle(articleId: String) {
        viewModelScope.launch {
            extendedRepo.deleteArticle(articleId)
            _snackbarMessage.value = "Article deleted"
        }
    }
}
