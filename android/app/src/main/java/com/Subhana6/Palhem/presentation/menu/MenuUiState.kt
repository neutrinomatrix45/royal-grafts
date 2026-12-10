package com.Subhana6.Palhem.presentation.menu

import com.Subhana6.Palhem.domain.model.GameSettings

data class MenuUiState(
    val bestScore: Int = 0,
    val deepestPlot: Int = 0,
    val totalLinks: Int = 0,
    val settings: GameSettings = GameSettings(),
    val settingsOpen: Boolean = false
) {
    val hasLedger: Boolean
        get() = bestScore > 0 && deepestPlot > 0
}
