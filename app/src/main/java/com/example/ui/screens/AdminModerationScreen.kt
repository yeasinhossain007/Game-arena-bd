package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BannedRecordEntity
import com.example.data.model.ReportEntity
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
import com.example.ui.theme.NeonCyan
import com.example.ui.viewmodel.GameArenaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminModerationScreen(
    viewModel: GameArenaViewModel,
    onBack: () -> Unit
) {
    val pendingReports by viewModel.pendingReports.collectAsStateWithLifecycle()
    val bannedRecords by viewModel.bannedRecords.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    // Dialog state for Direct Ban
    var showDirectBanDialog by remember { mutableStateOf(false) }
    var directBanTargetId by remember { mutableStateOf("") }
    var directBanReason by remember { mutableStateOf("") }
    var directBanViolationType by remember { mutableStateOf("RULE_VIOLATION") }
    var directBanDetails by remember { mutableStateOf("") }

    // Dialog state for Unban Confirmation
    var userToUnban by remember { mutableStateOf<BannedRecordEntity?>(null) }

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
                        .testTag("admin_moderation_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ArenaTextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Moderation & Disciplinary Desk",
                        color = ArenaTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ব্যবহারকারী ব্যান, রিপোর্ট ও ফেয়ার প্লে সিকিউরিটি",
                        color = ArenaTextMuted,
                        fontSize = 11.sp
                    )
                }

                // Quick Ban Action
                IconButton(
                    onClick = { showDirectBanDialog = true },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ArenaRed.copy(alpha = 0.2f))
                        .testTag("admin_direct_ban_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Ban User",
                        tint = ArenaRed,
                        modifier = Modifier.size(18.dp)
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
            // Stats Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = ArenaDarkSurface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Pending Tickets", color = ArenaTextMuted, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${pendingReports.size}",
                                color = if (pendingReports.isNotEmpty()) ArenaRed else ArenaGreen,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = ArenaDarkSurface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Banned Users (ব্যান)", color = ArenaTextMuted, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${bannedRecords.size}",
                                color = if (bannedRecords.isNotEmpty()) ArenaRed else NeonCyan,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            // Tabs
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ArenaDarkSurface,
                    contentColor = ArenaTextPrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = if (selectedTab == 1) ArenaRed else NeonCyan,
                            height = 3.dp
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = "Open Reports (${pendingReports.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = "🚫 Banned Accounts (${bannedRecords.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (selectedTab == 1) ArenaRed else ArenaTextSecondary
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                text = "Fair Play Rules",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    )
                }
            }

            // TAB 0: Open Reports / Tickets
            if (selectedTab == 0) {
                if (pendingReports.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            colors = CardDefaults.cardColors(containerColor = ArenaDarkCard)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ArenaGreen, modifier = Modifier.size(44.dp))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("No Pending Reports!", color = ArenaTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("All disputes and allegations have been resolved.", color = ArenaTextMuted, fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    items(pendingReports) { rep ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, ArenaRed.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = ArenaDarkCard)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(ArenaRed.copy(alpha = 0.2f))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = rep.reason.replace("_", " ").uppercase(),
                                                color = ArenaRed,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = rep.target_type.uppercase(),
                                            color = ArenaTextMuted,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(rep.created_at)),
                                        color = ArenaTextMuted,
                                        fontSize = 11.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = rep.description,
                                    color = ArenaTextPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Target ID: ${rep.target_id} • Reported by: ${rep.reporter_id.take(8)}...",
                                    color = ArenaTextMuted,
                                    fontSize = 11.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.resolveReport(rep.id, "DISMISSED", "Dismissed after investigation: insufficient evidence")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ArenaDarkSurface),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Dismiss", color = ArenaTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.resolveReport(rep.id, "WARNING_ISSUED", "Official Warning Issued to user")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange.copy(alpha = 0.2f)),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Issue Warn", color = ArenaOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.resolveReport(rep.id, "USER_BANNED", "Violation of fair play: Permanent Ban from Esports Arena")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ArenaRed),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1.1f)
                                    ) {
                                        Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Ban Target", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 1: Banned Accounts List
            else if (selectedTab == 1) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "স্থায়ীভাবে ব্যান করা একাউন্ট তালিকা",
                                color = ArenaTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "এই ব্যবহারকারীরা আর অ্যাপসে লগইন বা প্রবেশ করতে পারবে না",
                                color = ArenaTextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Button(
                            onClick = { showDirectBanDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaRed),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ব্যান করুন", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                if (bannedRecords.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            colors = CardDefaults.cardColors(containerColor = ArenaDarkCard)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = ArenaGreen, modifier = Modifier.size(44.dp))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("কোনো সক্রিয় ব্যান রেকর্ড নেই", color = ArenaTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("কোনো ব্যবহারকারী বর্তমানে ব্যান তালিকায় নেই।", color = ArenaTextMuted, fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    items(bannedRecords) { ban ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, ArenaRed.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                            colors = CardDefaults.cardColors(containerColor = ArenaDarkCard)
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
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(ArenaRed.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Block, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = ban.display_name ?: ban.username,
                                                color = ArenaTextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "@${ban.username} • ${ban.player_id}",
                                                color = ArenaTextMuted,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(ArenaRed)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "BANNED",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = ArenaDarkSurface, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "কারণ (Reason): ${ban.reason}",
                                    color = ArenaTextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "ধরন: ${ban.violation_type} • বাই: ${ban.banned_by}",
                                        color = ArenaTextMuted,
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(ban.banned_at)),
                                        color = ArenaTextMuted,
                                        fontSize = 10.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = { userToUnban = ban },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ArenaGreen),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("ব্যান প্রত্যাহার (Unban)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 2: Fair Play Rules
            else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ArenaDarkCard)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Standard Disciplinary Actions & Anti-Cheat Policy", color = ArenaTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("1. হ্যাকিং ও মোড এপিকে (Hacking & Mods): অ্যাপ ও ম্যাচ রুম থেকে আজীবনের জন্য স্থায়ী ব্যান এবং সমস্ত ব্যালেন্স ও পুরস্কার বাতিল।", color = ArenaTextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("2. ভুয়া স্ক্রিনশট / ফেক রেজাল্ট (Fake Screenshot): ৩ বার সতর্কবার্তা এবং টুর্নামেন্ট ব্লক।", color = ArenaTextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("3. টিম-আপ বা গ্রিফিং (Teaming/Griefing): টুর্নামেন্ট থেকে অযোগ্য ঘোষণা ও ব্যান।", color = ArenaTextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("4. পেমেন্ট প্রতারণা (Payment Fraud): একাউন্ট স্থায়ীভাবে লক ও আইনানুগ ব্যবস্থা।", color = ArenaTextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Direct Ban Dialog
    if (showDirectBanDialog) {
        AlertDialog(
            onDismissRequest = { showDirectBanDialog = false },
            containerColor = ArenaDarkCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Block, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ব্যবহারকারী ব্যান করুন (Ban User)", color = ArenaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "ইউজার আইডি, ইউজারনেম (@username) বা প্লেয়ার আইডি প্রদান করুন:",
                        color = ArenaTextMuted,
                        fontSize = 12.sp
                    )

                    OutlinedTextField(
                        value = directBanTargetId,
                        onValueChange = { directBanTargetId = it },
                        label = { Text("User ID / Username / Player ID") },
                        placeholder = { Text("e.g. user_me, gamer_01, GA-BD101") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaRed,
                            unfocusedBorderColor = ArenaDarkSurface,
                            focusedTextColor = ArenaTextPrimary,
                            unfocusedTextColor = ArenaTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = directBanReason,
                        onValueChange = { directBanReason = it },
                        label = { Text("ব্যানের কারণ (Reason)") },
                        placeholder = { Text("e.g. হ্যাকিং / নিয়ম লঙ্ঘন / ফেক স্কোর") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaRed,
                            unfocusedBorderColor = ArenaDarkSurface,
                            focusedTextColor = ArenaTextPrimary,
                            unfocusedTextColor = ArenaTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = directBanDetails,
                        onValueChange = { directBanDetails = it },
                        label = { Text("অতিরিক্ত বিবরণ / নোট (Optional)") },
                        placeholder = { Text("Details or tournament ID") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaRed,
                            unfocusedBorderColor = ArenaDarkSurface,
                            focusedTextColor = ArenaTextPrimary,
                            unfocusedTextColor = ArenaTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (directBanTargetId.isNotBlank()) {
                            viewModel.banUserDirectly(
                                userIdOrUsername = directBanTargetId,
                                reason = directBanReason.ifBlank { "নিয়ম লঙ্ঘনের কারণে একাউন্ট স্থায়ীভাবে ব্যান করা হয়েছে।" },
                                violationType = directBanViolationType,
                                details = directBanDetails
                            )
                            showDirectBanDialog = false
                            directBanTargetId = ""
                            directBanReason = ""
                            directBanDetails = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaRed)
                ) {
                    Text("স্থায়ী ব্যান নিশ্চিত করুন", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDirectBanDialog = false }) {
                    Text("বাতিল", color = ArenaTextSecondary)
                }
            }
        )
    }

    // Unban Confirmation Dialog
    userToUnban?.let { ban ->
        AlertDialog(
            onDismissRequest = { userToUnban = null },
            containerColor = ArenaDarkCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LockOpen, contentDescription = null, tint = ArenaGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ব্যান প্রত্যাহার (Unban Account)", color = ArenaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "আপনি কি নিশ্চিত যে @${ban.username} (${ban.player_id}) এর ব্যান প্রত্যাহার করে পুনরায় অ্যাপসে প্রবেশের অনুমতি দিতে চান?",
                    color = ArenaTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.unbanUser(ban.user_id)
                        userToUnban = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen)
                ) {
                    Text("হ্যাঁ, ব্যান প্রত্যাহার করুন", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { userToUnban = null }) {
                    Text("না", color = ArenaTextSecondary)
                }
            }
        )
    }
}
