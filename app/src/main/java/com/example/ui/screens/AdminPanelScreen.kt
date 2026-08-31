package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.AuditLogEntity
import com.example.data.model.GameEntity
import com.example.data.model.OrderWithItems
import com.example.data.model.ProductEntity
import com.example.data.model.ProfileEntity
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminPanelScreen(
    currentProfile: ProfileEntity?,
    allProfiles: List<ProfileEntity>,
    allTournaments: List<TournamentEntity>,
    allGames: List<GameEntity>,
    allOrders: List<OrderWithItems>,
    allProducts: List<ProductEntity>,
    auditLogs: List<AuditLogEntity>,
    onBack: () -> Unit,
    onUpdateUserStatus: (userId: String, status: String, reason: String?) -> Unit,
    onUpdateUserRole: (userId: String, role: String) -> Unit,
    onAddStaff: (name: String, username: String, email: String, role: String, permissions: String?) -> Unit,
    onUpdateTournament: (TournamentEntity) -> Unit,
    onDeleteTournament: (String) -> Unit,
    onAddGame: (name: String, slug: String, description: String, logoUrl: String?, bannerUrl: String?) -> Unit,
    onToggleGameActive: (gameId: String, isActive: Boolean) -> Unit,
    onNavigateToPaymentAdmin: () -> Unit,
    onNavigateToHelpCenterAdmin: () -> Unit,
    onNavigateToShopAdmin: () -> Unit,
    onNavigateToModerationAdmin: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Overview",
        "Users & Staff",
        "Tournaments",
        "Games",
        "Orders",
        "Audit Trail"
    )

    var showAddStaffDialog by remember { mutableStateOf(false) }
    var showAddGameDialog by remember { mutableStateOf(false) }
    var userSearchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf("all") }

    val filteredProfiles = allProfiles.filter { p ->
        val matchesQuery = p.username.contains(userSearchQuery, ignoreCase = true) ||
                (p.display_name?.contains(userSearchQuery, ignoreCase = true) == true) ||
                p.player_id.contains(userSearchQuery, ignoreCase = true) ||
                (p.email?.contains(userSearchQuery, ignoreCase = true) == true)
        val matchesRole = if (selectedRoleFilter == "all") true else p.role == selectedRoleFilter
        matchesQuery && matchesRole
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
            .testTag("screen_admin_panel")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Admin Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ArenaSurfaceDark)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("btn_admin_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Admin Control Room",
                                color = TextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(NeonAmber.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = (currentProfile?.role ?: "ADMIN").uppercase(),
                                    color = NeonAmber,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Text(
                            text = "GameArena BD Security & Operations",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onNavigateToModerationAdmin,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonRose),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonRose.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Disputes", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onNavigateToPaymentAdmin,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonEmerald),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Finance", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Scrollable Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = ArenaSurfaceDark,
                contentColor = NeonCyan,
                edgePadding = 16.dp,
                divider = { HorizontalDivider(color = ArenaBorder) }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                color = if (selectedTab == index) NeonCyan else TextSecondary,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> AdminOverviewTab(
                    profilesCount = allProfiles.size,
                    tournamentsCount = allTournaments.size,
                    gamesCount = allGames.size,
                    ordersCount = allOrders.size,
                    auditLogsCount = auditLogs.size,
                    onNavigateToFinance = onNavigateToPaymentAdmin,
                    onNavigateToHelpCenter = onNavigateToHelpCenterAdmin,
                    onNavigateToShop = onNavigateToShopAdmin
                )
                1 -> AdminUsersTab(
                    profiles = filteredProfiles,
                    searchQuery = userSearchQuery,
                    onSearchQueryChange = { userSearchQuery = it },
                    selectedRoleFilter = selectedRoleFilter,
                    onRoleFilterChange = { selectedRoleFilter = it },
                    onUpdateStatus = onUpdateUserStatus,
                    onUpdateRole = onUpdateUserRole,
                    onOpenAddStaff = { showAddStaffDialog = true }
                )
                2 -> AdminTournamentsTab(
                    tournaments = allTournaments,
                    games = allGames,
                    onUpdateTournament = onUpdateTournament,
                    onDeleteTournament = onDeleteTournament
                )
                3 -> AdminGamesTab(
                    games = allGames,
                    onToggleActive = onToggleGameActive,
                    onOpenAddGame = { showAddGameDialog = true }
                )
                4 -> AdminOrdersTab(
                    orders = allOrders,
                    onOpenShopManagement = onNavigateToShopAdmin
                )
                5 -> AdminAuditLogsTab(
                    logs = auditLogs
                )
            }
        }
    }

    // Dialog: Add Staff Member
    if (showAddStaffDialog) {
        AddStaffDialog(
            onDismiss = { showAddStaffDialog = false },
            onAdd = { name, username, email, role, perms ->
                onAddStaff(name, username, email, role, perms)
                showAddStaffDialog = false
            }
        )
    }

    // Dialog: Add Game
    if (showAddGameDialog) {
        AddGameDialog(
            onDismiss = { showAddGameDialog = false },
            onAdd = { name, slug, desc, logo, banner ->
                onAddGame(name, slug, desc, logo, banner)
                showAddGameDialog = false
            }
        )
    }
}

// -------------------------------------------------------------
// TAB 1: OVERVIEW & SYSTEM HEALTH
// -------------------------------------------------------------
@Composable
private fun AdminOverviewTab(
    profilesCount: Int,
    tournamentsCount: Int,
    gamesCount: Int,
    ordersCount: Int,
    auditLogsCount: Int,
    onNavigateToFinance: () -> Unit,
    onNavigateToHelpCenter: () -> Unit,
    onNavigateToShop: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "PLATFORM METRICS & HEALTH",
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    title = "Registered Players",
                    count = profilesCount.toString(),
                    icon = Icons.Default.Group,
                    color = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = "Tournaments",
                    count = tournamentsCount.toString(),
                    icon = Icons.Default.EmojiEvents,
                    color = NeonAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    title = "Active Games",
                    count = gamesCount.toString(),
                    icon = Icons.Default.GridView,
                    color = CyberVolt,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = "Shop Orders",
                    count = ordersCount.toString(),
                    icon = Icons.Default.ShoppingCart,
                    color = NeonEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            // Quick Subsystem Links
            Text(
                text = "SUBSYSTEM CONTROLS",
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AdminSubsystemRow(
                        title = "Payment Gateways & Proofs",
                        subtitle = "Verify bKash, Nagad, Rocket, Upay deposits and payout withdrawals",
                        icon = Icons.Default.Payments,
                        color = NeonEmerald,
                        onClick = onNavigateToFinance
                    )
                    HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f))
                    AdminSubsystemRow(
                        title = "Shop & Digital Catalog",
                        subtitle = "Manage gaming top-ups, in-game diamonds, pins, and delivery status",
                        icon = Icons.Default.ShoppingCart,
                        color = CyberVolt,
                        onClick = onNavigateToShop
                    )
                    HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f))
                    AdminSubsystemRow(
                        title = "Support Tickets & AI Bot Config",
                        subtitle = "Resolve player inquiries, FAQ database, and automated Bengali bot prompts",
                        icon = Icons.Default.SupportAgent,
                        color = NeonCyan,
                        onClick = onNavigateToHelpCenter
                    )
                }
            }
        }

        item {
            // Security & Compliance Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = NeonEmerald,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Fair Play & RLS Security Active",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Server-side price verification and audit logging active ($auditLogsCount logs logged)",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    count: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                }
                Text(text = count, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun AdminSubsystemRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(text = subtitle, color = TextSecondary, fontSize = 11.sp, maxLines = 1)
            }
        }
        Text(text = "Manage ›", color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

// -------------------------------------------------------------
// TAB 2: USER & STAFF MANAGEMENT
// -------------------------------------------------------------
@Composable
private fun AdminUsersTab(
    profiles: List<ProfileEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedRoleFilter: String,
    onRoleFilterChange: (String) -> Unit,
    onUpdateStatus: (userId: String, status: String, reason: String?) -> Unit,
    onUpdateRole: (userId: String, role: String) -> Unit,
    onOpenAddStaff: () -> Unit
) {
    var selectedUserForAction by remember { mutableStateOf<ProfileEntity?>(null) }
    var actionDialogType by remember { mutableStateOf<String?>(null) } // "status" or "role"

    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Add Staff Action Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArenaSurfaceDark)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search by name, ID, @handle, email...", color = TextMuted, fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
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

                Button(
                    onClick = onOpenAddStaff,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonAmber, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Staff", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Role Filters
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val roles = listOf("all", "user", "moderator", "staff", "admin", "super_admin")
                items(roles) { r ->
                    val isSelected = selectedRoleFilter == r
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) CyberVolt else ArenaSurfaceElevated)
                            .border(1.dp, if (isSelected) CyberVolt else ArenaBorder, RoundedCornerShape(20.dp))
                            .clickable { onRoleFilterChange(r) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (r == "all") "All Accounts (${profiles.size})" else r.replace("_", " ").uppercase(),
                            color = if (isSelected) Color.Black else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Users List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(profiles) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(ArenaSurfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (user.avatar_url?.isNotBlank() == true) {
                                        AsyncImage(
                                            model = user.avatar_url,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = (user.display_name ?: user.username).take(1).uppercase(),
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = user.display_name ?: user.username,
                                            color = TextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    when (user.role) {
                                                        "super_admin" -> NeonRose.copy(alpha = 0.2f)
                                                        "admin" -> NeonAmber.copy(alpha = 0.2f)
                                                        "staff", "moderator" -> NeonCyan.copy(alpha = 0.2f)
                                                        else -> ArenaSurfaceElevated
                                                    }
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = user.role.uppercase(),
                                                color = when (user.role) {
                                                    "super_admin" -> NeonRose
                                                    "admin" -> NeonAmber
                                                    "staff", "moderator" -> NeonCyan
                                                    else -> TextMuted
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${user.player_id} • @${user.username} • ${user.email}",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Status Tag
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when (user.status) {
                                            "active", "verified" -> NeonEmerald.copy(alpha = 0.2f)
                                            "suspended" -> NeonRose.copy(alpha = 0.2f)
                                            else -> ArenaSurfaceElevated
                                        }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = user.status.uppercase(),
                                    color = if (user.status == "suspended") NeonRose else NeonEmerald,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = ArenaBorder.copy(alpha = 0.4f))
                        Spacer(modifier = Modifier.height(8.dp))

                        // Actions Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedUserForAction = user
                                    actionDialogType = "role"
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)
                            ) {
                                Icon(imageVector = Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Assign Role", fontSize = 11.sp)
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            if (user.status == "suspended") {
                                OutlinedButton(
                                    onClick = { onUpdateStatus(user.id, "active", "Unbanned by admin") },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonEmerald)
                                ) {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Unban", fontSize = 11.sp)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        selectedUserForAction = user
                                        actionDialogType = "status"
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonRose)
                                ) {
                                    Icon(imageVector = Icons.Default.Block, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Suspend / Ban", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Role / Status Action Dialog
    selectedUserForAction?.let { user ->
        if (actionDialogType == "role") {
            ChangeRoleDialog(
                user = user,
                onDismiss = {
                    selectedUserForAction = null
                    actionDialogType = null
                },
                onConfirm = { newRole ->
                    onUpdateRole(user.id, newRole)
                    selectedUserForAction = null
                    actionDialogType = null
                }
            )
        } else if (actionDialogType == "status") {
            SuspendUserDialog(
                user = user,
                onDismiss = {
                    selectedUserForAction = null
                    actionDialogType = null
                },
                onConfirm = { reason ->
                    onUpdateStatus(user.id, "suspended", reason)
                    selectedUserForAction = null
                    actionDialogType = null
                }
            )
        }
    }
}

// -------------------------------------------------------------
// TAB 3: TOURNAMENT CONTROL
// -------------------------------------------------------------
@Composable
private fun AdminTournamentsTab(
    tournaments: List<TournamentEntity>,
    games: List<GameEntity>,
    onUpdateTournament: (TournamentEntity) -> Unit,
    onDeleteTournament: (String) -> Unit
) {
    var editingTournamentForBanner by remember { mutableStateOf<TournamentEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(tournaments) { tourney ->
            val game = games.find { it.id == tourney.game_id }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Top Row: Banner / Thumbnail preview + Title & Details
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Thumbnail Preview Box
                            Box(
                                modifier = Modifier
                                    .size(width = 68.dp, height = 46.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ArenaSurfaceElevated)
                                    .border(1.dp, ArenaBorder, RoundedCornerShape(8.dp))
                                    .clickable { editingTournamentForBanner = tourney },
                                contentAlignment = Alignment.Center
                            ) {
                                if (!tourney.banner_url.isNullOrBlank()) {
                                    AsyncImage(
                                        model = tourney.banner_url,
                                        contentDescription = "Thumbnail",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = NeonAmber,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tourney.title,
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${game?.name ?: "Game"} • ৳${tourney.prize_pool_demo.toInt()} Prize • ${tourney.max_players} Slots",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Status Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when (tourney.status) {
                                        "live" -> NeonRose.copy(alpha = 0.2f)
                                        "upcoming" -> NeonCyan.copy(alpha = 0.2f)
                                        "completed" -> NeonEmerald.copy(alpha = 0.2f)
                                        else -> ArenaSurfaceElevated
                                    }
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tourney.status.uppercase(),
                                color = when (tourney.status) {
                                    "live" -> NeonRose
                                    "upcoming" -> NeonCyan
                                    "completed" -> NeonEmerald
                                    else -> TextMuted
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = ArenaBorder.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(8.dp))

                    // Thumbnail Edit & Status Quick Switch Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { editingTournamentForBanner = tourney },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                            border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("থাম্বনেল অ্যাড/চেঞ্জ", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("upcoming", "live", "completed", "cancelled").forEach { st ->
                                val isCurrent = tourney.status == st
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isCurrent) CyberVolt else ArenaSurfaceElevated)
                                        .clickable {
                                            if (!isCurrent) {
                                                onUpdateTournament(tourney.copy(status = st))
                                            }
                                        }
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = st.take(4).uppercase(),
                                        color = if (isCurrent) Color.Black else TextSecondary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onDeleteTournament(tourney.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Tournament",
                                    tint = NeonRose,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog: Edit / Add Tournament Thumbnail & Banner
    editingTournamentForBanner?.let { tourney ->
        EditTournamentThumbnailDialog(
            tournament = tourney,
            onDismiss = { editingTournamentForBanner = null },
            onSave = { updatedBannerUrl ->
                onUpdateTournament(tourney.copy(banner_url = updatedBannerUrl.ifBlank { null }))
                editingTournamentForBanner = null
            }
        )
    }
}

@Composable
private fun EditTournamentThumbnailDialog(
    tournament: TournamentEntity,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var bannerInput by remember { mutableStateOf(tournament.banner_url ?: "") }

    val presetThumbnails = listOf(
        "Free Fire Bermuda" to "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=800&auto=format&fit=crop&q=80",
        "PUBG / BGMI Battle" to "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=800&auto=format&fit=crop&q=80",
        "Valorant Tactical" to "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=800&auto=format&fit=crop&q=80",
        "COD Mobile Arena" to "https://images.unsplash.com/photo-1560253023-3ec5d502959f?w=800&auto=format&fit=crop&q=80",
        "Mobile Legends" to "https://images.unsplash.com/photo-1579373903781-fd5c0c30c4cd?w=800&auto=format&fit=crop&q=80",
        "Esports Championship" to "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=800&auto=format&fit=crop&q=80"
    )

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurfaceCard,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("টুর্নামেন্ট থাম্বনেল / ব্যানার অ্যাড করুন", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "টুর্নামেন্ট: ${tournament.title}",
                    color = NeonAmber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                // Live Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ArenaDarkBg)
                        .border(1.dp, ArenaBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (bannerInput.isNotBlank()) {
                        AsyncImage(
                            model = bannerInput,
                            contentDescription = "Live Preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = TextMuted, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("থাম্বনেল প্রিভিউ দেখা যাবে এখানে", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }

                // Custom URL Input
                OutlinedTextField(
                    value = bannerInput,
                    onValueChange = { bannerInput = it },
                    label = { Text("ইমেজ / থাম্বনেল URL", fontSize = 12.sp) },
                    placeholder = { Text("https://example.com/banner.jpg", fontSize = 11.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "বা নিচের প্রিসেট গেম থাম্বনেল থেকে বেছে নিন:",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                // Preset Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presetThumbnails) { (name, url) ->
                        val isSelected = bannerInput == url
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) CyberVolt else ArenaSurfaceElevated)
                                .border(1.dp, if (isSelected) CyberVolt else ArenaBorder, RoundedCornerShape(8.dp))
                                .clickable { bannerInput = url }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = name,
                                color = if (isSelected) Color.Black else TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(bannerInput.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberVolt, contentColor = Color.Black)
            ) {
                Text("সেভ করুন (Save)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = TextSecondary)
            }
        }
    )
}

// -------------------------------------------------------------
// TAB 4: GAMES CATALOG
// -------------------------------------------------------------
@Composable
private fun AdminGamesTab(
    games: List<GameEntity>,
    onToggleActive: (gameId: String, isActive: Boolean) -> Unit,
    onOpenAddGame: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArenaSurfaceDark)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Game Titles Catalog", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = "${games.size} supported game titles", color = TextSecondary, fontSize = 11.sp)
            }

            Button(
                onClick = onOpenAddGame,
                colors = ButtonDefaults.buttonColors(containerColor = CyberVolt, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Game", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(games) { game ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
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
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ArenaSurfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!game.logo_url.isNullOrBlank()) {
                                    AsyncImage(model = game.logo_url, contentDescription = null, modifier = Modifier.fillMaxSize())
                                } else {
                                    Icon(imageVector = Icons.Default.GridView, contentDescription = null, tint = NeonCyan)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = game.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Slug: ${game.slug} • ${game.description.take(30)}...", color = TextSecondary, fontSize = 11.sp)
                            }
                        }

                        val isActive = game.status == "active"
                        OutlinedButton(
                            onClick = { onToggleActive(game.id, !isActive) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (isActive) NeonEmerald else NeonRose),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(if (isActive) "ACTIVE" else "DISABLED", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 5: ORDERS
// -------------------------------------------------------------
@Composable
private fun AdminOrdersTab(
    orders: List<OrderWithItems>,
    onOpenShopManagement: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArenaSurfaceDark)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Player Store Orders", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = "${orders.size} total orders processed", color = TextSecondary, fontSize = 11.sp)
            }

            Button(
                onClick = onOpenShopManagement,
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color(0xFF003919)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Manage Catalog", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(orders) { item ->
                val order = item.order
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Order #${order.order_number}",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${order.customer_name} (${order.customer_phone})",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }

                            Text(
                                text = "৳${order.total.toInt()}",
                                color = NeonEmerald,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Payment: ${order.payment_method} (${order.payment_status})",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Status: ${order.order_status.uppercase()}",
                                color = if (order.order_status.equals("completed", ignoreCase = true)) NeonEmerald else NeonAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 6: AUDIT TRAIL
// -------------------------------------------------------------
@Composable
private fun AdminAuditLogsTab(
    logs: List<AuditLogEntity>
) {
    var searchLog by remember { mutableStateOf("") }

    val filteredLogs = logs.filter { log ->
        log.actor_name.contains(searchLog, ignoreCase = true) ||
                log.action.contains(searchLog, ignoreCase = true) ||
                log.target.contains(searchLog, ignoreCase = true) ||
                log.details.contains(searchLog, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArenaSurfaceDark)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchLog,
                onValueChange = { searchLog = it },
                placeholder = { Text("Filter audit trail by actor, action, target...", color = TextMuted, fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredLogs) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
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
                                        .background(NeonAmber.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = NeonAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = log.action,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = formatAuditDate(log.timestamp),
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Actor: ${log.actor_name} (${log.actor_role}) • Target: ${log.target}",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = log.details,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// DIALOGS
// -------------------------------------------------------------
@Composable
private fun AddStaffDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, username: String, email: String, role: String, permissions: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("staff") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Add Staff Member", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "Assign Role:", color = TextSecondary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("moderator", "staff", "admin").forEach { r ->
                        val isSelected = role == r
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) NeonAmber else ArenaSurfaceElevated)
                                .clickable { role = r }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = r.uppercase(),
                                color = if (isSelected) Color.Black else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && username.isNotBlank() && email.isNotBlank()) {
                                onAdd(name, username, email, role, null)
                            }
                        },
                        enabled = name.isNotBlank() && username.isNotBlank() && email.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonAmber, contentColor = Color.Black)
                    ) {
                        Text("Add Staff", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddGameDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, slug: String, desc: String, logo: String?, banner: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var slug by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var logoUrl by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Add Supported Game", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (slug.isBlank()) slug = it.lowercase().replace(" ", "-")
                    },
                    label = { Text("Game Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = slug,
                    onValueChange = { slug = it },
                    label = { Text("Slug / Identifier *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Short Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = logoUrl,
                    onValueChange = { logoUrl = it },
                    label = { Text("Logo Image URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onAdd(name, slug, desc, logoUrl.ifBlank { null }, null)
                            }
                        },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberVolt, contentColor = Color.Black)
                    ) {
                        Text("Save Game", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangeRoleDialog(
    user: ProfileEntity,
    onDismiss: () -> Unit,
    onConfirm: (newRole: String) -> Unit
) {
    var selectedRole by remember { mutableStateOf(user.role) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Assign Role for @${user.username}", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "Current role: ${user.role.uppercase()}", color = TextSecondary, fontSize = 12.sp)

                listOf("user", "moderator", "staff", "admin", "super_admin").forEach { r ->
                    val isSelected = selectedRole == r
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) ArenaSurfaceElevated else Color.Transparent)
                            .clickable { selectedRole = r }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = r.replace("_", " ").uppercase(), color = if (isSelected) NeonCyan else TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        if (isSelected) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(selectedRole) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)
                    ) {
                        Text("Update Role", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SuspendUserDialog(
    user: ProfileEntity,
    onDismiss: () -> Unit,
    onConfirm: (reason: String) -> Unit
) {
    var reason by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, NeonRose.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Suspend / Ban User", color = NeonRose, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "Are you sure you want to suspend @${user.username}? They will be blocked from joining tournaments.", color = TextSecondary, fontSize = 12.sp)

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    placeholder = { Text("Enter violation reason (e.g. Fair Play Violation / Hacking)", color = TextMuted, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(reason.ifBlank { "Policy violation" }) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonRose, contentColor = Color.White)
                    ) {
                        Text("Confirm Ban", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun formatAuditDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH)
    return sdf.format(Date(timestamp))
}
