package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.GameEntity
import com.example.data.model.TournamentEntity
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TournamentListItem
import com.example.ui.viewmodel.TournamentViewModel

/**
 * Composable screen that observes a list of tournaments from [TournamentViewModel]
 * and displays them using a [LazyColumn] with styling for Title, Game, and Entry Fee,
 * complete with a horizontal row of category filter chips ('All', 'FPS', 'MOBA', 'Sports').
 */
@Composable
fun TournamentListScreen(
    viewModel: TournamentViewModel,
    modifier: Modifier = Modifier,
    onTournamentClick: (TournamentEntity) -> Unit = {}
) {
    // Observe filtered tournament items, raw lists, categories, loading state and selected filter state
    val filteredItems by viewModel.filteredTournamentItems.collectAsStateWithLifecycle()
    val allItems by viewModel.tournamentItems.collectAsStateWithLifecycle()
    val tournaments by viewModel.tournaments.collectAsStateWithLifecycle()
    val games by viewModel.games.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    TournamentListContent(
        tournamentItems = filteredItems,
        allTournamentItems = allItems,
        tournaments = tournaments,
        games = games,
        categories = viewModel.categories,
        selectedCategory = selectedCategory,
        isLoading = isLoading,
        onCategorySelected = { viewModel.selectCategory(it) },
        onTournamentClick = onTournamentClick,
        modifier = modifier
    )
}

/**
 * Stateless content composable displaying the filter chips and tournaments list.
 */
@Composable
fun TournamentListContent(
    tournamentItems: List<TournamentListItem>,
    allTournamentItems: List<TournamentListItem> = tournamentItems,
    tournaments: List<TournamentEntity> = emptyList(),
    games: List<GameEntity> = emptyList(),
    categories: List<String> = listOf("All", "FPS", "MOBA", "Sports"),
    selectedCategory: String = "All",
    isLoading: Boolean = false,
    onCategorySelected: (String) -> Unit = {},
    onTournamentClick: (TournamentEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val gameMap = remember(games) { games.associateBy { it.id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("tournament_list_screen")
    ) {
        // Screen Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyberPrimary.copy(alpha = 0.2f))
                    .border(1.dp, CyberPrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = CyberPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Active Tournaments",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${tournamentItems.size} ${if (selectedCategory == "All") "tournaments available" else "$selectedCategory events"}",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal Row of Game Category Filter Chips
        TournamentCategoryFilterRow(
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = onCategorySelected,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("category_filter_row")
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (isLoading) {
            // Visual feedback indicator while tournament data is fetching or processing
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tournament_loading_container"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("tournament_loading_indicator"),
                        color = CyberVolt,
                        strokeWidth = 3.5.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Loading tournaments...",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else if (tournamentItems.isEmpty() && tournaments.isEmpty()) {
            // Empty State
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("empty_tournaments_view"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (selectedCategory == "All") "No Tournaments Found" else "No $selectedCategory Tournaments",
                        color = TextSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (selectedCategory == "All") "Check back soon for new tournaments and cups." else "Try switching category filters to see more events.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tournament_lazy_column"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                if (tournamentItems.isNotEmpty()) {
                    items(
                        items = tournamentItems,
                        key = { it.id }
                    ) { item ->
                        TournamentItemCard(
                            title = item.title,
                            gameName = item.gameName,
                            entryFee = item.entryFee,
                            onClick = { onTournamentClick(item.rawTournament) },
                            modifier = Modifier.testTag("tournament_item_${item.id}")
                        )
                    }
                } else {
                    // Fallback filtering if raw tournament list is provided
                    val displayTourneys = if (selectedCategory == "All") {
                        tournaments
                    } else {
                        tournaments.filter { tourney ->
                            val game = gameMap[tourney.game_id]
                            val target = "${game?.name ?: ""} ${tourney.title}".lowercase()
                            when (selectedCategory.uppercase()) {
                                "MOBA" -> target.contains("moba") || target.contains("mlbb") || target.contains("mobile legends")
                                "SPORTS" -> target.contains("sport") || target.contains("efootball") || target.contains("fifa") || target.contains("pes")
                                "FPS" -> target.contains("free fire") || target.contains("pubg") || target.contains("fps") || target.contains("cod") || target.contains("valorant")
                                else -> true
                            }
                        }
                    }

                    items(
                        items = displayTourneys,
                        key = { it.id }
                    ) { tournament ->
                        val gameName = gameMap[tournament.game_id]?.name ?: "Free Fire"
                        val entryFee = when (tournament.entry_type.lowercase()) {
                            "free" -> "Free Entry"
                            "demo" -> "Free (Demo)"
                            else -> if (tournament.entry_type.startsWith("৳") || tournament.entry_type.startsWith("BDT")) {
                                tournament.entry_type
                            } else {
                                "৳ ${tournament.entry_type}"
                            }
                        }
                        TournamentItemCard(
                            title = tournament.title,
                            gameName = gameName,
                            entryFee = entryFee,
                            onClick = { onTournamentClick(tournament) },
                            modifier = Modifier.testTag("tournament_item_${tournament.id}")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Horizontal row of filter chips for game categories ('All', 'FPS', 'MOBA', 'Sports').
 */
@Composable
fun TournamentCategoryFilterRow(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(categories) { category ->
            val isSelected = category.equals(selectedCategory, ignoreCase = true)
            val icon = getCategoryIcon(category)

            CategoryFilterChip(
                category = category,
                icon = icon,
                isSelected = isSelected,
                onClick = { onCategorySelected(category) },
                modifier = Modifier.testTag("filter_chip_${category.lowercase()}")
            )
        }
    }
}

/**
 * Custom styled filter chip tailored for esports aesthetic.
 */
@Composable
fun CategoryFilterChip(
    category: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) CyberPrimary else ArenaSurfaceCard
    val contentColor = if (isSelected) Color.White else TextSecondary
    val borderColor = if (isSelected) CyberPrimary else ArenaBorder

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else NeonCyan,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = category,
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

private fun getCategoryIcon(category: String): ImageVector {
    return when (category.uppercase()) {
        "ALL" -> Icons.Default.FilterList
        "FPS" -> Icons.Default.TrackChanges
        "MOBA" -> Icons.Default.Gamepad
        "SPORTS" -> Icons.Default.Sports
        else -> Icons.Default.Category
    }
}

/**
 * Individual tournament item card with basic styling for Title, Game, and Entry Fee.
 */
@Composable
fun TournamentItemCard(
    title: String,
    gameName: String,
    entryFee: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Row: Game Name Badge & Entry Fee Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Game Name Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CyberPrimary.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("tournament_game"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = gameName,
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Entry Fee Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = NeonEmerald.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("tournament_entry_fee"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = NeonEmerald,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = entryFee,
                            color = NeonEmerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tournament Title
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("tournament_title")
            )
        }
    }
}
