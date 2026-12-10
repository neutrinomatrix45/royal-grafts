package com.Subhana6.Palhem.presentation.gameover

import androidx.lifecycle.ViewModel
import com.Subhana6.Palhem.domain.model.RoundSummary
import com.Subhana6.Palhem.domain.repository.LedgerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GameOverUiState(
    val summary: RoundSummary,
    val bestScore: Int = 0,
    val totalLinks: Int = 0,
    val bestStreak: Int = 0
)

class GameOverViewModel(
    summary: RoundSummary,
    private val ledgerRepository: LedgerRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState(summary))
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        val record = ledgerRepository.load()
        _state.update {
            it.copy(
                bestScore = record.bestScore,
                totalLinks = record.totalLinks,
                bestStreak = record.bestStreak
            )
        }
    }
}
