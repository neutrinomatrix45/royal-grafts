package com.Subhana6.Palhem.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Subhana6.Palhem.core.di.AppViewModelFactory
import com.Subhana6.Palhem.core.navigation.Screen
import com.Subhana6.Palhem.core.theme.InkDeepest
import com.Subhana6.Palhem.presentation.almanac.AlmanacRoute
import com.Subhana6.Palhem.presentation.game.GameRoute
import com.Subhana6.Palhem.presentation.gameover.GameOverRoute
import com.Subhana6.Palhem.presentation.menu.MenuRoute
import com.Subhana6.Palhem.presentation.splash.SplashRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory())
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            (context as? Activity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkDeepest)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                when (targetState) {
                    is Screen.Game -> (
                        fadeIn(tween(durationMillis = 360)) +
                            slideInVertically(tween(durationMillis = 360)) { full -> full / 10 }
                        ) togetherWith fadeOut(tween(durationMillis = 240))

                    is Screen.GameOver -> (
                        fadeIn(tween(durationMillis = 420)) + scaleIn(initialScale = 0.96f)
                        ) togetherWith fadeOut(tween(durationMillis = 260))

                    else -> fadeIn(tween(durationMillis = 420)) togetherWith
                        fadeOut(tween(durationMillis = 300))
                }
            },
            label = "ledger_screen"
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashRoute(
                    onFinished = { appViewModel.openMenuFromSplash() }
                )

                is Screen.Menu -> MenuRoute(
                    onPlay = { appViewModel.startGame() },
                    onRules = { appViewModel.openAlmanac() }
                )

                is Screen.Game -> GameRoute(
                    session = current.session,
                    onGameOver = { summary -> appViewModel.showResult(summary) },
                    onRules = { appViewModel.openAlmanac() },
                    onMenu = { appViewModel.goMenu() }
                )

                is Screen.GameOver -> GameOverRoute(
                    summary = current.summary,
                    onPlayAgain = { appViewModel.replayGame() },
                    onMenu = { appViewModel.goMenu() }
                )

                is Screen.Almanac -> AlmanacRoute(
                    onBack = { appViewModel.back() }
                )
            }
        }
    }
}
