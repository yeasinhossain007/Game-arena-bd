package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.GameArenaDatabase
import com.example.data.model.AnnouncementEntity
import com.example.data.model.BrandSettingsEntity
import com.example.data.model.TournamentEntity
import com.example.data.repository.GameArenaRepository
import com.example.service.GameArenaMessagingService
import com.example.ui.components.AdminAnnouncementDialog
import com.example.ui.components.AdminBrandSettingsDialog
import com.example.ui.components.AppErrorBoundary
import com.example.ui.components.CreateTournamentDialog
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.FloatingBottomNav
import com.example.ui.components.RegisterTournamentDialog
import com.example.ui.components.SubmitScoreDialog
import com.example.ui.components.TournamentCommentsSheet
import com.example.ui.screens.AdminHelpCenterScreen
import com.example.ui.screens.AdminModerationScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AdminPaymentScreen
import com.example.ui.screens.AiSupportChatContent
import com.example.ui.screens.AiSupportChatModal
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BannedAccountBlockedScreen
import com.example.ui.screens.ClanHubScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HelpCenterScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LiveStreamsAndNewsScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PlayerProgressScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferralAndDailyMissionsScreen
import com.example.ui.screens.SecuritySettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.TournamentDetailScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.YeasifGameZoneSplashScreen
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.GameArenaBDTheme
import com.example.ui.viewmodel.ExtendedFeaturesViewModel
import com.example.ui.viewmodel.GameArenaViewModel
import com.example.ui.viewmodel.GameArenaViewModelFactory
import com.example.ui.viewmodel.ScreenNav
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class MainActivity : ComponentActivity() {

    private val applicationScope = CoroutineScope(Dispatchers.Default)

    private val viewModel: GameArenaViewModel by viewModels {
        val database = GameArenaDatabase.getDatabase(applicationContext, applicationScope)
        val sessionManager = com.example.data.remote.supabase.SessionManager.getInstance(applicationContext)
        val repository = GameArenaRepository(database, sessionManager)
        GameArenaViewModelFactory(repository)
    }

    private val extendedViewModel: ExtendedFeaturesViewModel by viewModels {
        val database = GameArenaDatabase.getDatabase(applicationContext, applicationScope)
        val sessionManager = com.example.data.remote.supabase.SessionManager.getInstance(applicationContext)
        val repository = GameArenaRepository(database, sessionManager)
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return ExtendedFeaturesViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize notification channels for background FCM alerts
        try {
            GameArenaMessagingService.createNotificationChannels(this)
        } catch (_: Exception) {}

        handleDeepLinkIntent(intent)

        setContent {
            GameArenaBDTheme {
                GameArenaApp(viewModel = viewModel, extendedViewModel = extendedViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        val targetScreen = intent?.getStringExtra("EXTRA_SCREEN")
        val targetId = intent?.getStringExtra("EXTRA_ID")

        if (!targetScreen.isNullOrBlank()) {
            when (targetScreen.lowercase()) {
                "tournaments", "tournament" -> {
                    if (!targetId.isNullOrBlank()) {
                        viewModel.navigateTo(ScreenNav.TournamentDetail(targetId))
                    } else {
                        viewModel.navigateTo(ScreenNav.Tournaments)
                    }
                }
                "shop", "orders", "cart" -> viewModel.navigateTo(ScreenNav.Shop)
                "wallet" -> viewModel.navigateTo(ScreenNav.Wallet)
                "notifications" -> viewModel.navigateTo(ScreenNav.Notifications)
                "help", "support" -> viewModel.navigateTo(ScreenNav.HelpCenter)
                "profile" -> viewModel.navigateTo(ScreenNav.Profile)
                "admin" -> viewModel.navigateTo(ScreenNav.AdminPanel)
                else -> viewModel.navigateTo(ScreenNav.Home)
            }
        }
    }
}

@Composable
fun GameArenaApp(
    viewModel: GameArenaViewModel,
    extendedViewModel: ExtendedFeaturesViewModel
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val allGames by viewModel.allGames.collectAsStateWithLifecycle()
    val filteredTournaments by viewModel.filteredTournaments.collectAsStateWithLifecycle()
    val allTournaments by viewModel.allTournaments.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val currentProfile by viewModel.currentProfile.collectAsStateWithLifecycle()
    val userParticipations by viewModel.userParticipations.collectAsStateWithLifecycle()
    val userResults by viewModel.userResults.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadNotifCount by viewModel.unreadNotifCount.collectAsStateWithLifecycle()
    val topPlayers by viewModel.topPlayers.collectAsStateWithLifecycle()

    val selectedGameFilter by viewModel.selectedGameFilter.collectAsStateWithLifecycle()
    val selectedStatusFilter by viewModel.selectedStatusFilter.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val selectedTournament by viewModel.selectedTournament.collectAsStateWithLifecycle()
    val selectedTournamentParticipants by viewModel.selectedTournamentParticipants.collectAsStateWithLifecycle()
    val selectedTournamentResults by viewModel.selectedTournamentResults.collectAsStateWithLifecycle()
    val selectedTournamentBrackets by viewModel.currentTournamentBrackets.collectAsStateWithLifecycle()

    // Community and Social StateFlows
    val allLikes by viewModel.allLikes.collectAsStateWithLifecycle()
    val allComments by viewModel.allComments.collectAsStateWithLifecycle()
    val allAnnouncements by viewModel.allAnnouncements.collectAsStateWithLifecycle()
    val activeAnnouncements by viewModel.activeAnnouncements.collectAsStateWithLifecycle()

    // AI Support & Help Center StateFlows
    val isAiSupportModalOpen by viewModel.isAiSupportModalOpen.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val isAiThinking by viewModel.isAiThinking.collectAsStateWithLifecycle()
    val aiErrorMessage by viewModel.aiErrorMessage.collectAsStateWithLifecycle()
    val activeFaqs by viewModel.activeFaqs.collectAsStateWithLifecycle()
    val allFaqs by viewModel.allFaqs.collectAsStateWithLifecycle()
    val contactSettings by viewModel.contactSettings.collectAsStateWithLifecycle()
    val userSupportTickets by viewModel.userSupportTickets.collectAsStateWithLifecycle()
    val allSupportTickets by viewModel.allSupportTickets.collectAsStateWithLifecycle()
    val aiSettings by viewModel.aiSettings.collectAsStateWithLifecycle()

    // Shop StateFlows
    val userWallet by viewModel.userWallet.collectAsStateWithLifecycle()
    val activeProducts by viewModel.activeProducts.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val userCartItems by viewModel.userCartItems.collectAsStateWithLifecycle()
    val cartItemCount by viewModel.cartItemCount.collectAsStateWithLifecycle()
    val userOrders by viewModel.userOrders.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val brandSettings by viewModel.brandSettings.collectAsStateWithLifecycle()
    val paymentMethods by viewModel.paymentMethods.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val navStack by viewModel.navStack.collectAsStateWithLifecycle()

    val registerDialogTournament by viewModel.registerDialogTournament.collectAsStateWithLifecycle()
    val submitScoreDialogTournament by viewModel.submitScoreDialogTournament.collectAsStateWithLifecycle()
    val showCreateTournamentDialog by viewModel.showCreateTournamentDialog.collectAsStateWithLifecycle()
    val showEditProfileDialog by viewModel.showEditProfileDialog.collectAsStateWithLifecycle()
    val showBrandSettingsDialog by viewModel.showBrandSettingsDialog.collectAsStateWithLifecycle()
    val isTournamentLoading by viewModel.isTournamentLoading.collectAsStateWithLifecycle()
    val isTournamentProcessing by viewModel.isTournamentProcessing.collectAsStateWithLifecycle()

    // Modal Sheet State for Comments and Announcements
    var commentSheetTournament by remember { mutableStateOf<TournamentEntity?>(null) }
    var showAdminAnnouncementDialog by remember { mutableStateOf(false) }
    var announcementToEdit by remember { mutableStateOf<AnnouncementEntity?>(null) }
    var isSplashShowing by remember { mutableStateOf(true) }

    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsStateWithLifecycle()
    val authMode by viewModel.authMode.collectAsStateWithLifecycle()
    val otpBannerMessage by viewModel.otpBannerMessage.collectAsStateWithLifecycle()
    val generatedOtp by viewModel.generatedOtp.collectAsStateWithLifecycle()
    val authErrorMessage by viewModel.authErrorMessage.collectAsStateWithLifecycle()
    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()
    val bannedRecords by viewModel.bannedRecords.collectAsStateWithLifecycle()

    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val currentUserId = currentProfile?.id ?: "user-bd-001"

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Unified Android hardware/gesture back handling
    val hasOpenLocalModal = commentSheetTournament != null || showAdminAnnouncementDialog
    val canGoBack = hasOpenLocalModal ||
            isAiSupportModalOpen ||
            registerDialogTournament != null ||
            submitScoreDialogTournament != null ||
            showCreateTournamentDialog ||
            showEditProfileDialog ||
            showBrandSettingsDialog ||
            navStack.size > 1 ||
            currentScreen !is ScreenNav.Home

    BackHandler(enabled = canGoBack) {
        if (commentSheetTournament != null) {
            commentSheetTournament = null
        } else if (showAdminAnnouncementDialog) {
            showAdminAnnouncementDialog = false
            announcementToEdit = null
        } else {
            viewModel.navigateBack()
        }
    }

    if (isSplashShowing) {
        YeasifGameZoneSplashScreen(
            onAnimationComplete = { isSplashShowing = false }
        )
    } else {
        Scaffold(
            modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = ArenaDarkBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (isUserLoggedIn && currentScreen !is ScreenNav.TournamentDetail && currentScreen !is ScreenNav.Auth && currentScreen !is ScreenNav.AdminPayment && currentScreen !is ScreenNav.AdminPanel && currentScreen !is ScreenNav.AdminHelpCenter) {
                FloatingBottomNav(
                    currentScreen = currentScreen,
                    onNavigate = { viewModel.navigateTo(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AppErrorBoundary(
                hasError = false,
                onRetry = { viewModel.navigateTo(currentScreen) },
                onGoHome = { viewModel.navigateTo(ScreenNav.Home) }
            ) {
                val activeBan = bannedRecords.find { ban ->
                    ban.user_id == currentUserId ||
                    (currentProfile?.username != null && ban.username.equals(currentProfile?.username, ignoreCase = true)) ||
                    (currentProfile?.player_id != null && ban.player_id.equals(currentProfile?.player_id, ignoreCase = true))
                }
                val isBanned = currentProfile?.status in listOf("banned", "suspended") || activeBan != null

                if (!isUserLoggedIn || currentScreen is ScreenNav.Auth) {
                    AuthScreen(
                        authMode = authMode,
                        errorMessage = authErrorMessage,
                        isLoading = isAuthLoading,
                        otpBannerMessage = otpBannerMessage,
                        generatedOtp = generatedOtp,
                        allProfiles = allProfiles,
                        onSetAuthMode = { viewModel.setAuthMode(it) },
                        onLogin = { id, pass -> viewModel.login(id, pass) },
                        onRegister = { name, uName, email, phone, pass, cPass ->
                            viewModel.register(name, uName, email, phone, pass, cPass)
                        },
                        onSendOtp = { viewModel.sendOtp(it) },
                        onVerifyOtp = { phone, otp -> viewModel.verifyOtp(phone, otp) },
                        onResetPassword = { id, pass, cPass -> viewModel.resetPassword(id, pass, cPass) },
                        onDismissOtpBanner = { viewModel.dismissOtpBanner() },
                        onDemoLogin = { viewModel.loginDemo(it) }
                    )
                } else if (isBanned) {
                    BannedAccountBlockedScreen(
                        profile = currentProfile,
                        banReason = activeBan?.reason,
                        onLogout = { viewModel.logout() },
                        onContactSupport = { viewModel.openAiSupport() }
                    )
                } else {
                    when (val screen = currentScreen) {
                        is ScreenNav.Home -> {
                            HomeScreen(
                                tournaments = filteredTournaments,
                                games = allGames,
                                userParticipations = userParticipations,
                                currentProfile = currentProfile,
                                announcements = activeAnnouncements,
                                likes = allLikes,
                                comments = allComments,
                                brandSettings = brandSettings,
                                currentUserId = currentUserId,
                                selectedGameFilter = selectedGameFilter,
                                selectedStatusFilter = selectedStatusFilter,
                                searchQuery = searchQuery,
                                unreadNotifCount = unreadNotifCount,
                                cartCount = cartItemCount,
                                isTournamentLoading = isTournamentLoading,
                                onGameFilterSelected = { viewModel.setGameFilter(it) },
                                onStatusFilterSelected = { viewModel.setStatusFilter(it) },
                                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                                onTournamentClick = { viewModel.navigateTo(ScreenNav.TournamentDetail(it)) },
                                onJoinTournament = { viewModel.openRegisterDialog(it) },
                                onToggleLike = { viewModel.toggleLikeTournament(it) },
                                onOpenComments = { commentSheetTournament = it },
                                onAnnouncementClick = { ann ->
                                    if (!ann.action_url.isNullOrBlank()) {
                                        viewModel.setGameFilter(null)
                                        viewModel.navigateTo(ScreenNav.Tournaments)
                                    }
                                },
                                onManageAnnouncementsClick = {
                                    announcementToEdit = null
                                    showAdminAnnouncementDialog = true
                                },
                                onHostTournamentClick = { viewModel.setCreateTournamentDialog(true) },
                                onNotificationsClick = { viewModel.navigateTo(ScreenNav.Notifications) },
                                onShopClick = { viewModel.navigateTo(ScreenNav.Shop) },
                                onLaunchAiChat = { viewModel.openAiSupport() },
                                onNavigateToHelpCenter = { viewModel.navigateTo(ScreenNav.HelpCenter) },
                                onNavigateToGames = { viewModel.navigateTo(ScreenNav.Games) },
                                onNavigateToTournaments = { viewModel.navigateTo(ScreenNav.Tournaments) },
                                onNavigateToLeaderboard = { viewModel.navigateTo(ScreenNav.Leaderboard) },
                                onNavigateToWallet = { viewModel.navigateTo(ScreenNav.Wallet) },
                                onNavigateToProfile = { viewModel.navigateTo(ScreenNav.Profile) },
                                onNavigateToClans = { viewModel.navigateTo(ScreenNav.ClanHub) },
                                onNavigateToRewards = { viewModel.navigateTo(ScreenNav.ReferralAndMissions) },
                                onNavigateToMedia = { viewModel.navigateTo(ScreenNav.LiveStreamsAndNews) }
                            )
                        }

                        is ScreenNav.Games -> {
                            GamesScreen(
                                games = allGames,
                                tournaments = allTournaments,
                                onSelectGame = { gameId ->
                                    viewModel.setGameFilter(gameId)
                                    viewModel.navigateTo(ScreenNav.Tournaments)
                                }
                            )
                        }

                        is ScreenNav.Tournaments -> {
                            TournamentsScreen(
                                tournaments = filteredTournaments,
                                games = allGames,
                                userParticipations = userParticipations,
                                likes = allLikes,
                                comments = allComments,
                                currentUserId = currentUserId,
                                selectedGameFilter = selectedGameFilter,
                                selectedStatusFilter = selectedStatusFilter,
                                selectedTypeFilter = selectedTypeFilter,
                                searchQuery = searchQuery,
                                isLoading = isTournamentLoading,
                                onGameFilterSelected = { viewModel.setGameFilter(it) },
                                onStatusFilterSelected = { viewModel.setStatusFilter(it) },
                                onTypeFilterSelected = { viewModel.setTypeFilter(it) },
                                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                                onTournamentClick = { viewModel.navigateTo(ScreenNav.TournamentDetail(it)) },
                                onJoinTournament = { viewModel.openRegisterDialog(it) },
                                onHostTournamentClick = { viewModel.setCreateTournamentDialog(true) },
                                onToggleLike = { viewModel.toggleLikeTournament(it) },
                                onOpenComments = { commentSheetTournament = it },
                                onRefresh = { viewModel.refreshTournaments() }
                            )
                        }

                        is ScreenNav.Leaderboard -> {
                            LeaderboardScreen(
                                topPlayers = topPlayers
                            )
                        }

                        is ScreenNav.Wallet -> {
                            WalletScreen(
                                viewModel = viewModel
                            )
                        }

                        is ScreenNav.AdminPayment -> {
                            AdminPaymentScreen(
                                viewModel = viewModel
                            )
                        }

                        is ScreenNav.MyMatches -> {
                            MyMatchesScreen(
                                tournaments = allTournaments,
                                games = allGames,
                                userParticipations = userParticipations,
                                onTournamentClick = { viewModel.navigateTo(ScreenNav.TournamentDetail(it)) },
                                onSubmitScoreClick = { viewModel.openSubmitScoreDialog(it) },
                                onExploreTournaments = { viewModel.navigateTo(ScreenNav.Tournaments) }
                            )
                        }

                        is ScreenNav.Notifications -> {
                            NotificationsScreen(
                                notifications = notifications,
                                onMarkAllAsRead = { viewModel.markAllNotificationsRead() },
                                onNotificationClick = { notifId ->
                                    val notif = notifications.find { it.id == notifId }
                                    viewModel.markNotificationRead(notifId)
                                    when (notif?.type) {
                                        "match_start", "tournament_start", "registration", "result_out", "tournament_results" -> {
                                            viewModel.navigateTo(ScreenNav.Tournaments)
                                        }
                                        "order_status", "shop_order", "digital_pin" -> {
                                            viewModel.navigateTo(ScreenNav.Shop)
                                        }
                                        "wallet_deposit", "wallet_withdraw", "wallet_reward", "wallet" -> {
                                            viewModel.navigateTo(ScreenNav.Wallet)
                                        }
                                        "support_reply", "ticket_response" -> {
                                            viewModel.navigateTo(ScreenNav.HelpCenter)
                                        }
                                        "announcement", "broadcast" -> {
                                            viewModel.navigateTo(ScreenNav.Home)
                                        }
                                        else -> {}
                                    }
                                }
                            )
                        }

                        is ScreenNav.Profile -> {
                            ProfileScreen(
                                currentProfile = currentProfile,
                                allProfiles = allProfiles,
                                userParticipations = userParticipations,
                                userResults = userResults,
                                wallet = userWallet,
                                onEditProfileClick = { viewModel.setEditProfileDialog(true) },
                                onSwitchUser = { viewModel.switchUser(it) },
                                onLogoutClick = { viewModel.logout() },
                                onNavigateToWallet = { viewModel.navigateTo(ScreenNav.Wallet) },
                                onNavigateToHelpCenter = { viewModel.navigateTo(ScreenNav.HelpCenter) },
                                onLaunchAiChat = { viewModel.openAiSupport() },
                                onNavigateToAdminPanel = { viewModel.navigateTo(ScreenNav.AdminPanel) },
                                onNavigateToClans = { viewModel.navigateTo(ScreenNav.ClanHub) },
                                onNavigateToProgress = { viewModel.navigateTo(ScreenNav.PlayerProgress) },
                                onNavigateToSecurity = { viewModel.navigateTo(ScreenNav.SecuritySettings) },
                                onNavigateHome = { viewModel.navigateTo(ScreenNav.Home) },
                                onRetry = { viewModel.switchUser(viewModel.currentUserId.value) }
                            )
                        }

                        is ScreenNav.TournamentDetail -> {
                            val game = allGames.find { it.id == selectedTournament?.game_id }
                            val isRegistered = userParticipations.any { it.tournament_id == selectedTournament?.id }
                            val tournamentCheckIns by viewModel.getTournamentCheckIns(selectedTournament?.id ?: "").collectAsStateWithLifecycle(emptyList())
                            val tournamentMedia by viewModel.getTournamentMedia(selectedTournament?.id ?: "").collectAsStateWithLifecycle(emptyList())
                            val isAdmin = currentProfile?.role == "admin" || currentProfile?.role == "super_admin" || currentProfile?.username == "admin" || currentUserId == "user_me"
                            val context = androidx.compose.ui.platform.LocalContext.current

                            TournamentDetailScreen(
                                tournament = selectedTournament,
                                game = game,
                                participants = selectedTournamentParticipants,
                                results = selectedTournamentResults,
                                allProfiles = allProfiles,
                                brackets = selectedTournamentBrackets,
                                likes = allLikes,
                                comments = allComments,
                                checkIns = tournamentCheckIns,
                                mediaList = tournamentMedia,
                                isAdmin = isAdmin,
                                currentUserId = currentUserId,
                                isUserRegistered = isRegistered,
                                onBack = { viewModel.navigateTo(ScreenNav.Home) },
                                onJoinClick = { selectedTournament?.let { viewModel.openRegisterDialog(it) } },
                                onLeaveClick = { selectedTournament?.let { viewModel.leaveTournament(it.id) } },
                                onSubmitScoreClick = { selectedTournament?.let { viewModel.openSubmitScoreDialog(it) } },
                                onCheckIn = { matchId, teamName -> viewModel.checkInToMatch(selectedTournament?.id ?: "", matchId, teamName) },
                                onToggleLike = { viewModel.toggleLikeTournament(it) },
                                onAddComment = { tId, text -> viewModel.addComment(tId, text) },
                                onEditComment = { cId, text -> viewModel.editComment(cId, text) },
                                onDeleteComment = { cId -> viewModel.deleteComment(cId) },
                                onAdminHideComment = { cId -> viewModel.adminHideComment(cId) },
                                onPostMediaFromCamera = { bitmap, caption, mediaType, tag ->
                                    viewModel.postTournamentMediaFromCamera(context, selectedTournament?.id ?: "", bitmap, caption, mediaType, tag)
                                },
                                onPostMediaFromUri = { uri, caption, mediaType, tag ->
                                    viewModel.postTournamentMediaFromUri(context, selectedTournament?.id ?: "", uri, caption, mediaType, tag)
                                },
                                onDeleteMedia = { mediaId -> viewModel.deleteTournamentMedia(mediaId) },
                                onLikeMedia = { mediaId -> viewModel.likeTournamentMedia(mediaId) },
                                onTogglePinMedia = { mediaId, pinned -> viewModel.togglePinTournamentMedia(mediaId, pinned) }
                            )
                        }

                        is ScreenNav.HelpCenter -> {
                            HelpCenterScreen(
                                currentProfile = currentProfile,
                                faqs = activeFaqs,
                                contactSettings = contactSettings,
                                userTickets = userSupportTickets,
                                onBack = { viewModel.navigateTo(ScreenNav.Home) },
                                onLaunchAiChat = { viewModel.openAiSupport() },
                                onCreateTicket = { subj, cat, msg, att ->
                                    viewModel.createSupportTicket(subj, cat, msg, att)
                                },
                                onOpenAdminHelpCenter = { viewModel.navigateTo(ScreenNav.AdminHelpCenter) }
                            )
                        }

                        is ScreenNav.AiSupport -> {
                            AiSupportChatContent(
                                messages = aiMessages,
                                isThinking = isAiThinking,
                                errorMessage = aiErrorMessage,
                                onSendMessage = { viewModel.sendAiMessage(it) },
                                onStartNewChat = { viewModel.startNewAiChat() },
                                onClearChat = { viewModel.clearAiChat() },
                                onClose = { viewModel.navigateTo(ScreenNav.Home) },
                                onNavigateToHelpCenter = { viewModel.navigateTo(ScreenNav.HelpCenter) }
                            )
                        }

                        is ScreenNav.AdminHelpCenter -> {
                            AdminHelpCenterScreen(
                                tickets = allSupportTickets,
                                faqs = allFaqs,
                                contactSettings = contactSettings,
                                aiSettings = aiSettings,
                                onBack = { viewModel.navigateTo(ScreenNav.HelpCenter) },
                                onUpdateTicketStatus = { ticketId, status, reply ->
                                    viewModel.updateTicketStatus(ticketId, status, reply)
                                },
                                onDeleteTicket = { ticketId ->
                                    viewModel.deleteTicket(ticketId)
                                },
                                onAddOrUpdateFaq = { faq ->
                                    viewModel.addOrUpdateFaq(faq)
                                },
                                onDeleteFaq = { faqId ->
                                    viewModel.deleteFaq(faqId)
                                },
                                onUpdateContactSettings = { settings ->
                                    viewModel.updateContactSettings(settings)
                                },
                                onUpdateAiSettings = { settings ->
                                    viewModel.updateAiSettings(settings)
                                }
                            )
                        }

                        is ScreenNav.Shop -> {
                            ShopScreen(
                                products = allProducts,
                                cartItems = userCartItems,
                                cartCount = cartItemCount,
                                orders = if (currentProfile?.role == "admin" || currentProfile?.username == "admin") allOrders else userOrders,
                                currentProfile = currentProfile,
                                paymentMethods = paymentMethods,
                                onBack = { viewModel.navigateTo(ScreenNav.Home) },
                                onAddToCart = { productId, qty, uid, zoneId ->
                                    viewModel.addToCart(productId, qty, uid, zoneId)
                                },
                                onRemoveFromCart = { viewModel.removeFromCart(it) },
                                onClearCart = { viewModel.clearCart() },
                                onPlaceOrder = { name, phone, method, txId, uid, zone, addr, items, onSuccess ->
                                    viewModel.placeShopOrder(name, phone, method, txId, uid, zone, addr, items, onSuccess)
                                },
                                onSaveProduct = { viewModel.saveProduct(it) },
                                onDeleteProduct = { viewModel.deleteProduct(it) },
                                onUpdateOrderStatus = { orderId, orderStatus, paymentStatus, deliveryStatus ->
                                    viewModel.updateOrderStatus(orderId, orderStatus, paymentStatus, deliveryStatus)
                                }
                            )
                        }

                        is ScreenNav.AdminShop -> {
                            ShopScreen(
                                products = allProducts,
                                cartItems = userCartItems,
                                cartCount = cartItemCount,
                                orders = allOrders,
                                currentProfile = currentProfile,
                                paymentMethods = paymentMethods,
                                onBack = { viewModel.navigateTo(ScreenNav.Home) },
                                onAddToCart = { productId, qty, uid, zoneId ->
                                    viewModel.addToCart(productId, qty, uid, zoneId)
                                },
                                onRemoveFromCart = { viewModel.removeFromCart(it) },
                                onClearCart = { viewModel.clearCart() },
                                onPlaceOrder = { name, phone, method, txId, uid, zone, addr, items, onSuccess ->
                                    viewModel.placeShopOrder(name, phone, method, txId, uid, zone, addr, items, onSuccess)
                                },
                                onSaveProduct = { viewModel.saveProduct(it) },
                                onDeleteProduct = { viewModel.deleteProduct(it) },
                                onUpdateOrderStatus = { orderId, orderStatus, paymentStatus, deliveryStatus ->
                                    viewModel.updateOrderStatus(orderId, orderStatus, paymentStatus, deliveryStatus)
                                }
                            )
                        }

                        is ScreenNav.AdminPanel -> {
                            AdminPanelScreen(
                                currentProfile = currentProfile,
                                allProfiles = allProfiles,
                                allTournaments = allTournaments,
                                allGames = allGames,
                                allOrders = allOrders,
                                allProducts = allProducts,
                                auditLogs = auditLogs,
                                onBack = { viewModel.navigateBack() },
                                onUpdateUserStatus = { uId, st, reason -> viewModel.adminUpdateUserStatus(uId, st, reason) },
                                onUpdateUserRole = { uId, r -> viewModel.adminUpdateUserRole(uId, r) },
                                onAddStaff = { name, uName, email, r, perms -> viewModel.adminAddStaff(name, uName, email, r, perms) },
                                onUpdateTournament = { t -> viewModel.adminUpdateTournament(t) },
                                onDeleteTournament = { tId -> viewModel.adminDeleteTournament(tId) },
                                onAddGame = { name, slug, desc, logo, banner -> viewModel.adminAddGame(name, slug, desc, logo, banner) },
                                onToggleGameActive = { gId, act -> viewModel.adminToggleGameActive(gId, act) },
                                onNavigateToPaymentAdmin = { viewModel.navigateTo(ScreenNav.AdminPayment) },
                                onNavigateToHelpCenterAdmin = { viewModel.navigateTo(ScreenNav.AdminHelpCenter) },
                                onNavigateToShopAdmin = { viewModel.navigateTo(ScreenNav.AdminShop) },
                                onNavigateToModerationAdmin = { viewModel.navigateTo(ScreenNav.AdminModeration) }
                            )
                        }

                        is ScreenNav.ClanHub, is ScreenNav.ClanDetail -> {
                            ClanHubScreen(
                                viewModel = viewModel,
                                onBack = { viewModel.navigateTo(ScreenNav.Home) }
                            )
                        }

                        is ScreenNav.AdminModeration -> {
                            AdminModerationScreen(
                                viewModel = viewModel,
                                onBack = { viewModel.navigateBack() }
                            )
                        }

                        is ScreenNav.PlayerProgress -> {
                            PlayerProgressScreen(
                                viewModel = viewModel,
                                onBack = { viewModel.navigateBack() }
                            )
                        }

                        is ScreenNav.SecuritySettings -> {
                            SecuritySettingsScreen(
                                viewModel = viewModel,
                                onBack = { viewModel.navigateBack() }
                            )
                        }

                        is ScreenNav.ReferralAndMissions -> {
                            ReferralAndDailyMissionsScreen(
                                viewModel = extendedViewModel,
                                onBack = { viewModel.navigateBack() }
                            )
                        }

                        is ScreenNav.LiveStreamsAndNews -> {
                            LiveStreamsAndNewsScreen(
                                viewModel = extendedViewModel,
                                onBack = { viewModel.navigateBack() }
                            )
                        }

                        is ScreenNav.Auth -> {
                            // Handled by outer condition
                        }
                    }
                }
            }
        }
    }

    // AI Support Modal Bottom Sheet
    if (isAiSupportModalOpen) {
        AiSupportChatModal(
            messages = aiMessages,
            isThinking = isAiThinking,
            errorMessage = aiErrorMessage,
            onSendMessage = { viewModel.sendAiMessage(it) },
            onStartNewChat = { viewModel.startNewAiChat() },
            onClearChat = { viewModel.clearAiChat() },
            onDismiss = { viewModel.closeAiSupport() },
            onNavigateToHelpCenter = {
                viewModel.closeAiSupport()
                viewModel.navigateTo(ScreenNav.HelpCenter)
            }
        )
    }

    // Modal Dialogs & Bottom Sheets
    registerDialogTournament?.let { tournament ->
        val game = allGames.find { it.id == tournament.game_id }
        RegisterTournamentDialog(
            tournament = tournament,
            game = game,
            defaultPlayerId = currentProfile?.player_id ?: "GA-BD787",
            isProcessing = isTournamentProcessing,
            onDismiss = { viewModel.closeRegisterDialog() },
            onConfirmJoin = { inGameId, teamName ->
                viewModel.joinTournament(tournament.id, inGameId, teamName)
            }
        )
    }

    submitScoreDialogTournament?.let { tournament ->
        SubmitScoreDialog(
            tournament = tournament,
            onDismiss = { viewModel.closeSubmitScoreDialog() },
            onSubmitScore = { score, proofNote ->
                viewModel.submitScore(tournament.id, score, proofNote)
            }
        )
    }

    if (showCreateTournamentDialog) {
        CreateTournamentDialog(
            games = allGames,
            onDismiss = { viewModel.setCreateTournamentDialog(false) },
            onCreateTournament = { title, gameId, type, maxPlayers, prizePool, entryType, description ->
                viewModel.createNewTournament(
                    title = title,
                    gameId = gameId,
                    type = type,
                    maxPlayers = maxPlayers,
                    prizePool = prizePool,
                    entryType = entryType,
                    description = description
                )
            }
        )
    }

    val profileToEdit = currentProfile
    if (showEditProfileDialog && profileToEdit != null) {
        EditProfileDialog(
            profile = profileToEdit,
            onDismiss = { viewModel.setEditProfileDialog(false) },
            onSave = { displayName, username, bio, country, avatarUrl, favoriteGame, discordId ->
                viewModel.updateProfile(
                    displayName = displayName,
                    username = username,
                    bio = bio,
                    country = country,
                    avatarUrl = avatarUrl,
                    favoriteGame = favoriteGame,
                    discordId = discordId
                )
            }
        )
    }

    // Tournament Comments Bottom Sheet
    commentSheetTournament?.let { tourney ->
        val tourneyComments = allComments.filter { it.tournament_id == tourney.id }
        TournamentCommentsSheet(
            tournamentTitle = tourney.title,
            comments = tourneyComments,
            profiles = allProfiles,
            currentUserId = currentUserId,
            onDismiss = { commentSheetTournament = null },
            onAddComment = { text -> viewModel.addComment(tourney.id, text) },
            onEditComment = { cId, text -> viewModel.editComment(cId, text) },
            onDeleteComment = { cId -> viewModel.deleteComment(cId) },
            onAdminHideComment = { cId -> viewModel.adminHideComment(cId) }
        )
    }

    // Admin Announcement Broadcast Manager Dialog
    if (showAdminAnnouncementDialog) {
        AdminAnnouncementDialog(
            announcements = allAnnouncements,
            onDismiss = { showAdminAnnouncementDialog = false },
            onCreate = { title, message, priority, type, actionUrl ->
                viewModel.createAnnouncement(
                    title = title,
                    message = message,
                    priority = priority,
                    type = type,
                    actionUrl = actionUrl
                )
            },
            onToggleActive = { id, isActive ->
                viewModel.toggleAnnouncementActive(id, isActive)
            },
            onDelete = { id ->
                viewModel.deleteAnnouncement(id)
            }
        )
    }

    // Admin Brand Settings Dialog
    if (showBrandSettingsDialog) {
        AdminBrandSettingsDialog(
            currentSettings = brandSettings,
            onDismiss = { viewModel.setBrandSettingsDialog(false) },
            onSave = { updated ->
                viewModel.updateBrandSettings(updated)
            }
        )
    }
    }
}
