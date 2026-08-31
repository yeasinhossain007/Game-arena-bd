package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AnnouncementEntity
import com.example.data.model.BrandSettingsEntity
import com.example.data.model.GameEntity
import com.example.data.model.ParticipantEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.TournamentCommentEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentLikeEntity
import com.example.ui.components.AboutSection
import com.example.ui.components.AiSupportFloatingButton
import com.example.ui.components.AnnouncementBanner
import com.example.ui.components.BrandFooterSection
import com.example.ui.components.ModernCartIcon
import com.example.ui.components.PremiumFooter
import com.example.ui.components.TeamMembersSection
import com.example.ui.components.TournamentCard
import com.example.ui.components.WhatWeDoSection
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.StatusLive
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    tournaments: List<TournamentEntity>,
    games: List<GameEntity>,
    userParticipations: List<ParticipantEntity>,
    currentProfile: ProfileEntity?,
    announcements: List<AnnouncementEntity> = emptyList(),
    likes: List<TournamentLikeEntity> = emptyList(),
    comments: List<TournamentCommentEntity> = emptyList(),
    brandSettings: BrandSettingsEntity? = null,
    currentUserId: String = "",
    selectedGameFilter: String?,
    selectedStatusFilter: String,
    searchQuery: String,
    unreadNotifCount: Int,
    cartCount: Int = 0,
    isTournamentLoading: Boolean = false,
    onGameFilterSelected: (String?) -> Unit,
    onStatusFilterSelected: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onTournamentClick: (String) -> Unit,
    onJoinTournament: (TournamentEntity) -> Unit,
    onToggleLike: (String) -> Unit = {},
    onOpenComments: (TournamentEntity) -> Unit = {},
    onAnnouncementClick: (AnnouncementEntity) -> Unit = {},
    onManageAnnouncementsClick: () -> Unit = {},
    onHostTournamentClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onShopClick: () -> Unit = {},
    onLaunchAiChat: () -> Unit = {},
    onNavigateToHelpCenter: () -> Unit = {},
    onNavigateToGames: () -> Unit = {},
    onNavigateToTournaments: () -> Unit = {},
    onNavigateToLeaderboard: () -> Unit = {},
    onNavigateToWallet: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToClans: () -> Unit = {},
    onNavigateToRewards: () -> Unit = {},
    onNavigateToMedia: () -> Unit = {}
) {
    val liveTournaments = tournaments.filter { it.status == "live" }
    val featuredTournament = tournaments.find { it.status == "live" || it.status == "registration_open" }
        ?: tournaments.firstOrNull()

    // Precalculate like counts & map
    val likeCountMap = remember(likes) {
        likes.groupingBy { it.tournament_id }.eachCount()
    }
    val userLikedSet = remember(likes, currentUserId) {
        likes.filter { it.user_id == currentUserId }.map { it.tournament_id }.toSet()
    }
    val commentCountMap = remember(comments) {
        comments.filter { it.status != "hidden" }.groupingBy { it.tournament_id }.eachCount()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Premium Master Header: Esports Branding + Action Icons (Notifications, Shop, Admin)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF0F172A),
                                    Color(0xFF090D16),
                                    ArenaDarkBg
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // GameArena BD Premium Branding
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.testTag("brand_header_logo")
                        ) {
                            // Esports Shield/Hexagon Icon
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .shadow(12.dp, RoundedCornerShape(12.dp), spotColor = NeonCyan)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(CyberPrimary, Color(0xFF6366F1), NeonCyan)
                                        )
                                    )
                                    .border(
                                        1.dp,
                                        Brush.linearGradient(listOf(CyberVolt, NeonCyan)),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SportsEsports,
                                    contentDescription = "GameArena BD Logo",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "GAMEARENA",
                                        color = TextPrimary,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = "BD",
                                        color = CyberVolt,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(NeonCyan.copy(alpha = 0.18f))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "PRO",
                                            color = NeonCyan,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Text(
                                    text = "BANGLADESH ESPORTS HUB 🇧🇩",
                                    color = TextMuted,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }

                        // Top Action Icons (Admin Announcements + Notifications + Shop)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Admin Broadcast Manager Action
                            val isAdmin = currentProfile?.role in listOf("admin", "super_admin", "staff", "moderator")
                            if (isAdmin) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(ArenaSurfaceCard)
                                        .border(1.dp, ArenaBorder, CircleShape)
                                        .clickable { onManageAnnouncementsClick() }
                                        .testTag("btn_manage_announcements"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Campaign,
                                        contentDescription = "Broadcasts",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Notification Bell
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(ArenaSurfaceCard)
                                    .border(1.dp, ArenaBorder, CircleShape)
                                    .clickable { onNotificationsClick() }
                                    .testTag("btn_notifications_bell"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                if (unreadNotifCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 6.dp, end = 6.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(NeonRose)
                                            .border(1.2.dp, ArenaDarkBg, CircleShape)
                                    )
                                }
                            }

                            // Gaming Shop Icon (Top-Right)
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .shadow(6.dp, CircleShape, spotColor = NeonCyan)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(NeonCyan.copy(alpha = 0.22f), ArenaSurfaceElevated)
                                        )
                                    )
                                    .border(1.dp, NeonCyan.copy(alpha = 0.6f), CircleShape)
                                    .clickable { onShopClick() }
                                    .testTag("btn_home_shop"),
                                contentAlignment = Alignment.Center
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (cartCount > 0) {
                                            Badge(
                                                containerColor = CyberVolt,
                                                contentColor = Color.Black
                                            ) {
                                                Text(
                                                    text = if (cartCount > 99) "99+" else cartCount.toString(),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 8.5.sp
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    ModernCartIcon(
                                        contentDescription = "GameArena Shop",
                                        tint = NeonCyan,
                                        size = 18.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 1. ANNOUNCEMENT CAROUSEL (ADMIN-CONTROLLED BROADCASTS)
            if (announcements.isNotEmpty()) {
                item {
                    AnnouncementBanner(
                        announcements = announcements,
                        onAnnouncementClick = onAnnouncementClick,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // 2. HERO FEATURED CUP BANNER
            item {
                featuredTournament?.let { feat ->
                    val featGame = games.find { it.id == feat.game_id }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(
                                1.2.dp,
                                Brush.horizontalGradient(listOf(CyberPrimary, NeonCyan, CyberVolt)),
                                RoundedCornerShape(22.dp)
                            )
                            .clickable { onTournamentClick(feat.id) }
                            .testTag("hero_banner_card"),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                        ) {
                            // Background Image
                            Image(
                                painter = painterResource(id = R.drawable.hero_banner_1786987008659),
                                contentDescription = "Championship Hero Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Glass Gradient Scrim
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                ArenaDarkBg.copy(alpha = 0.65f),
                                                ArenaDarkBg.copy(alpha = 0.95f)
                                            )
                                        )
                                    )
                            )

                            // Content overlay
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Top row badge
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (feat.status == "live") NeonRose else CyberPrimary,
                                        modifier = Modifier.shadow(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (feat.status == "live") Icons.Default.Whatshot else Icons.Default.Bolt,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (feat.status == "live") "🔴 LIVE MATCH" else "FEATURED CUP",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ArenaSurfaceElevated.copy(alpha = 0.85f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                                    ) {
                                        Text(
                                            text = featGame?.name ?: "Esports",
                                            color = NeonCyan,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                // Bottom Details
                                Column {
                                    Text(
                                        text = feat.title,
                                        color = TextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1
                                    )

                                    Row(
                                        modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Prize: ৳ ${feat.prize_pool_demo.toInt()}",
                                            color = CyberVolt,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            text = "• ${feat.joined_players}/${feat.max_players} Players",
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "• ${feat.tournament_type.uppercase()}",
                                            color = NeonCyan,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Button(
                                        onClick = { onJoinTournament(feat) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CyberPrimary,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("hero_join_now_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            tint = CyberVolt,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "JOIN CHAMPIONSHIP",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions Hub
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Action: Tourneys
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp))
                            .clickable { onNavigateToTournaments() }
                            .testTag("quick_action_tournaments"),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = CyberVolt,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tournaments",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Quick Action: Games
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp))
                            .clickable { onNavigateToGames() }
                            .testTag("quick_action_games"),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gamepad,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Games",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Quick Action: Rankings
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp))
                            .clickable { onNavigateToLeaderboard() }
                            .testTag("quick_action_rankings"),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Leaderboard,
                                contentDescription = null,
                                tint = CyberPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Standings",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Quick Action: Wallet
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp))
                            .clickable { onNavigateToWallet() }
                            .testTag("quick_action_wallet"),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Wallet",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Teams & Esports Clan Hub Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            1.dp,
                            Brush.horizontalGradient(listOf(NeonCyan.copy(alpha = 0.6f), CyberPrimary.copy(alpha = 0.6f))),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { onNavigateToClans() }
                        .testTag("home_clan_hub_banner"),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.25f), CyberPrimary.copy(alpha = 0.25f)))
                                    )
                                    .border(1.dp, NeonCyan, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🛡️", fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Teams & Esports Clans",
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(CyberVolt.copy(alpha = 0.2f))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text("NEW", color = CyberVolt, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                                Text(
                                    text = "Form squads, compete in team brackets & win",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Clan Hub",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Quests, Daily Streaks & Referrals Banner
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Daily Missions & Streak Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, ArenaGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .clickable { onNavigateToRewards() }
                            .testTag("home_missions_card"),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🔥 Quests", color = ArenaGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(ArenaGold.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("DAILY", color = ArenaGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Earn XP, check-in streak & ৳ cash", color = TextMuted, fontSize = 11.sp)
                        }
                    }

                    // Live Broadcasts & Esports News Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, NeonRose.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .clickable { onNavigateToMedia() }
                            .testTag("home_media_card"),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🔴 Live & News", color = NeonRose, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(NeonRose.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("VOD", color = NeonRose, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Live streams, highlights & updates", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Supported Games
            item {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Supported Games",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "View All",
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onNavigateToGames() }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(games) { game ->
                            val gameTourneyCount = tournaments.count { it.game_id == game.id }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ArenaSurfaceCard,
                                border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onGameFilterSelected(game.id)
                                        onNavigateToTournaments()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(CyberPrimary.copy(alpha = 0.25f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SportsEsports,
                                            contentDescription = null,
                                            tint = CyberVolt,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = game.name,
                                            color = TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$gameTourneyCount Live/Upcoming",
                                            color = TextSecondary,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live & Upcoming Tournament Feed
            item {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Active Matches",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (liveTournaments.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = NeonRose.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "${liveTournaments.size} LIVE",
                                        color = NeonRose,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Explore All",
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onNavigateToTournaments() }
                        )
                    }
                }
            }

            // Tournament Feed Cards with Likes & Comments
            if (isTournamentLoading && tournaments.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("home_tournament_loading_card"),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("home_tournament_loading_indicator"),
                                color = CyberVolt,
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Loading active tournaments...",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                items(tournaments.take(5), key = { it.id }) { tourney ->
                    val game = games.find { it.id == tourney.game_id }
                    val isRegistered = userParticipations.any { it.tournament_id == tourney.id }
                    val likeCount = likeCountMap[tourney.id] ?: 0
                    val isLiked = userLikedSet.contains(tourney.id)
                    val commentCount = commentCountMap[tourney.id] ?: 0

                    TournamentCard(
                        tournament = tourney,
                        game = game,
                        isRegistered = isRegistered,
                        likeCount = likeCount,
                        isLiked = isLiked,
                        commentCount = commentCount,
                        onCardClick = { onTournamentClick(tourney.id) },
                        onJoinClick = { onJoinTournament(tourney) },
                        onLikeClick = { onToggleLike(tourney.id) },
                        onCommentClick = { onOpenComments(tourney) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // 3. "OUR TEAM & LEADERSHIP" / TEAM MEMBERS WITH PICTURE & ARTICLE BIO
            item {
                TeamMembersSection(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onContactSupportClick = onNavigateToHelpCenter
                )
            }

            // 4. "WHY GAMEARENA BD?" / WHAT WE DO
            item {
                WhatWeDoSection(modifier = Modifier.padding(horizontal = 16.dp))
            }

            // 5. "ABOUT GAMEARENA BD"
            item {
                AboutSection(modifier = Modifier.padding(horizontal = 16.dp))
            }

            // 6. OFFICIAL BRAND FOOTER & MANIFESTO
            item {
                BrandFooterSection(
                    brandSettings = brandSettings,
                    onNavigate = { dest ->
                        when (dest) {
                            "home" -> {}
                            "games" -> onNavigateToGames()
                            "tournaments" -> onNavigateToTournaments()
                            "leaderboard", "rankings" -> onNavigateToLeaderboard()
                            "wallet" -> onNavigateToWallet()
                            "profile" -> onNavigateToProfile()
                            "help", "support" -> onNavigateToHelpCenter()
                            "shop" -> onShopClick()
                            else -> {}
                        }
                    },
                    onOpenAiChat = onLaunchAiChat
                )
            }
        }

        // Floating AI Support Button (Left side, floating above bottom navigation)
        AiSupportFloatingButton(
            onClick = onLaunchAiChat,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 85.dp)
        )
    }
}
