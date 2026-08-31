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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameEntity
import com.example.data.model.ParticipantEntity
import com.example.data.model.TournamentCommentEntity
import com.example.data.model.TournamentEntity
import com.example.data.model.TournamentLikeEntity
import com.example.ui.components.TournamentCard
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TournamentsScreen(
    tournaments: List<TournamentEntity>,
    games: List<GameEntity>,
    userParticipations: List<ParticipantEntity>,
    likes: List<TournamentLikeEntity> = emptyList(),
    comments: List<TournamentCommentEntity> = emptyList(),
    currentUserId: String = "",
    selectedGameFilter: String?,
    selectedStatusFilter: String,
    selectedTypeFilter: String,
    searchQuery: String,
    isLoading: Boolean = false,
    onGameFilterSelected: (String?) -> Unit,
    onStatusFilterSelected: (String) -> Unit,
    onTypeFilterSelected: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onTournamentClick: (String) -> Unit,
    onJoinTournament: (TournamentEntity) -> Unit,
    onToggleLike: (String) -> Unit = {},
    onOpenComments: (TournamentEntity) -> Unit = {},
    onHostTournamentClick: () -> Unit,
    onRefresh: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val statuses = listOf(
        "all" to "All Status",
        "live" to "🔴 Live",
        "registration_open" to "🟢 Open",
        "upcoming" to "⏳ Upcoming",
        "completed" to "🏆 Ended"
    )

    val types = listOf(
        "all" to "All Modes",
        "solo" to "Solo (1v100)",
        "duo" to "Duo (2v2)",
        "squad" to "Squad (4v4)"
    )

    // Precalculate like counts & map
    val likeCountMap = remember(likes) {
        likes.groupingBy { it.tournament_id }.eachCount()
    }
    val userLikedSet = remember(likes, currentUserId) {
        likes.filter { it.user_id == currentUserId }.map { it.tournament_id }.toSet()
    }
    val commentCountMap = remember(comments) {
        comments.filter { it.status != "hidden" }.groupingBy { it.tournament_id }.eachCount()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("tournaments_screen"),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Section
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "COMMUNITY & ESPORTS",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = "Tournaments Feed",
                                color = TextPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ArenaSurfaceCard)
                                    .border(1.dp, ArenaBorder, RoundedCornerShape(12.dp))
                                    .testTag("refresh_tournaments_btn")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .testTag("tournaments_header_progress"),
                                        color = CyberVolt,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh Tournaments",
                                        tint = CyberVolt,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = onHostTournamentClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("host_tourney_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = CyberVolt,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Host",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                "Search by tournament title or format...",
                                color = TextMuted,
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = CyberVolt
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ArenaSurfaceCard,
                            unfocusedContainerColor = ArenaSurfaceCard,
                            focusedBorderColor = CyberPrimary,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tournaments_search_bar")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Game Filter Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            val isSelected = selectedGameFilter == null
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) CyberPrimary else ArenaSurfaceCard,
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) CyberVolt else ArenaBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onGameFilterSelected(null) }
                            ) {
                                Text(
                                    text = "All Games",
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }

                        items(games) { game ->
                            val isSelected = selectedGameFilter == game.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) CyberPrimary else ArenaSurfaceCard,
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) CyberVolt else ArenaBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onGameFilterSelected(game.id) }
                            ) {
                                Text(
                                    text = game.name,
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Type Mode Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(types) { (key, label) ->
                            val isSelected = selectedTypeFilter == key
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) ArenaSurfaceElevated else Color.Transparent,
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) NeonCyan else ArenaBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onTypeFilterSelected(key) }
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) NeonCyan else TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Status Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(statuses) { (key, label) ->
                            val isSelected = selectedStatusFilter == key
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) ArenaSurfaceElevated else Color.Transparent,
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) CyberVolt else ArenaBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onStatusFilterSelected(key) }
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) CyberVolt else TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Results count banner
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${tournaments.size} tournaments available",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(14.dp)
                                    .testTag("tournaments_sync_indicator"),
                                color = CyberVolt,
                                strokeWidth = 2.dp
                            )
                        }
                    }
                    Text(
                        text = "Timezone: Asia/Dhaka (BST) 🇧🇩",
                        color = CyberVolt,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Tournament Feed Items
            if (isLoading && tournaments.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp)
                            .testTag("tournaments_loading_card"),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("tournaments_progress_indicator"),
                                color = CyberVolt,
                                strokeWidth = 3.5.dp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Fetching Tournaments...",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Connecting to arena cloud servers...",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            } else if (tournaments.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Tournaments Found",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Try adjusting your filters or search keywords.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            } else {
                items(tournaments, key = { it.id }) { tournament ->
                    val game = games.find { it.id == tournament.game_id }
                    val isRegistered = userParticipations.any { it.tournament_id == tournament.id }
                    val likeCount = likeCountMap[tournament.id] ?: 0
                    val isLiked = userLikedSet.contains(tournament.id)
                    val commentCount = commentCountMap[tournament.id] ?: 0

                    TournamentCard(
                        tournament = tournament,
                        game = game,
                        isRegistered = isRegistered,
                        likeCount = likeCount,
                        isLiked = isLiked,
                        commentCount = commentCount,
                        onCardClick = { onTournamentClick(tournament.id) },
                        onJoinClick = { onJoinTournament(tournament) },
                        onLikeClick = { onToggleLike(tournament.id) },
                        onCommentClick = { onOpenComments(tournament) }
                    )
                }
            }
        }
    }
}
