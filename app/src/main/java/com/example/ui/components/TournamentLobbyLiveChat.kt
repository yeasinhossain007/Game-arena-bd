package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Badge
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ProfileEntity
import com.example.data.model.TournamentCommentEntity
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
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LobbyChatMessage(
    val id: String,
    val senderName: String,
    val senderRole: String, // "ADMIN", "REFEREE", "MODERATOR", "PLAYER", "VIP", "SYSTEM"
    val senderAvatar: String,
    val text: String,
    val timestamp: String,
    val isOfficial: Boolean = false,
    val isTransferNotice: Boolean = false,
    val isBusyNotice: Boolean = false,
    val isFromMe: Boolean = false,
    val reactions: Map<String, Int> = emptyMap(),
    val agentName: String? = null
)

data class QuickActionChip(
    val id: String,
    val icon: ImageVector,
    val labelBangla: String,
    val labelEnglish: String,
    val promptText: String,
    val automatedAnswer: String,
    val color: Color
)

val DEFAULT_QUICK_ACTIONS = listOf(
    QuickActionChip(
        id = "room_pass",
        icon = Icons.Default.Key,
        labelBangla = "🔑 রুম পাসওয়ার্ড কখন?",
        labelEnglish = "Room ID & Pass?",
        promptText = "রুম আইডি ও পাসওয়ার্ড কখন দেওয়া হবে?",
        automatedAnswer = "ম্যাচ শুরুর ঠিক ১৫ মিনিট আগে এই টুর্নামেন্ট স্ক্রিনের 'Custom Room Access' কার্ডে স্বয়ংক্রিয়ভাবে রুম আইডি এবং পাসওয়ার্ড পোস্ট করা হবে।",
        color = CyberVolt
    ),
    QuickActionChip(
        id = "match_time",
        icon = Icons.Default.AccessTime,
        labelBangla = "⏰ ম্যাচ কখন শুরু?",
        labelEnglish = "Match Start Time?",
        promptText = "ম্যাচ শুরু হতে আর কত সময় বাকি?",
        automatedAnswer = "ম্যাচের কাউন্টডাউন টাইমার স্ক্রিনের উপরে লাইভ চলছে। শিডিউল অনুযায়ী রুম আইডি প্রকাশের পর ১০ মিনিটের মধ্যে সকলকে লবিতে ঢুকতে হবে।",
        color = NeonCyan
    ),
    QuickActionChip(
        id = "admin_help",
        icon = Icons.Default.HeadsetMic,
        labelBangla = "👨‍💼 এডমিন/রেফারি সাপোর্ট",
        labelEnglish = "Admin Support",
        promptText = "আমার একজন লাইভ এডমিন বা রেফারির সরাসরি সহায়তা প্রয়োজন।",
        automatedAnswer = "আপনার রিকোয়েস্ট আমাদের টুর্নামেন্ট ডেস্কে পাঠানো হয়েছে। ফ্রি থাকা প্রতিনিধি আপনার সাথে যুক্ত হচ্ছেন।",
        color = NeonRose
    ),
    QuickActionChip(
        id = "report_hack",
        icon = Icons.Default.Security,
        labelBangla = "🛡️ হ্যাকার / রুলব্রেক রিপোর্ট",
        labelEnglish = "Report Rule Violation",
        promptText = "আমি একটি সন্দেহজনক প্লেয়ার বা রুলভঙ্গকারী রিপোর্ট করতে চাই।",
        automatedAnswer = "ম্যাচের রেজাল্ট স্ক্রিনশট বা কিলক্যাম ক্লিপ জমা দিন। আমাদের অ্যান্টি-চিট টিম সাথে সাথে ভেরিফাই করে ওই প্লেয়ারকে ডিসকোয়ালিফাই করবে।",
        color = NeonAmber
    ),
    QuickActionChip(
        id = "prize_payout",
        icon = Icons.Default.FlashOn,
        labelBangla = "💰 প্রাইজমানি কিভাবে পাবো?",
        labelEnglish = "Prize Payout",
        promptText = "ম্যাচ জয়ের পর প্রাইজমানি কতক্ষণের মধ্যে অ্যাকাউন্টে যোগ হবে?",
        automatedAnswer = "ম্যাচ সমাপ্তির ৫-১০ মিনিটের মধ্যে ভেরিফিকেশন শেষ হলে প্রাইজমানি সরাসরি আপনার অ্যাপ ওয়ালেটে স্বয়ংক্রিয়ভাবে জমা হবে, যা বিকাশ বা নগদে উইথড্র করা যাবে।",
        color = NeonEmerald
    ),
    QuickActionChip(
        id = "find_team",
        icon = Icons.Default.Group,
        labelBangla = "🤝 স্কোয়াড মেম্বার খুঁজছি",
        labelEnglish = "Find Squad/Duo",
        promptText = "এই ম্যাচের জন্য আমার একজন ডুও/স্কোয়াড টিমমেট প্রয়োজন। কেউ আগ্রহী আছেন?",
        automatedAnswer = "আপনার টিম সার্চ মেসেজ গ্লোবাল লবি চ্যাটে পোস্ট করা হয়েছে। আগ্রহী খেলোয়াড়রা আপনাকে চ্যাটে রিপ্লাই দেবে।",
        color = ImmersiveLilac
    )
)

enum class RepresentativeStatus {
    AVAILABLE, // প্রতিনিধি ফ্রি ও রেডি
    BUSY,      // প্রতিনিধি ব্যস্ত (অন্য রুম ভেরিফিকেশন করছে)
}

@Composable
fun TournamentLobbyLiveChat(
    tournament: TournamentEntity,
    currentProfile: ProfileEntity?,
    existingComments: List<TournamentCommentEntity>,
    allProfiles: List<ProfileEntity>,
    onAddComment: (tournamentId: String, text: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager: ClipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    // Chat messages list
    val chatMessages = remember(tournament.id) {
        mutableStateListOf(
            LobbyChatMessage(
                id = "sys_welcome",
                senderName = "YEASIF GAME ZONE Official",
                senderRole = "SYSTEM",
                senderAvatar = "",
                text = "🏆 স্বাগতম ${tournament.title} গ্লোবাল টুর্নামেন্ট লবিতে! ফেয়ার প্লে বজায় রাখুন। যেকোনো সহায়তার জন্য নিচের কুইক অ্যাকশন বা চ্যাট ব্যবহার করুন।",
                timestamp = "Just now",
                isOfficial = true
            ),
            LobbyChatMessage(
                id = "admin_broadcast",
                senderName = "Md. Yeasin Arafat (Yeasif)",
                senderRole = "ADMIN",
                senderAvatar = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?w=400&auto=format&fit=crop&q=80",
                text = "🔥 হ্যালো চ্যাম্পিয়নরা! আজকের ম্যাচ ফুল ফেয়ার-প্লে মোডে হবে। রুম আইডি প্রকাশের সাথে সাথে সবাই নিজ নিজ স্লটে যোগ দিন। বেস্ট অফ লাক!",
                timestamp = "2m ago",
                isOfficial = true
            ),
            LobbyChatMessage(
                id = "player_msg_1",
                senderName = "Tanvir_BD",
                senderRole = "PRO PLAYER",
                senderAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=400&auto=format&fit=crop&q=80",
                text = "আজকের প্রাইজপুল অসাম! সবাই কেমন প্র্যাকটিস করলেন?",
                timestamp = "1m ago"
            )
        )
    }

    var messageInput by remember { mutableStateOf("") }
    var representativeStatus by remember { mutableStateOf(RepresentativeStatus.AVAILABLE) }
    var isTyping by remember { mutableStateOf(false) }
    var activeRepName by remember { mutableStateOf("Md. Yeasin Arafat (Yeasif)") }
    var showRepSimulatorDialog by remember { mutableStateOf(false) }
    var chatFilter by remember { mutableStateOf("ALL") } // "ALL" or "OFFICIAL"

    val listState = rememberLazyListState()

    // Pulse animation for representative indicator
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rep_pulse"
    )

    fun handleSendUserMessage(text: String, isQuickAction: Boolean = false, quickAction: QuickActionChip? = null) {
        if (text.isBlank()) return

        val myName = currentProfile?.display_name ?: currentProfile?.username ?: "Player"
        val myRole = if (currentProfile?.role in listOf("admin", "super_admin")) "ADMIN" else "PLAYER"
        val timeNow = SimpleDateFormat("h:mm a", Locale.US).format(Date())

        val userMsg = LobbyChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = myName,
            senderRole = myRole,
            senderAvatar = currentProfile?.avatar_url ?: "",
            text = text,
            timestamp = timeNow,
            isFromMe = true
        )
        chatMessages.add(userMsg)
        onAddComment(tournament.id, text)

        coroutineScope.launch {
            delay(100)
            listState.animateScrollToItem(chatMessages.size - 1)
        }

        // Smart Representative Dispatch Engine
        coroutineScope.launch {
            delay(600)
            isTyping = true
            delay(1200)
            isTyping = false

            if (representativeStatus == RepresentativeStatus.BUSY) {
                // When busy: provide automated notice and queue ticket
                val busyNotice = LobbyChatMessage(
                    id = "rep_busy_${System.currentTimeMillis()}",
                    senderName = "SUPPORT DESK (স্বয়ংক্রিয় নোটিশ)",
                    senderRole = "SYSTEM",
                    senderAvatar = "",
                    text = "📢 [ব্যস্ততার নোটিশ] আমাদের প্রধান এডমিন $activeRepName ও রেফারি দল বর্তমানে চলমান রুম ভেরিফিকেশনে ব্যস্ত আছেন। আপনার বার্তা প্রায়োরিটি কিউতে জমা করা হয়েছে।\n\n💡 সমাধান: ${quickAction?.automatedAnswer ?: "আপনার টুর্নামেন্ট রিলেটেড যেকোনো তথ্যের জন্য রুলবুক ও কাস্টম রুম সেকশন দেখুন।"}",
                    timestamp = SimpleDateFormat("h:mm a", Locale.US).format(Date()),
                    isOfficial = true,
                    isBusyNotice = true
                )
                chatMessages.add(busyNotice)
            } else {
                // When available/free: directly transfer to active representative
                val transferNotice = LobbyChatMessage(
                    id = "rep_transfer_${System.currentTimeMillis()}",
                    senderName = "LIVE DISPATCH",
                    senderRole = "SYSTEM",
                    senderAvatar = "",
                    text = "🟢 [সরাসরি সংযোগ] প্রতিনিধি ফ্রি থাকায় আপনার চ্যাট সরাসরি টুর্নামেন্ট এডমিন $activeRepName-এর কাছে হস্তান্তর (Transfer) করা হয়েছে!",
                    timestamp = SimpleDateFormat("h:mm a", Locale.US).format(Date()),
                    isOfficial = true,
                    isTransferNotice = true
                )
                chatMessages.add(transferNotice)

                delay(800)
                isTyping = true
                delay(1200)
                isTyping = false

                val repResponse = LobbyChatMessage(
                    id = "rep_reply_${System.currentTimeMillis()}",
                    senderName = activeRepName,
                    senderRole = "ADMIN",
                    senderAvatar = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?w=400&auto=format&fit=crop&q=80",
                    text = if (quickAction != null) {
                        "আসসালামু আলাইকুম @$myName! ${quickAction.automatedAnswer} আপনার আর কোনো প্রশ্ন থাকলে জানান, আমি সার্বক্ষণিক লাইভে আছি।"
                    } else {
                        "ধন্যবাদ @$myName। আপনার মেসেজ পেয়েছি। টুর্নামেন্ট সম্পর্কিত যেকোনো বিষয়ে আমরা সর্বোচ্চ ফেয়ারনেস নিশ্চিত করছি।"
                    },
                    timestamp = SimpleDateFormat("h:mm a", Locale.US).format(Date()),
                    isOfficial = true,
                    agentName = activeRepName
                )
                chatMessages.add(repResponse)
            }

            delay(100)
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("tournament_lobby_live_chat")
    ) {
        // 1. Live Lobby Header with Representative Status & Dispatcher
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
            border = BorderStroke(
                1.dp,
                if (representativeStatus == RepresentativeStatus.AVAILABLE) NeonEmerald.copy(alpha = 0.5f) else NeonAmber.copy(alpha = 0.5f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                if (representativeStatus == RepresentativeStatus.AVAILABLE) NeonEmerald.copy(alpha = 0.08f) else NeonAmber.copy(alpha = 0.08f),
                                ArenaSurfaceCard
                            )
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .scale(if (representativeStatus == RepresentativeStatus.AVAILABLE) pulseAlpha else 1f)
                                .clip(CircleShape)
                                .background(if (representativeStatus == RepresentativeStatus.AVAILABLE) NeonEmerald else NeonAmber)
                        )
                        Column {
                            Text(
                                text = "GLOBAL TOURNAMENT LOBBY",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = if (representativeStatus == RepresentativeStatus.AVAILABLE)
                                    "🟢 প্রতিনিধি ফ্রি আছেন (Direct Admin Transfer)"
                                else
                                    "🟡 প্রতিনিধি ব্যস্ত আছেন (Automated Queue)",
                                color = if (representativeStatus == RepresentativeStatus.AVAILABLE) NeonEmerald else NeonAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Toggle Representative Status Button (To demonstrate both states)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ArenaSurfaceElevated,
                        border = BorderStroke(0.8.dp, ArenaBorder),
                        modifier = Modifier.clickable {
                            representativeStatus = if (representativeStatus == RepresentativeStatus.AVAILABLE)
                                RepresentativeStatus.BUSY
                            else
                                RepresentativeStatus.AVAILABLE
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Toggle Status",
                                tint = if (representativeStatus == RepresentativeStatus.AVAILABLE) NeonEmerald else NeonAmber,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (representativeStatus == RepresentativeStatus.AVAILABLE) "Status: FREE" else "Status: BUSY",
                                color = TextSecondary,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Representative Notice Banner
                if (representativeStatus == RepresentativeStatus.BUSY) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonAmber.copy(alpha = 0.12f))
                            .border(1.dp, NeonAmber.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = null,
                                tint = NeonAmber,
                                modifier = Modifier.size(16.dp).padding(top = 1.dp)
                            )
                            Column {
                                Text(
                                    text = "প্রতিনিধি ব্যস্ততার নোটিশ (Representative Busy):",
                                    color = NeonAmber,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "আমাদের টুর্নামেন্ট রেফারি ও এডমিন টিম বর্তমানে ম্যাচ কাস্টম লবি তৈরি ও রেজাল্ট স্ক্রিনশট যাচাইয়ে ব্যস্ত আছেন। আপনি মেসেজ দিলে তা কিউতে জমা হবে এবং অটোমেটেড অ্যাসিস্ট্যান্ট তাৎক্ষণিক সহায়তা প্রদান করবে।",
                                    color = TextSecondary,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonEmerald.copy(alpha = 0.12f))
                            .border(1.dp, NeonEmerald.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SupportAgent,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "সরাসরি এডমিন কানেক্টেড (Live Admin Ready):",
                                    color = NeonEmerald,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "এডমিন $activeRepName লাইভ আছেন। যেকোনো প্রশ্ন করলে সরাসরি তার কাছে মেসেজ ট্রান্সফার করা হবে।",
                                    color = TextSecondary,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Quick Chat Action Chips (কুইক চাট একশন)
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚡ QUICK CHAT ACTIONS (এক ক্লিকে বার্তা পাঠান)",
                    color = TextMuted,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Tap to Send",
                    color = CyberVolt,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DEFAULT_QUICK_ACTIONS.forEach { action ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ArenaSurfaceElevated,
                        border = BorderStroke(1.dp, action.color.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clickable {
                                handleSendUserMessage(
                                    text = action.promptText,
                                    isQuickAction = true,
                                    quickAction = action
                                )
                            }
                            .testTag("quick_action_${action.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = null,
                                tint = action.color,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = action.labelBangla,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Filter tabs (All messages vs Official Only)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (chatFilter == "ALL") CyberPrimary else ArenaSurfaceCard,
                    border = BorderStroke(1.dp, if (chatFilter == "ALL") CyberPrimary else ArenaBorder),
                    modifier = Modifier.clickable { chatFilter = "ALL" }
                ) {
                    Text(
                        text = "All Chat (${chatMessages.size})",
                        color = if (chatFilter == "ALL") Color.White else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (chatFilter == "OFFICIAL") NeonRose.copy(alpha = 0.2f) else ArenaSurfaceCard,
                    border = BorderStroke(1.dp, if (chatFilter == "OFFICIAL") NeonRose else ArenaBorder),
                    modifier = Modifier.clickable { chatFilter = "OFFICIAL" }
                ) {
                    Text(
                        text = "🛡️ Official Notices",
                        color = if (chatFilter == "OFFICIAL") NeonRose else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "⚡ Real-Time",
                color = NeonCyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4. Live Message Stream
        val displayedMessages = if (chatFilter == "OFFICIAL") {
            chatMessages.filter { it.isOfficial }
        } else {
            chatMessages
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceDark),
            border = BorderStroke(1.dp, ArenaBorder)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayedMessages, key = { it.id }) { msg ->
                        LobbyChatMessageItem(msg = msg)
                    }

                    if (isTyping) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(NeonCyan)
                                )
                                Text(
                                    text = "$activeRepName typing response...",
                                    color = NeonCyan,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 5. Input Field with Send Button and Quick Reactions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = messageInput,
                onValueChange = { if (it.length <= 300) messageInput = it },
                placeholder = {
                    Text(
                        text = "লবি চ্যাটে লিখুন বা প্রশ্ন করুন...",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_lobby_chat"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ArenaSurfaceElevated,
                    unfocusedContainerColor = ArenaSurfaceElevated,
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = ArenaBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                maxLines = 2
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    if (messageInput.isNotBlank()) {
                        handleSendUserMessage(messageInput)
                        messageInput = ""
                    }
                },
                enabled = messageInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberPrimary,
                    disabledContainerColor = ArenaSurfaceElevated
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_send_lobby_chat"),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send Message",
                    tint = if (messageInput.isNotBlank()) Color.White else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Quick Emoji Reaction Bar
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("🔥", "👑", "🎯", "🚀", "GG", "👏", "💀", "❤️").forEach { emoji ->
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ArenaSurfaceElevated,
                    border = BorderStroke(0.6.dp, ArenaBorder),
                    modifier = Modifier
                        .clickable {
                            handleSendUserMessage(emoji)
                        }
                ) {
                    Text(
                        text = emoji,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LobbyChatMessageItem(msg: LobbyChatMessage) {
    if (msg.isTransferNotice) {
        // Special Transfer Notice Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(NeonEmerald.copy(alpha = 0.15f))
                .border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = NeonEmerald,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = msg.text,
                    color = NeonEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        return
    }

    if (msg.isBusyNotice) {
        // Special Busy Notice Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(NeonAmber.copy(alpha = 0.15f))
                .border(1.dp, NeonAmber.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        tint = NeonAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = msg.senderName,
                        color = NeonAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = msg.text,
                    color = TextPrimary,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
        return
    }

    val isOfficialAdmin = msg.senderRole == "ADMIN" || msg.senderRole == "REFEREE" || msg.senderRole == "SYSTEM"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (msg.isFromMe) Alignment.End else Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (msg.isFromMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            if (!msg.isFromMe) {
                // Sender Avatar
                if (msg.senderAvatar.isNotBlank()) {
                    AsyncImage(
                        model = msg.senderAvatar,
                        contentDescription = null,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.dp, if (isOfficialAdmin) CyberVolt else ArenaBorder, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isOfficialAdmin) CyberPrimary else ArenaSurfaceElevated)
                            .border(1.dp, if (isOfficialAdmin) CyberVolt else ArenaBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = msg.senderName.take(1).uppercase(),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier.widthIn(max = 280.dp),
                horizontalAlignment = if (msg.isFromMe) Alignment.End else Alignment.Start
            ) {
                // Sender Name + Role Badge + Timestamp
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (msg.isFromMe) "You" else msg.senderName,
                        color = if (isOfficialAdmin) CyberVolt else TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Role Badge
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = when (msg.senderRole) {
                            "ADMIN" -> CyberVolt.copy(alpha = 0.2f)
                            "REFEREE" -> NeonCyan.copy(alpha = 0.2f)
                            "SYSTEM" -> NeonRose.copy(alpha = 0.2f)
                            "PRO PLAYER" -> ImmersiveLilac.copy(alpha = 0.2f)
                            else -> ArenaSurfaceElevated
                        }
                    ) {
                        Text(
                            text = msg.senderRole,
                            color = when (msg.senderRole) {
                                "ADMIN" -> CyberVolt
                                "REFEREE" -> NeonCyan
                                "SYSTEM" -> NeonRose
                                "PRO PLAYER" -> ImmersiveLilac
                                else -> TextMuted
                            },
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }

                    Text(
                        text = msg.timestamp,
                        color = TextMuted,
                        fontSize = 9.sp
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Chat Bubble
                Box(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (msg.isFromMe) 12.dp else 2.dp,
                                bottomEnd = if (msg.isFromMe) 2.dp else 12.dp
                            )
                        )
                        .background(
                            if (msg.isFromMe) {
                                CyberPrimary
                            } else if (isOfficialAdmin) {
                                ArenaSurfaceElevated
                            } else {
                                ArenaSurfaceCard
                            }
                        )
                        .border(
                            1.dp,
                            if (msg.isFromMe) CyberPrimary else if (isOfficialAdmin) CyberVolt.copy(alpha = 0.4f) else ArenaBorder,
                            RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (msg.isFromMe) 12.dp else 2.dp,
                                bottomEnd = if (msg.isFromMe) 2.dp else 12.dp
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = msg.text,
                        color = if (msg.isFromMe) Color.White else TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
