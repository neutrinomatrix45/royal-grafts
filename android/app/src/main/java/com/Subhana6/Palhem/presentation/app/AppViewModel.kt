package com.Subhana6.Palhem.presentation.app

import androidx.lifecycle.ViewModel
import com.Subhana6.Palhem.core.navigation.Screen
import com.Subhana6.Palhem.domain.model.RoundSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = mutableListOf<Screen>()
    private var session = 0

    fun openMenuFromSplash() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun startGame() {
        session += 1
        backStack.add(_screen.value)
        _screen.value = Screen.Game(session)
    }

    fun replayGame() {
        session += 1
        _screen.value = Screen.Game(session)
    }

    fun openAlmanac() {
        backStack.add(_screen.value)
        _screen.value = Screen.Almanac
    }

    fun showResult(summary: RoundSummary) {
        _screen.value = Screen.GameOver(summary)
    }

    fun goMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }
}
