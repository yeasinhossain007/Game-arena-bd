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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ParticipantEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.ResultEntity
import com.example.data.model.WalletEntity
import com.example.ui.components.EsportsPassportCard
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
fun ProfileScreen(
    currentProfile: ProfileEntity?,
    allProfiles: List<ProfileEntity>,
    userParticipations: List<ParticipantEntity>,
    userResults: List<ResultEntity>,
    wallet: WalletEntity? = null,
    onEditProfileClick: () -> Unit,
    onSwitchUser: (String) -> Unit,
    onLogoutClick: () -> Unit,
    onNavigateToWallet: () -> Unit = {},
    onNavigateToHelpCenter: () -> Unit = {},
    onLaunchAiChat: () -> Unit = {},
    onNavigateToAdminPanel: () -> Unit = {},
    onNavigateToClans: () -> Unit = {},
    onNavigateToProgress: () -> Unit = {},
    onNavigateToSecurity: () -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onRetry: () -> Unit = {}
) {
    val clipboardManager: ClipboardManager = LocalClipboardManager.current
    val isAdminUser = currentProfile?.role in listOf("admin", "super_admin", "staff", "moderator")

    if (currentProfile == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ArenaDarkBg)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Profile unavailable",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Unable to load player identity profile.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = ImmersiveLilac),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Retry", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onNavigateHome,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Go Home", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val winsCount = userResults.count { it.rank == 1 && it.result_status == "verified" }
    val totalEarnings = userResults.sumOf { res ->
        if (res.rank == 1 && res.result_status == "verified") 12000.0
        else if (res.rank == 2 && res.result_status == "verified") 5000.0
        else 0.0
    }

    val formattedJoinedDate = rememberDate(currentProfile.created_at)

    var showMenu by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showSwitchUserDialog by remember { mutableStateOf(false) }
    var showApkExportDialog by remember { mutableStateOf(false) }

    // Settings preferences states
    var notificationEnabled by remember { mutableStateOf(true) }
    var matchRoomAlerts by remember { mutableStateOf(true) }
    var soundFxEnabled by remember { mutableStateOf(true) }
    var hapticFeedbackEnabled by remember { mutableStateOf(true) }
    var darkModeAmoled by remember { mutableStateOf(true) }
    var selectedLanguage by remember { mutableStateOf("বাংলা (Bengali)") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Header with Edit, 3-Dot Overflow Menu & Logout actions
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PLAYER IDENTITY & ACCOUNT",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Esports Passport 🇧🇩",
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = onEditProfileClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder),
                            modifier = Modifier.testTag("btn_edit_profile")
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // 3-DOT OVERFLOW MENU (সকল সেটিংস সিস্টেম)
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ArenaSurfaceCard)
                                    .border(1.dp, ArenaBorder, RoundedCornerShape(10.dp))
                                    .testTag("btn_profile_3dot_menu")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "All Settings Menu",
                                    tint = CyberVolt,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier
                                    .background(ArenaSurfaceDark)
                                    .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp))
                                    .padding(vertical = 4.dp)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Settings, contentDescription = null, tint = CyberVolt, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("সকল অ্যাপ সেটিংস (App Settings)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("নোটিফিকেশন, সাউন্ড ও প্রেফারেন্স", color = TextMuted, fontSize = 10.sp)
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        showSettingsDialog = true
                                    }
                                )

                                HorizontalDivider(color = ArenaBorder.copy(alpha = 0.4f))

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Language, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("ভাষা পরিবর্তন (Language)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text(selectedLanguage, color = NeonCyan, fontSize = 10.sp)
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        showLanguageDialog = true
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.SwitchAccount, contentDescription = null, tint = ImmersiveLilac, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("একাউন্ট পরিবর্তন (Switch User)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("অন্য প্লেয়ার প্রোফাইলে লগইন করুন", color = TextMuted, fontSize = 10.sp)
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        showSwitchUserDialog = true
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.HelpOutline, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("২৪/৭ হেল্প ও সাপোর্ট (Help Center)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("লাইভ সাপোর্ট এজেন্ট ও গাইড", color = TextMuted, fontSize = 10.sp)
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        onNavigateToHelpCenter()
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Shield, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("টিম ও ক্ল্যান হাব (Team / Clan)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("টিম তৈরি, মেম্বার রোল ও টুর্নামেন্ট স্কোয়াড", color = TextMuted, fontSize = 10.sp)
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        onNavigateToClans()
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("প্লেয়ার প্রগ্রেস ও র‍্যাঙ্ক টায়ার (Progression)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("লেভেল আপ, ব্যাজ, স্ট্রিক ও রিওয়ার্ড", color = TextMuted, fontSize = 10.sp)
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        onNavigateToProgress()
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Security, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("একাউন্ট সিকিউরিটি ও পিন (Security)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("2FA, ওয়ালেট পিন ও ডিভাইস সেশন", color = TextMuted, fontSize = 10.sp)
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        onNavigateToSecurity()
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = ImmersiveLilac, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("এআই স্ট্র্যাটেজি অ্যাসিস্ট্যান্ট (AI Bot)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("টিপস, গান রিকমেন্ডেশন ও গাইড", color = TextMuted, fontSize = 10.sp)
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        onLaunchAiChat()
                                    }
                                )

                                if (isAdminUser) {
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text("এডমিন কন্ট্রোল প্যানেল (Admin)", color = NeonAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                    Text("টুর্নামেন্ট ম্যানেজমেন্ট ও ভেরিফিকেশন", color = TextMuted, fontSize = 10.sp)
                                                }
                                            }
                                        },
                                        onClick = {
                                            showMenu = false
                                            onNavigateToAdminPanel()
                                        }
                                    )
                                }

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Download, contentDescription = null, tint = CyberVolt, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("ডিরেক্ট APK ফাইল স্ট্যাটাস", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("GameArenaBD-debug.apk", color = CyberVolt, fontSize = 10.sp)
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        showApkExportDialog = true
                                    }
                                )

                                HorizontalDivider(color = ArenaBorder.copy(alpha = 0.4f))

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Policy, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text("ফেয়ার প্লে রুলস ও পলিসি", color = TextPrimary, fontSize = 12.5.sp)
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        showRulesDialog = true
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Shield, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text("প্রাইভেসি ও সিকিউরিটি", color = TextPrimary, fontSize = 12.5.sp)
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        showPrivacyDialog = true
                                    }
                                )

                                HorizontalDivider(color = ArenaBorder.copy(alpha = 0.4f))

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Logout, contentDescription = null, tint = NeonRose, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text("লগআউট (Logout)", color = NeonRose, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        onLogoutClick()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Digital Passport Card
            item {
                EsportsPassportCard(
                    profile = currentProfile,
                    tournamentsJoinedCount = userParticipations.size,
                    winsCount = winsCount,
                    totalEarnings = totalEarnings,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // 💰 Esports Wallet / Balance Card
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onNavigateToWallet() }
                        .testTag("profile_wallet_card"),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.2.dp,
                        Brush.horizontalGradient(
                            listOf(
                                CyberVolt.copy(alpha = 0.7f),
                                NeonCyan.copy(alpha = 0.5f),
                                CyberPrimary.copy(alpha = 0.3f)
                            )
                        )
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        CyberVolt.copy(alpha = 0.08f),
                                        ArenaSurfaceElevated,
                                        ArenaSurfaceDark
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(CyberVolt.copy(alpha = 0.25f), NeonCyan.copy(alpha = 0.15f))
                                            )
                                        )
                                        .border(1.dp, CyberVolt.copy(alpha = 0.6f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = "Wallet",
                                        tint = CyberVolt,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "💰 ESPORTS WALLET",
                                            color = TextMuted,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.sp
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(NeonEmerald.copy(alpha = 0.15f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "ACTIVE",
                                                color = NeonEmerald,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "৳ ${String.format(java.util.Locale.US, "%.2f", wallet?.balance ?: 0.0)}",
                                        color = TextPrimary,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    if ((wallet?.pending_balance ?: 0.0) > 0.0) {
                                        Text(
                                            text = "৳ ${String.format(java.util.Locale.US, "%.2f", wallet?.pending_balance ?: 0.0)} Pending",
                                            color = NeonAmber,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = onNavigateToWallet,
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text("View Wallet", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Account Metadata & Authentication Details Card
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "ACCOUNT & VERIFICATION STATUS",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // 1. Unique Username
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Unique Username", color = TextSecondary, fontSize = 13.sp)
                                Text(
                                    text = "@${currentProfile.username}",
                                    color = ImmersiveLilac,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 10.dp))

                            // 2. Player ID
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Official Player ID", color = TextSecondary, fontSize = 13.sp)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ArenaSurfaceElevated)
                                        .clickable {
                                            clipboardManager.setText(AnnotatedString(currentProfile.player_id))
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = currentProfile.player_id,
                                        color = NeonAmber,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy Player ID",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 10.dp))

                            // 3. Account Status
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Account Status", color = TextSecondary, fontSize = 13.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when (currentProfile.status) {
                                                "active", "verified" -> NeonEmerald.copy(alpha = 0.2f)
                                                "suspended" -> NeonRose.copy(alpha = 0.2f)
                                                else -> ArenaSurfaceElevated
                                            }
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = currentProfile.status.uppercase() + " • FAIR PLAY VERIFIED",
                                        color = if (currentProfile.status == "suspended") NeonRose else NeonEmerald,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 10.dp))

                            // 4. Account Creation Date
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Account Created", color = TextSecondary, fontSize = 13.sp)
                                }
                                Text(
                                    text = formattedJoinedDate,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 10.dp))

                            // 5. Contact & Phone Info
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Phone / OTP", color = TextSecondary, fontSize = 13.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = currentProfile.phone_number ?: "+8801711223344",
                                        color = TextPrimary,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Verified", tint = NeonEmerald, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Admin Control Room (Visible only to Staff / Admins / SuperAdmins)
            if (isAdminUser) {
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = "GAMEARENA BD BACKSTAGE",
                            color = NeonAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, NeonAmber.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .clickable { onNavigateToAdminPanel() }
                                .testTag("btn_admin_control_room"),
                            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(NeonAmber.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = "Admin Panel",
                                            tint = NeonAmber,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Admin Control Room",
                                            color = TextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Role: ${currentProfile.role.uppercase()} • Full Platform Control",
                                            color = NeonAmber,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Button(
                                    onClick = onNavigateToAdminPanel,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonAmber,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Open", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Switch Player Account (Testing & Multi-Gamer View)
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "SWITCH DEMO PLAYER PROFILE",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            allProfiles.forEachIndexed { idx, p ->
                                val isSelected = p.id == currentProfile.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) ArenaSurfaceElevated else Color.Transparent)
                                        .clickable { onSwitchUser(p.id) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) NeonEmerald else ArenaSurfaceElevated),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = (p.display_name ?: p.username).take(1).uppercase(),
                                                color = if (isSelected) Color(0xFF003919) else TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = p.display_name ?: p.username,
                                                color = TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${p.player_id} • @${p.username}",
                                                color = TextSecondary,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Active Profile",
                                            tint = NeonEmerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (idx < allProfiles.size - 1) {
                                    HorizontalDivider(color = ArenaBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Help Center & AI Support Section
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "HELP & CUSTOMER SUPPORT",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // 24/7 AI Support Bot Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onLaunchAiChat() }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(NeonCyan.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SmartToy,
                                            contentDescription = "AI Support",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "GameArena AI Assistant",
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Instant 24/7 answers in বাংলা & English",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = ArenaBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 4.dp))

                            // Help Center & Tickets Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onNavigateToHelpCenter() }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(NeonEmerald.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.HelpOutline,
                                            contentDescription = "Help Center",
                                            tint = NeonEmerald,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Help Center & FAQs",
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Support tickets, contact channels, tournament rules",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Platform Rules & Trust Section
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "BANGLADESH ESPORTS COMPLIANCE",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Anti-Cheat & Fair Play Verified",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "All GameArena BD matches adhere to official Bangladesh esports tournament standards with automatic screenshot verification.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Direct APK Download & Export Information
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "APK INSTALLATION & EXPORT",
                        color = CyberVolt,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyberVolt.copy(alpha = 0.4f))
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
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(CyberVolt.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Android,
                                            contentDescription = "APK Build",
                                            tint = CyberVolt,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "GameArena BD v2.4.0 APK",
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Updated directly in project files",
                                            color = NeonEmerald,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "লেটেস্ট বিল্ড APK ফাইল প্রজেক্টের রুট ডিরেক্টরিতে './GameArenaBD-debug.apk' এবং './apks/GameArenaBD-debug.apk' হিসেবে সরাসরি জেনারেট ও সেভ করা হয়েছে। আপনি ফাইল ম্যানেজার বা ডাউনলোড সেকশন থেকে সরাসরি ইন্সটল করতে পারবেন।",
                                color = TextSecondary,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // ==========================================
        // 1. ALL SETTINGS DIALOG (সকল অ্যাপ সেটিংস)
        // ==========================================
        if (showSettingsDialog) {
            AlertDialog(
                onDismissRequest = { showSettingsDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = CyberVolt, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("App Settings & Preferences", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Push Notifications
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Match Notifications", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Room ID & match start alerts", color = TextMuted, fontSize = 10.5.sp)
                            }
                            Switch(
                                checked = notificationEnabled,
                                onCheckedChange = { notificationEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = CyberVolt, checkedTrackColor = CyberVolt.copy(alpha = 0.4f))
                            )
                        }

                        // Room Alerts Vibration
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Haptic & Touch Feedback", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Vibration on button taps & alerts", color = TextMuted, fontSize = 10.5.sp)
                            }
                            Switch(
                                checked = hapticFeedbackEnabled,
                                onCheckedChange = { hapticFeedbackEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonCyan.copy(alpha = 0.4f))
                            )
                        }

                        // Sound FX
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Sound FX & Audio", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("In-game lobby & tournament audio", color = TextMuted, fontSize = 10.5.sp)
                            }
                            Switch(
                                checked = soundFxEnabled,
                                onCheckedChange = { soundFxEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = NeonEmerald, checkedTrackColor = NeonEmerald.copy(alpha = 0.4f))
                            )
                        }

                        // Dark AMOLED Theme
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Cyber AMOLED Theme", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("True black battery saving layout", color = TextMuted, fontSize = 10.5.sp)
                            }
                            Switch(
                                checked = darkModeAmoled,
                                onCheckedChange = { darkModeAmoled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = ImmersiveLilac, checkedTrackColor = ImmersiveLilac.copy(alpha = 0.4f))
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showSettingsDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberVolt),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save Settings", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSettingsDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = ArenaSurfaceDark,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // ==========================================
        // 2. LANGUAGE SELECTOR DIALOG (ভাষা নির্বাচন)
        // ==========================================
        if (showLanguageDialog) {
            AlertDialog(
                onDismissRequest = { showLanguageDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Select Language (ভাষা নির্বাচন)", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "বাংলা (Bengali - ডিফল্ট)",
                            "English (International)",
                            "বাংলা + English (Bilingual)"
                        ).forEach { lang ->
                            val isSelected = selectedLanguage.startsWith(lang.take(5))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) CyberPrimary.copy(alpha = 0.2f) else ArenaSurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) CyberPrimary else ArenaBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedLanguage = lang
                                        showLanguageDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(lang, color = if (isSelected) NeonCyan else TextPrimary, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                    if (isSelected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLanguageDialog = false }) {
                        Text("Close", color = TextSecondary)
                    }
                },
                containerColor = ArenaSurfaceDark,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // ==========================================
        // 3. RULES & FAIR PLAY DIALOG
        // ==========================================
        if (showRulesDialog) {
            AlertDialog(
                onDismissRequest = { showRulesDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Policy, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Fair Play Rules & Policies", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("1. কোনো প্রকার থার্ড পার্টি হ্যাক, স্ক্রিপ্ট বা কনফিগ কঠোরভাবে নিষিদ্ধ।", color = TextPrimary, fontSize = 12.sp)
                        Text("2. ম্যাচ শেষ হওয়ার সাথে সাথে বিজয়ী স্ক্রিনশট সাবমিট করতে হবে।", color = TextPrimary, fontSize = 12.sp)
                        Text("3. লাইভ লবিতে অসদাচরণ বা ফেক ক্লেইম করলে একাউন্ট পার্মানেন্ট ব্যান করা হবে।", color = TextPrimary, fontSize = 12.sp)
                        Text("4. প্রাইজমানি সরাসরি বিকাশ বা নগদ ওয়ালেটে সর্বোচ্চ ১০ মিনিটে পেআউট হয়।", color = TextPrimary, fontSize = 12.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showRulesDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonAmber),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("I Agree & Understand", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = ArenaSurfaceDark,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // ==========================================
        // 4. PRIVACY & SECURITY DIALOG
        // ==========================================
        if (showPrivacyDialog) {
            AlertDialog(
                onDismissRequest = { showPrivacyDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Privacy & Data Protection", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🛡️ আপনার ফোন নম্বর ও ওয়ালেট তথ্য এন্ড-টু-এন্ড এনক্রিপশনে সুরক্ষিত।", color = TextPrimary, fontSize = 12.sp)
                        Text("🔒 ইন-গেম প্লেয়ার আইডি শুধুমাত্র ম্যাচ স্লট ভেরিফিকেশনের জন্য ব্যবহার করা হয়।", color = TextPrimary, fontSize = 12.sp)
                        Text("⚡ পাসওয়ার্ড ও বায়োমেট্রিক সিকিউরিটি সর্বদা আপনার লোকাল ডিভাইসে সুরক্ষিত থাকে।", color = TextPrimary, fontSize = 12.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showPrivacyDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Understood", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = ArenaSurfaceDark,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // ==========================================
        // 5. APK EXPORT & DOWNLOAD STATUS DIALOG
        // ==========================================
        if (showApkExportDialog) {
            AlertDialog(
                onDismissRequest = { showApkExportDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Android, contentDescription = null, tint = CyberVolt, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("APK Build & Installation Info", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "GameArena BD v2.4.0 APK ফাইলটি প্রজেক্টের রুট ডিরেক্টরিতে তৈরি আছে:",
                            color = TextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ArenaSurfaceElevated)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "📁 /app/GameArenaBD-debug.apk\n📁 /app/apks/GameArenaBD-debug.apk",
                                color = CyberVolt,
                                fontSize = 11.5.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }
                        Text(
                            text = "আপনি যেকোনো সময় এই APK ফাইল সরাসরি আপনার অ্যান্ড্রয়েড ডিভাইসে ইন্সটল করতে পারবেন।",
                            color = TextSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showApkExportDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberVolt),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("OK", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = ArenaSurfaceDark,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // ==========================================
        // 6. SWITCH USER ACCOUNT DIALOG
        // ==========================================
        if (showSwitchUserDialog) {
            AlertDialog(
                onDismissRequest = { showSwitchUserDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SwitchAccount, contentDescription = null, tint = ImmersiveLilac, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Switch Player Profile", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        allProfiles.forEach { profile ->
                            val isCurrent = profile.id == currentProfile.id
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrent) ImmersiveLilac.copy(alpha = 0.15f) else ArenaSurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isCurrent) ImmersiveLilac else ArenaBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSwitchUser(profile.id)
                                        showSwitchUserDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(profile.display_name ?: profile.username, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("@${profile.username} • ${profile.role.uppercase()}", color = TextMuted, fontSize = 10.sp)
                                    }
                                    if (isCurrent) {
                                        Text("Active", color = ImmersiveLilac, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSwitchUserDialog = false }) {
                        Text("Close", color = TextSecondary)
                    }
                },
                containerColor = ArenaSurfaceDark,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

private fun rememberDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
    return sdf.format(Date(timestamp))
}

