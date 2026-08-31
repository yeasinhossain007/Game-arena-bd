package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fireplace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ProfileEntity
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaDarkCard
import com.example.ui.theme.ArenaDarkSurface
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.ImmersiveLilac
import com.example.ui.theme.NeonCyan
import com.example.ui.viewmodel.GameArenaViewModel

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val currentProgress: Int,
    val maxProgress: Int,
    val xpReward: Int,
    val coinReward: Double,
    val isCompleted: Boolean
)

data class RankTier(
    val name: String,
    val minPoints: Int,
    val maxPoints: Int,
    val badgeIcon: String,
    val color: Color,
    val perk: String
)

@Composable
fun PlayerProgressScreen(
    viewModel: GameArenaViewModel,
    onBack: () -> Unit
) {
    val currentProfile by viewModel.currentProfile.collectAsStateWithLifecycle()
    val userParticipations by viewModel.userParticipations.collectAsStateWithLifecycle()
    val userResults by viewModel.userResults.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var streakClaimed by remember { mutableStateOf(false) }

    val matchesCount: Int = userParticipations.size
    val winsCount: Int = userResults.count { it.rank == 1 }
    val totalKills: Int = (userResults.size * 3) + matchesCount
    val totalPrizes: Double = winsCount * 250.0

    val calculatedXp: Int = (matchesCount * 150) + (winsCount * 600) + (totalKills * 50) + (if (streakClaimed) 200 else 50)
    val currentLevel: Int = (calculatedXp / 500) + 1
    val xpInCurrentLevel: Int = calculatedXp % 500
    val progressFraction: Float = (xpInCurrentLevel.toFloat() / 500f).coerceIn(0f, 1f)

    val rankTiers = listOf(
        RankTier("Bronze", 0, 500, "🥉", Color(0xFFCD7F32), "Standard Match Access"),
        RankTier("Silver", 501, 1500, "🥈", Color(0xFFC0C0C0), "5% Bonus XP on Kills"),
        RankTier("Gold", 1501, 3000, "🥇", ArenaGold, "Priority Customer Support"),
        RankTier("Platinum", 3001, 5500, "💎", NeonCyan, "Custom Clan Badge & Verified Frame"),
        RankTier("Diamond", 5501, 9000, "👑", ImmersiveLilac, "VIP Tournaments & Free Entry Vouchers"),
        RankTier("Conqueror", 9001, 99999, "🔥", ArenaRed, "Hall of Fame & Exclusive Merch")
    )

    val currentTier = rankTiers.findLast { tier -> calculatedXp >= tier.minPoints } ?: rankTiers.first()

    val achievements = listOf(
        AchievementItem("ach_1", "First Blood", "Enter your first tournament match", "⚔️", matchesCount.coerceAtMost(1), 1, 150, 10.0, matchesCount >= 1),
        AchievementItem("ach_2", "Sharpshooter", "Score 10 total tournament eliminations", "🎯", totalKills.coerceAtMost(10), 10, 300, 25.0, totalKills >= 10),
        AchievementItem("ach_3", "Victory Royale", "Claim #1 Champion Rank in any tournament", "🏆", winsCount.coerceAtMost(1), 1, 500, 50.0, winsCount >= 1),
        AchievementItem("ach_4", "Esports Veteran", "Participate in 10 separate tournaments", "🎖️", matchesCount.coerceAtMost(10), 10, 800, 75.0, matchesCount >= 10),
        AchievementItem("ach_5", "Big Earner", "Earn over ৳500 from tournament prize pools", "💰", totalPrizes.toInt().coerceAtMost(500), 500, 1000, 100.0, totalPrizes >= 500.0),
        AchievementItem("ach_6", "Streak Master", "Login & check in for 5 consecutive days", "🔥", if (streakClaimed) 5 else 4, 5, 400, 30.0, streakClaimed)
    )

    Scaffold(
        containerColor = ArenaDarkBg,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ArenaDarkSurface)
                        .testTag("player_progress_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ArenaTextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Player Progression & Tiers",
                        color = ArenaTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Level up, earn badges & unlock rank perks",
                        color = ArenaTextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Level & Rank Header Hero Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            1.dp,
                            Brush.linearGradient(listOf(currentTier.color, CyberPrimary)),
                            RoundedCornerShape(20.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = ArenaDarkSurface)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(Brush.sweepGradient(listOf(currentTier.color, CyberPrimary, currentTier.color)))
                                        .padding(3.dp)
                                        .clip(CircleShape)
                                        .background(ArenaDarkCard),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(currentTier.badgeIcon, fontSize = 28.sp)
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = currentProfile?.display_name ?: "Pro Player",
                                            color = ArenaTextPrimary,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(currentTier.color.copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = currentTier.name.uppercase(),
                                                color = currentTier.color,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Level $currentLevel • $calculatedXp Total XP",
                                        color = ArenaTextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CyberVolt.copy(alpha = 0.15f))
                                    .border(1.dp, CyberVolt.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("LVL", color = CyberVolt, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    Text("$currentLevel", color = ArenaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // XP Progress Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Next Level Progress", color = ArenaTextMuted, fontSize = 11.sp)
                            Text("$xpInCurrentLevel / 500 XP", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = NeonCyan,
                            trackColor = ArenaDarkCard
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Tier Perk Highlight
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ArenaDarkCard)
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = currentTier.color, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Active Tier Perk: ${currentTier.perk}",
                                    color = ArenaTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Daily Login & Streak Claim Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, ArenaOrange.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = ArenaDarkCard)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔥", fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("5-Day Active Streak", color = ArenaTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("Daily Check-In: +200 XP & ৳5 Bonus", color = ArenaTextMuted, fontSize = 11.sp)
                                }
                            }

                            Button(
                                onClick = {
                                    if (!streakClaimed) {
                                        streakClaimed = true
                                        viewModel.showNotification("Daily Streak Claimed! +200 XP added to your profile.")
                                    }
                                },
                                enabled = !streakClaimed,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArenaOrange,
                                    disabledContainerColor = ArenaDarkSurface
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("claim_streak_button")
                            ) {
                                Text(
                                    text = if (streakClaimed) "Claimed ✓" else "Claim",
                                    color = if (streakClaimed) ArenaTextMuted else Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Navigation Tabs
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ArenaDarkSurface,
                    contentColor = ArenaTextPrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = NeonCyan,
                            height = 3.dp
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Achievements (${achievements.count { it.isCompleted }}/${achievements.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Rank Tiers", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                }
            }

            // Tab Content
            if (selectedTab == 0) {
                // Achievements List
                items(achievements) { ach ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                1.dp,
                                if (ach.isCompleted) ArenaGreen.copy(alpha = 0.5f) else ArenaDarkSurface,
                                RoundedCornerShape(14.dp)
                            ),
                        colors = CardDefaults.cardColors(containerColor = ArenaDarkCard)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (ach.isCompleted) ArenaGreen.copy(alpha = 0.15f) else ArenaDarkSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(ach.icon, fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(ach.title, color = ArenaTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    if (ach.isCompleted) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ArenaGreen, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Text(ach.description, color = ArenaTextMuted, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (ach.currentProgress.toFloat() / ach.maxProgress.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (ach.isCompleted) ArenaGreen else NeonCyan,
                                    trackColor = ArenaDarkSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${ach.currentProgress} / ${ach.maxProgress}", color = ArenaTextSecondary, fontSize = 10.sp)
                                    Text("+${ach.xpReward} XP • +৳${ach.coinReward.toInt()}", color = ArenaGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                // Rank Tiers Explanation
                items(rankTiers) { tier ->
                    val isUnlocked = calculatedXp >= tier.minPoints
                    val isCurrent = tier.name == currentTier.name

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                1.dp,
                                if (isCurrent) tier.color else if (isUnlocked) tier.color.copy(alpha = 0.3f) else ArenaDarkSurface,
                                RoundedCornerShape(14.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) ArenaDarkSurface else ArenaDarkCard
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(tier.color.copy(alpha = if (isUnlocked) 0.2f else 0.05f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(tier.badgeIcon, fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = tier.name,
                                        color = if (isUnlocked) tier.color else ArenaTextMuted,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isCurrent) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(tier.color)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("CURRENT", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                                Text(
                                    text = "${tier.minPoints} - ${if (tier.maxPoints > 10000) "∞" else "${tier.maxPoints}"} XP required",
                                    color = ArenaTextMuted,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "🎁 ${tier.perk}",
                                    color = ArenaTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            if (!isUnlocked) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = ArenaTextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
