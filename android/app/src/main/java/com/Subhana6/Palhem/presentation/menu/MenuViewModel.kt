package com.Subhana6.Palhem.presentation.menu

import androidx.lifecycle.ViewModel
import com.Subhana6.Palhem.core.config.GameConfig
import com.Subhana6.Palhem.domain.repository.LedgerRepository
import com.Subhana6.Palhem.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val ledgerRepository: LedgerRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val record = ledgerRepository.load()
        val settings = settingsRepository.load()
        _state.update {
            it.copy(
                bestScore = record.bestScore,
                deepestPlot = record.deepestPlot,
                totalLinks = record.totalLinks,
                settings = settings
            )
        }
    }

    fun openSettings() {
        _state.update { it.copy(settingsOpen = true) }
    }

    fun dismissSettings() {
        _state.update { it.copy(settingsOpen = false) }
    }

    fun selectStartingPlot(plot: Int) {
        val clamped = plot.coerceIn(GameConfig.FIRST_PLOT, GameConfig.LAST_START_PLOT)
        _state.update { it.copy(settings = it.settings.copy(startingPlot = clamped)) }
    }

    fun setAutoStrike(enabled: Boolean) {
        _state.update { it.copy(settings = it.settings.copy(autoStrike = enabled)) }
    }

    fun setHighContrast(enabled: Boolean) {
        _state.update { it.copy(settings = it.settings.copy(highContrast = enabled)) }
    }

    fun saveSettings() {
        settingsRepository.save(_state.value.settings)
        _state.update { it.copy(settingsOpen = false) }
    }
}
