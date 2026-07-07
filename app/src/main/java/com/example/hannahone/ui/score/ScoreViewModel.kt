package com.example.hannahone.ui.score

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val score: Int = 0,
    val colorHex: Long // ARGB Long representation (e.g. 0xFFFFD1DC)
)

data class ScoreUiState(
    val players: List<Player> = emptyList(),
    val showAddPlayerDialog: Boolean = false
)

class ScoreViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ScoreUiState())
    val uiState: StateFlow<ScoreUiState> = _uiState.asStateFlow()

    // Predefined premium colors for player theme selection
    val availableColors = listOf(
        0xFFFADBD8, // Soft Coral
        0xFFD4EFDF, // Soft Mint Green
        0xFFD6EAF8, // Soft Ocean Blue
        0xFFFCF3CF, // Soft Pastel Yellow
        0xFFEBDEF0, // Soft Lavender
        0xFFE5E7E9  // Soft Warm Grey
    )

    fun openAddPlayerDialog() {
        _uiState.update { it.copy(showAddPlayerDialog = true) }
    }

    fun closeAddPlayerDialog() {
        _uiState.update { it.copy(showAddPlayerDialog = false) }
    }

    fun addPlayer(name: String, colorHex: Long) {
        if (name.isBlank()) return
        val newPlayer = Player(name = name, colorHex = colorHex)
        _uiState.update { state ->
            state.copy(
                players = state.players + newPlayer,
                showAddPlayerDialog = false
            )
        }
    }

    fun incrementScore(playerId: String) {
        _uiState.update { state ->
            state.copy(
                players = state.players.map { player ->
                    if (player.id == playerId) player.copy(score = player.score + 1) else player
                }
            )
        }
    }

    fun decrementScore(playerId: String) {
        _uiState.update { state ->
            state.copy(
                players = state.players.map { player ->
                    if (player.id == playerId) player.copy(score = player.score - 1) else player
                }
            )
        }
    }

    fun resetScores() {
        _uiState.update { state ->
            state.copy(
                players = state.players.map { player -> player.copy(score = 0) }
            )
        }
    }

    fun clearAllPlayers() {
        _uiState.update { state ->
            state.copy(players = emptyList())
        }
    }
}
