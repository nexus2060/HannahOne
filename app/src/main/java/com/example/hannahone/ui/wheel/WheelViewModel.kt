package com.example.hannahone.ui.wheel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

enum class CharSet {
    ENGLISH,
    THAI
}

data class WheelUiState(
    val charSet: CharSet = CharSet.ENGLISH,
    val activeLetters: List<String> = emptyList(),
    val eliminatedLetters: Set<String> = emptySet(),
    val selectedLetter: String? = null,
    val isSpinning: Boolean = false,
    val showResultPanel: Boolean = false,
    val targetRotationAngle: Float = 0f
)

class WheelViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(WheelUiState())
    val uiState: StateFlow<WheelUiState> = _uiState.asStateFlow()

    private val englishAlphabet = ('A'..'Z').map { it.toString() }
    private val thaiAlphabet = listOf(
        "ก", "ข", "ฃ", "ค", "ฅ", "ฆ", "ง", "จ", "ฉ", "ช", "ซ", "ฌ", "ญ",
        "ฎ", "ฏ", "ฐ", "ฑ", "ฒ", "ณ", "ด", "ต", "ถ", "ท", "ธ", "น", "บ",
        "ป", "ผ", "ฝ", "พ", "ฟ", "ภ", "ม", "ย", "ร", "ล", "ว", "ศ", "ษ",
        "ส", "ห", "ฬ", "อ", "ฮ"
    )

    init {
        resetWheel(CharSet.ENGLISH)
    }

    fun setCharSet(charSet: CharSet) {
        resetWheel(charSet)
    }

    fun spinWheel() {
        val state = _uiState.value
        if (state.isSpinning || state.activeLetters.isEmpty()) return

        _uiState.update { it.copy(isSpinning = true, selectedLetter = null, showResultPanel = false) }
        
        // Generate a new target rotation angle (5+ rotations + random offset)
        val extraRotations = 5 + Random.nextInt(5)
        val randomDegree = Random.nextFloat() * 360f
        val newTargetAngle = state.targetRotationAngle + (extraRotations * 360f) + randomDegree
        
        // Find a random index from active letters
        val randomIndex = Random.nextInt(state.activeLetters.size)
        val chosenLetter = state.activeLetters[randomIndex]

        _uiState.update { 
            it.copy(
                targetRotationAngle = newTargetAngle,
                selectedLetter = chosenLetter
            )
        }
    }

    fun finishSpinning() {
        _uiState.update { it.copy(isSpinning = false, showResultPanel = true) }
    }

    fun confirmRemoval() {
        val letter = _uiState.value.selectedLetter
        if (letter != null) {
            _uiState.update { state ->
                val newActive = state.activeLetters.filter { it != letter }
                val newEliminated = state.eliminatedLetters + letter
                state.copy(
                    activeLetters = newActive,
                    eliminatedLetters = newEliminated,
                    showResultPanel = false
                )
            }
        }
    }

    fun dismissResultPanel() {
        _uiState.update { it.copy(showResultPanel = false) }
    }

    fun resetWheel(charSet: CharSet = _uiState.value.charSet) {
        val baseLetters = when (charSet) {
            CharSet.ENGLISH -> englishAlphabet
            CharSet.THAI -> thaiAlphabet
        }
        _uiState.update {
            WheelUiState(
                charSet = charSet,
                activeLetters = baseLetters,
                eliminatedLetters = emptySet(),
                selectedLetter = null,
                isSpinning = false,
                showResultPanel = false,
                targetRotationAngle = 0f
            )
        }
    }
}
