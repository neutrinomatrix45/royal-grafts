package com.Subhana6.Palhem.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Subhana6.Palhem.R
import com.Subhana6.Palhem.core.config.GameConfig
import com.Subhana6.Palhem.domain.model.GameSettings
import com.Subhana6.Palhem.domain.model.LedgerRecord
import com.Subhana6.Palhem.domain.model.Plot
import com.Subhana6.Palhem.domain.model.RoundOutcome
import com.Subhana6.Palhem.domain.model.RoundSummary
import com.Subhana6.Palhem.domain.model.VarietyPair
import com.Subhana6.Palhem.domain.repository.LedgerRepository
import com.Subhana6.Palhem.domain.repository.SettingsRepository
import com.Subhana6.Palhem.domain.usecase.GeneratePlotUseCase
import com.Subhana6.Palhem.domain.usecase.LedgerNote
import com.Subhana6.Palhem.domain.usecase.LedgerNoteKind
import com.Subhana6.Palhem.domain.usecase.RuledOutUseCase
import com.Subhana6.Palhem.domain.usecase.ScoreLinkUseCase
import com.Subhana6.Palhem.domain.usecase.SolvePlotUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val generatePlot: GeneratePlotUseCase,
    private val solvePlot: SolvePlotUseCase,
    private val ruledOut: RuledOutUseCase,
    private val scoreLink: ScoreLinkUseCase,
    private val ledgerRepository: LedgerRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val links = mutableMapOf<Int, VarietyPair>()
    private val struckBySeedling = mutableMapOf<Int, MutableSet<Int>>()

    private var settings: GameSettings = GameSettings()
    private var plot: Plot = EMPTY_PLOT
    private var candidates: Map<Int, List<VarietyPair>> = emptyMap()
    private var remainingMs: Long = GameConfig.ROUND_DURATION_MS
    private var score = 0
    private var streak = 0
    private var bestLine = 0
    private var linksSealed = 0
    private var sealsLeft = GameConfig.MAX_SEALS
    private var tokens = 0
    private var loop: Job? = null
    private var bannerJob: Job? = null

    init {
        settings = settingsRepository.load()
        startPlot(settings.startingPlot)
    }

    fun resume() {
        val current = _state.value
        if (current.finished || current.paused) return
        if (loop?.isActive == true) return
        loop = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.TICK_MS)
                remainingMs -= GameConfig.TICK_MS
                val seconds = ((remainingMs + 999L) / 1000L).toInt().coerceAtLeast(0)
                if (seconds != _state.value.secondsLeft) {
                    _state.update { it.copy(secondsLeft = seconds) }
                }
                if (remainingMs <= 0L) {
                    finish(RoundOutcome.LANTERN_OUT)
                    return@launch
                }
            }
        }
    }

    fun pause() {
        loop?.cancel()
        loop = null
    }

    fun openPause() {
        if (_state.value.finished) return
        pause()
        _state.update { it.copy(paused = true) }
    }

    fun closePause() {
        if (_state.value.finished) return
        _state.update { it.copy(paused = false) }
        resume()
    }

    fun selectSeedling(index: Int) {
        val current = _state.value
        if (current.busy || current.finished) return
        if (index !in current.seedlings.indices) return
        _state.update { it.copy(activeSeedling = index, selected = emptyList()) }
        publishStruck()
    }

    fun toggleStrikeMode() {
        val current = _state.value
        if (current.busy || current.finished) return
        _state.update { it.copy(strikeMode = !it.strikeMode) }
    }

    fun clearSelection() {
        val current = _state.value
        if (current.busy || current.finished) return
        _state.update { it.copy(selected = emptyList()) }
    }

    fun tapCrest(varietyId: Int) {
        val current = _state.value
        if (current.busy || current.paused || current.finished) return
        val active = current.activeSeedling
        if (current.strikeMode) {
            val marks = struckBySeedling.getOrPut(active) { mutableSetOf() }
            if (!marks.remove(varietyId)) marks.add(varietyId)
            publishStruck()
            return
        }
        if (struckBySeedling[active]?.contains(varietyId) == true) return
        if (current.seedlings.getOrNull(active)?.link != null) return
        val selection = current.selected.toMutableList()
        if (!selection.remove(varietyId)) {
            if (selection.size >= 2) selection.removeAt(0)
            selection.add(varietyId)
        }
        _state.update { it.copy(selected = selection) }
    }

    fun graft() {
        val current = _state.value
        if (!current.canGraft) return
        val active = current.activeSeedling
        val pair = VarietyPair.of(current.selected[0], current.selected[1])
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            val correct = solvePlot.isConsistent(
                plot.varieties,
                plot.seedlings,
                links,
                active,
                pair
            )
            if (correct) sealLink(active, pair) else rejectLink(active, pair)
            delay(GameConfig.RESOLVE_MS)
            _state.update { it.copy(busy = false, selected = emptyList()) }
            if (!correct) {
                if (sealsLeft <= 0) finish(RoundOutcome.SEALS_SPENT)
                return@launch
            }
            if (links.size >= plot.seedlings.size) completePlot()
        }
    }

    private fun startPlot(index: Int) {
        val safeIndex = index.coerceAtLeast(GameConfig.FIRST_PLOT)
        plot = generatePlot(safeIndex)
        links.clear()
        struckBySeedling.clear()
        candidates = solvePlot.candidates(plot.varieties, plot.seedlings, links)
        remainingMs = GameConfig.ROUND_DURATION_MS
        sealsLeft = GameConfig.MAX_SEALS
        streak = 0
        _state.update {
            it.copy(
                plotIndex = plot.index,
                seed = plot.seed,
                varieties = plot.varieties,
                seedlings = plot.seedlings.map { seedling ->
                    SeedlingUi(seedling.index, seedling.traits, null)
                },
                activeSeedling = 0,
                selected = emptyList(),
                struck = emptySet(),
                proven = emptySet(),
                strikeMode = false,
                sealsLeft = sealsLeft,
                score = score,
                streak = 0,
                bestLine = bestLine,
                multiplierTier = scoreLink.tier(0),
                linksSealed = linksSealed,
                secondsLeft = (GameConfig.ROUND_DURATION_MS / 1000L).toInt(),
                busy = false,
                highContrast = settings.highContrast,
                banner = null,
                columns = if (plot.varieties.size <= 6) 3 else 4
            )
        }
    }

    private fun sealLink(seedlingIndex: Int, pair: VarietyPair) {
        val before = candidates
        links[seedlingIndex] = pair
        candidates = solvePlot.candidates(plot.varieties, plot.seedlings, links)
        val notes = ruledOut(plot.varieties, before, candidates)
        score += scoreLink.points(streak)
        streak += 1
        if (streak > bestLine) bestLine = streak
        linksSealed += 1
        if (settings.autoStrike) applyAutoStrike()
        val nextOpen = plot.seedlings.firstOrNull { !links.containsKey(it.index) }?.index
            ?: seedlingIndex
        _state.update {
            it.copy(
                seedlings = it.seedlings.map { seedling ->
                    if (seedling.index == seedlingIndex) {
                        seedling.copy(link = pair)
                    } else {
                        seedling
                    }
                },
                activeSeedling = nextOpen,
                score = score,
                streak = streak,
                bestLine = bestLine,
                linksSealed = linksSealed,
                multiplierTier = scoreLink.tier(streak),
                proven = provenVarieties()
            )
        }
        publishStruck()
        showBanner(notes, seedlingIndex)
    }

    private fun rejectLink(seedlingIndex: Int, pair: VarietyPair) {
        sealsLeft -= 1
        streak = 0
        tokens += 1
        val traitsMatch = solvePlot.childOf(plot.varieties, pair) ==
            plot.seedlings[seedlingIndex].traits
        _state.update {
            it.copy(
                sealsLeft = sealsLeft.coerceAtLeast(0),
                streak = 0,
                multiplierTier = scoreLink.tier(0),
                shakeToken = tokens
            )
        }
        queueBanner(
            BannerUi(
                token = tokens,
                messageRes = if (traitsMatch) {
                    R.string.banner_reject_cover
                } else {
                    R.string.banner_reject_traits
                },
                varietyNameRes = null,
                seedlingIndex = null
            )
        )
    }

    private fun completePlot() {
        val bonus = GameConfig.PLOT_BONUS + _state.value.secondsLeft * GameConfig.SECOND_BONUS
        score += bonus
        tokens += 1
        _state.update { it.copy(score = score, ribbonToken = tokens) }
        queueBanner(
            BannerUi(
                token = tokens,
                messageRes = R.string.banner_plot_restored,
                varietyNameRes = null,
                seedlingIndex = null
            )
        )
        viewModelScope.launch {
            delay(GameConfig.RIBBON_MS)
            if (_state.value.finished) return@launch
            startPlot(plot.index + 1)
        }
    }

    private fun applyAutoStrike() {
        candidates.forEach { (seedlingIndex, options) ->
            val marks = struckBySeedling.getOrPut(seedlingIndex) { mutableSetOf() }
            marks.addAll(solvePlot.ruledOutVarieties(plot.varieties, options))
        }
    }

    private fun provenVarieties(): Set<Int> {
        val proven = mutableSetOf<Int>()
        links.values.forEach { proven.add(it.low); proven.add(it.high) }
        return proven
    }

    private fun publishStruck() {
        val active = _state.value.activeSeedling
        val marks = struckBySeedling[active]?.toSet() ?: emptySet()
        _state.update { it.copy(struck = marks) }
    }

    private fun showBanner(notes: List<LedgerNote>, seedlingIndex: Int) {
        tokens += 1
        val note = notes.firstOrNull()
        val banner = if (note == null) {
            BannerUi(
                token = tokens,
                messageRes = R.string.banner_sealed,
                varietyNameRes = null,
                seedlingIndex = seedlingIndex
            )
        } else {
            BannerUi(
                token = tokens,
                messageRes = if (note.kind == LedgerNoteKind.FORCED) {
                    R.string.banner_forced
                } else {
                    R.string.banner_rules_out
                },
                varietyNameRes = plot.varieties.firstOrNull { it.id == note.varietyId }?.nameRes,
                seedlingIndex = note.seedlingIndex
            )
        }
        queueBanner(banner)
    }

    private fun queueBanner(banner: BannerUi) {
        bannerJob?.cancel()
        _state.update { it.copy(banner = banner) }
        bannerJob = viewModelScope.launch {
            delay(GameConfig.BANNER_MS)
            _state.update { current ->
                if (current.banner?.token == banner.token) current.copy(banner = null) else current
            }
        }
    }

    private suspend fun finish(outcome: RoundOutcome) {
        if (_state.value.finished) return
        pause()
        bannerJob?.cancel()
        val record = ledgerRepository.load()
        val newRecord = score > record.bestScore
        ledgerRepository.save(
            LedgerRecord(
                bestScore = maxOf(record.bestScore, score),
                deepestPlot = maxOf(record.deepestPlot, plot.index),
                totalLinks = record.totalLinks + linksSealed,
                bestStreak = maxOf(record.bestStreak, bestLine)
            )
        )
        _state.update { it.copy(finished = true, banner = null) }
        _events.send(
            GameEvent.RoundOver(
                RoundSummary(
                    outcome = outcome,
                    score = score,
                    linksSealed = linksSealed,
                    bestLine = bestLine,
                    plotIndex = plot.index,
                    seed = plot.seed,
                    newRecord = newRecord
                )
            )
        )
    }

    override fun onCleared() {
        super.onCleared()
        pause()
    }

    private companion object {
        val EMPTY_PLOT = Plot(
            index = GameConfig.FIRST_PLOT,
            seed = 0L,
            varieties = emptyList(),
            seedlings = emptyList(),
            solution = emptyMap()
        )
    }
}
