package com.Subhana6.Palhem.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Subhana6.Palhem.domain.model.RoundOutcome
import com.Subhana6.Palhem.domain.model.RoundSummary
import com.Subhana6.Palhem.presentation.almanac.AlmanacViewModel
import com.Subhana6.Palhem.presentation.app.AppViewModel
import com.Subhana6.Palhem.presentation.game.GameViewModel
import com.Subhana6.Palhem.presentation.gameover.GameOverViewModel
import com.Subhana6.Palhem.presentation.menu.MenuViewModel
import com.Subhana6.Palhem.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val summary: RoundSummary? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) ->
                AppViewModel()

            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel()

            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(
                    ServiceLocator.ledgerRepository(),
                    ServiceLocator.settingsRepository()
                )

            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    ServiceLocator.generatePlot,
                    ServiceLocator.solvePlot,
                    ServiceLocator.ruledOut,
                    ServiceLocator.scoreLink,
                    ServiceLocator.ledgerRepository(),
                    ServiceLocator.settingsRepository()
                )

            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(
                    summary ?: EMPTY_SUMMARY,
                    ServiceLocator.ledgerRepository()
                )

            modelClass.isAssignableFrom(AlmanacViewModel::class.java) ->
                AlmanacViewModel(ServiceLocator.inheritTraits, ServiceLocator.solvePlot)

            else -> error(modelClass.name)
        }
        return created as T
    }

    private companion object {
        val EMPTY_SUMMARY = RoundSummary(
            outcome = RoundOutcome.LANTERN_OUT,
            score = 0,
            linksSealed = 0,
            bestLine = 0,
            plotIndex = 1,
            seed = 0L,
            newRecord = false
        )
    }
}
