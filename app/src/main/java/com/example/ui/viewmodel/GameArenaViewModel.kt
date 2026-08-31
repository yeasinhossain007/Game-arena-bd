package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AiConversationEntity
import com.example.data.model.AiMessageEntity
import com.example.data.model.AiSupportSettingsEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.BankAccountEntity
import com.example.data.model.BrandSettingsEntity
import com.example.data.model.CartItemEntity
import com.example.data.model.CartItemWithProduct
import com.example.data.model.ContactSettingsEntity
import com.example.data.model.FaqEntity
import com.example.data.model.GameEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity
import com.example.data.model.OrderWithItems
import com.example.data.model.ParticipantEntity
import com.example.data.model.PaymentGatewayLogEntity
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.PaymentProofEntity
import com.example.data.model.ProductEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.ResultEntity
import com.example.data.model.SupportTicketEntity
import com.example.data.model.TournamentEntity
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
import com.example.data.model.BannedRecordEntity
import com.example.data.model.DeviceSessionEntity
import com.example.data.model.SecuritySettingsEntity
import com.example.data.model.TournamentMediaEntity
import com.example.data.model.WalletEntity
import com.example.data.model.WalletTransactionEntity
import com.example.data.model.WithdrawalRequestEntity
import com.example.data.payment.PaymentResult
import com.example.data.payment.ProviderConfigInfo
import com.example.data.payment.VerificationResult
import com.example.data.repository.GameArenaRepository
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed class ScreenNav {
    data object Home : ScreenNav()
    data object Games : ScreenNav()
    data object Tournaments : ScreenNav()
    data object Leaderboard : ScreenNav()
    data object Wallet : ScreenNav()
    data object Profile : ScreenNav()
    data object MyMatches : ScreenNav()
    data object Notifications : ScreenNav()
    data object Auth : ScreenNav()
    data object AdminPayment : ScreenNav()
    data object HelpCenter : ScreenNav()
    data object AiSupport : ScreenNav()
    data object AdminHelpCenter : ScreenNav()
    data object Shop : ScreenNav()
    data object AdminShop : ScreenNav()
    data object AdminPanel : ScreenNav()
    data class TournamentDetail(val tournamentId: String) : ScreenNav()
    data object ClanHub : ScreenNav()
    data class ClanDetail(val clanId: String) : ScreenNav()
    data object PlayerProgress : ScreenNav()
    data object SecuritySettings : ScreenNav()
    data object AdminModeration : ScreenNav()
    data object ReferralAndMissions : ScreenNav()
    data object LiveStreamsAndNews : ScreenNav()
}

data class LeaderboardPlayer(
    val profile: ProfileEntity,
    val totalScore: Double,
    val tournamentsPlayed: Int,
    val wins: Int,
    val totalEarnings: Double
)

class GameArenaViewModel(
    private val repository: GameArenaRepository
) : ViewModel() {

    private val paymentRepo = repository.paymentRepository
    private val helpSupportRepo = repository.helpSupportRepository
    private val shopRepo = repository.shopRepository

    // Active User & Auth State
    private val _currentUserId = MutableStateFlow("user_me")
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    private val _isUserLoggedIn = MutableStateFlow(true)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    private val _authMode = MutableStateFlow("login") // login, register, otp, forgot_password
    val authMode: StateFlow<String> = _authMode.asStateFlow()

    private val _generatedOtp = MutableStateFlow("")
    val generatedOtp: StateFlow<String> = _generatedOtp.asStateFlow()

    private val _otpBannerMessage = MutableStateFlow<String?>(null)
    val otpBannerMessage: StateFlow<String?> = _otpBannerMessage.asStateFlow()

    private val _authErrorMessage = MutableStateFlow<String?>(null)
    val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    // Navigation & UI View State with explicit BackStack
    private val _currentScreen = MutableStateFlow<ScreenNav>(ScreenNav.Home)
    val currentScreen: StateFlow<ScreenNav> = _currentScreen.asStateFlow()

    private val _navStack = MutableStateFlow<List<ScreenNav>>(listOf(ScreenNav.Home))
    val navStack: StateFlow<List<ScreenNav>> = _navStack.asStateFlow()

    // Filters
    private val _selectedGameFilter = MutableStateFlow<String?>(null) // null = all
    val selectedGameFilter: StateFlow<String?> = _selectedGameFilter.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow("all") // all, live, registration_open, upcoming, completed
    val selectedStatusFilter: StateFlow<String> = _selectedStatusFilter.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow("all") // all, solo, duo, squad
    val selectedTypeFilter: StateFlow<String> = _selectedTypeFilter.asStateFlow()

    private val _rankingTimeFilter = MutableStateFlow("global") // global, weekly, monthly, game
    val rankingTimeFilter: StateFlow<String> = _rankingTimeFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Payment & Sandbox State
    private val _isSandboxMode = MutableStateFlow(false)
    val isSandboxMode: StateFlow<Boolean> = _isSandboxMode.asStateFlow()

    private val _activePaymentResult = MutableStateFlow<PaymentResult?>(null)
    val activePaymentResult: StateFlow<PaymentResult?> = _activePaymentResult.asStateFlow()

    private val _isPaymentActionInProgress = MutableStateFlow(false)
    val isPaymentActionInProgress: StateFlow<Boolean> = _isPaymentActionInProgress.asStateFlow()

    // Selected Tournament for Details
    private val _selectedTournamentId = MutableStateFlow<String?>(null)
    val selectedTournamentId: StateFlow<String?> = _selectedTournamentId.asStateFlow()

    // Dialogs State
    private val _registerDialogTournament = MutableStateFlow<TournamentEntity?>(null)
    val registerDialogTournament: StateFlow<TournamentEntity?> = _registerDialogTournament.asStateFlow()

    private val _submitScoreDialogTournament = MutableStateFlow<TournamentEntity?>(null)
    val submitScoreDialogTournament: StateFlow<TournamentEntity?> = _submitScoreDialogTournament.asStateFlow()

    private val _showCreateTournamentDialog = MutableStateFlow(false)
    val showCreateTournamentDialog: StateFlow<Boolean> = _showCreateTournamentDialog.asStateFlow()

    private val _showEditProfileDialog = MutableStateFlow(false)
    val showEditProfileDialog: StateFlow<Boolean> = _showEditProfileDialog.asStateFlow()

    private val _showBrandSettingsDialog = MutableStateFlow(false)
    val showBrandSettingsDialog: StateFlow<Boolean> = _showBrandSettingsDialog.asStateFlow()

    // Tournament Data Loading & Processing States
    private val _isTournamentLoading = MutableStateFlow(false)
    val isTournamentLoading: StateFlow<Boolean> = _isTournamentLoading.asStateFlow()

    private val _isTournamentProcessing = MutableStateFlow(false)
    val isTournamentProcessing: StateFlow<Boolean> = _isTournamentProcessing.asStateFlow()

    // Toast / Feedback message
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Data Flows from Repository
    val allGames: StateFlow<List<GameEntity>> = repository.getAllGames()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTournaments: StateFlow<List<TournamentEntity>> = repository.getAllTournaments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProfiles: StateFlow<List<ProfileEntity>> = repository.getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentProfile: StateFlow<ProfileEntity?> = _currentUserId.flatMapLatest { userId ->
        repository.getProfile(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userParticipations: StateFlow<List<ParticipantEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getUserParticipations(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userResults: StateFlow<List<ResultEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getResultsForUser(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allResults: StateFlow<List<ResultEntity>> = repository.getAllResults()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getNotificationsForUser(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotifCount: StateFlow<Int> = _currentUserId.flatMapLatest { userId ->
        repository.getUnreadCount(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val allLikes: StateFlow<List<com.example.data.model.TournamentLikeEntity>> = repository.getAllLikes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allComments: StateFlow<List<com.example.data.model.TournamentCommentEntity>> = repository.getAllComments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnnouncements: StateFlow<List<com.example.data.model.AnnouncementEntity>> = repository.getAllAnnouncements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAnnouncements: StateFlow<List<com.example.data.model.AnnouncementEntity>> = repository.getActiveAnnouncements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ==========================================
    // PAYMENT & WALLET FLOWS (ROOM INTEGRATION)
    // ==========================================

    val paymentMethods: StateFlow<List<PaymentMethodEntity>> = paymentRepo.getAllPaymentMethods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userWallet: StateFlow<WalletEntity?> = _currentUserId.flatMapLatest { userId ->
        paymentRepo.getWalletForUser(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userWalletTransactions: StateFlow<List<WalletTransactionEntity>> = _currentUserId.flatMapLatest { userId ->
        paymentRepo.getWalletTransactionsForUser(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWalletTransactions: StateFlow<List<WalletTransactionEntity>> = paymentRepo.getAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = _currentUserId.flatMapLatest { userId ->
        paymentRepo.getWithdrawalsForUser(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = paymentRepo.getAllWithdrawals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = paymentRepo.getPendingWithdrawals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingProofs: StateFlow<List<PaymentProofEntity>> = paymentRepo.getAllPendingProofs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProofs: StateFlow<List<PaymentProofEntity>> = paymentRepo.getAllProofs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userBankAccounts: StateFlow<List<BankAccountEntity>> = _currentUserId.flatMapLatest { userId ->
        paymentRepo.getBankAccountsForUser(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gatewayLogs: StateFlow<List<PaymentGatewayLogEntity>> = paymentRepo.getAllGatewayLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getProviderConfigs(): List<ProviderConfigInfo> = paymentRepo.getProviderConfigInfos()

    // ==========================================
    // HELP CENTER & AI SUPPORT FLOWS
    // ==========================================

    private val _currentAiConversationId = MutableStateFlow<String?>(null)
    val currentAiConversationId: StateFlow<String?> = _currentAiConversationId.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _aiErrorMessage = MutableStateFlow<String?>(null)
    val aiErrorMessage: StateFlow<String?> = _aiErrorMessage.asStateFlow()

    private val _isAiSupportModalOpen = MutableStateFlow(false)
    val isAiSupportModalOpen: StateFlow<Boolean> = _isAiSupportModalOpen.asStateFlow()

    val aiMessages: StateFlow<List<AiMessageEntity>> = _currentAiConversationId.flatMapLatest { convId ->
        if (convId != null) helpSupportRepo.getMessagesForConversation(convId) else kotlinx.coroutines.flow.flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiSettings: StateFlow<AiSupportSettingsEntity?> = helpSupportRepo.getAiSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeFaqs: StateFlow<List<FaqEntity>> = helpSupportRepo.getActiveFaqs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFaqs: StateFlow<List<FaqEntity>> = helpSupportRepo.getAllFaqs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contactSettings: StateFlow<ContactSettingsEntity?> = helpSupportRepo.getContactSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val brandSettings: StateFlow<BrandSettingsEntity?> = helpSupportRepo.getBrandSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userSupportTickets: StateFlow<List<SupportTicketEntity>> = _currentUserId.flatMapLatest { userId ->
        helpSupportRepo.getTicketsForUser(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSupportTickets: StateFlow<List<SupportTicketEntity>> = helpSupportRepo.getAllTickets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ==========================================
    // SHOP & GAMING STORE FLOWS
    // ==========================================

    val allProducts: StateFlow<List<ProductEntity>> = shopRepo.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProducts: StateFlow<List<ProductEntity>> = shopRepo.getActiveProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val featuredProducts: StateFlow<List<ProductEntity>> = shopRepo.getFeaturedProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userCartItems: StateFlow<List<CartItemWithProduct>> = _currentUserId.flatMapLatest { userId ->
        shopRepo.getCartItemsWithProducts(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItemCount: StateFlow<Int> = _currentUserId.flatMapLatest { userId ->
        shopRepo.getCartItemCount(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val userOrders: StateFlow<List<OrderWithItems>> = _currentUserId.flatMapLatest { userId ->
        shopRepo.getOrdersForUser(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderWithItems>> = shopRepo.getAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Tournament Details Data
    val selectedTournament: StateFlow<TournamentEntity?> = _selectedTournamentId.flatMapLatest { id ->
        if (id != null) repository.getTournament(id) else kotlinx.coroutines.flow.flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedTournamentParticipants: StateFlow<List<ParticipantEntity>> = _selectedTournamentId.flatMapLatest { id ->
        if (id != null) repository.getParticipantsForTournament(id) else kotlinx.coroutines.flow.flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedTournamentResults: StateFlow<List<ResultEntity>> = _selectedTournamentId.flatMapLatest { id ->
        if (id != null) repository.getResultsForTournament(id) else kotlinx.coroutines.flow.flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Tournaments
    val filteredTournaments: StateFlow<List<TournamentEntity>> = combine(
        allTournaments,
        _selectedGameFilter,
        _selectedStatusFilter,
        _selectedTypeFilter,
        _searchQuery
    ) { tournaments, gameFilter, statusFilter, typeFilter, query ->
        tournaments.filter { t ->
            val matchesGame = gameFilter == null || t.game_id == gameFilter
            val matchesStatus = when (statusFilter) {
                "all" -> true
                else -> t.status.equals(statusFilter, ignoreCase = true)
            }
            val matchesType = when (typeFilter) {
                "all" -> true
                else -> t.tournament_type.equals(typeFilter, ignoreCase = true)
            }
            val matchesQuery = query.isBlank() ||
                    t.title.contains(query, ignoreCase = true) ||
                    t.description.contains(query, ignoreCase = true) ||
                    t.tournament_type.contains(query, ignoreCase = true)

            matchesGame && matchesStatus && matchesType && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Leaderboard Aggregation
    val topPlayers: StateFlow<List<LeaderboardPlayer>> = combine(
        allProfiles,
        allResults,
        allTournaments
    ) { profiles, results, tournaments ->
        profiles.map { profile ->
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
            LeaderboardPlayer(
                profile = profile,
                totalScore = totalScore,
                tournamentsPlayed = userRes.size.coerceAtLeast(1),
                wins = wins,
                totalEarnings = earnings
            )
        }.sortedByDescending { it.totalEarnings * 10 + it.totalScore }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Offline Cached Tournament Brackets
    val allBrackets: StateFlow<List<TournamentBracketEntity>> =
        repository.getAllTournamentBracketsFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentTournamentBrackets: StateFlow<List<TournamentBracketEntity>> = _selectedTournamentId
        .flatMapLatest { tournamentId ->
            if (tournamentId.isNullOrBlank()) {
                kotlinx.coroutines.flow.flowOf(emptyList())
            } else {
                repository.getTournamentBracketsFlow(tournamentId)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Offline Cached Leaderboard Standings
    val cachedLeaderboard: StateFlow<List<LeaderboardCacheEntity>> =
        repository.getAllCachedLeaderboardFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                repository.ensureInitialized()
            } catch (e: Exception) {
                android.util.Log.e("GameArenaVM", "Init repo error: ${e.message}", e)
            }
            try {
                paymentRepo.ensureWalletExists(_currentUserId.value)
            } catch (e: Exception) {
                android.util.Log.e("GameArenaVM", "Init wallet error: ${e.message}", e)
            }
        }

        // Periodically keep offline leaderboard cache in sync with local Room profiles & results
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            combine(allProfiles, allResults, allTournaments) { profiles, results, tournaments ->
                if (profiles.isNotEmpty()) {
                    repository.syncLeaderboardToCache(profiles, results, tournaments)
                }
            }.collect {}
        }
    }

    // Actions
    fun hasOpenDialogOrModal(): Boolean {
        return _registerDialogTournament.value != null ||
                _submitScoreDialogTournament.value != null ||
                _showCreateTournamentDialog.value ||
                _showEditProfileDialog.value ||
                _showBrandSettingsDialog.value ||
                _isAiSupportModalOpen.value
    }

    fun canNavigateBack(): Boolean {
        return hasOpenDialogOrModal() || _navStack.value.size > 1 || _currentScreen.value !is ScreenNav.Home
    }

    fun navigateTo(screen: ScreenNav, addToBackStack: Boolean = true) {
        if (_currentScreen.value == screen) return

        if (screen is ScreenNav.Home) {
            _navStack.value = listOf(ScreenNav.Home)
        } else if (addToBackStack) {
            val current = _navStack.value.toMutableList()
            if (current.lastOrNull() != screen) {
                current.add(screen)
            }
            _navStack.value = current
        }

        _currentScreen.value = screen
        if (screen is ScreenNav.TournamentDetail) {
            _selectedTournamentId.value = screen.tournamentId
        }
    }

    fun navigateBack(): Boolean {
        // Priority 1: Dismiss active overlay dialogs / modals
        if (_registerDialogTournament.value != null) {
            _registerDialogTournament.value = null
            return true
        }
        if (_submitScoreDialogTournament.value != null) {
            _submitScoreDialogTournament.value = null
            return true
        }
        if (_showCreateTournamentDialog.value) {
            _showCreateTournamentDialog.value = false
            return true
        }
        if (_showEditProfileDialog.value) {
            _showEditProfileDialog.value = false
            return true
        }
        if (_showBrandSettingsDialog.value) {
            _showBrandSettingsDialog.value = false
            return true
        }
        if (_isAiSupportModalOpen.value) {
            _isAiSupportModalOpen.value = false
            return true
        }

        // Priority 2: Pop back stack history
        val currentStack = _navStack.value
        if (currentStack.size > 1) {
            val updated = currentStack.dropLast(1)
            _navStack.value = updated
            val prev = updated.last()
            _currentScreen.value = prev
            if (prev is ScreenNav.TournamentDetail) {
                _selectedTournamentId.value = prev.tournamentId
            }
            return true
        } else {
            if (_currentScreen.value !is ScreenNav.Home) {
                _currentScreen.value = ScreenNav.Home
                _navStack.value = listOf(ScreenNav.Home)
                return true
            }
            // Already on Home screen with empty history
            return false
        }
    }

    fun setGameFilter(gameId: String?) {
        _selectedGameFilter.value = gameId
    }

    fun setStatusFilter(status: String) {
        _selectedStatusFilter.value = status
    }

    fun setTypeFilter(type: String) {
        _selectedTypeFilter.value = type
    }

    fun setRankingTimeFilter(filter: String) {
        _rankingTimeFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSandboxMode(enabled: Boolean) {
        _isSandboxMode.value = enabled
        _snackbarMessage.value = if (enabled) {
            "🧪 Sandbox Test Mode Active (Simulated Provider Mocking)"
        } else {
            "⚡ Live Production Mode Active (Real Gateway API Enforced)"
        }
    }

    fun clearActivePaymentResult() {
        _activePaymentResult.value = null
    }

    // --- Deposit Payment Initiation ---
    fun initiateDepositPayment(
        methodSlug: String,
        amount: Double,
        customerPhone: String? = null
    ) {
        if (amount <= 0) {
            _snackbarMessage.value = "Please enter a valid deposit amount."
            return
        }

        viewModelScope.launch {
            _isPaymentActionInProgress.value = true
            val result = paymentRepo.initiatePayment(
                userId = _currentUserId.value,
                paymentMethodSlug = methodSlug,
                amount = amount,
                isSandbox = _isSandboxMode.value,
                customerPhone = customerPhone,
                idempotencyKey = "dep_" + UUID.randomUUID().toString().take(12)
            )
            _isPaymentActionInProgress.value = false
            _activePaymentResult.value = result

            when (result) {
                is PaymentResult.Success -> {
                    _snackbarMessage.value = "Payment initiated successfully! Ref: ${result.internalTransactionId}"
                    paymentRepo.verifyAndCompletePayment(
                        internalTxId = result.internalTransactionId,
                        providerTxId = result.providerTransactionId,
                        isSandbox = _isSandboxMode.value
                    )
                }
                is PaymentResult.RequiresAction -> {
                    _snackbarMessage.value = "Action required: Complete payment instructions."
                }
                is PaymentResult.NotConfigured -> {
                    _snackbarMessage.value = "⚠️ ${result.message}"
                }
                is PaymentResult.Failure -> {
                    _snackbarMessage.value = "Payment failed: ${result.errorMessage}"
                }
            }
        }
    }

    // --- Verify and Complete Payment ---
    fun verifyPayment(internalTxId: String, providerTxId: String?) {
        viewModelScope.launch {
            _isPaymentActionInProgress.value = true
            val verification = paymentRepo.verifyAndCompletePayment(
                internalTxId = internalTxId,
                providerTxId = providerTxId,
                isSandbox = _isSandboxMode.value
            )
            _isPaymentActionInProgress.value = false

            when (verification) {
                is VerificationResult.Verified -> {
                    _activePaymentResult.value = null
                    _snackbarMessage.value = "🎉 Payment Verified! ৳${verification.amount.toInt()} credited to your wallet ledger."
                }
                is VerificationResult.Failed -> {
                    _snackbarMessage.value = "❌ Verification failed: ${verification.reason}"
                }
                is VerificationResult.Pending -> {
                    _snackbarMessage.value = "⏳ Payment is currently pending confirmation from ${verification.internalTransactionId}."
                }
            }
        }
    }

    // --- Manual Payment Proof Submission ---
    fun submitPaymentProof(
        internalTxId: String,
        senderAccount: String,
        transactionReference: String,
        notes: String?
    ) {
        if (senderAccount.isBlank() || transactionReference.isBlank()) {
            _snackbarMessage.value = "Please enter Sender Account and Transaction Reference ID."
            return
        }

        viewModelScope.launch {
            _isPaymentActionInProgress.value = true
            val res = paymentRepo.submitPaymentProof(
                internalTxId = internalTxId,
                userId = _currentUserId.value,
                senderAccount = senderAccount,
                transactionReference = transactionReference,
                proofImageUrl = null,
                notes = notes
            )
            _isPaymentActionInProgress.value = false
            res.fold(
                onSuccess = {
                    _activePaymentResult.value = null
                    _snackbarMessage.value = "📄 Deposit proof submitted! Admin will verify and credit your balance shortly."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to submit proof: ${err.message}"
                }
            )
        }
    }

    // --- Withdrawal Submission ---
    fun submitWithdrawal(
        amount: Double,
        payoutMethod: String,
        destinationAccount: String,
        accountHolderName: String?
    ) {
        if (amount < 100) {
            _snackbarMessage.value = "Minimum withdrawal is ৳100."
            return
        }
        if (destinationAccount.isBlank()) {
            _snackbarMessage.value = "Please enter a valid destination account number."
            return
        }

        viewModelScope.launch {
            _isPaymentActionInProgress.value = true
            val res = paymentRepo.requestWithdrawal(
                userId = _currentUserId.value,
                amount = amount,
                payoutMethod = payoutMethod,
                destinationAccount = destinationAccount,
                accountHolderName = accountHolderName,
                isSandbox = _isSandboxMode.value
            )
            _isPaymentActionInProgress.value = false
            res.fold(
                onSuccess = { wdr ->
                    _snackbarMessage.value = "✅ Withdrawal request for ৳${wdr.amount.toInt()} submitted. Funds held in pending balance."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Withdrawal failed: ${err.message}"
                }
            )
        }
    }

    // --- Bank Account Management ---
    fun addBankAccount(
        bankName: String,
        holderName: String,
        accountNumber: String,
        routingNumber: String,
        branchName: String
    ) {
        if (bankName.isBlank() || holderName.isBlank() || accountNumber.isBlank()) {
            _snackbarMessage.value = "Please fill in all bank details."
            return
        }

        viewModelScope.launch {
            val res = paymentRepo.addBankAccount(
                userId = _currentUserId.value,
                bankName = bankName,
                accountHolderName = holderName,
                accountNumber = accountNumber,
                routingNumber = routingNumber,
                branchName = branchName
            )
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "🏦 Bank account linked successfully."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to link bank: ${err.message}"
                }
            )
        }
    }

    fun deleteBankAccount(id: String) {
        viewModelScope.launch {
            paymentRepo.deleteBankAccount(id)
            _snackbarMessage.value = "Bank account removed."
        }
    }

    // --- Admin Operations ---
    fun adminTogglePaymentMethod(methodId: String, isEnabled: Boolean) {
        viewModelScope.launch {
            paymentRepo.togglePaymentMethodEnabled(methodId, isEnabled)
            _snackbarMessage.value = "Payment method updated: ${if (isEnabled) "Enabled" else "Disabled"}"
        }
    }

    fun adminToggleMethodConfig(methodId: String, isConfigured: Boolean) {
        viewModelScope.launch {
            paymentRepo.updatePaymentMethodConfigStatus(methodId, isConfigured)
            _snackbarMessage.value = "Configuration status updated to: ${if (isConfigured) "Configured (Live)" else "Unconfigured"}"
        }
    }

    fun adminApproveProof(proofId: String) {
        viewModelScope.launch {
            val res = paymentRepo.approvePaymentProof(proofId, _currentUserId.value)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "✅ Deposit proof approved and wallet balance credited!"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Approval error: ${err.message}"
                }
            )
        }
    }

    fun adminRejectProof(proofId: String, reason: String) {
        viewModelScope.launch {
            val res = paymentRepo.rejectPaymentProof(proofId, reason, _currentUserId.value)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "❌ Deposit proof rejected."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Rejection error: ${err.message}"
                }
            )
        }
    }

    fun adminApproveWithdrawal(withdrawalId: String) {
        viewModelScope.launch {
            val res = paymentRepo.approveAndProcessWithdrawal(withdrawalId, _isSandboxMode.value)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "🚀 Withdrawal approved and payout dispatched!"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Payout error: ${err.message}"
                }
            )
        }
    }

    fun adminRejectWithdrawal(withdrawalId: String, reason: String) {
        viewModelScope.launch {
            val res = paymentRepo.rejectWithdrawal(withdrawalId, reason)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Withdrawal rejected. Held funds refunded back to player balance."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Action failed: ${err.message}"
                }
            )
        }
    }

    // --- Tournament Registration & Scoring ---
    fun openRegisterDialog(tournament: TournamentEntity) {
        _registerDialogTournament.value = tournament
    }

    fun closeRegisterDialog() {
        _registerDialogTournament.value = null
    }

    fun openSubmitScoreDialog(tournament: TournamentEntity) {
        _submitScoreDialogTournament.value = tournament
    }

    fun closeSubmitScoreDialog() {
        _submitScoreDialogTournament.value = null
    }

    fun openCreateTournamentDialog() {
        _showCreateTournamentDialog.value = true
    }

    fun closeCreateTournamentDialog() {
        _showCreateTournamentDialog.value = false
    }

    fun setCreateTournamentDialog(show: Boolean) {
        _showCreateTournamentDialog.value = show
    }

    fun openEditProfileDialog() {
        _showEditProfileDialog.value = true
    }

    fun closeEditProfileDialog() {
        _showEditProfileDialog.value = false
    }

    fun setEditProfileDialog(show: Boolean) {
        _showEditProfileDialog.value = show
    }

    fun dismissSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun dismissOtpBanner() {
        _otpBannerMessage.value = null
    }

    fun refreshTournaments() {
        viewModelScope.launch {
            _isTournamentLoading.value = true
            repository.syncPublicContent()
            _isTournamentLoading.value = false
            _snackbarMessage.value = "🔄 Tournament list refreshed from cloud"
        }
    }

    fun refreshTournamentDetails(tournamentId: String) {
        viewModelScope.launch {
            repository.refreshTournamentDetails(tournamentId)
        }
    }

    fun joinTournament(tournamentId: String, inGameId: String, teamName: String?) {
        registerForTournament(tournamentId, inGameId, teamName)
    }

    fun registerForTournament(tournamentId: String, inGameId: String, teamName: String?) {
        if (inGameId.isBlank()) {
            _snackbarMessage.value = "Please enter your in-game player ID/IGN."
            return
        }

        viewModelScope.launch {
            _isTournamentProcessing.value = true
            val success = repository.joinTournament(
                tournamentId = tournamentId,
                userId = _currentUserId.value,
                inGameId = inGameId.trim(),
                teamName = teamName?.trim()?.ifBlank { null }
            )
            _isTournamentProcessing.value = false
            if (success) {
                _registerDialogTournament.value = null
                _snackbarMessage.value = "🎟️ Registered successfully! Slot confirmed."
            } else {
                _snackbarMessage.value = "Unable to join: Already registered, tournament full, or closed."
            }
        }
    }

    fun leaveTournament(tournamentId: String) {
        viewModelScope.launch {
            val success = repository.leaveTournament(tournamentId, _currentUserId.value)
            if (success) {
                _snackbarMessage.value = "You have left the tournament."
            } else {
                _snackbarMessage.value = "Cannot leave tournament after match has started or finished."
            }
        }
    }

    fun submitScore(tournamentId: String, score: Double, proofNote: String?) {
        submitTournamentScore(tournamentId, score, proofNote)
    }

    fun submitTournamentScore(tournamentId: String, score: Double, proofNote: String?) {
        viewModelScope.launch {
            val res = repository.submitResult(
                tournamentId = tournamentId,
                userId = _currentUserId.value,
                score = score,
                proofNote = proofNote
            )
            res.fold(
                onSuccess = {
                    _submitScoreDialogTournament.value = null
                    _snackbarMessage.value = "📊 Match score submitted! Pending organizer verification."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to submit score: ${err.message}"
                }
            )
        }
    }

    fun createNewTournament(
        title: String,
        gameId: String,
        type: String,
        maxPlayers: Int,
        prizePool: Double,
        entryType: String,
        description: String
    ) {
        viewModelScope.launch {
            val slug = title.lowercase().replace(Regex("[^a-z0-9]"), "-").trim('-') + "-" + (100..999).random()
            val tournament = TournamentEntity(
                id = "tour_" + UUID.randomUUID().toString().take(8),
                title = title,
                slug = slug,
                game_id = gameId,
                tournament_type = type,
                max_players = maxPlayers,
                prize_pool_demo = prizePool,
                entry_type = entryType,
                description = description,
                start_time = System.currentTimeMillis() + 86400000L,
                status = "upcoming"
            )
            repository.createTournament(tournament)
            _showCreateTournamentDialog.value = false
            _snackbarMessage.value = "🏆 Tournament '$title' created successfully!"
        }
    }

    fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        country: String,
        avatarUrl: String? = null,
        favoriteGame: String? = null,
        discordId: String? = null
    ) {
        viewModelScope.launch {
            val current = currentProfile.value
            if (current != null) {
                val updated = current.copy(
                    display_name = displayName,
                    username = username.ifBlank { current.username },
                    bio = bio,
                    country = country,
                    avatar_url = avatarUrl ?: current.avatar_url,
                    favorite_game = favoriteGame ?: current.favorite_game,
                    discord_id = discordId ?: current.discord_id,
                    updated_at = System.currentTimeMillis()
                )
                repository.updateProfile(updated)
                _showEditProfileDialog.value = false
                _snackbarMessage.value = "✨ Esports Passport profile updated!"
            }
        }
    }

    fun switchUser(userId: String) {
        _currentUserId.value = userId
        viewModelScope.launch {
            paymentRepo.ensureWalletExists(userId)
        }
        _snackbarMessage.value = "Switched active player account."
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead(_currentUserId.value)
            _snackbarMessage.value = "All notifications marked as read."
        }
    }

    // --- Authentication Actions ---
    fun setAuthMode(mode: String) {
        _authMode.value = mode
        _authErrorMessage.value = null
    }

    fun login(identifier: String, pass: String) {
        loginWithPassword(identifier, pass)
    }

    fun loginWithPassword(identifier: String, pass: String) {
        if (identifier.isBlank() || pass.isBlank()) {
            _authErrorMessage.value = "Please enter username/email/phone and password."
            return
        }
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authErrorMessage.value = null
            val res = repository.login(identifier, pass)
            _isAuthLoading.value = false
            res.fold(
                onSuccess = { profile ->
                    _currentUserId.value = profile.id
                    paymentRepo.ensureWalletExists(profile.id)
                    _isUserLoggedIn.value = true
                    _currentScreen.value = ScreenNav.Home
                    _navStack.value = listOf(ScreenNav.Home)
                    _snackbarMessage.value = "🎮 Welcome back, ${profile.display_name ?: profile.username}!"
                },
                onFailure = { err ->
                    _authErrorMessage.value = err.message ?: "Login failed. Please check credentials."
                }
            )
        }
    }

    fun register(
        displayName: String,
        username: String,
        email: String,
        phone: String?,
        password: String,
        confirmPass: String
    ) {
        if (displayName.isBlank() || username.isBlank() || email.isBlank() || password.isBlank()) {
            _authErrorMessage.value = "Please fill in all required registration fields."
            return
        }
        if (password != confirmPass) {
            _authErrorMessage.value = "Passwords do not match."
            return
        }
        if (password.length < 6) {
            _authErrorMessage.value = "Password must be at least 6 characters."
            return
        }
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authErrorMessage.value = null
            val res = repository.registerUser(
                displayName = displayName,
                username = username,
                email = email,
                phone = phone,
                password = password
            )
            _isAuthLoading.value = false
            res.fold(
                onSuccess = { profile ->
                    _currentUserId.value = profile.id
                    paymentRepo.ensureWalletExists(profile.id)
                    _isUserLoggedIn.value = true
                    _currentScreen.value = ScreenNav.Home
                    _navStack.value = listOf(ScreenNav.Home)
                    _snackbarMessage.value = "🎉 Esports Passport ${profile.player_id} Created!"
                },
                onFailure = { err ->
                    _authErrorMessage.value = err.message ?: "Registration failed."
                }
            )
        }
    }

    fun sendOtp(phone: String) {
        if (phone.isBlank() || phone.length < 8) {
            _authErrorMessage.value = "Please enter a valid Bangladesh phone number (e.g. 017xxxxxxxx)."
            return
        }
        val generated = (100000..999999).random().toString()
        _generatedOtp.value = generated
        _otpBannerMessage.value = "📲 SMS from GameArena BD: Your 6-digit verification OTP code is $generated"
        _authErrorMessage.value = null
        _snackbarMessage.value = "OTP code sent to $phone"
    }

    fun verifyOtp(phone: String, inputOtp: String) {
        if (inputOtp.length != 6) {
            _authErrorMessage.value = "Please enter a valid 6-digit OTP code."
            return
        }
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authErrorMessage.value = null
            val res = repository.verifyPhoneOtpLogin(phone, inputOtp, _generatedOtp.value)
            _isAuthLoading.value = false
            res.fold(
                onSuccess = { profile ->
                    _currentUserId.value = profile.id
                    paymentRepo.ensureWalletExists(profile.id)
                    _isUserLoggedIn.value = true
                    _otpBannerMessage.value = null
                    _currentScreen.value = ScreenNav.Home
                    _navStack.value = listOf(ScreenNav.Home)
                    _snackbarMessage.value = "✅ Phone verified! Welcome, ${profile.display_name ?: profile.username}."
                },
                onFailure = { err ->
                    _authErrorMessage.value = err.message ?: "Invalid OTP code."
                }
            )
        }
    }

    fun resetPassword(identifier: String, newPass: String, confirmPass: String) {
        if (identifier.isBlank() || newPass.isBlank()) {
            _authErrorMessage.value = "Please enter identifier and new password."
            return
        }
        if (newPass != confirmPass) {
            _authErrorMessage.value = "Passwords do not match."
            return
        }
        if (newPass.length < 6) {
            _authErrorMessage.value = "Password must be at least 6 characters."
            return
        }
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authErrorMessage.value = null
            val res = repository.resetPassword(identifier, newPass)
            _isAuthLoading.value = false
            res.fold(
                onSuccess = {
                    _authMode.value = "login"
                    _snackbarMessage.value = "🔑 Password reset successfully! Please sign in with your new password."
                },
                onFailure = { err ->
                    _authErrorMessage.value = err.message ?: "Could not reset password."
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                repository.logout()
            } catch (e: Exception) {
                android.util.Log.w("GameArenaVM", "Logout error: ${e.message}")
            }
        }
        _isUserLoggedIn.value = false
        _authMode.value = "login"
        _authErrorMessage.value = null
        _currentScreen.value = ScreenNav.Home
        _navStack.value = listOf(ScreenNav.Home)
        _snackbarMessage.value = "Signed out of GameArena BD."
    }

    fun loginDemo(userId: String) {
        viewModelScope.launch {
            if (repository.isUserBanned(userId)) {
                _authErrorMessage.value = "🚫 এই অ্যাকাউন্টটি নিয়ম লঙ্ঘনের কারণে স্থায়ীভাবে ব্যান ও ব্লক করা রয়েছে।"
                _snackbarMessage.value = "🚫 অ্যাকাউন্টটি ব্যান করা রয়েছে!"
                return@launch
            }
            _currentUserId.value = userId
            paymentRepo.ensureWalletExists(userId)
            _isUserLoggedIn.value = true
            _authErrorMessage.value = null
            _currentScreen.value = ScreenNav.Home
            _navStack.value = listOf(ScreenNav.Home)
            _snackbarMessage.value = "Logged in as ${userId}."
        }
    }

    // ==========================================
    // COMMUNITY: LIKES, COMMENTS, ANNOUNCEMENTS
    // ==========================================

    fun toggleTournamentLike(tournamentId: String) {
        val uid = _currentUserId.value
        viewModelScope.launch {
            try {
                val isLiked = repository.toggleTournamentLike(tournamentId, uid)
                if (isLiked) {
                    _snackbarMessage.value = "❤️ Tournament liked!"
                } else {
                    _snackbarMessage.value = "🤍 Removed like."
                }
            } catch (e: Exception) {
                _snackbarMessage.value = "Error: ${e.message}"
            }
        }
    }

    fun toggleLikeTournament(tournamentId: String) = toggleTournamentLike(tournamentId)

    fun addTournamentComment(tournamentId: String, commentText: String) {
        val uid = _currentUserId.value
        val text = commentText.trim()
        if (text.isBlank()) {
            _snackbarMessage.value = "Please enter a comment."
            return
        }
        viewModelScope.launch {
            val res = repository.addTournamentComment(tournamentId, uid, text)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "💬 Comment posted!"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun addComment(tournamentId: String, commentText: String) = addTournamentComment(tournamentId, commentText)

    fun editOwnComment(commentId: String, newText: String) {
        val uid = _currentUserId.value
        viewModelScope.launch {
            val res = repository.editOwnComment(commentId, uid, newText)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "✏️ Comment updated!"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun editComment(commentId: String, newText: String) = editOwnComment(commentId, newText)

    fun deleteOwnComment(commentId: String) {
        val uid = _currentUserId.value
        viewModelScope.launch {
            val res = repository.deleteOwnComment(commentId, uid)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "🗑️ Comment deleted."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun deleteComment(commentId: String) = deleteOwnComment(commentId)

    fun adminHideComment(commentId: String) {
        viewModelScope.launch {
            val res = repository.adminHideComment(commentId)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "🛡️ Comment hidden by moderator."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun updateProfileAvatar(avatarUrl: String?) {
        val uid = _currentUserId.value
        viewModelScope.launch {
            val res = repository.updateProfileAvatar(uid, avatarUrl)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = if (avatarUrl != null) "🖼️ Profile avatar updated!" else "Avatar removed."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun updateProfileExtended(
        displayName: String,
        username: String,
        bio: String,
        country: String,
        favoriteGame: String?,
        discordId: String?,
        socialLinks: String?
    ) {
        val uid = _currentUserId.value
        viewModelScope.launch {
            val res = repository.updateProfileExtended(
                userId = uid,
                displayName = displayName,
                username = username,
                bio = bio,
                country = country,
                favoriteGame = favoriteGame,
                discordId = discordId,
                socialLinks = socialLinks
            )
            res.fold(
                onSuccess = {
                    _showEditProfileDialog.value = false
                    _snackbarMessage.value = "✅ Profile details updated!"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Update failed: ${err.message}"
                }
            )
        }
    }

    fun createAnnouncement(
        title: String,
        message: String,
        priority: Int,
        type: String,
        actionUrl: String?
    ) {
        viewModelScope.launch {
            val res = repository.createAnnouncement(title, message, priority, type, actionUrl)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "📢 Announcement published to Home feed!"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun updateAnnouncement(announcement: com.example.data.model.AnnouncementEntity) {
        viewModelScope.launch {
            val res = repository.updateAnnouncement(announcement)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "📢 Announcement updated."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun toggleAnnouncementActive(id: String, isActive: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleAnnouncementActive(id, isActive)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = if (isActive) "Announcement activated." else "Announcement paused."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun deleteAnnouncement(id: String) {
        viewModelScope.launch {
            val res = repository.deleteAnnouncement(id)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "🗑️ Announcement removed."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    // ==========================================
    // AI SUPPORT & HELP CENTER METHODS
    // ==========================================

    fun openAiSupport() {
        _isAiSupportModalOpen.value = true
        _aiErrorMessage.value = null
        viewModelScope.launch {
            val conv = helpSupportRepo.getOrCreateConversation(_currentUserId.value, aiSettings.value?.welcome_message)
            _currentAiConversationId.value = conv.id
        }
    }

    fun closeAiSupport() {
        _isAiSupportModalOpen.value = false
    }

    fun startNewAiChat() {
        viewModelScope.launch {
            _aiErrorMessage.value = null
            val conv = helpSupportRepo.startNewConversation(_currentUserId.value, aiSettings.value?.welcome_message)
            _currentAiConversationId.value = conv.id
            _snackbarMessage.value = "Started a new AI Support conversation."
        }
    }

    fun clearAiChat() {
        val convId = _currentAiConversationId.value ?: return
        viewModelScope.launch {
            _aiErrorMessage.value = null
            helpSupportRepo.clearConversation(convId, aiSettings.value?.welcome_message)
            _snackbarMessage.value = "Chat history cleared."
        }
    }

    fun sendAiMessage(query: String) {
        val convId = _currentAiConversationId.value
        val trimmed = query.trim()
        if (trimmed.isBlank() || _isAiThinking.value) return

        viewModelScope.launch {
            val activeConvId = convId ?: run {
                val conv = helpSupportRepo.getOrCreateConversation(_currentUserId.value, aiSettings.value?.welcome_message)
                _currentAiConversationId.value = conv.id
                conv.id
            }

            _isAiThinking.value = true
            _aiErrorMessage.value = null

            val profile = currentProfile.value
            val userContext = "User: ${profile?.display_name ?: profile?.username ?: "Player"}, In-Game UID: ${profile?.player_id ?: "Not set"}"

            val res = helpSupportRepo.sendUserMessageAndGetAiReply(activeConvId, trimmed, userContext)
            _isAiThinking.value = false

            res.fold(
                onSuccess = {
                    _aiErrorMessage.value = null
                },
                onFailure = { err ->
                    _aiErrorMessage.value = err.message ?: "Failed to receive AI reply."
                }
            )
        }
    }

    fun createSupportTicket(
        subject: String,
        category: String,
        message: String,
        attachmentUrl: String? = null
    ) {
        val profile = currentProfile.value
        val userName = profile?.display_name ?: profile?.username ?: "Player"
        val userEmail = profile?.email ?: "support@gamearenabd.com"

        viewModelScope.launch {
            val res = helpSupportRepo.createSupportTicket(
                userId = _currentUserId.value,
                userName = userName,
                userEmail = userEmail,
                subject = subject,
                category = category,
                message = message,
                attachmentUrl = attachmentUrl
            )
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "🎫 Support Ticket submitted successfully! Admin will respond soon."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to submit ticket: ${err.message}"
                }
            )
        }
    }

    fun updateTicketStatus(ticketId: String, newStatus: String, adminReply: String) {
        viewModelScope.launch {
            val res = helpSupportRepo.updateTicketStatus(ticketId, newStatus, adminReply)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Ticket status updated to $newStatus."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun deleteTicket(ticketId: String) {
        viewModelScope.launch {
            val res = helpSupportRepo.deleteTicket(ticketId)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Ticket deleted."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun addOrUpdateFaq(faq: FaqEntity) {
        viewModelScope.launch {
            val res = helpSupportRepo.addOrUpdateFaq(faq)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "FAQ saved successfully."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun deleteFaq(faqId: String) {
        viewModelScope.launch {
            val res = helpSupportRepo.deleteFaq(faqId)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "FAQ deleted."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun updateContactSettings(settings: ContactSettingsEntity) {
        viewModelScope.launch {
            val res = helpSupportRepo.updateContactSettings(settings)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Contact settings updated."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun updateAiSettings(settings: AiSupportSettingsEntity) {
        viewModelScope.launch {
            val res = helpSupportRepo.updateAiSettings(settings)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "AI Support settings updated."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun setBrandSettingsDialog(show: Boolean) {
        _showBrandSettingsDialog.value = show
    }

    fun updateBrandSettings(settings: BrandSettingsEntity) {
        viewModelScope.launch {
            val res = helpSupportRepo.updateBrandSettings(settings)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Brand settings updated successfully."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to update brand settings: ${err.message}"
                }
            )
        }
    }

    // ==========================================
    // SHOP OPERATIONS
    // ==========================================
    fun addToCart(productId: String, quantity: Int = 1, uid: String? = null, zoneId: String? = null) {
        val userId = _currentUserId.value
        viewModelScope.launch {
            val result = shopRepo.addToCart(userId, productId, quantity, uid, zoneId)
            result.fold(
                onSuccess = {
                    _snackbarMessage.value = "Added to Gaming Cart!"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to add to cart: ${err.message}"
                }
            )
        }
    }

    fun updateCartQuantity(cartItemId: String, newQuantity: Int) {
        viewModelScope.launch {
            val result = shopRepo.updateCartQuantity(cartItemId, newQuantity)
            result.fold(
                onSuccess = {
                    if (newQuantity <= 0) {
                        _snackbarMessage.value = "Item removed from cart"
                    }
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Error: ${err.message}"
                }
            )
        }
    }

    fun removeFromCart(cartItemId: String) {
        viewModelScope.launch {
            val result = shopRepo.removeCartItem(cartItemId)
            result.fold(
                onSuccess = {
                    _snackbarMessage.value = "Item removed from cart"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Error: ${err.message}"
                }
            )
        }
    }

    fun clearCart() {
        val userId = _currentUserId.value
        viewModelScope.launch {
            shopRepo.clearCart(userId)
        }
    }

    fun syncShopCloud() {
        val userId = _currentUserId.value
        viewModelScope.launch {
            repository.cloudSyncManager.syncUserCart(userId)
            repository.cloudSyncManager.syncUserOrders(userId)
            val profile = currentProfile.value
            if (profile?.role in listOf("admin", "super_admin", "staff", "moderator")) {
                repository.cloudSyncManager.syncAllOrdersAdmin()
                repository.cloudSyncManager.syncAllProductsAdmin()
            }
        }
    }

    fun placeShopOrder(
        customerName: String,
        customerPhone: String,
        paymentMethod: String,
        transactionId: String?,
        inGameUid: String?,
        inGameZoneId: String?,
        shippingAddress: String?,
        itemsToPurchase: List<Pair<String, Int>>,
        onSuccess: (OrderEntity) -> Unit
    ) {
        val userId = _currentUserId.value
        viewModelScope.launch {
            val result = shopRepo.placeOrder(
                userId = userId,
                customerName = customerName,
                customerPhone = customerPhone,
                paymentMethod = paymentMethod,
                transactionId = transactionId,
                inGameUid = inGameUid,
                inGameZoneId = inGameZoneId,
                shippingAddress = shippingAddress,
                itemsToPurchase = itemsToPurchase
            )
            result.fold(
                onSuccess = { order ->
                    _snackbarMessage.value = "Order #${order.order_number} placed successfully!"
                    onSuccess(order)
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Order failed: ${err.message}"
                }
            )
        }
    }

    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            val result = shopRepo.saveOrUpdateProduct(product)
            result.fold(
                onSuccess = {
                    _snackbarMessage.value = "Product '${product.name}' saved successfully."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to save product: ${err.message}"
                }
            )
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            val result = shopRepo.deleteProduct(productId)
            result.fold(
                onSuccess = {
                    _snackbarMessage.value = "Product deleted successfully."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to delete product: ${err.message}"
                }
            )
        }
    }

    fun updateOrderStatus(orderId: String, orderStatus: String, paymentStatus: String, deliveryStatus: String) {
        viewModelScope.launch {
            val result = shopRepo.updateOrderStatus(orderId, orderStatus, paymentStatus, deliveryStatus)
            result.fold(
                onSuccess = {
                    _snackbarMessage.value = "Order status updated to $orderStatus ($deliveryStatus)."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to update order: ${err.message}"
                }
            )
        }
    }

    // ==========================================
    // COMPLETE ADMIN PANEL OPERATIONS & AUDIT
    // ==========================================
    val allAuditLogs: StateFlow<List<AuditLogEntity>> = repository.getAllAuditLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val auditLogs: StateFlow<List<AuditLogEntity>> = allAuditLogs

    fun logAdminAudit(action: String, target: String, details: String, result: String = "SUCCESS") {
        val user = currentProfile.value
        val actorId = user?.id ?: _currentUserId.value
        val actorName = user?.display_name ?: user?.username ?: "Admin"
        val actorRole = user?.role ?: "super_admin"

        viewModelScope.launch {
            repository.logAudit(
                actorId = actorId,
                actorName = actorName,
                actorRole = actorRole,
                action = action,
                target = target,
                details = details,
                result = result
            )
        }
    }

    fun adminUpdateUserStatus(userId: String, status: String, reason: String? = null) {
        viewModelScope.launch {
            val res = repository.updateUserStatus(userId, status)
            res.fold(
                onSuccess = {
                    logAdminAudit("USER_STATUS_CHANGE", userId, "Changed user status to $status. Reason: ${reason ?: "N/A"}")
                    _snackbarMessage.value = "User status updated to $status."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to update user status: ${err.message}"
                }
            )
        }
    }

    fun adminUpdateUserRole(userId: String, role: String) {
        viewModelScope.launch {
            val res = repository.updateUserRole(userId, role)
            res.fold(
                onSuccess = {
                    logAdminAudit("STAFF_ROLE_CHANGE", userId, "Assigned role: $role")
                    _snackbarMessage.value = "User role updated to $role."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to update role: ${err.message}"
                }
            )
        }
    }

    fun adminAddStaff(name: String, username: String, email: String, role: String, permissions: String?) {
        viewModelScope.launch {
            val res = repository.addStaffMember(name, username, email, role, permissions)
            res.fold(
                onSuccess = { staff ->
                    logAdminAudit("STAFF_CREATED", staff.id, "Created staff ${staff.username} with role $role")
                    _snackbarMessage.value = "Staff member @${staff.username} added successfully."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to add staff: ${err.message}"
                }
            )
        }
    }

    fun adminUpdateTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            val res = repository.updateTournament(tournament)
            res.fold(
                onSuccess = {
                    logAdminAudit("TOURNAMENT_UPDATED", tournament.id, "Updated tournament '${tournament.title}' status: ${tournament.status}")
                    _snackbarMessage.value = "Tournament '${tournament.title}' updated."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to update tournament: ${err.message}"
                }
            )
        }
    }

    fun adminVerifyResult(resultId: String, rank: Int?, status: String = "verified") {
        viewModelScope.launch {
            val res = repository.verifyTournamentResult(resultId, rank, status)
            res.fold(
                onSuccess = {
                    logAdminAudit("RESULT_VERIFIED", resultId, "Result status updated to $status (Rank: ${rank ?: "N/A"})")
                    _snackbarMessage.value = "Match result status updated to $status."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun adminDeleteTournament(tournamentId: String) {
        viewModelScope.launch {
            val res = repository.deleteTournament(tournamentId)
            res.fold(
                onSuccess = {
                    logAdminAudit("TOURNAMENT_DELETED", tournamentId, "Deleted tournament ID: $tournamentId")
                    _snackbarMessage.value = "Tournament removed."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to delete tournament: ${err.message}"
                }
            )
        }
    }

    fun adminAddGame(name: String, slug: String, description: String, logoUrl: String?, bannerUrl: String?) {
        viewModelScope.launch {
            val game = GameEntity(
                id = "game_" + java.util.UUID.randomUUID().toString().take(6),
                name = name,
                slug = slug.ifBlank { name.lowercase().replace(" ", "-") },
                description = description,
                logo_url = logoUrl ?: "",
                banner_url = bannerUrl ?: "",
                status = "active"
            )
            repository.addOrUpdateGame(game)
            logAdminAudit("GAME_CREATED", game.id, "Added new game '${game.name}'")
            _snackbarMessage.value = "Game '${game.name}' added successfully."
        }
    }

    fun adminToggleGameActive(gameId: String, isActive: Boolean) {
        viewModelScope.launch {
            repository.toggleGameActive(gameId, isActive)
            logAdminAudit("GAME_STATUS_CHANGE", gameId, "Toggled active: $isActive")
            _snackbarMessage.value = "Game status updated."
        }
    }

    // =========================================================================
    // 1. TEAM / CLAN SYSTEM
    // =========================================================================

    val allClans: StateFlow<List<ClanEntity>> = repository.getAllClansFlow()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val userClanMembership: StateFlow<ClanMemberEntity?> = _currentUserId
        .flatMapLatest { uid -> repository.getUserClanMembershipFlow(uid) }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val myClan: StateFlow<ClanEntity?> = userClanMembership
        .flatMapLatest { membership ->
            if (membership != null) repository.getClanByIdFlow(membership.clan_id)
            else kotlinx.coroutines.flow.flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val myClanMembers: StateFlow<List<ClanMemberEntity>> = userClanMembership
        .flatMapLatest { membership ->
            if (membership != null) repository.getClanMembersFlow(membership.clan_id)
            else kotlinx.coroutines.flow.flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val myClanPendingRequests: StateFlow<List<ClanJoinRequestEntity>> = userClanMembership
        .flatMapLatest { membership ->
            if (membership != null && (membership.role == "LEADER" || membership.role == "CO_LEADER")) {
                repository.getPendingClanJoinRequestsFlow(membership.clan_id)
            } else {
                kotlinx.coroutines.flow.flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedClanId = MutableStateFlow<String?>(null)
    val selectedClanId: StateFlow<String?> = _selectedClanId.asStateFlow()

    val selectedClan: StateFlow<ClanEntity?> = _selectedClanId
        .flatMapLatest { clanId ->
            if (clanId != null) repository.getClanByIdFlow(clanId)
            else kotlinx.coroutines.flow.flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val selectedClanMembers: StateFlow<List<ClanMemberEntity>> = _selectedClanId
        .flatMapLatest { clanId ->
            if (clanId != null) repository.getClanMembersFlow(clanId)
            else kotlinx.coroutines.flow.flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun selectClan(clanId: String?) {
        _selectedClanId.value = clanId
    }

    fun createClan(
        name: String,
        tag: String,
        description: String,
        gameId: String,
        gameName: String,
        joinPolicy: String,
        onSuccess: (ClanEntity) -> Unit = {}
    ) {
        val user = currentProfile.value ?: return
        viewModelScope.launch {
            val res = repository.createClan(name, tag, description, gameId, gameName, joinPolicy, user)
            res.fold(
                onSuccess = { created ->
                    _snackbarMessage.value = "Clan '${created.name}' [${created.tag}] created successfully!"
                    onSuccess(created)
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to create clan: ${err.message}"
                }
            )
        }
    }

    fun requestToJoinClan(clan: ClanEntity, message: String) {
        val user = currentProfile.value ?: return
        viewModelScope.launch {
            val res = repository.requestToJoinClan(clan, user, message)
            res.fold(
                onSuccess = { msg ->
                    _snackbarMessage.value = msg
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun respondToClanJoinRequest(request: ClanJoinRequestEntity, accept: Boolean) {
        viewModelScope.launch {
            val res = repository.respondToJoinRequest(request, accept)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = if (accept) "Accepted ${request.display_name} into clan!" else "Rejected join request."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun updateClanMemberRole(memberId: String, newRole: String) {
        viewModelScope.launch {
            val res = repository.updateClanMemberRole(memberId, newRole)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Role updated to $newRole"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to update role: ${err.message}"
                }
            )
        }
    }

    fun leaveClan(clanId: String) {
        val userId = currentUserId.value
        viewModelScope.launch {
            val res = repository.leaveClan(clanId, userId)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "You have left the clan."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to leave clan: ${err.message}"
                }
            )
        }
    }

    fun updateClanAnnouncement(clanId: String, announcement: String) {
        viewModelScope.launch {
            val res = repository.updateClanAnnouncement(clanId, announcement)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Clan announcement updated!"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to update announcement: ${err.message}"
                }
            )
        }
    }

    // =========================================================================
    // 2. MATCH CHECK-IN & ROOM RELEASE TIMING
    // =========================================================================

    fun getTournamentCheckIns(tournamentId: String): Flow<List<MatchCheckInEntity>> =
        repository.getMatchCheckInsFlow(tournamentId)

    fun checkInToMatch(tournamentId: String, matchId: String, teamName: String) {
        val userId = currentUserId.value
        viewModelScope.launch {
            val res = repository.checkInToMatch(tournamentId, matchId, userId, teamName)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Checked in successfully for match! Room details are live."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Check-in failed: ${err.message}"
                }
            )
        }
    }

    // =========================================================================
    // 3. XP, RANK & ACHIEVEMENTS
    // =========================================================================

    val userProgress: StateFlow<UserProgressEntity?> = _currentUserId
        .flatMapLatest { uid -> repository.getUserProgressFlow(uid) }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val allAchievements: StateFlow<List<AchievementEntity>> = repository.getAllAchievementsFlow()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val userAchievements: StateFlow<List<UserAchievementEntity>> = _currentUserId
        .flatMapLatest { uid -> repository.getUserAchievementsFlow(uid) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun claimDailyStreakReward() {
        val userId = currentUserId.value
        viewModelScope.launch {
            val res = repository.claimDailyStreakReward(userId)
            res.fold(
                onSuccess = { (xp, diamonds) ->
                    _snackbarMessage.value = "Streak reward claimed! +$xp XP, +$diamonds 💎"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to claim reward: ${err.message}"
                }
            )
        }
    }

    fun claimAchievementReward(achievement: AchievementEntity) {
        val userId = currentUserId.value
        viewModelScope.launch {
            val res = repository.claimAchievementReward(
                userId = userId,
                achievementId = achievement.id,
                rewardXp = achievement.reward_xp,
                rewardDiamonds = achievement.reward_diamonds
            )
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Claimed ${achievement.title}! +${achievement.reward_xp} XP, +${achievement.reward_diamonds} 💎"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    // =========================================================================
    // 4. REPORT & MODERATION SYSTEM
    // =========================================================================

    val allReports: StateFlow<List<ReportEntity>> = repository.getAllReportsFlow()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val pendingReports: StateFlow<List<ReportEntity>> = repository.getAllReportsFlow()
        .map { list -> list.filter { it.status == "PENDING" } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun showNotification(message: String) {
        _snackbarMessage.value = message
    }

    fun submitReport(
        targetType: String,
        targetId: String,
        targetName: String,
        reason: String,
        description: String,
        proofImageUrl: String? = null
    ) {
        val user = currentProfile.value ?: return
        viewModelScope.launch {
            val res = repository.submitReport(
                reporterId = user.id,
                reporterName = user.display_name ?: user.username,
                targetType = targetType,
                targetId = targetId,
                targetName = targetName,
                reason = reason,
                description = description,
                proofImageUrl = proofImageUrl
            )
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Report submitted. Our moderation team will inspect this shortly."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to submit report: ${err.message}"
                }
            )
        }
    }

    fun resolveReport(
        reportId: String,
        actionTaken: String,
        adminNotes: String?
    ) {
        val adminName = currentProfile.value?.display_name ?: "Admin"
        viewModelScope.launch {
            val res = repository.resolveReport(reportId, actionTaken, adminNotes, adminName)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = if (actionTaken == "USER_BANNED") {
                        "🚫 Target user has been PERMANENTLY BANNED and blocked from the app!"
                    } else {
                        "Report resolved with action: $actionTaken"
                    }
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to resolve report: ${err.message}"
                }
            )
        }
    }

    // Moderation & Banned Users
    val bannedRecords: StateFlow<List<BannedRecordEntity>> =
        repository.getAllBannedRecords()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun banUserDirectly(
        userIdOrUsername: String,
        reason: String,
        violationType: String = "RULE_VIOLATION",
        details: String? = null
    ) {
        val adminName = currentProfile.value?.display_name ?: "Moderator Admin"
        viewModelScope.launch {
            val res = repository.banUser(
                userId = userIdOrUsername.trim(),
                reason = reason.trim(),
                violationType = violationType,
                details = details,
                adminName = adminName
            )
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "🚫 ব্যবহারকারীকে সফলভাবে স্থায়ীভাবে ব্যান ও ব্লক করা হয়েছে!"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "ব্যান করতে ব্যর্থ: ${err.message}"
                }
            )
        }
    }

    fun unbanUser(userId: String) {
        val adminName = currentProfile.value?.display_name ?: "Moderator Admin"
        viewModelScope.launch {
            val res = repository.unbanUser(userId, adminName)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "✅ ব্যবহারকারীর ব্যান প্রত্যাহার (Unban) সফল হয়েছে।"
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Unban failed: ${err.message}"
                }
            )
        }
    }

    // =========================================================================
    // 5. DEVICE MANAGEMENT & LOGIN SECURITY
    // =========================================================================

    val userDeviceSessions: StateFlow<List<DeviceSessionEntity>> = _currentUserId
        .flatMapLatest { uid -> repository.getUserDeviceSessionsFlow(uid) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val userSecuritySettings: StateFlow<SecuritySettingsEntity?> = _currentUserId
        .flatMapLatest { uid -> repository.getUserSecuritySettingsFlow(uid) }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    fun logoutDeviceSession(sessionId: String) {
        viewModelScope.launch {
            val res = repository.logoutDevice(sessionId)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Session terminated and device logged out."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to logout device: ${err.message}"
                }
            )
        }
    }

    fun logoutAllOtherDevices() {
        val userId = currentUserId.value
        viewModelScope.launch {
            val res = repository.logoutAllOtherDevices(userId)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "All other active device sessions have been revoked."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun update2FASettings(enabled: Boolean, method: String) {
        val userId = currentUserId.value
        viewModelScope.launch {
            val res = repository.update2FASettings(userId, enabled, method)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = if (enabled) "2-Factor Authentication enabled ($method)!" else "2FA disabled."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    fun updateSecurityPin(pin: String?) {
        val userId = currentUserId.value
        viewModelScope.launch {
            val res = repository.updateSecurityPin(userId, pin)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Security PIN updated."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed to update PIN: ${err.message}"
                }
            )
        }
    }

    fun updateSecurityToggles(loginAlerts: Boolean, withdrawal2fa: Boolean, biometric: Boolean) {
        val userId = currentUserId.value
        viewModelScope.launch {
            val res = repository.updateSecurityToggles(userId, loginAlerts, withdrawal2fa, biometric)
            res.fold(
                onSuccess = {
                    _snackbarMessage.value = "Security preferences updated."
                },
                onFailure = { err ->
                    _snackbarMessage.value = "Failed: ${err.message}"
                }
            )
        }
    }

    // =========================================================================
    // FEATURE 6: TOURNAMENT MEDIA & CAMERA HIGHLIGHT REELS
    // =========================================================================

    fun getTournamentMedia(tournamentId: String): Flow<List<TournamentMediaEntity>> {
        return repository.getTournamentMediaFlow(tournamentId)
    }

    fun postTournamentMediaFromCamera(
        context: Context,
        tournamentId: String,
        bitmap: Bitmap,
        caption: String,
        mediaType: String,
        tag: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val mediaDir = File(context.filesDir, "tournament_media").apply { if (!exists()) mkdirs() }
                val fileName = "camera_media_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg"
                val file = File(mediaDir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                val profile = currentProfile.value
                val uploaderName = profile?.display_name ?: profile?.username ?: "Tournament Admin"
                val media = TournamentMediaEntity(
                    id = "med_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}",
                    tournament_id = tournamentId,
                    uploader_id = currentUserId.value,
                    uploader_name = "$uploaderName (Admin)",
                    media_type = mediaType,
                    media_url = file.absolutePath,
                    caption = caption,
                    tag = tag,
                    likes_count = 0,
                    is_pinned = false,
                    created_at = System.currentTimeMillis()
                )
                repository.insertTournamentMedia(media)
                _snackbarMessage.value = "📸 Highlight photo published to tournament media gallery!"
            } catch (e: Exception) {
                _snackbarMessage.value = "Failed to post media: ${e.localizedMessage}"
            }
        }
    }

    fun postTournamentMediaFromUri(
        context: Context,
        tournamentId: String,
        uri: Uri,
        caption: String,
        mediaType: String,
        tag: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val mediaDir = File(context.filesDir, "tournament_media").apply { if (!exists()) mkdirs() }
                val fileName = "gallery_media_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg"
                val file = File(mediaDir, fileName)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                val profile = currentProfile.value
                val uploaderName = profile?.display_name ?: profile?.username ?: "Tournament Admin"
                val media = TournamentMediaEntity(
                    id = "med_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}",
                    tournament_id = tournamentId,
                    uploader_id = currentUserId.value,
                    uploader_name = "$uploaderName (Admin)",
                    media_type = mediaType,
                    media_url = file.absolutePath,
                    caption = caption,
                    tag = tag,
                    likes_count = 0,
                    is_pinned = false,
                    created_at = System.currentTimeMillis()
                )
                repository.insertTournamentMedia(media)
                _snackbarMessage.value = "📸 Match event media published to tournament gallery!"
            } catch (e: Exception) {
                _snackbarMessage.value = "Failed to import media: ${e.localizedMessage}"
            }
        }
    }

    fun deleteTournamentMedia(mediaId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.deleteTournamentMedia(mediaId)
                _snackbarMessage.value = "Media item removed from tournament gallery."
            } catch (e: Exception) {
                _snackbarMessage.value = "Error removing media: ${e.localizedMessage}"
            }
        }
    }

    fun likeTournamentMedia(mediaId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.likeTournamentMedia(mediaId)
        }
    }

    fun togglePinTournamentMedia(mediaId: String, pinned: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.togglePinTournamentMedia(mediaId, pinned)
            _snackbarMessage.value = if (pinned) "Media pinned to top of tournament gallery." else "Media unpinned."
        }
    }
}

class GameArenaViewModelFactory(
    private val repository: GameArenaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameArenaViewModel::class.java)) {
            return GameArenaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
