package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.GameEntity
import com.example.data.model.TournamentEntity
import com.example.data.repository.GameArenaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TournamentListItem(
    val id: String,
    val title: String,
    val gameName: String,
    val category: String = "FPS",
    val entryFee: String,
    val prizePool: Double,
    val joinedPlayers: Int,
    val maxPlayers: Int,
    val status: String,
    val rawTournament: TournamentEntity
)

class TournamentViewModel(
    private val repository: GameArenaRepository
) : ViewModel() {

    val categories: List<String> = listOf("All", "FPS", "MOBA", "Sports")

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Observes raw list of tournaments from the repository
    val tournaments: StateFlow<List<TournamentEntity>> = repository.getAllTournaments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val games: StateFlow<List<GameEntity>> = repository.getAllGames()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectCategory(category: String) {
        if (_selectedCategory.value != category) {
            _selectedCategory.value = category
            viewModelScope.launch {
                _isLoading.value = true
                kotlinx.coroutines.delay(200)
                _isLoading.value = false
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            kotlinx.coroutines.delay(500)
            _isLoading.value = false
        }
    }

    // Combined UI model resolving game names, categories, and formatted entry fees
    val tournamentItems: StateFlow<List<TournamentListItem>> = combine(
        tournaments,
        games
    ) { tourneyList, gameList ->
        val gameMap = gameList.associateBy { it.id }
        tourneyList.map { tourney ->
            val game = gameMap[tourney.game_id]
            val gameName = game?.name ?: "Free Fire"
            val category = resolveCategory(gameName, game?.slug ?: "", tourney.title)
            val feeFormatted = when (tourney.entry_type.lowercase()) {
                "free" -> "Free Entry"
                "demo" -> "Free (Demo)"
                else -> if (tourney.entry_type.startsWith("৳") || tourney.entry_type.startsWith("BDT")) {
                    tourney.entry_type
                } else {
                    "৳ ${tourney.entry_type}"
                }
            }
            TournamentListItem(
                id = tourney.id,
                title = tourney.title,
                gameName = gameName,
                category = category,
                entryFee = feeFormatted,
                prizePool = tourney.prize_pool_demo,
                joinedPlayers = tourney.joined_players,
                maxPlayers = tourney.max_players,
                status = tourney.status,
                rawTournament = tourney
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Filtered by selected category
    val filteredTournamentItems: StateFlow<List<TournamentListItem>> = combine(
        tournamentItems,
        _selectedCategory
    ) { items, category ->
        if (category == "All") {
            items
        } else {
            items.filter { it.category.equals(category, ignoreCase = true) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private fun resolveCategory(gameName: String, gameSlug: String, tourneyTitle: String): String {
        val target = "$gameName $gameSlug $tourneyTitle".lowercase()
        return when {
            target.contains("moba") || target.contains("mobile legends") || target.contains("mlbb") ||
            target.contains("dota") || target.contains("league") || target.contains("lol") ||
            target.contains("wild rift") || target.contains("honor of kings") -> "MOBA"

            target.contains("sports") || target.contains("efootball") || target.contains("fifa") ||
            target.contains("pes") || target.contains("fc") || target.contains("cricket") ||
            target.contains("football") || target.contains("nba") -> "Sports"

            else -> "FPS"
        }
    }
}

class TournamentViewModelFactory(
    private val repository: GameArenaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TournamentViewModel::class.java)) {
            return TournamentViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class $modelClass")
    }
}
