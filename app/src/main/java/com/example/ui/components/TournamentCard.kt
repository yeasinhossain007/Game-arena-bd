package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.GameEntity
import com.example.data.model.TournamentEntity
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.ImmersiveLilac
import com.example.ui.theme.ImmersivePinkBadge
import com.example.ui.theme.ImmersivePurpleDark
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.DateTimeUtils
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TournamentCard(
    tournament: TournamentEntity,
    game: GameEntity?,
    isRegistered: Boolean,
    likeCount: Int = 0,
    isLiked: Boolean = false,
    commentCount: Int = 0,
    onCardClick: () -> Unit,
    onJoinClick: () -> Unit,
    onLikeClick: () -> Unit = {},
    onCommentClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Countdown state that ticks every second safely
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
        "full" -> NeonAmber
        "completed" -> TextSecondary
        else -> ArenaBorder
    }

    val statusLabel = when (tournament.status.lowercase()) {
        "live" -> "● LIVE"
        "registration_open" -> "OPEN FOR ENTRY"
        "upcoming" -> "UPCOMING"
        "full" -> "SLOTS FULL"
        "completed" -> "ENDED"
        else -> tournament.status.uppercase()
    }

    val totalSlots = tournament.max_players.coerceAtLeast(1)
    val remainingSlots = (totalSlots - tournament.joined_players).coerceAtLeast(0)
    val progress = (tournament.joined_players.toFloat() / totalSlots.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, ArenaBorder, RoundedCornerShape(22.dp))
            .testTag("tournament_card_${tournament.id}"),
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column {
            // 1. THUMBNAIL / BANNER HEADER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clickable { onCardClick() }
            ) {
                // Background Banner / Gradient Placeholder
                if (!tournament.banner_url.isNullOrBlank()) {
                    AsyncImage(
                        model = tournament.banner_url,
                        contentDescription = tournament.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Fallback Stylized Esports Banner Gradient
                    val gradientBrush = when (game?.slug?.lowercase()) {
                        "pubg-mobile" -> Brush.linearGradient(listOf(Color(0xFF8B4513), Color(0xFF1E1005), Color(0xFF0F0B1E)))
                        "free-fire" -> Brush.linearGradient(listOf(Color(0xFFE65100), Color(0xFF4A148C), Color(0xFF0D0B1E)))
                        "mobile-legends" -> Brush.linearGradient(listOf(Color(0xFF006064), Color(0xFF1A237E), Color(0xFF0F0B1E)))
                        "valorant" -> Brush.linearGradient(listOf(Color(0xFFB71C1C), Color(0xFF311B92), Color(0xFF0F0B1E)))
                        else -> Brush.linearGradient(listOf(Color(0xFF4A148C), Color(0xFF283593), Color(0xFF0D0B1E)))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(gradientBrush)
                    ) {
                        // Watermark Crest
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .size(130.dp)
                                .align(Alignment.CenterEnd)
                                .padding(end = 16.dp)
                        )
                    }
                }

                // Dark Vignette Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color.Transparent,
                                    ArenaSurfaceCard.copy(alpha = 0.95f)
                                )
                            )
                        )
                )

                // Top Floating Badges (Status & Entry Type)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Game & Format Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = (game?.name ?: "ESPORTS").uppercase(),
                                color = NeonCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = " • ${tournament.tournament_type.uppercase()}",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Live / Open Status Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.2f))
                            .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            color = statusColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Bottom Overlay: Live Countdown Pill
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF0F0B1E).copy(alpha = 0.85f))
                        .border(1.dp, ImmersiveLilac.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = if (countdown.isLive) ImmersivePinkBadge else CyberVolt,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${countdown.label}: ",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = countdown.formattedTime,
                            color = if (countdown.isLive) ImmersivePinkBadge else TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // 2. CARD CONTENT
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                // Title
                Text(
                    text = tournament.title,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { onCardClick() }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // DATE / DAY / TIME ROW (ASIA/DHAKA)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ArenaSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder.copy(alpha = 0.6f))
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
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = DateTimeUtils.formatDhakaDate(tournament.start_time),
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(ArenaBorder)
                        )

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "MATCH TIME (BST)",
                                color = TextMuted,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold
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

                Spacer(modifier = Modifier.height(12.dp))

                // PRIZE POOL & SLOTS CAPACITY
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Prize Info
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = NeonAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "PRIZE POOL",
                                color = TextMuted,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "৳ ${String.format(Locale.US, "%,.0f", tournament.prize_pool_demo)}",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Slots Info
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${tournament.joined_players} / ${tournament.max_players} Players",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (remainingSlots > 0) "$remainingSlots Slots Left" else "Tournament Full",
                            color = if (remainingSlots > 0) NeonCyan else NeonAmber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Capacity Progress Bar
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (progress >= 1f) NeonAmber else ImmersiveLilac,
                    trackColor = ArenaSurfaceElevated
                )

                Spacer(modifier = Modifier.height(12.dp))

                // PRIMARY ACTION BUTTONS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isRegistered) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NeonEmerald.copy(alpha = 0.15f))
                                .border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .clickable { onCardClick() }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "JOINED / VIEW ROOM",
                                    color = NeonEmerald,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (tournament.status == "registration_open" && remainingSlots > 0) {
                        Button(
                            onClick = onJoinClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("btn_join_${tournament.id}")
                        ) {
                            Text(
                                text = "JOIN TOURNAMENT",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = onCardClick,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ImmersiveLilac),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                        ) {
                            Text(
                                text = if (tournament.status == "live") "WATCH LIVE" else "VIEW DETAILS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Details Button
                    OutlinedButton(
                        onClick = onCardClick,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(38.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Text(
                            text = "DETAILS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // DIVIDER
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(ArenaBorder.copy(alpha = 0.6f))
                )

                Spacer(modifier = Modifier.height(6.dp))

                // 3. SOCIAL FOOTER: LIKE & COMMENT INTERACTION
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Like Toggle Action
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onLikeClick() }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val likeColor by animateColorAsState(
                            targetValue = if (isLiked) NeonRose else TextSecondary,
                            animationSpec = tween(durationMillis = 200),
                            label = "likeColor"
                        )
                        Icon(
                            imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like Tournament",
                            tint = likeColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$likeCount",
                            color = if (isLiked) NeonRose else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isLiked) FontWeight.Bold else FontWeight.Medium
                        )
                        Text(
                            text = " Likes",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }

                    // Comment Action
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onCommentClick() }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Tournament Comments",
                            tint = NeonCyan,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$commentCount",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = " Comments",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
