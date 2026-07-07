package com.example.hannahone.ui.main

import com.example.hannahone.ui.wheel.CharSet
import com.example.hannahone.ui.wheel.WheelViewModel
import com.example.hannahone.ui.score.ScoreViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MainScreenViewModelTest {

    @Test
    fun wheelViewModel_initialState_isEnglishAndNotSpinning() {
        val viewModel = WheelViewModel()
        val state = viewModel.uiState.value
        assertEquals(CharSet.ENGLISH, state.charSet)
        assertEquals(26, state.activeLetters.size)
        assertTrue(state.eliminatedLetters.isEmpty())
        assertNull(state.selectedLetter)
        assertFalse(state.isSpinning)
    }

    @Test
    fun wheelViewModel_setCharSetToThai_updatesLetters() {
        val viewModel = WheelViewModel()
        viewModel.setCharSet(CharSet.THAI)
        val state = viewModel.uiState.value
        assertEquals(CharSet.THAI, state.charSet)
        assertEquals(44, state.activeLetters.size)
    }

    @Test
    fun wheelViewModel_spinWheel_startsSpinning() {
        val viewModel = WheelViewModel()
        viewModel.spinWheel()
        val state = viewModel.uiState.value
        assertTrue(state.isSpinning)
        assertNotNull(state.selectedLetter)
    }

    @Test
    fun wheelViewModel_eliminateLetter_removesFromActivePool() {
        val viewModel = WheelViewModel()
        // Spin and complete spin
        viewModel.spinWheel()
        val selected = viewModel.uiState.value.selectedLetter
        assertNotNull(selected)
        viewModel.finishSpinning()
        
        // Confirm removal
        viewModel.confirmRemoval()
        val state = viewModel.uiState.value
        assertFalse(state.activeLetters.contains(selected))
        assertTrue(state.eliminatedLetters.contains(selected))
        assertFalse(state.showResultPanel)
    }

    @Test
    fun scoreboardViewModel_addPlayer_updatesList() {
        val viewModel = ScoreViewModel()
        assertTrue(viewModel.uiState.value.players.isEmpty())
        
        val color = viewModel.availableColors.first()
        viewModel.addPlayer("Alice", color)
        
        val state = viewModel.uiState.value
        assertEquals(1, state.players.size)
        assertEquals("Alice", state.players.first().name)
        assertEquals(0, state.players.first().score)
        assertEquals(color, state.players.first().colorHex)
    }

    @Test
    fun scoreboardViewModel_incrementDecrementScore_updatesScore() {
        val viewModel = ScoreViewModel()
        viewModel.addPlayer("Alice", viewModel.availableColors.first())
        val player = viewModel.uiState.value.players.first()
        
        viewModel.incrementScore(player.id)
        assertEquals(1, viewModel.uiState.value.players.first().score)
        
        viewModel.decrementScore(player.id)
        assertEquals(0, viewModel.uiState.value.players.first().score)
    }

    @Test
    fun scoreboardViewModel_resetScores_zerosAllScores() {
        val viewModel = ScoreViewModel()
        viewModel.addPlayer("Alice", viewModel.availableColors.first())
        viewModel.addPlayer("Bob", viewModel.availableColors.first())
        
        viewModel.incrementScore(viewModel.uiState.value.players[0].id)
        viewModel.incrementScore(viewModel.uiState.value.players[1].id)
        
        viewModel.resetScores()
        assertEquals(0, viewModel.uiState.value.players[0].score)
        assertEquals(0, viewModel.uiState.value.players[1].score)
    }

    @Test
    fun scoreboardViewModel_showTip_logic() {
        val viewModel = ScoreViewModel()
        // 1. Initially false
        assertFalse(viewModel.uiState.value.showTip)

        // 2. Add first player -> showTip becomes true
        viewModel.addPlayer("Alice", viewModel.availableColors.first())
        assertTrue(viewModel.uiState.value.showTip)

        // 3. Add second player -> showTip remains true
        viewModel.addPlayer("Bob", viewModel.availableColors.first())
        assertTrue(viewModel.uiState.value.showTip)

        // 4. Dismiss tip -> showTip becomes false
        viewModel.dismissTip()
        assertFalse(viewModel.uiState.value.showTip)

        // 5. Reset scores -> showTip remains false
        viewModel.resetScores()
        assertFalse(viewModel.uiState.value.showTip)

        // 6. Delete Bob (Alice remains) -> showTip remains false
        val bobId = viewModel.uiState.value.players.first { it.name == "Bob" }.id
        viewModel.deletePlayer(bobId)
        assertFalse(viewModel.uiState.value.showTip)

        // 7. Delete Alice (no players left) -> showTip becomes false
        val aliceId = viewModel.uiState.value.players.first { it.name == "Alice" }.id
        viewModel.deletePlayer(aliceId)
        assertFalse(viewModel.uiState.value.showTip)

        // 8. Add player again (when empty) -> showTip becomes true
        viewModel.addPlayer("Charlie", viewModel.availableColors.first())
        assertTrue(viewModel.uiState.value.showTip)

        // 9. Clear all players -> showTip becomes false
        viewModel.clearAllPlayers()
        assertFalse(viewModel.uiState.value.showTip)
    }
}
