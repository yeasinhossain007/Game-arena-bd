package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DailyMissionEntity
import com.example.data.model.DailyStreakEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.ReferralInviteEntity
import com.example.data.model.UserDailyMissionEntity
import com.example.data.model.UserReferralStatsEntity
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaDarkCard
import com.example.ui.theme.ArenaDarkSurface
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaNeonGreen
import com.example.ui.theme.ArenaPrimaryOrange
import com.example.ui.viewmodel.ExtendedFeaturesViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReferralAndDailyMissionsScreen(
    viewModel: ExtendedFeaturesViewModel,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Daily Missions & Streaks", "Refer & Earn ৳")

    val streak by viewModel.dailyStreak.collectAsStateWithLifecycle()
    val activeMissions by viewModel.activeMissions.collectAsStateWithLifecycle()
    val userMissions by viewModel.userMissionsToday.collectAsStateWithLifecycle()

    val referralStats by viewModel.referralStats.collectAsStateWithLifecycle()
    val referralInvites by viewModel.referralInvites.collectAsStateWithLifecycle()
    val profile by viewModel.currentUserProfile.collectAsStateWithLifecycle()

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
    ) {
        // Top App Bar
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
                    .background(ArenaDarkSurface, CircleShape)
                    .testTag("btn_back_referral_missions")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Rewards & Missions",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Earn XP, Coins & Wallet Cash",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }

        // Tab Row
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ArenaDarkSurface,
            contentColor = ArenaPrimaryOrange,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = ArenaPrimaryOrange,
                    height = 3.dp
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) ArenaPrimaryOrange else Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                )
            }
        }

        if (selectedTab == 0) {
            DailyMissionsTabContent(
                streak = streak,
                missions = activeMissions,
                userMissions = userMissions,
                onCheckIn = { viewModel.claimDailyCheckIn() },
                onClaimMission = { viewModel.claimMissionReward(it) }
            )
        } else {
            ReferralTabContent(
                stats = referralStats,
                invites = referralInvites,
                profile = profile,
                onRedeemCode = { viewModel.redeemReferralCode(it) },
                onClaimRewards = { viewModel.claimAllReferralRewards() },
                onShare = { code ->
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "🎮 Join GameArena Esports BD! Use my invite code: $code to get ৳25 Welcome Bonus instantly!\nDownload now: https://gamearena.bd/app"
                        )
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share Referral Code"))
                },
                onCopy = { code ->
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("GameArena Referral Code", code)
                    clipboard.setPrimaryClip(clip)
                    viewModel.showSnackbar("Copied code $code to clipboard!")
                }
            )
        }
    }
}

@Composable
private fun DailyMissionsTabContent(
    streak: DailyStreakEntity?,
    missions: List<DailyMissionEntity>,
    userMissions: List<UserDailyMissionEntity>,
    onCheckIn: () -> Unit,
    onClaimMission: (String) -> Unit
) {
    val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val isCheckedInToday = streak?.last_check_in_date == todayKey
    val currentStreakDays = streak?.current_streak ?: 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Daily Streak Hero Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2C1605), Color(0xFF1E1005))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(ArenaPrimaryOrange.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Whatshot,
                                    contentDescription = "Streak",
                                    tint = ArenaPrimaryOrange,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$currentStreakDays Day Login Streak",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isCheckedInToday) "Checked in for today! 🔥" else "Check-in daily for bonus XP & coins",
                                    color = if (isCheckedInToday) ArenaNeonGreen else Color.LightGray,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 7-day visual streak circles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (day in 1..7) {
                                val isDone = day <= (currentStreakDays % 7).let { if (it == 0 && currentStreakDays > 0) 7 else it }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isDone) ArenaPrimaryOrange else ArenaDarkSurface
                                            )
                                            .border(
                                                1.dp,
                                                if (isDone) ArenaGold else Color.Gray.copy(alpha = 0.4f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isDone) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Done",
                                                tint = Color.Black,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "D$day",
                                                color = Color.Gray,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "+${day * 30}XP",
                                        color = if (isDone) ArenaGold else Color.Gray,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = onCheckIn,
                            enabled = !isCheckedInToday,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArenaPrimaryOrange,
                                disabledContainerColor = ArenaDarkSurface
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("btn_daily_checkin")
                        ) {
                            Text(
                                text = if (isCheckedInToday) "Checked in Today ✓" else "Claim Daily Check-In Bonus",
                                fontWeight = FontWeight.Bold,
                                color = if (isCheckedInToday) Color.Gray else Color.Black
                            )
                        }
                    }
                }
            }
        }

        // Daily Missions Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.TaskAlt,
                    contentDescription = null,
                    tint = ArenaNeonGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Daily Quests & Missions",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Missions List
        if (missions.isEmpty()) {
            item {
                Text(
                    text = "No daily missions active. Check back tomorrow!",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                )
            }
        } else {
            items(missions) { mission ->
                val userMission = userMissions.find { it.mission_id == mission.id }
                val progress = userMission?.current_progress ?: 0
                val isCompleted = userMission?.is_completed == true || progress >= mission.target_count
                val isClaimed = userMission?.is_claimed == true

                MissionItemCard(
                    mission = mission,
                    currentProgress = progress,
                    isCompleted = isCompleted,
                    isClaimed = isClaimed,
                    onClaim = { onClaimMission(mission.id) }
                )
            }
        }
    }
}

@Composable
private fun MissionItemCard(
    mission: DailyMissionEntity,
    currentProgress: Int,
    isCompleted: Boolean,
    isClaimed: Boolean,
    onClaim: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaDarkCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(ArenaDarkSurface, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (mission.mission_type) {
                            "TOURNAMENT", "JOIN_TOURNAMENT" -> Icons.Default.EmojiEvents
                            "STORE", "VISIT_SHOP" -> Icons.Default.MonetizationOn
                            "SOCIAL", "SHARE_APP" -> Icons.Default.Groups
                            else -> Icons.Default.Stars
                        },
                        contentDescription = null,
                        tint = ArenaGold,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mission.title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = mission.description,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "+${mission.reward_xp} XP",
                        color = ArenaGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    if (mission.reward_coins > 0) {
                        Text(
                            text = "+৳${mission.reward_coins.toInt()}",
                            color = ArenaNeonGreen,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress bar and action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Progress",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "$currentProgress / ${mission.target_count}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (currentProgress.toFloat() / mission.target_count).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (isCompleted) ArenaNeonGreen else ArenaPrimaryOrange,
                        trackColor = ArenaDarkSurface
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                if (isClaimed) {
                    Text(
                        text = "Claimed ✓",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Button(
                        onClick = onClaim,
                        enabled = isCompleted,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArenaNeonGreen,
                            disabledContainerColor = ArenaDarkSurface
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = "Claim",
                            color = if (isCompleted) Color.Black else Color.Gray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferralTabContent(
    stats: UserReferralStatsEntity?,
    invites: List<ReferralInviteEntity>,
    profile: ProfileEntity?,
    onRedeemCode: (String) -> Unit,
    onClaimRewards: () -> Unit,
    onShare: (String) -> Unit,
    onCopy: (String) -> Unit
) {
    var inputCode by remember { mutableStateOf("") }
    val myCode = stats?.referral_code ?: (profile?.username?.take(6)?.uppercase() ?: "GA100")
    val pendingRewards = stats?.pending_rewards ?: 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Referral Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1B2B1B), Color(0xFF0F170F))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(ArenaNeonGreen.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CardGiftcard,
                                    contentDescription = null,
                                    tint = ArenaNeonGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Refer Friends, Earn ৳50 Each!",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Your friend gets ৳25 Welcome Bonus instantly",
                                    color = Color.LightGray,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Referral Code Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ArenaDarkSurface, RoundedCornerShape(12.dp))
                                .border(1.dp, ArenaNeonGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "YOUR REFERRAL CODE",
                                        color = Color.Gray,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = myCode,
                                        color = ArenaGold,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = { onCopy(myCode) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { onShare(myCode) },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(ArenaNeonGreen, CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Share",
                                            tint = Color.Black,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Stats Summary Row
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ReferralStatPill(
                                title = "Total Invites",
                                value = "${stats?.total_invites ?: 0}"
                            )
                            ReferralStatPill(
                                title = "Total Earned",
                                value = "৳${(stats?.total_earnings ?: 0.0).toInt()}"
                            )
                            ReferralStatPill(
                                title = "VIP Tier",
                                value = stats?.tier_level ?: "BRONZE"
                            )
                        }

                        if (pendingRewards > 0) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onClaimRewards,
                                colors = ButtonDefaults.buttonColors(containerColor = ArenaGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                            ) {
                                Text(
                                    text = "Claim Pending ৳${pendingRewards.toInt()} Rewards",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Redeem a Friend's Code Section
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Have an Invite Code?",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Enter a friend's referral code to get ৳25 bonus in your wallet!",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputCode,
                            onValueChange = { inputCode = it.uppercase() },
                            placeholder = { Text("e.g. YEASIN100", color = Color.Gray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = ArenaPrimaryOrange,
                                unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                                focusedContainerColor = ArenaDarkSurface,
                                unfocusedContainerColor = ArenaDarkSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = {
                                if (inputCode.isNotBlank()) {
                                    onRedeemCode(inputCode.trim())
                                    inputCode = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaPrimaryOrange),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Redeem", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Invites List
        item {
            Text(
                text = "Recent Friends Invited (${invites.size})",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (invites.isEmpty()) {
            item {
                Text(
                    text = "No friends invited yet. Share your code to start earning cash!",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            items(invites) { invite ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaDarkSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(ArenaDarkCard, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MilitaryTech,
                                    contentDescription = null,
                                    tint = ArenaNeonGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = invite.invitee_name,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = invite.status,
                                    color = if (invite.status == "COMPLETED") ArenaNeonGreen else Color.Gray,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Text(
                            text = "+৳${invite.reward_amount.toInt()}",
                            color = ArenaGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferralStatPill(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(text = title, color = Color.Gray, fontSize = 11.sp)
    }
}
