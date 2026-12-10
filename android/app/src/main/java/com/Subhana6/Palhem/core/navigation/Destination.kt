package com.Subhana6.Palhem.core.navigation

import com.Subhana6.Palhem.domain.model.RoundSummary

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data object Almanac : Screen

    data class Game(val session: Int) : Screen

    data class GameOver(val summary: RoundSummary) : Screen
}
