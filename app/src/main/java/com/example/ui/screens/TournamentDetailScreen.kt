package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.File
import com.example.data.model.TournamentMediaEntity
import com.example.data.model.GameEntity
import com.example.data.model.ParticipantEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.ResultEntity
import com.example.data.model.TournamentCommentEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentLikeEntity
import com.example.data.model.TournamentBracketEntity
import com.example.data.model.MatchCheckInEntity
import com.example.ui.components.TournamentLobbyLiveChat
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceDark
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.ImmersiveLilac
import com.example.ui.theme.ImmersivePinkBadge
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRose
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusLive
import com.example.ui.theme.StatusOpen
import com.example.ui.theme.StatusUpcoming
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.DateTimeUtils
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TournamentDetailScreen(
    tournament: TournamentEntity?,
    game: GameEntity?,
    participants: List<ParticipantEntity>,
    results: List<ResultEntity>,
    allProfiles: List<ProfileEntity>,
    brackets: List<TournamentBracketEntity> = emptyList(),
    likes: List<TournamentLikeEntity> = emptyList(),
    comments: List<TournamentCommentEntity> = emptyList(),
    checkIns: List<MatchCheckInEntity> = emptyList(),
    mediaList: List<TournamentMediaEntity> = emptyList(),
    isAdmin: Boolean = false,
    currentUserId: String = "",
    isUserRegistered: Boolean,
    onBack: () -> Unit,
    onJoinClick: () -> Unit,
    onLeaveClick: () -> Unit,
    onSubmitScoreClick: () -> Unit,
    onCheckIn: (matchId: String, teamName: String) -> Unit = { _, _ -> },
    onToggleLike: (String) -> Unit = {},
    onAddComment: (tournamentId: String, text: String) -> Unit = { _, _ -> },
    onEditComment: (commentId: String, newText: String) -> Unit = { _, _ -> },
    onDeleteComment: (commentId: String) -> Unit = {},
    onAdminHideComment: (commentId: String) -> Unit = {},
    onPostMediaFromCamera: (bitmap: Bitmap, caption: String, mediaType: String, tag: String) -> Unit = { _, _, _, _ -> },
    onPostMediaFromUri: (uri: Uri, caption: String, mediaType: String, tag: String) -> Unit = { _, _, _, _ -> },
    onDeleteMedia: (mediaId: String) -> Unit = {},
    onLikeMedia: (mediaId: String) -> Unit = {},
    onTogglePinMedia: (mediaId: String, pinned: Boolean) -> Unit = { _, _ -> }
) {
    if (tournament == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ArenaDarkBg),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("tournament_detail_loading_indicator"),
                    color = CyberVolt,
                    strokeWidth = 3.5.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Loading tournament details...",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        }
        return
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val clipboardManager: ClipboardManager = LocalClipboardManager.current

    // Live countdown state
    var countdown by remember(tournament.start_time, tournament.status) {
        mutableStateOf(DateTimeUtils.calculateCountdown(tournament.start_time, tournament.status))
    }

    LaunchedEffect(tournament.start_time, tournament.status) {
        while (!countdown.isEnded) {
            delay(1000)
            countdown = DateTimeUtils.calculateCountdown(tournament.start_time, tournament.status)
        }
    }

    val statusColor = when (tournament.status.lowercase()) {
        "live" -> ImmersivePinkBadge
        "registration_open" -> NeonEmerald
        "upcoming" -> NeonCyan
        "completed" -> StatusCompleted
        else -> ArenaBorder
    }

    val progress = (tournament.joined_players.toFloat() / tournament.max_players.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)

    val isLiked = likes.any { it.tournament_id == tournament.id && it.user_id == currentUserId }
    val likeCount = likes.count { it.tournament_id == tournament.id }
    val tournamentComments = comments.filter { it.tournament_id == tournament.id }
    val profileMap = remember(allProfiles) { allProfiles.associateBy { it.id } }

    var newCommentInput by remember { mutableStateOf("") }
    var editingComment by remember { mutableStateOf<TournamentCommentEntity?>(null) }
    var editCommentText by remember { mutableStateOf("") }

    val context = LocalContext.current
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showPostMediaDialog by remember { mutableStateOf(false) }
    var postMediaCaption by remember { mutableStateOf("") }
    var postMediaType by remember { mutableStateOf("PHOTO") }
    var postMediaTag by remember { mutableStateOf("MATCH_ACTION") }
    var mediaTagFilter by remember { mutableStateOf("ALL") }
    var activeLightboxMedia by remember { mutableStateOf<TournamentMediaEntity?>(null) }
    var mediaToDelete by remember { mutableStateOf<TournamentMediaEntity?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            selectedImageUri = null
            postMediaCaption = ""
            postMediaType = "PHOTO"
            postMediaTag = "MATCH_ACTION"
            showPostMediaDialog = true
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Camera permission is required to capture match event photos", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            capturedBitmap = null
            postMediaCaption = ""
            postMediaType = "PHOTO"
            postMediaTag = "MATCH_ACTION"
            showPostMediaDialog = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
        ) {
            // Top Navigation Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ArenaSurfaceCard)
                            .border(1.dp, ArenaBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }

                    Text(
                        text = "Tournament Details",
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Like Button in Top App Bar
                    IconButton(
                        onClick = { onToggleLike(tournament.id) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ArenaSurfaceCard)
                            .border(1.dp, if (isLiked) NeonRose.copy(alpha = 0.5f) else ArenaBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like Tournament",
                            tint = if (isLiked) NeonRose else TextPrimary
                        )
                    }
                }
            }

            // Tournament Banner & Countdown Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    if (!tournament.banner_url.isNullOrBlank()) {
                        AsyncImage(
                            model = tournament.banner_url,
                            contentDescription = tournament.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        val bannerGradient = Brush.linearGradient(
                            listOf(Color(0xFF311B92), Color(0xFF1A237E), Color(0xFF0F0B1E))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(bannerGradient)
                        )
                    }

                    // Scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.3f),
                                        Color.Transparent,
                                        ArenaSurfaceCard.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )

                    // Badges
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${(game?.name ?: "ESPORTS").uppercase()} • ${tournament.tournament_type.uppercase()}",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(statusColor.copy(alpha = 0.25f))
                                .border(1.dp, statusColor, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = tournament.status.uppercase(),
                                color = statusColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Bottom Countdown Box
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 14.dp, bottom = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.8f))
                            .border(1.dp, ImmersiveLilac.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = if (countdown.isLive) ImmersivePinkBadge else CyberVolt,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${countdown.label}: ${countdown.formattedTime}",
                                color = if (countdown.isLive) ImmersivePinkBadge else TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Tournament Title & Key Stats Card
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, ArenaBorder, RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = tournament.title,
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 26.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Asia/Dhaka schedule block
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = ArenaSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder.copy(alpha = 0.5f))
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
                                        text = DateTimeUtils.formatDhakaDay(tournament.start_time),
                                        color = NeonCyan,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = DateTimeUtils.formatDhakaDate(tournament.start_time),
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "TIME (BST)",
                                        color = TextMuted,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = DateTimeUtils.formatDhakaTime(tournament.start_time),
                                        color = CyberVolt,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Stats Highlights Grid
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ArenaSurfaceElevated)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("PRIZE POOL", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "৳ ${String.format(Locale.US, "%,.0f", tournament.prize_pool_demo)}",
                                    color = NeonAmber,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Box(modifier = Modifier.width(1.dp).height(32.dp).background(ArenaBorder))

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("FORMAT", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = tournament.tournament_type.uppercase(),
                                    color = NeonCyan,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(modifier = Modifier.width(1.dp).height(32.dp).background(ArenaBorder))

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("LIKES", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "❤️ $likeCount",
                                    color = NeonRose,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Slots Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Registered: ${tournament.joined_players}/${tournament.max_players} Slots",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                color = if (progress >= 1f) NeonRose else NeonEmerald,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (progress >= 1f) NeonRose else NeonEmerald,
                            trackColor = ArenaSurfaceDark
                        )
                    }
                }
            }

            // Room Credentials Card & Match Check-In Station
            item {
                val isCheckedIn = checkIns.any { it.user_id == currentUserId }
                val hasRoomAccess = (isUserRegistered && isCheckedIn) || tournament.status == "live" || tournament.status == "completed"
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            1.dp,
                            if (tournament.status == "live") NeonRose else if (isCheckedIn) NeonEmerald else ArenaBorder,
                            RoundedCornerShape(16.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (tournament.status == "live") ArenaSurfaceElevated else ArenaSurfaceCard
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MeetingRoom,
                                    contentDescription = null,
                                    tint = if (tournament.status == "live") NeonRose else if (isCheckedIn) NeonEmerald else NeonCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Match Room & Security",
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (tournament.status == "live") {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(NeonRose)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("ROOM UNLOCKED", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            } else if (isCheckedIn) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(NeonEmerald.copy(alpha = 0.2f))
                                        .border(1.dp, NeonEmerald, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("✅ CHECKED IN", color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Match Check-in Callout if registered but not checked in yet
                        if (isUserRegistered && !isCheckedIn && tournament.status != "completed") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CyberVolt.copy(alpha = 0.1f))
                                    .border(1.dp, CyberVolt.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("⚡", fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Mandatory Match Check-In",
                                            color = CyberVolt,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Confirm player attendance to receive private Custom Room ID and slot allocation.",
                                        color = TextSecondary,
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            val myPart = participants.find { it.user_id == currentUserId }
                                            val teamOrPlayerName = myPart?.team_id ?: myPart?.game_player_id ?: "Player"
                                            onCheckIn(tournament.id, teamOrPlayerName)
                                        },
                                        modifier = Modifier.fillMaxWidth().height(38.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberVolt, contentColor = Color.Black),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Check In for Match Now", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        if (hasRoomAccess && !tournament.room_id.isNullOrBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ArenaDarkBg)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("CUSTOM ROOM ID", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = tournament.room_id ?: "ROOM#BD-9041",
                                        color = NeonCyan,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("ROOM PASSWORD", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = tournament.room_password ?: "ga888",
                                        color = NeonAmber,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val text = "Room ID: ${tournament.room_id}, Pass: ${tournament.room_password}"
                                        clipboardManager.setText(AnnotatedString(text))
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy Credentials",
                                        tint = NeonEmerald
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = if (!isUserRegistered) {
                                    "Join this tournament and complete match check-in to receive Room ID and Password 15 minutes before the match."
                                } else if (!isCheckedIn) {
                                    "Complete match check-in above to reveal Room ID and Password."
                                } else {
                                    "Checked in! Room ID and Password will be posted here automatically 15 minutes before match start."
                                },
                                color = TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Tab Navigation (Overview, Roster, Discussion, Standings, Media)
            item {
                Spacer(modifier = Modifier.height(14.dp))
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = ArenaDarkBg,
                    contentColor = ImmersiveLilac,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = ImmersiveLilac
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Rules", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Roster (${participants.size})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTabIndex == 2,
                        onClick = { selectedTabIndex = 2 },
                        text = { Text("Brackets 🏆", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTabIndex == 3,
                        onClick = { selectedTabIndex = 3 },
                        text = { Text("Lobby Chat 💬", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTabIndex == 4,
                        onClick = { selectedTabIndex = 4 },
                        text = { Text("Standings", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTabIndex == 5,
                        onClick = { selectedTabIndex = 5 },
                        text = { Text("📸 Media (${mediaList.size})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            // Tab Content
            when (selectedTabIndex) {
                0 -> {
                    // TAB 0: Overview & Rules
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Prize Distribution Table
                            Text(
                                text = "PRIZE DISTRIBUTION",
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    val total = tournament.prize_pool_demo
                                    listOf(
                                        Triple("🥇 1st Place (Champion)", "50%", total * 0.5),
                                        Triple("🥈 2nd Place (Runner Up)", "30%", total * 0.3),
                                        Triple("🥉 3rd Place", "15%", total * 0.15),
                                        Triple("🎖️ MVP / Top Fragger", "5%", total * 0.05)
                                    ).forEach { (pos, pct, amt) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(pos, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                            Text("৳ ${String.format(Locale.US, "%,.0f", amt)} ($pct)", color = NeonAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                        HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Tournament Rules
                            Text(
                                text = "TOURNAMENT RULES & FAIR PLAY",
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    val rulesList = if (tournament.rules.isNotBlank()) {
                                        tournament.rules.split("\n")
                                    } else {
                                        listOf(
                                            "1. No emulators or external third-party configs allowed.",
                                            "2. Players must join custom room within 10 minutes of credential release.",
                                            "3. Screenshots of the final result screen must be uploaded for verification.",
                                            "4. Unsportsmanlike conduct or toxic behavior in comments will result in match ban.",
                                            "5. Organizers' decisions are final in case of dispute."
                                        )
                                    }
                                    rulesList.forEach { rule ->
                                        if (rule.isNotBlank()) {
                                            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                                Icon(Icons.Default.Security, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(rule, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: Roster
                    if (participants.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No participants yet. Be the first to join!", color = TextSecondary)
                            }
                        }
                    } else {
                        itemsIndexed(participants) { index, p ->
                            val prof = profileMap[p.user_id]
                            val isTeamParticipant = !p.team_id.isNullOrBlank()
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("#${index + 1}", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            if (!prof?.avatar_url.isNullOrBlank()) {
                                                AsyncImage(
                                                    model = prof?.avatar_url,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(34.dp).clip(CircleShape),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier.size(34.dp).clip(CircleShape).background(if (isTeamParticipant) CyberVolt.copy(alpha = 0.2f) else CyberPrimary.copy(alpha = 0.2f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        if (isTeamParticipant) "🛡️" else (prof?.username ?: "P").take(1).uppercase(),
                                                        color = CyberVolt,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = if (isTeamParticipant) 16.sp else 13.sp
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                if (isTeamParticipant) {
                                                    Text(p.team_id ?: "Esports Team", color = CyberVolt, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                    Text("Leader: ${prof?.display_name ?: prof?.username ?: "Captain"}", color = TextSecondary, fontSize = 11.sp)
                                                } else {
                                                    Text(prof?.display_name ?: prof?.username ?: "Player", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                    Text(p.game_player_id ?: prof?.player_id ?: "Player", color = NeonCyan, fontSize = 11.sp)
                                                }
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(NeonEmerald.copy(alpha = 0.15f))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(if (isTeamParticipant) "SQUAD READY" else "CONFIRMED", color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    // Display detailed roster lineup if present in game_player_id
                                    if (isTeamParticipant && !p.game_player_id.isNullOrBlank() && p.game_player_id.contains("|")) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(ArenaSurfaceElevated)
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = p.game_player_id,
                                                color = TextMuted,
                                                fontSize = 10.5.sp,
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: Offline-Cached Tournament Brackets & Match Stages
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = NeonAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "PLAYOFF BRACKET",
                                        color = TextMuted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(NeonCyan.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text("⚡ OFFLINE CACHED", color = NeonCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    if (brackets.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Brackets Stage In Preparation",
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Playoff bracket matches will be generated and cached automatically once registrations close.",
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    } else {
                        val groupedRounds = brackets.groupBy { it.round_name }
                        groupedRounds.forEach { (roundName, matches) ->
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ArenaSurfaceElevated)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = roundName.uppercase(),
                                        color = NeonAmber,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                            }

                            items(matches) { match ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Match #${match.match_number} • ${match.map_name ?: "Arena Map"}",
                                                color = TextMuted,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            val statusBadgeColor = when (match.status.lowercase()) {
                                                "live" -> NeonRose
                                                "completed" -> NeonEmerald
                                                else -> NeonCyan
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(statusBadgeColor.copy(alpha = 0.2f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = match.status.uppercase(),
                                                    color = statusBadgeColor,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Team A vs Team B
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = match.team_a_name,
                                                        color = if (match.winner_name == match.team_a_name) NeonEmerald else TextPrimary,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (match.winner_name == match.team_a_name) FontWeight.ExtraBold else FontWeight.Medium
                                                    )
                                                    if (match.winner_name == match.team_a_name) {
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("🏆", fontSize = 11.sp)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = match.team_b_name,
                                                        color = if (match.winner_name == match.team_b_name) NeonEmerald else TextPrimary,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (match.winner_name == match.team_b_name) FontWeight.ExtraBold else FontWeight.Medium
                                                    )
                                                    if (match.winner_name == match.team_b_name) {
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("🏆", fontSize = 11.sp)
                                                    }
                                                }
                                            }

                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "${match.team_a_score}",
                                                    color = if (match.winner_name == match.team_a_name) NeonEmerald else NeonCyan,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "${match.team_b_score}",
                                                    color = if (match.winner_name == match.team_b_name) NeonEmerald else NeonCyan,
                                                    fontSize = 14.sp,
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

                3 -> {
                    // TAB 3: Global Tournament Lobby Chat & Live Support Dispatch
                    item {
                        TournamentLobbyLiveChat(
                            tournament = tournament,
                            currentProfile = profileMap[currentUserId],
                            existingComments = tournamentComments,
                            allProfiles = allProfiles,
                            onAddComment = onAddComment
                        )
                    }
                }

                4 -> {
                    // TAB 4: Standings & Results
                    if (results.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                                Text("Match in progress. Standings will appear after results verification.", color = TextSecondary, fontSize = 13.sp)
                            }
                        }
                    } else {
                        itemsIndexed(results) { idx, r ->
                            val prof = profileMap[r.user_id]
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("#${r.rank ?: (idx + 1)}", color = NeonAmber, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(prof?.display_name ?: prof?.username ?: "Player", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text(r.proof_note ?: "Status: ${r.result_status.uppercase()}", color = TextSecondary, fontSize = 11.sp)
                                        }
                                    }
                                    Text("${r.score} PTS", color = NeonCyan, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }

                5 -> {
                    // TAB 5: Tournament Media & Camera Highlights
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Section Header & Subtitle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = null,
                                            tint = NeonCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "MEDIA & HIGHLIGHT REELS",
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.sp
                                        )
                                    }
                                    Text(
                                        text = "Official match snaps, clutch moments & victory podiums",
                                        color = TextSecondary,
                                        fontSize = 11.5.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NeonCyan.copy(alpha = 0.15f))
                                        .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${mediaList.size} Items",
                                        color = NeonCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Admin Camera / Upload Station
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isAdmin) CyberVolt.copy(alpha = 0.4f) else ArenaBorder)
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
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(CyberVolt.copy(alpha = 0.15f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PhotoCamera,
                                                    contentDescription = null,
                                                    tint = CyberVolt,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = if (isAdmin) "Admin Camera Dispatch" else "Tournament Camera Lens",
                                                    color = TextPrimary,
                                                    fontSize = 13.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = if (isAdmin) "Snap live match photos or highlight reels" else "Referees and admins capture live match event photos",
                                                    color = TextSecondary,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }

                                        if (isAdmin) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(CyberVolt)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("ADMIN", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                val hasPermission = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.CAMERA
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (hasPermission) {
                                                    cameraLauncher.launch(null)
                                                } else {
                                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                                }
                                            },
                                            modifier = Modifier.weight(1f).height(44.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CyberVolt,
                                                contentColor = Color.Black
                                            )
                                        ) {
                                            Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Take Photo", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                galleryLauncher.launch("image/*")
                                            },
                                            modifier = Modifier.weight(1f).height(44.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                                        ) {
                                            Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Upload", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Tag Filter Chips
                            val tags = listOf(
                                "ALL" to "All",
                                "CLUTCH_MOMENT" to "🔥 Clutch",
                                "PODIUM" to "🏆 Podium",
                                "MATCH_ACTION" to "⚔️ Action",
                                "STAGE_EVENT" to "🎪 Stage",
                                "TROPHY_CEREMONY" to "🎖️ Trophy"
                            )
                            androidx.compose.foundation.lazy.LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(tags) { (tagKey, label) ->
                                    val isSelected = mediaTagFilter == tagKey
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { mediaTagFilter = tagKey },
                                        label = { Text(label, fontSize = 11.5.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NeonCyan.copy(alpha = 0.25f),
                                            selectedLabelColor = NeonCyan,
                                            containerColor = ArenaSurfaceCard,
                                            labelColor = TextSecondary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSelected,
                                            borderColor = if (isSelected) NeonCyan else ArenaBorder,
                                            selectedBorderColor = NeonCyan
                                        ),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    val filteredMedia = mediaList.filter {
                        if (mediaTagFilter == "ALL") true else it.tag.equals(mediaTagFilter, ignoreCase = true)
                    }

                    if (filteredMedia.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(NeonCyan.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoCamera,
                                            contentDescription = null,
                                            tint = NeonCyan,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = if (mediaTagFilter == "ALL") "No Tournament Media Yet" else "No Media in this Category",
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Admins and referees can capture live stage photos or match highlight reels using the camera above.",
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredMedia, key = { it.id }) { item ->
                            TournamentMediaCard(
                                media = item,
                                isAdmin = isAdmin,
                                onLike = { onLikeMedia(item.id) },
                                onDelete = { mediaToDelete = item },
                                onTogglePin = { onTogglePinMedia(item.id, !item.is_pinned) },
                                onOpenLightbox = { activeLightboxMedia = item }
                            )
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }

        // Bottom Sticky Action Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ArenaDarkBg.copy(alpha = 0.95f),
                            ArenaDarkBg
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            if (isUserRegistered) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onLeaveClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonRose),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonRose.copy(alpha = 0.5f))
                    ) {
                        Text("Leave Match", fontSize = 13.sp)
                    }

                    Button(
                        onClick = onSubmitScoreClick,
                        modifier = Modifier.weight(1.5f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonAmber,
                            contentColor = Color(0xFF452B00)
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Submit Score", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            } else if (tournament.status == "registration_open" && tournament.joined_players < tournament.max_players) {
                Button(
                    onClick = onJoinClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_detail_join_tournament"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ImmersiveLilac,
                        contentColor = com.example.ui.theme.ImmersivePurpleDark
                    )
                ) {
                    Icon(imageVector = Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Join Tournament (Free Entry)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ArenaSurfaceElevated)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (tournament.status == "completed") "Match Completed" else "Registration Closed",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Edit Comment Dialog
    if (editingComment != null) {
        AlertDialog(
            onDismissRequest = { editingComment = null },
            title = { Text("Edit Comment", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editCommentText,
                    onValueChange = { if (it.length <= 500) editCommentText = it },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ArenaSurfaceElevated,
                        unfocusedContainerColor = ArenaSurfaceElevated,
                        focusedBorderColor = CyberPrimary,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    maxLines = 4
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val comment = editingComment
                        if (comment != null && editCommentText.isNotBlank()) {
                            onEditComment(comment.id, editCommentText)
                            editingComment = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary)
                ) {
                    Text("Update", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingComment = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = ArenaSurfaceCard
        )
    }

    // Post Media Composer Dialog
    if (showPostMediaDialog && (capturedBitmap != null || selectedImageUri != null)) {
        AlertDialog(
            onDismissRequest = {
                showPostMediaDialog = false
                capturedBitmap = null
                selectedImageUri = null
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = CyberVolt,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Post Tournament Highlight", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    // Preview captured image
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ArenaSurfaceDark)
                            .border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (capturedBitmap != null) {
                            Image(
                                bitmap = capturedBitmap!!.asImageBitmap(),
                                contentDescription = "Camera Photo Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else if (selectedImageUri != null) {
                            AsyncImage(
                                model = selectedImageUri,
                                contentDescription = "Gallery Photo Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Media Type Selector
                    Text("MEDIA TYPE", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val types = listOf("PHOTO" to "📸 Photo", "HIGHLIGHT_REEL" to "🎬 Reel Clip")
                        types.forEach { (typeKey, typeLabel) ->
                            val isSelected = postMediaType == typeKey
                            OutlinedButton(
                                onClick = { postMediaType = typeKey },
                                modifier = Modifier.weight(1f).height(36.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) CyberVolt.copy(alpha = 0.2f) else ArenaSurfaceElevated,
                                    contentColor = if (isSelected) CyberVolt else TextSecondary
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) CyberVolt else ArenaBorder),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(typeLabel, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tag Selector
                    Text("CATEGORY TAG", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    val tagOptions = listOf(
                        "MATCH_ACTION" to "⚔️ Action",
                        "CLUTCH_MOMENT" to "🔥 Clutch",
                        "PODIUM" to "🏆 Podium",
                        "STAGE_EVENT" to "🎪 Stage",
                        "TROPHY_CEREMONY" to "🎖️ Trophy"
                    )
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(tagOptions) { (tagKey, tagLabel) ->
                            val isSelected = postMediaTag == tagKey
                            FilterChip(
                                selected = isSelected,
                                onClick = { postMediaTag = tagKey },
                                label = { Text(tagLabel, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberVolt.copy(alpha = 0.2f),
                                    selectedLabelColor = CyberVolt,
                                    containerColor = ArenaSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) CyberVolt else ArenaBorder,
                                    selectedBorderColor = CyberVolt
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Caption field
                    Text("CAPTION / DESCRIPTION", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = postMediaCaption,
                        onValueChange = { if (it.length <= 250) postMediaCaption = it },
                        placeholder = { Text("e.g. Dhaka Vipers winning the Round 3 squad clutch wipe!", color = TextMuted, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ArenaSurfaceElevated,
                            unfocusedContainerColor = ArenaSurfaceElevated,
                            focusedBorderColor = CyberVolt,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val bitmap = capturedBitmap
                        val uri = selectedImageUri
                        val caption = postMediaCaption.ifBlank { "Match Highlight Snap" }
                        if (bitmap != null) {
                            onPostMediaFromCamera(bitmap, caption, postMediaType, postMediaTag)
                        } else if (uri != null) {
                            onPostMediaFromUri(uri, caption, postMediaType, postMediaTag)
                        }
                        showPostMediaDialog = false
                        capturedBitmap = null
                        selectedImageUri = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberVolt, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Publish to Tournament", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPostMediaDialog = false
                        capturedBitmap = null
                        selectedImageUri = null
                    }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = ArenaSurfaceCard
        )
    }

    // Fullscreen Media Lightbox Dialog
    if (activeLightboxMedia != null) {
        val media = activeLightboxMedia!!
        AlertDialog(
            onDismissRequest = { activeLightboxMedia = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = media.caption.ifBlank { "Tournament Media" },
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { activeLightboxMedia = null }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        TournamentMediaImage(
                            mediaUrl = media.media_url,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Posted by ${media.uploader_name}", color = TextSecondary, fontSize = 11.5.sp)
                            Text(text = DateTimeUtils.formatTimeAgo(media.created_at), color = TextMuted, fontSize = 10.sp)
                        }
                        Button(
                            onClick = {
                                onLikeMedia(media.id)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRose.copy(alpha = 0.2f), contentColor = NeonRose),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${media.likes_count} Likes", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeLightboxMedia = null }) {
                    Text("Close", color = NeonCyan)
                }
            },
            containerColor = ArenaSurfaceCard
        )
    }

    // Delete Media Confirmation Dialog
    if (mediaToDelete != null) {
        val media = mediaToDelete!!
        AlertDialog(
            onDismissRequest = { mediaToDelete = null },
            title = { Text("Delete Media Highlight?", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text("Are you sure you want to remove this photo highlight from the tournament profile? This cannot be undone.", color = TextSecondary, fontSize = 13.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMedia(media.id)
                        mediaToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonRose)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mediaToDelete = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = ArenaSurfaceCard
        )
    }
}

@Composable
fun TournamentMediaCard(
    media: TournamentMediaEntity,
    isAdmin: Boolean,
    onLike: () -> Unit,
    onDelete: () -> Unit,
    onTogglePin: () -> Unit,
    onOpenLightbox: () -> Unit
) {
    val tagColor = when (media.tag.uppercase()) {
        "PODIUM", "TROPHY_CEREMONY" -> NeonAmber
        "CLUTCH_MOMENT" -> NeonRose
        "MATCH_ACTION" -> NeonCyan
        "STAGE_EVENT" -> NeonEmerald
        else -> ImmersiveLilac
    }

    val tagLabel = when (media.tag.uppercase()) {
        "PODIUM" -> "🏆 PODIUM"
        "TROPHY_CEREMONY" -> "🎖️ TROPHY"
        "CLUTCH_MOMENT" -> "🔥 CLUTCH"
        "MATCH_ACTION" -> "⚔️ ACTION"
        "STAGE_EVENT" -> "🎪 STAGE"
        else -> "📸 EVENT"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                1.dp,
                if (media.is_pinned) NeonAmber.copy(alpha = 0.6f) else ArenaBorder,
                RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            // Media Image Thumbnail / Banner with overlay badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clickable { onOpenLightbox() }
            ) {
                TournamentMediaImage(
                    mediaUrl = media.media_url,
                    modifier = Modifier.fillMaxSize()
                )

                // Top Gradient Scrim
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent)
                            )
                        )
                )

                // Top Badges Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(tagColor.copy(alpha = 0.9f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = tagLabel,
                                color = Color.Black,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        if (media.media_type == "HIGHLIGHT_REEL") {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonPurple.copy(alpha = 0.9f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "🎬 HIGHLIGHT",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    if (media.is_pinned) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonAmber)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("PINNED", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                // Expand / Fullscreen hint icon at bottom-right of image
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = "View Fullscreen",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Body info
            Column(modifier = Modifier.padding(14.dp)) {
                // Caption
                if (media.caption.isNotBlank()) {
                    Text(
                        text = media.caption,
                        color = TextPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Uploader metadata row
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
                                .background(NeonCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = media.uploader_name,
                                    color = TextPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified Admin",
                                    tint = CyberVolt,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = DateTimeUtils.formatTimeAgo(media.created_at),
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    // Action Controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Like Button
                        Button(
                            onClick = onLike,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonRose.copy(alpha = 0.15f),
                                contentColor = NeonRose
                            ),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${media.likes_count}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        if (isAdmin) {
                            // Pin Toggle
                            IconButton(
                                onClick = onTogglePin,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = "Pin Media",
                                    tint = if (media.is_pinned) NeonAmber else TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Delete Media
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Media",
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
}

@Composable
fun TournamentMediaImage(
    mediaUrl: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val imageModel: Any = remember(mediaUrl) {
        when {
            mediaUrl.startsWith("/") -> File(mediaUrl)
            mediaUrl == "freefire_logo" -> com.example.R.drawable.tournament_banner_1786987024806
            mediaUrl == "pubg_logo" -> com.example.R.drawable.hero_banner_1786987008659
            mediaUrl == "mlbb_logo" -> com.example.R.drawable.shop_gaming_gear_1787047283812
            mediaUrl.startsWith("http") -> mediaUrl
            else -> {
                val resId = context.resources.getIdentifier(mediaUrl, "drawable", context.packageName)
                if (resId != 0) resId else com.example.R.drawable.tournament_banner_1786987024806
            }
        }
    }

    AsyncImage(
        model = imageModel,
        contentDescription = "Tournament Match Media",
        modifier = modifier,
        contentScale = contentScale
    )
}
