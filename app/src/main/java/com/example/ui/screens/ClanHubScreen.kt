package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ClanEntity
import com.example.data.model.ClanJoinRequestEntity
import com.example.data.model.ClanMemberEntity
import com.example.ui.components.CreateClanDialog
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaDarkCard
import com.example.ui.theme.ArenaDarkSurface
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaPurple
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.viewmodel.GameArenaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClanHubScreen(
    viewModel: GameArenaViewModel,
    onBack: () -> Unit
) {
    val clans by viewModel.allClans.collectAsStateWithLifecycle()
    val myClan by viewModel.myClan.collectAsStateWithLifecycle()
    val myMembership by viewModel.userClanMembership.collectAsStateWithLifecycle()
    val myMembers by viewModel.myClanMembers.collectAsStateWithLifecycle()
    val pendingRequests by viewModel.myClanPendingRequests.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(if (myClan != null) 1 else 0) }
    var showCreateClanDialog by remember { mutableStateOf(false) }
    var joinRequestDialogClan by remember { mutableStateOf<ClanEntity?>(null) }
    var editAnnouncementDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedGameFilter by remember { mutableStateOf("ALL") }

    val tabs = listOf("🌐 Explore Clans", "🛡️ My Clan", "🏆 Leaderboard")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Teams & Clans",
                            color = ArenaTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        if (myClan != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ArenaCyan.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "[${myClan?.tag}]",
                                    color = ArenaCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ArenaTextPrimary
                        )
                    }
                },
                actions = {
                    if (myClan == null) {
                        Button(
                            onClick = { showCreateClanDialog = true },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("create_clan_top_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArenaCyan,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Create", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ArenaDarkBg
                )
            )
        },
        containerColor = ArenaDarkBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab Row
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = ArenaDarkSurface,
                contentColor = ArenaCyan,
                edgePadding = 16.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = ArenaCyan,
                        height = 3.dp
                    )
                },
                divider = {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                color = if (selectedTabIndex == index) ArenaCyan else ArenaTextMuted,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> ExploreClansTab(
                    clans = clans,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    selectedGame = selectedGameFilter,
                    onSelectGame = { selectedGameFilter = it },
                    myMembership = myMembership,
                    onJoinClan = { clan ->
                        if (clan.join_policy == "OPEN") {
                            viewModel.requestToJoinClan(clan, "")
                        } else {
                            joinRequestDialogClan = clan
                        }
                    },
                    onCreateClanClick = { showCreateClanDialog = true }
                )
                1 -> MyClanTab(
                    myClan = myClan,
                    membership = myMembership,
                    members = myMembers,
                    pendingRequests = pendingRequests,
                    onCreateClanClick = { showCreateClanDialog = true },
                    onExploreClick = { selectedTabIndex = 0 },
                    onUpdateAnnouncement = { editAnnouncementDialog = true },
                    onApproveRequest = { req -> viewModel.respondToClanJoinRequest(req, true) },
                    onRejectRequest = { req -> viewModel.respondToClanJoinRequest(req, false) },
                    onUpdateRole = { memberId, newRole -> viewModel.updateClanMemberRole(memberId, newRole) },
                    onLeaveClan = { clanId -> viewModel.leaveClan(clanId) }
                )
                2 -> ClanLeaderboardTab(clans = clans)
            }
        }
    }

    if (showCreateClanDialog) {
        CreateClanDialog(
            onDismiss = { showCreateClanDialog = false },
            onCreateClan = { name, tag, desc, gameId, gameName, policy ->
                viewModel.createClan(name, tag, desc, gameId, gameName, policy) {
                    showCreateClanDialog = false
                    selectedTabIndex = 1
                }
            }
        )
    }

    joinRequestDialogClan?.let { clan ->
        var message by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { joinRequestDialogClan = null },
            title = {
                Text(
                    text = "Join [${clan.tag}] ${clan.name}",
                    color = ArenaTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "This clan requires leader approval. Add an intro note highlighting your rank and experience:",
                        color = ArenaTextMuted,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        placeholder = { Text("e.g. KD 4.5, active every evening for scrims...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = ArenaTextPrimary,
                            unfocusedTextColor = ArenaTextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.requestToJoinClan(clan, message)
                        joinRequestDialogClan = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaCyan,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Submit Request", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { joinRequestDialogClan = null }) {
                    Text("Cancel", color = ArenaTextMuted)
                }
            },
            containerColor = ArenaDarkSurface,
            shape = RoundedCornerShape(20.dp)
        )
    }

    if (editAnnouncementDialog && myClan != null) {
        var announcementText by remember { mutableStateOf(myClan?.announcement ?: "") }
        AlertDialog(
            onDismissRequest = { editAnnouncementDialog = false },
            title = {
                Text("Edit Clan Announcement", color = ArenaTextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        "Broadcast a message, match schedule, or Discord link to all clan members:",
                        color = ArenaTextMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = announcementText,
                        onValueChange = { announcementText = it },
                        placeholder = { Text("e.g. Scrims tonight at 9 PM BST!") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = ArenaTextPrimary,
                            unfocusedTextColor = ArenaTextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateClanAnnouncement(myClan!!.id, announcementText)
                        editAnnouncementDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaGold,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Save & Post", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editAnnouncementDialog = false }) {
                    Text("Cancel", color = ArenaTextMuted)
                }
            },
            containerColor = ArenaDarkSurface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun ExploreClansTab(
    clans: List<ClanEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedGame: String,
    onSelectGame: (String) -> Unit,
    myMembership: ClanMemberEntity?,
    onJoinClan: (ClanEntity) -> Unit,
    onCreateClanClick: () -> Unit
) {
    val filteredClans = remember(clans, searchQuery, selectedGame) {
        clans.filter { clan ->
            val matchQuery = searchQuery.isBlank() ||
                clan.name.contains(searchQuery, ignoreCase = true) ||
                clan.tag.contains(searchQuery, ignoreCase = true) ||
                clan.game_name.contains(searchQuery, ignoreCase = true)

            val matchGame = selectedGame == "ALL" || clan.game_id == selectedGame
            matchQuery && matchGame
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Search & Filter
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search by clan name, tag, or game...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = ArenaTextMuted
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clan_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArenaCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                    focusedContainerColor = ArenaDarkCard,
                    unfocusedContainerColor = ArenaDarkCard,
                    focusedTextColor = ArenaTextPrimary,
                    unfocusedTextColor = ArenaTextPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )
        }

        // Game Filter Chips
        item {
            val games = listOf(
                "ALL" to "All Games",
                "free-fire" to "🔥 Free Fire",
                "pubg-mobile" to "🪖 PUBG",
                "valorant" to "🎯 Valorant",
                "mlbb" to "⚔️ MLBB"
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(games) { (id, label) ->
                    val isSelected = selectedGame == id
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectGame(id) },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ArenaCyan.copy(alpha = 0.25f),
                            selectedLabelColor = ArenaCyan,
                            containerColor = ArenaDarkCard,
                            labelColor = ArenaTextMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color.White.copy(alpha = 0.1f),
                            selectedBorderColor = ArenaCyan
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        if (filteredClans.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🛡️", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No clans found",
                            color = ArenaTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Be the first to create an esports squad!",
                            color = ArenaTextMuted,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        if (myMembership == null) {
                            Button(
                                onClick = onCreateClanClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArenaCyan,
                                    contentColor = Color.Black
                                )
                            ) {
                                Text("Create Clan", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredClans) { clan ->
                ClanExploreCard(
                    clan = clan,
                    isMyClan = myMembership?.clan_id == clan.id,
                    hasAnyClan = myMembership != null,
                    onJoin = { onJoinClan(clan) }
                )
            }
        }
    }
}

@Composable
fun ClanExploreCard(
    clan: ClanEntity,
    isMyClan: Boolean,
    hasAnyClan: Boolean,
    onJoin: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clan_card_${clan.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaDarkSurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isMyClan) ArenaCyan.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF1E293B),
                                        Color(0xFF0F172A)
                                    )
                                )
                            )
                            .border(1.dp, ArenaGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = clan.tag.take(3),
                            color = ArenaGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = clan.name,
                                color = ArenaTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (clan.is_verified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = ArenaCyan,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Text(
                            text = "${clan.game_name} • Led by ${clan.leader_name}",
                            color = ArenaTextMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                // Level Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ArenaGold.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "LVL ${clan.clan_level}",
                        color = ArenaGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = clan.description,
                color = ArenaTextMuted,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Stats Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ArenaDarkCard)
                    .padding(vertical = 8.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = ArenaCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${clan.member_count}/${clan.max_members} Members",
                        color = ArenaTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = ArenaGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${clan.total_wins} Wins",
                        color = ArenaGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (clan.join_policy == "OPEN") ArenaGreen.copy(alpha = 0.2f)
                            else ArenaOrange.copy(alpha = 0.2f)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (clan.join_policy == "OPEN") "OPEN" else "REQUEST",
                        color = if (clan.join_policy == "OPEN") ArenaGreen else ArenaOrange,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Join / Member Status Button
            if (isMyClan) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ArenaCyan.copy(alpha = 0.15f))
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⭐ Your Active Clan",
                        color = ArenaCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (!hasAnyClan) {
                Button(
                    onClick = onJoin,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (clan.join_policy == "OPEN") ArenaCyan else ArenaGold,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (clan.join_policy == "OPEN") "Join Squad Instantly" else "Request to Join",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun MyClanTab(
    myClan: ClanEntity?,
    membership: ClanMemberEntity?,
    members: List<ClanMemberEntity>,
    pendingRequests: List<ClanJoinRequestEntity>,
    onCreateClanClick: () -> Unit,
    onExploreClick: () -> Unit,
    onUpdateAnnouncement: () -> Unit,
    onApproveRequest: (ClanJoinRequestEntity) -> Unit,
    onRejectRequest: (ClanJoinRequestEntity) -> Unit,
    onUpdateRole: (memberId: String, newRole: String) -> Unit,
    onLeaveClan: (clanId: String) -> Unit
) {
    if (myClan == null || membership == null) {
        // Empty State: User has no clan
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaDarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(ArenaGold, ArenaOrange))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "You are not in a Clan",
                        color = ArenaTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Join or create a competitive esports clan to compete in team brackets, share prize pools, and unlock exclusive rewards!",
                        color = ArenaTextMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExploreClick,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ArenaCyan)
                        ) {
                            Text("Find Squad", color = ArenaCyan, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onCreateClanClick,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArenaCyan,
                                contentColor = Color.Black
                            )
                        ) {
                            Text("Create Clan", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        return
    }

    val isLeaderOrCoLeader = membership.role == "LEADER" || membership.role == "CO_LEADER"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Clan Hero Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaDarkSurface),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(ArenaGold, ArenaCyan))
                ),
                modifier = Modifier.fillMaxWidth()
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
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xFF0F172A),
                                                Color(0xFF1E293B)
                                            )
                                        )
                                    )
                                    .border(1.5.dp, ArenaGold, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = myClan.tag,
                                    color = ArenaGold,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = myClan.name,
                                        color = ArenaTextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (myClan.is_verified) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = "Verified",
                                            tint = ArenaCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${myClan.game_name} • Clan Level ${myClan.clan_level}",
                                    color = ArenaTextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Role Pill
                        val roleBadgeColor = when (membership.role) {
                            "LEADER" -> ArenaGold
                            "CO_LEADER" -> ArenaCyan
                            "OFFICER" -> ArenaPurple
                            else -> ArenaGreen
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(roleBadgeColor.copy(alpha = 0.2f))
                                .border(1.dp, roleBadgeColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when (membership.role) {
                                    "LEADER" -> "👑 LEADER"
                                    "CO_LEADER" -> "⭐ CO-LEADER"
                                    "OFFICER" -> "🛡️ OFFICER"
                                    else -> "⚔️ MEMBER"
                                },
                                color = roleBadgeColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // XP Progress
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Clan XP Progress", color = ArenaTextMuted, fontSize = 11.sp)
                            Text("${myClan.clan_xp} / 10,000 XP", color = ArenaCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (myClan.clan_xp % 10000) / 10000f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = ArenaCyan,
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ClanMetricItem(label = "Members", value = "${members.size}/${myClan.max_members}")
                        ClanMetricItem(label = "Matches", value = "${myClan.total_matches}")
                        ClanMetricItem(label = "Wins", value = "${myClan.total_wins}")
                        ClanMetricItem(label = "Win Rate", value = if (myClan.total_matches > 0) "${(myClan.total_wins * 100) / myClan.total_matches}%" else "0%")
                    }
                }
            }
        }

        // Announcement Billboard
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaDarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, ArenaGold.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = ArenaGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Clan Billboard & Schedule",
                                color = ArenaGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (isLeaderOrCoLeader) {
                            IconButton(
                                onClick = onUpdateAnnouncement,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Announcement",
                                    tint = ArenaTextMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = myClan.announcement ?: "No active clan announcement. Leaders can post schedule and scrim updates here.",
                        color = ArenaTextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Pending Join Requests (Visible to Leaders)
        if (isLeaderOrCoLeader && pendingRequests.isNotEmpty()) {
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pending Join Requests (${pendingRequests.size})",
                            color = ArenaTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ArenaOrange.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("ACTION NEEDED", color = ArenaOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    pendingRequests.forEach { request ->
                        ClanJoinRequestItem(
                            request = request,
                            onApprove = { onApproveRequest(request) },
                            onReject = { onRejectRequest(request) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        // Clan Roster / Members List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Clan Roster (${members.size})",
                    color = ArenaTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Role & XP Contribution",
                    color = ArenaTextMuted,
                    fontSize = 11.sp
                )
            }
        }

        // Members list
        items(members) { member ->
            ClanMemberCard(
                member = member,
                isCurrentUser = member.user_id == membership.user_id,
                canManageRoles = membership.role == "LEADER" && member.user_id != membership.user_id,
                onPromote = { newRole -> onUpdateRole(member.id, newRole) },
                onKick = { onLeaveClan(myClan.id) }
            )
        }

        // Leave Clan Button
        item {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = { onLeaveClan(myClan.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("leave_clan_button"),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = ArenaRed
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, ArenaRed.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (membership.role == "LEADER") "Disband Clan" else "Leave Clan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun ClanMetricItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = ArenaTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = ArenaTextMuted, fontSize = 11.sp)
    }
}

@Composable
fun ClanJoinRequestItem(
    request: ClanJoinRequestEntity,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaDarkCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = request.display_name,
                    color = ArenaTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "@${request.username} • ID: ${request.player_id}",
                    color = ArenaTextMuted,
                    fontSize = 11.sp
                )
                if (request.message.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "\"${request.message}\"",
                        color = ArenaCyan,
                        fontSize = 11.sp,
                        maxLines = 2
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = onReject,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ArenaRed.copy(alpha = 0.2f))
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Decline", tint = ArenaRed, modifier = Modifier.size(16.dp))
                }
                IconButton(
                    onClick = onApprove,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ArenaGreen.copy(alpha = 0.2f))
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Approve", tint = ArenaGreen, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun ClanMemberCard(
    member: ClanMemberEntity,
    isCurrentUser: Boolean,
    canManageRoles: Boolean,
    onPromote: (String) -> Unit,
    onKick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaDarkSurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isCurrentUser) ArenaCyan.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.05f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            when (member.role) {
                                "LEADER" -> ArenaGold.copy(alpha = 0.25f)
                                "CO_LEADER" -> ArenaCyan.copy(alpha = 0.25f)
                                else -> Color.White.copy(alpha = 0.1f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (member.role) {
                            "LEADER" -> Icons.Default.Stars
                            "CO_LEADER" -> Icons.Default.MilitaryTech
                            else -> Icons.Default.Person
                        },
                        contentDescription = null,
                        tint = when (member.role) {
                            "LEADER" -> ArenaGold
                            "CO_LEADER" -> ArenaCyan
                            else -> ArenaTextMuted
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = member.display_name,
                            color = ArenaTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (isCurrentUser) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("(You)", color = ArenaCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = "ID: ${member.player_id} • +${member.contribution_xp} XP",
                        color = ArenaTextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            // Role Badge & Role Management
            Column(horizontalAlignment = Alignment.End) {
                val roleColor = when (member.role) {
                    "LEADER" -> ArenaGold
                    "CO_LEADER" -> ArenaCyan
                    "OFFICER" -> ArenaPurple
                    else -> ArenaTextMuted
                }
                Text(
                    text = when (member.role) {
                        "LEADER" -> "Leader"
                        "CO_LEADER" -> "Co-Leader"
                        "OFFICER" -> "Officer"
                        else -> "Member"
                    },
                    color = roleColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                if (canManageRoles) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (member.role != "CO_LEADER") {
                            Text(
                                text = "Make Co-Leader",
                                color = ArenaCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { onPromote("CO_LEADER") }
                                    .padding(vertical = 2.dp)
                            )
                        } else {
                            Text(
                                text = "Demote",
                                color = ArenaOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { onPromote("MEMBER") }
                                    .padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClanLeaderboardTab(clans: List<ClanEntity>) {
    val sortedClans = remember(clans) {
        clans.sortedWith(
            compareByDescending<ClanEntity> { it.total_wins }
                .thenByDescending { it.clan_xp }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Esports Clan Standings",
                color = ArenaTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Rankings based on official tournament wins and clan level",
                color = ArenaTextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        items(sortedClans.mapIndexed { index, clan -> Pair(index + 1, clan) }) { (rank, clan) ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaDarkSurface),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    when (rank) {
                        1 -> ArenaGold.copy(alpha = 0.6f)
                        2 -> ArenaCyan.copy(alpha = 0.5f)
                        3 -> ArenaOrange.copy(alpha = 0.5f)
                        else -> Color.White.copy(alpha = 0.05f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    when (rank) {
                                        1 -> ArenaGold.copy(alpha = 0.2f)
                                        2 -> ArenaCyan.copy(alpha = 0.2f)
                                        3 -> ArenaOrange.copy(alpha = 0.2f)
                                        else -> Color.White.copy(alpha = 0.05f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (rank) {
                                    1 -> "🥇"
                                    2 -> "🥈"
                                    3 -> "🥉"
                                    else -> "#$rank"
                                },
                                color = when (rank) {
                                    1 -> ArenaGold
                                    2 -> ArenaCyan
                                    3 -> ArenaOrange
                                    else -> ArenaTextMuted
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = if (rank <= 3) 14.sp else 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = clan.name,
                                    color = ArenaTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "[${clan.tag}]",
                                    color = ArenaGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${clan.game_name} • LVL ${clan.clan_level}",
                                color = ArenaTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${clan.total_wins} Wins",
                            color = ArenaGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${clan.clan_xp} XP",
                            color = ArenaCyan,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
