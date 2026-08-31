package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.GameEntity
import com.example.data.model.TournamentEntity
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceDark
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.ImmersiveLilac
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import java.util.UUID

/**
 * Data class representing a team roster member in tournament registration
 */
data class RosterPlayer(
    val id: String = UUID.randomUUID().toString(),
    var name: String = "",
    var inGameId: String = "",
    var gameUid: String = "",
    var role: String = "Rusher", // IGL, Rusher, Sniper, Support, Sub
    var isCaptain: Boolean = false,
    var contactPhone: String = ""
)

// Available Team Crest Emojis / Logos
val TEAM_CREST_ICONS = listOf("🐅", "🐉", "🦅", "🐺", "👑", "⚡", "🔥", "🛡️", "🎯", "💀")

// Player In-Game Roles
val ROSTER_ROLES = listOf("IGL / Leader", "Rusher", "Sniper", "Fragger", "Support", "Substitute")

@Composable
fun RegisterTournamentDialog(
    tournament: TournamentEntity,
    game: GameEntity?,
    defaultPlayerId: String,
    isProcessing: Boolean = false,
    onDismiss: () -> Unit,
    onConfirmJoin: (inGameId: String, teamName: String?) -> Unit
) {
    val isTeamTournament = tournament.tournament_type.lowercase() != "solo"
    val isSquad = tournament.tournament_type.lowercase() == "squad"
    val isDuo = tournament.tournament_type.lowercase() == "duo"
    val totalSteps = if (isTeamTournament) 4 else 3

    var currentStep by remember { mutableIntStateOf(1) }

    // --- SOLO FIELDS ---
    var soloIgn by remember { mutableStateOf(defaultPlayerId) }
    var soloUid by remember { mutableStateOf("") }
    var soloPhone by remember { mutableStateOf("") }
    var soloDevice by remember { mutableStateOf("Android Mobile") }
    var soloRole by remember { mutableStateOf("Rusher / Fragger") }

    // --- TEAM FIELDS ---
    var teamName by remember { mutableStateOf("") }
    var teamTag by remember { mutableStateOf("") }
    var selectedTeamCrest by remember { mutableStateOf("🐅") }
    var captainIgn by remember { mutableStateOf(defaultPlayerId) }
    var captainUid by remember { mutableStateOf("") }
    var captainPhone by remember { mutableStateOf("") }
    var teamDiscord by remember { mutableStateOf("") }

    // Team Roster State
    val rosterList = remember {
        mutableStateListOf<RosterPlayer>().apply {
            // Captain (Player 1)
            add(
                RosterPlayer(
                    name = "Captain / IGL",
                    inGameId = defaultPlayerId,
                    gameUid = "",
                    role = "IGL / Leader",
                    isCaptain = true,
                    contactPhone = ""
                )
            )
            // Player 2
            add(
                RosterPlayer(
                    name = "Player 2",
                    inGameId = "",
                    gameUid = "",
                    role = "Rusher",
                    isCaptain = false
                )
            )
            if (isSquad) {
                // Player 3
                add(
                    RosterPlayer(
                        name = "Player 3",
                        inGameId = "",
                        gameUid = "",
                        role = "Sniper",
                        isCaptain = false
                    )
                )
                // Player 4
                add(
                    RosterPlayer(
                        name = "Player 4",
                        inGameId = "",
                        gameUid = "",
                        role = "Support",
                        isCaptain = false
                    )
                )
            }
        }
    }

    // --- COMMON FAIR PLAY & RULES CHECKBOXES ---
    var agreeNoEmulator by remember { mutableStateOf(true) }
    var agreeRecordingScreenshot by remember { mutableStateOf(true) }
    var agreeTimePunctuality by remember { mutableStateOf(true) }
    var agreeFairPlayPolicy by remember { mutableStateOf(true) }

    val areRulesAccepted = agreeNoEmulator && agreeRecordingScreenshot && agreeTimePunctuality && agreeFairPlayPolicy

    // Helper for team roster validation
    val isRosterValid = remember(rosterList, teamName, isSquad, isDuo) {
        val requiredCount = if (isSquad) 4 else if (isDuo) 2 else 1
        val filledPlayers = rosterList.filter { it.inGameId.isNotBlank() }
        filledPlayers.size >= requiredCount
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, ArenaBorder, RoundedCornerShape(24.dp))
                .testTag("dialog_register_tournament_multistep"),
            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // ==========================================
                // 1. HEADER & STEP PROGRESS INDICATOR
                // ==========================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isTeamTournament) CyberPrimary.copy(alpha = 0.2f)
                                    else NeonEmerald.copy(alpha = 0.2f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isTeamTournament) Icons.Default.Groups else Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = if (isTeamTournament) CyberVolt else NeonEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isTeamTournament) "Team Registration & Roster" else "Solo Tournament Registration",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${game?.name ?: "GameArena BD"} • Format: ${tournament.tournament_type.uppercase()}",
                                color = NeonCyan,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(ArenaSurfaceElevated)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // STEP PROGRESS BAR
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                !isTeamTournament && currentStep == 1 -> "Step 1: Player Information"
                                !isTeamTournament && currentStep == 2 -> "Step 2: Fair Play & Rules"
                                !isTeamTournament && currentStep == 3 -> "Step 3: Review & Confirm"
                                isTeamTournament && currentStep == 1 -> "Step 1: Team Profile & Captain"
                                isTeamTournament && currentStep == 2 -> "Step 2: Team Roster Management"
                                isTeamTournament && currentStep == 3 -> "Step 3: Anti-Cheat & Rules"
                                else -> "Step 4: Roster Review & Confirmation"
                            },
                            color = CyberVolt,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Step $currentStep of $totalSteps",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (step in 1..totalSteps) {
                            val isCompleted = step < currentStep
                            val isCurrent = step == currentStep
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        when {
                                            isCompleted -> NeonEmerald
                                            isCurrent -> CyberVolt
                                            else -> ArenaBorder
                                        }
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Match details mini strip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ArenaSurfaceElevated,
                    border = BorderStroke(1.dp, ArenaBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = tournament.title,
                                color = TextPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Entry: Free Slot • Slots: ${tournament.joined_players}/${tournament.max_players}",
                                color = TextMuted,
                                fontSize = 10.5.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonAmber.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "৳ ${String.format(Locale.US, "%,.0f", tournament.prize_pool_demo)} BDT",
                                color = NeonAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ==========================================
                // 2. STEP CONTENT (ANIMATED)
                // ==========================================
                Box(modifier = Modifier.weight(1f)) {
                    if (!isTeamTournament) {
                        // ----------------------------------------------------
                        // SOLO TOURNAMENT MULTI-STEP FLOW (3 STEPS)
                        // ----------------------------------------------------
                        when (currentStep) {
                            1 -> {
                                // SOLO STEP 1: PLAYER INFO
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    item {
                                        Text("In-Game Name (IGN) *", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedTextField(
                                            value = soloIgn,
                                            onValueChange = { soloIgn = it },
                                            placeholder = { Text("e.g. BD_Viper#992", color = TextMuted, fontSize = 12.sp) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("input_solo_ign"),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = NeonEmerald,
                                                unfocusedBorderColor = ArenaBorder,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary,
                                                focusedContainerColor = ArenaDarkBg,
                                                unfocusedContainerColor = ArenaDarkBg
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                    }

                                    item {
                                        Text("Game Character UID / ID *", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedTextField(
                                            value = soloUid,
                                            onValueChange = { soloUid = it },
                                            placeholder = { Text("e.g. 5182947291", color = TextMuted, fontSize = 12.sp) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("input_solo_uid"),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = NeonCyan,
                                                unfocusedBorderColor = ArenaBorder,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary,
                                                focusedContainerColor = ArenaDarkBg,
                                                unfocusedContainerColor = ArenaDarkBg
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                    }

                                    item {
                                        Text("WhatsApp / Phone Number (For Room ID Alerts) *", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedTextField(
                                            value = soloPhone,
                                            onValueChange = { soloPhone = it },
                                            placeholder = { Text("017XXXXXXXX or 018XXXXXXXX", color = TextMuted, fontSize = 12.sp) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("input_solo_phone"),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = CyberVolt,
                                                unfocusedBorderColor = ArenaBorder,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary,
                                                focusedContainerColor = ArenaDarkBg,
                                                unfocusedContainerColor = ArenaDarkBg
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                    }

                                    item {
                                        Text("Device & Platform", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf("Android Mobile", "iOS iPhone", "iPad / Tablet").forEach { dev ->
                                                val isSelected = soloDevice == dev
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isSelected) CyberPrimary.copy(alpha = 0.2f) else ArenaSurfaceElevated,
                                                    border = BorderStroke(1.dp, if (isSelected) CyberVolt else ArenaBorder),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable { soloDevice = dev }
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(vertical = 8.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = dev,
                                                            color = if (isSelected) CyberVolt else TextSecondary,
                                                            fontSize = 10.5.sp,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                // SOLO STEP 2: FAIR PLAY & RULES
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    item {
                                        Text(
                                            text = "Tournament Fair Play Agreement",
                                            color = CyberVolt,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Please verify and accept the tournament competition guidelines before entering the match lobby.",
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }

                                    item {
                                        RuleCheckboxItem(
                                            checked = agreeNoEmulator,
                                            onCheckedChange = { agreeNoEmulator = it },
                                            title = "No Emulators & Third-Party Scripts",
                                            description = "Playing on PC emulators, modified APKs, recoil scripts or game booster hacks is strictly prohibited."
                                        )
                                    }

                                    item {
                                        RuleCheckboxItem(
                                            checked = agreeRecordingScreenshot,
                                            onCheckedChange = { agreeRecordingScreenshot = it },
                                            title = "Screenshot & Result Submission",
                                            description = "I agree to take a screenshot of my final rank / kill count screen immediately after the match to claim prize money."
                                        )
                                    }

                                    item {
                                        RuleCheckboxItem(
                                            checked = agreeTimePunctuality,
                                            onCheckedChange = { agreeTimePunctuality = it },
                                            title = "15-Minute Punctuality Policy",
                                            description = "Custom Room ID & Password will be revealed in 'My Matches' 15 minutes before start. Missing the room cutoff forfeits the slot."
                                        )
                                    }

                                    item {
                                        RuleCheckboxItem(
                                            checked = agreeFairPlayPolicy,
                                            onCheckedChange = { agreeFairPlayPolicy = it },
                                            title = "Respectful Conduct & Sportsmanship",
                                            description = "Toxic behavior in comments or chat will lead to permanent account suspension."
                                        )
                                    }
                                }
                            }

                            3 -> {
                                // SOLO STEP 3: REVIEW & CONFIRM
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = ArenaSurfaceElevated,
                                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f))
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Default.Person, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Player Registration Summary", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(NeonEmerald.copy(alpha = 0.2f))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("READY", color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))
                                                HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f))
                                                Spacer(modifier = Modifier.height(10.dp))

                                                InfoRow("In-Game Name (IGN)", soloIgn)
                                                InfoRow("Game Character UID", soloUid.ifBlank { "Auto-linked" })
                                                InfoRow("Contact Phone", soloPhone.ifBlank { "On Profile" })
                                                InfoRow("Device Type", soloDevice)
                                                InfoRow("Rules Status", "✅ All Verified & Agreed")
                                            }
                                        }
                                    }

                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(NeonCyan.copy(alpha = 0.1f))
                                                .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                                .padding(10.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Info, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Your slot will be reserved immediately upon confirmation. You can view match room credentials in My Matches tab.",
                                                    color = TextSecondary,
                                                    fontSize = 11.sp,
                                                    lineHeight = 15.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // ----------------------------------------------------
                        // TEAM TOURNAMENT MULTI-STEP FLOW (4 STEPS)
                        // ----------------------------------------------------
                        when (currentStep) {
                            1 -> {
                                // TEAM STEP 1: TEAM PROFILE & CAPTAIN INFO
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    item {
                                        Text("Team / Clan Full Name *", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedTextField(
                                            value = teamName,
                                            onValueChange = { teamName = it },
                                            placeholder = { Text("e.g. Red Tigers Esports BD", color = TextMuted, fontSize = 12.sp) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("input_team_name"),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = CyberVolt,
                                                unfocusedBorderColor = ArenaBorder,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary,
                                                focusedContainerColor = ArenaDarkBg,
                                                unfocusedContainerColor = ArenaDarkBg
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                    }

                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Clan Tag / Prefix *", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                OutlinedTextField(
                                                    value = teamTag,
                                                    onValueChange = { if (it.length <= 6) teamTag = it.uppercase() },
                                                    placeholder = { Text("e.g. [RT]", color = TextMuted, fontSize = 12.sp) },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth().testTag("input_team_tag"),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = NeonCyan,
                                                        unfocusedBorderColor = ArenaBorder,
                                                        focusedTextColor = TextPrimary,
                                                        unfocusedTextColor = TextPrimary,
                                                        focusedContainerColor = ArenaDarkBg,
                                                        unfocusedContainerColor = ArenaDarkBg
                                                    ),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Team Crest / Icon", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(56.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(ArenaDarkBg)
                                                        .border(1.dp, ArenaBorder, RoundedCornerShape(10.dp))
                                                        .padding(horizontal = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceAround
                                                ) {
                                                    TEAM_CREST_ICONS.take(5).forEach { crest ->
                                                        val isSelected = selectedTeamCrest == crest
                                                        Text(
                                                            text = crest,
                                                            fontSize = if (isSelected) 22.sp else 16.sp,
                                                            modifier = Modifier
                                                                .clickable { selectedTeamCrest = crest }
                                                                .clip(CircleShape)
                                                                .background(if (isSelected) CyberPrimary.copy(alpha = 0.3f) else Color.Transparent)
                                                                .padding(4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item {
                                        Text("Captain In-Game Name (IGN) *", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedTextField(
                                            value = captainIgn,
                                            onValueChange = {
                                                captainIgn = it
                                                if (rosterList.isNotEmpty()) {
                                                    rosterList[0] = rosterList[0].copy(inGameId = it)
                                                }
                                            },
                                            placeholder = { Text("Captain IGN (e.g. RT_Commander)", color = TextMuted, fontSize = 12.sp) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("input_captain_ign"),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = NeonEmerald,
                                                unfocusedBorderColor = ArenaBorder,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary,
                                                focusedContainerColor = ArenaDarkBg,
                                                unfocusedContainerColor = ArenaDarkBg
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                    }

                                    item {
                                        Text("Captain Game UID & Phone Number *", color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = captainUid,
                                                onValueChange = {
                                                    captainUid = it
                                                    if (rosterList.isNotEmpty()) {
                                                        rosterList[0] = rosterList[0].copy(gameUid = it)
                                                    }
                                                },
                                                placeholder = { Text("Game UID", color = TextMuted, fontSize = 12.sp) },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f).testTag("input_captain_uid"),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = NeonCyan,
                                                    unfocusedBorderColor = ArenaBorder,
                                                    focusedTextColor = TextPrimary,
                                                    unfocusedTextColor = TextPrimary,
                                                    focusedContainerColor = ArenaDarkBg,
                                                    unfocusedContainerColor = ArenaDarkBg
                                                ),
                                                shape = RoundedCornerShape(10.dp)
                                            )

                                            OutlinedTextField(
                                                value = captainPhone,
                                                onValueChange = {
                                                    captainPhone = it
                                                    if (rosterList.isNotEmpty()) {
                                                        rosterList[0] = rosterList[0].copy(contactPhone = it)
                                                    }
                                                },
                                                placeholder = { Text("WhatsApp (017...)", color = TextMuted, fontSize = 12.sp) },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f).testTag("input_captain_phone"),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = NeonEmerald,
                                                    unfocusedBorderColor = ArenaBorder,
                                                    focusedTextColor = TextPrimary,
                                                    unfocusedTextColor = TextPrimary,
                                                    focusedContainerColor = ArenaDarkBg,
                                                    unfocusedContainerColor = ArenaDarkBg
                                                ),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            2 -> {
                                // TEAM STEP 2: TEAM ROSTER MANAGEMENT
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Squad Roster (${rosterList.size} Players)",
                                                    color = CyberVolt,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = if (isSquad) "Minimum 4 players required for Squad format." else "Minimum 2 players required for Duo format.",
                                                    color = TextMuted,
                                                    fontSize = 11.sp
                                                )
                                            }

                                            // Quick Preset Roster autofill button for test/fast entry
                                            OutlinedButton(
                                                onClick = {
                                                    val prefix = if (teamTag.isNotBlank()) teamTag else "RT"
                                                    if (rosterList.size >= 2) {
                                                        rosterList[1] = rosterList[1].copy(inGameId = "${prefix}_Striker", gameUid = "51928371")
                                                    }
                                                    if (isSquad && rosterList.size >= 4) {
                                                        rosterList[2] = rosterList[2].copy(inGameId = "${prefix}_EagleEye", gameUid = "51928372")
                                                        rosterList[3] = rosterList[3].copy(inGameId = "${prefix}_Medic", gameUid = "51928373")
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                border = BorderStroke(1.dp, CyberVolt.copy(alpha = 0.5f))
                                            ) {
                                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CyberVolt, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Auto-Fill Demo", color = CyberVolt, fontSize = 10.5.sp)
                                            }
                                        }
                                    }

                                    // Dynamic Roster Member Cards
                                    itemsIndexed(rosterList) { index, member ->
                                        RosterMemberCard(
                                            index = index,
                                            player = member,
                                            canDelete = !member.isCaptain && rosterList.size > (if (isSquad) 4 else 2),
                                            onUpdate = { updated ->
                                                rosterList[index] = updated
                                            },
                                            onDelete = {
                                                rosterList.removeAt(index)
                                            }
                                        )
                                    }

                                    // Add Substitute / Extra Member Button (up to 6 players)
                                    if (rosterList.size < 6) {
                                        item {
                                            OutlinedButton(
                                                onClick = {
                                                    rosterList.add(
                                                        RosterPlayer(
                                                            name = "Reserve / Sub ${rosterList.size + 1}",
                                                            inGameId = "",
                                                            gameUid = "",
                                                            role = "Substitute",
                                                            isCaptain = false
                                                        )
                                                    )
                                                },
                                                modifier = Modifier.fillMaxWidth().height(42.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("+ Add Substitute Player (Optional)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }

                            3 -> {
                                // TEAM STEP 3: ANTI-CHEAT & RULES COMPLIANCE
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    item {
                                        Text(
                                            text = "Team Fair Play & Anti-Cheat Compliance",
                                            color = CyberVolt,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "The Captain is solely responsible for ensuring the entire team obeys all esports tournament regulations.",
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }

                                    item {
                                        RuleCheckboxItem(
                                            checked = agreeNoEmulator,
                                            onCheckedChange = { agreeNoEmulator = it },
                                            title = "All Roster Members on Mobile Only",
                                            description = "All roster players must play strictly on official Android/iOS mobile devices. Any emulator player disqualifies the full team."
                                        )
                                    }

                                    item {
                                        RuleCheckboxItem(
                                            checked = agreeRecordingScreenshot,
                                            onCheckedChange = { agreeRecordingScreenshot = it },
                                            title = "Captain Result & Kill Screenshot",
                                            description = "Captain must submit the squad final score screenshot within 15 minutes of match completion for prize verification."
                                        )
                                    }

                                    item {
                                        RuleCheckboxItem(
                                            checked = agreeTimePunctuality,
                                            onCheckedChange = { agreeTimePunctuality = it },
                                            title = "Squad Room Entry in Assigned Slot",
                                            description = "Team must occupy their allotted slot in the custom lobby 10 minutes prior to countdown. Non-roster players will be kicked."
                                        )
                                    }

                                    item {
                                        RuleCheckboxItem(
                                            checked = agreeFairPlayPolicy,
                                            onCheckedChange = { agreeFairPlayPolicy = it },
                                            title = "No Teaming & Anti-Cheat Pledge",
                                            description = "No cross-team collaboration, match-fixing, or toxic behavior. Organizers' referee decisions are final."
                                        )
                                    }
                                }
                            }

                            4 -> {
                                // TEAM STEP 4: FINAL REVIEW & ROSTER LOCK
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Team Summary Card
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = ArenaSurfaceElevated,
                                            border = BorderStroke(1.dp, CyberVolt.copy(alpha = 0.4f))
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(selectedTeamCrest, fontSize = 24.sp)
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Column {
                                                            Text(
                                                                text = teamName.ifBlank { "My Esports Team" },
                                                                color = TextPrimary,
                                                                fontSize = 14.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                            Text(
                                                                text = "Tag: ${teamTag.ifBlank { "N/A" }} • Captain: ${captainIgn.ifBlank { "N/A" }}",
                                                                color = NeonCyan,
                                                                fontSize = 11.sp
                                                            )
                                                        }
                                                    }

                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(NeonEmerald.copy(alpha = 0.2f))
                                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                                    ) {
                                                        Text("ROSTER READY", color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))
                                                HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f))
                                                Spacer(modifier = Modifier.height(8.dp))

                                                Text("FINAL TEAM ROSTER:", color = TextMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(6.dp))

                                                rosterList.filter { it.inGameId.isNotBlank() }.forEachIndexed { idx, p ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 3.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text("#${idx + 1}", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(p.inGameId, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                            if (p.isCaptain) {
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("(Captain)", color = NeonAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        }

                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(CyberPrimary.copy(alpha = 0.2f))
                                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                                        ) {
                                                            Text(p.role, color = NeonCyan, fontSize = 9.5.sp, fontWeight = FontWeight.Medium)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(NeonEmerald.copy(alpha = 0.1f))
                                                .border(1.dp, NeonEmerald.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                                .padding(10.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Security, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Room credentials will be sent to the Captain's WhatsApp & published in 'My Matches' 15 minutes before match kick-off.",
                                                    color = TextSecondary,
                                                    fontSize = 11.sp,
                                                    lineHeight = 15.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ==========================================
                // 3. BOTTOM NAVIGATION & ACTION BUTTONS
                // ==========================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ArenaBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Back", fontSize = 12.sp)
                        }
                    } else {
                        TextButton(
                            onClick = onDismiss,
                            colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                        ) {
                            Text("Cancel", fontSize = 12.sp)
                        }
                    }

                    if (currentStep < totalSteps) {
                        // Next Step Button
                        val canProceedNext = when {
                            !isTeamTournament && currentStep == 1 -> soloIgn.isNotBlank()
                            !isTeamTournament && currentStep == 2 -> areRulesAccepted
                            isTeamTournament && currentStep == 1 -> teamName.isNotBlank() && captainIgn.isNotBlank()
                            isTeamTournament && currentStep == 2 -> isRosterValid
                            isTeamTournament && currentStep == 3 -> areRulesAccepted
                            else -> true
                        }

                        Button(
                            onClick = {
                                if (canProceedNext) currentStep++
                            },
                            enabled = canProceedNext,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberVolt,
                                contentColor = Color.Black,
                                disabledContainerColor = ArenaBorder,
                                disabledContentColor = TextMuted
                            )
                        ) {
                            Text("Next Step", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    } else {
                        // FINAL CONFIRM BUTTON
                        Button(
                            onClick = {
                                if (!isProcessing) {
                                    if (!isTeamTournament) {
                                        val formattedPlayerId = "$soloIgn (UID: ${soloUid.ifBlank { "N/A" }}) [${soloDevice}]"
                                        onConfirmJoin(formattedPlayerId, null)
                                    } else {
                                        val formattedTeamName = "$selectedTeamCrest ${if (teamTag.isNotBlank()) "[$teamTag] " else ""}$teamName"
                                        val rosterSummary = rosterList
                                            .filter { it.inGameId.isNotBlank() }
                                            .joinToString(", ") { "${it.inGameId} [${it.role}]" }
                                        val fullPlayerString = "Captain: $captainIgn | Roster: $rosterSummary"
                                        onConfirmJoin(fullPlayerString, formattedTeamName)
                                    }
                                }
                            },
                            enabled = !isProcessing && (if (!isTeamTournament) soloIgn.isNotBlank() && areRulesAccepted else isRosterValid && areRulesAccepted),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonEmerald,
                                contentColor = Color(0xFF003314),
                                disabledContainerColor = ArenaBorder,
                                disabledContentColor = TextMuted
                            ),
                            modifier = Modifier.testTag("btn_confirm_join")
                        ) {
                            if (isProcessing) {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .testTag("registration_confirm_progress"),
                                    color = Color(0xFF003314),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Processing...",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isTeamTournament) "Lock Roster & Register Team" else "Confirm Slot Registration (Free)",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// HELPER COMPOSABLES
// ----------------------------------------------------

@Composable
private fun RosterMemberCard(
    index: Int,
    player: RosterPlayer,
    canDelete: Boolean,
    onUpdate: (RosterPlayer) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ArenaSurfaceElevated,
        border = BorderStroke(1.dp, if (player.isCaptain) CyberVolt.copy(alpha = 0.5f) else ArenaBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (player.isCaptain) CyberVolt else CyberPrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            color = if (player.isCaptain) Color.Black else CyberVolt,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (player.isCaptain) "Player 1 (Team Captain & IGL)" else "Player ${index + 1}",
                        color = if (player.isCaptain) CyberVolt else TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (canDelete) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = NeonRose, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // IGN & UID Fields
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = player.inGameId,
                    onValueChange = { onUpdate(player.copy(inGameId = it)) },
                    placeholder = { Text("Player IGN *", color = TextMuted, fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ArenaDarkBg,
                        unfocusedContainerColor = ArenaDarkBg
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = player.gameUid,
                    onValueChange = { onUpdate(player.copy(gameUid = it)) },
                    placeholder = { Text("Game UID", color = TextMuted, fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonEmerald,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ArenaDarkBg,
                        unfocusedContainerColor = ArenaDarkBg
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Role selection chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Rusher", "Sniper", "Support", "Fragger").forEach { roleName ->
                    val isSelected = player.role == roleName
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) CyberPrimary.copy(alpha = 0.3f) else ArenaDarkBg)
                            .border(1.dp, if (isSelected) CyberVolt else ArenaBorder.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .clickable { onUpdate(player.copy(role = roleName)) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = roleName,
                            color = if (isSelected) CyberVolt else TextMuted,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleCheckboxItem(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    description: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (checked) NeonEmerald.copy(alpha = 0.08f) else ArenaSurfaceElevated,
        border = BorderStroke(1.dp, if (checked) NeonEmerald.copy(alpha = 0.4f) else ArenaBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = NeonEmerald,
                    uncheckedColor = ArenaBorder,
                    checkmarkColor = Color.Black
                ),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    color = if (checked) TextPrimary else TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    color = TextMuted,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextMuted, fontSize = 11.5.sp)
        Text(value, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
