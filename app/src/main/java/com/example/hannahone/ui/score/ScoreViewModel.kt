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
    val colorHex: Long // ARGB Long representation
)

data class ScoreUiState(
    val players: List<Player> = emptyList(),
    val showAddPlayerDialog: Boolean = false,
    val maxScore: Int? = null,
    val winnerPlayer: Player? = null,
    val showSettingsDialog: Boolean = false,
    val showTip: Boolean = false,
    val enableSound: Boolean = true,
    val enableVibration: Boolean = true
)

class ScoreViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ScoreUiState())
    val uiState: StateFlow<ScoreUiState> = _uiState.asStateFlow()

    // 25 premium vibrant colors matching the reference grid
    val availableColors = listOf(
        0xFF1565C0L, 0xFF03A9F4L, 0xFF64B5F6L, 0xFF5C6BC0L, 0xFFAB47BCL, // Row 1
        0xFFE53935L, 0xFFF4511EL, 0xFFFF9800L, 0xFFFFB74DL, 0xFFEF9A9AL, // Row 2
        0xFFE91E63L, 0xFF00796BL, 0xFF26A69AL, 0xFF8BC34AL, 0xFF81C784L, // Row 3
        0xFFFFEB3BL, 0xFFFFF59DL, 0xFFFFCC80L, 0xFF9E9E9EL, 0xFFB0BEC5L, // Row 4
        0xFF8D6E63L, 0xFF5D4037L, 0xFF000000L, 0xFF212121L, 0x00000001L  // Row 5 (25th is rainbow sentinel!)
    )

    fun openAddPlayerDialog() {
        _uiState.update { it.copy(showAddPlayerDialog = true) }
    }

    fun closeAddPlayerDialog() {
        _uiState.update { it.copy(showAddPlayerDialog = false) }
    }

    fun openSettingsDialog() {
        _uiState.update { it.copy(showSettingsDialog = true) }
    }

    fun closeSettingsDialog() {
        _uiState.update { it.copy(showSettingsDialog = false) }
    }

    fun setMaxScore(max: Int?) {
        _uiState.update { state ->
            val winner = max?.let { m ->
                state.players.firstOrNull { it.score >= m }
            }
            state.copy(maxScore = max, winnerPlayer = winner)
        }
    }

    fun dismissWinner() {
        _uiState.update { it.copy(winnerPlayer = null) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        _uiState.update { it.copy(enableSound = enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        _uiState.update { it.copy(enableVibration = enabled) }
    }

    fun dismissTip() {
        _uiState.update { it.copy(showTip = false) }
    }

    fun addPlayer(name: String, colorHex: Long) {
        if (name.isBlank()) return
        val newPlayer = Player(name = name, colorHex = colorHex)
        _uiState.update { state ->
            val updatedPlayers = state.players + newPlayer
            val winner = state.maxScore?.let { max ->
                updatedPlayers.firstOrNull { it.score >= max }
            }
            state.copy(
                players = updatedPlayers,
                showAddPlayerDialog = false,
                winnerPlayer = winner,
                showTip = if (state.players.isEmpty()) true else state.showTip
            )
        }
    }

    fun updatePlayer(playerId: String, name: String, colorHex: Long) {
        _uiState.update { state ->
            val updatedPlayers = state.players.map { player ->
                if (player.id == playerId) {
                    player.copy(name = name, colorHex = colorHex)
                } else {
                    player
                }
            }
            val winner = state.maxScore?.let { max ->
                updatedPlayers.firstOrNull { it.score >= max }
            }
            state.copy(players = updatedPlayers, winnerPlayer = winner)
        }
    }

    fun deletePlayer(playerId: String) {
        _uiState.update { state ->
            val updatedPlayers = state.players.filter { it.id != playerId }
            val winner = state.maxScore?.let { max ->
                updatedPlayers.firstOrNull { it.score >= max }
            }
            state.copy(
                players = updatedPlayers,
                winnerPlayer = winner,
                showTip = if (updatedPlayers.isEmpty()) false else state.showTip
            )
        }
    }

    fun incrementScore(playerId: String) {
        _uiState.update { state ->
            val updatedPlayers = state.players.map { player ->
                if (player.id == playerId) player.copy(score = player.score + 1) else player
            }
            val winner = state.maxScore?.let { max ->
                updatedPlayers.firstOrNull { it.score >= max }
            }
            state.copy(
                players = updatedPlayers,
                winnerPlayer = winner
            )
        }
    }

    fun decrementScore(playerId: String) {
        _uiState.update { state ->
            val updatedPlayers = state.players.map { player ->
                if (player.id == playerId) player.copy(score = maxOf(0, player.score - 1)) else player
            }
            val winner = state.maxScore?.let { max ->
                updatedPlayers.firstOrNull { it.score >= max }
            }
            state.copy(
                players = updatedPlayers,
                winnerPlayer = winner
            )
        }
    }

    fun resetScores() {
        _uiState.update { state ->
            state.copy(
                players = state.players.map { player -> player.copy(score = 0) },
                winnerPlayer = null
            )
        }
    }

    fun clearAllPlayers() {
        _uiState.update { state ->
            state.copy(
                players = emptyList(),
                winnerPlayer = null,
                showTip = false
            )
        }
    }
}
