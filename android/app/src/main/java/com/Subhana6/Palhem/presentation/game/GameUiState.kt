package com.Subhana6.Palhem.presentation.game

import com.Subhana6.Palhem.core.config.GameConfig
import com.Subhana6.Palhem.domain.model.RoundSummary
import com.Subhana6.Palhem.domain.model.TraitTriple
import com.Subhana6.Palhem.domain.model.Variety
import com.Subhana6.Palhem.domain.model.VarietyPair

data class SeedlingUi(
    val index: Int,
    val traits: TraitTriple,
    val link: VarietyPair?
)

data class BannerUi(
    val token: Int,
    val messageRes: Int,
    val varietyNameRes: Int?,
    val seedlingIndex: Int?
)

data class GameUiState(
    val plotIndex: Int = GameConfig.FIRST_PLOT,
    val seed: Long = 0L,
    val varieties: List<Variety> = emptyList(),
    val seedlings: List<SeedlingUi> = emptyList(),
    val activeSeedling: Int = 0,
    val selected: List<Int> = emptyList(),
    val struck: Set<Int> = emptySet(),
    val proven: Set<Int> = emptySet(),
    val strikeMode: Boolean = false,
    val sealsLeft: Int = GameConfig.MAX_SEALS,
    val score: Int = 0,
    val streak: Int = 0,
    val bestLine: Int = 0,
    val multiplierTier: Int = 0,
    val linksSealed: Int = 0,
    val secondsLeft: Int = (GameConfig.ROUND_DURATION_MS / 1000L).toInt(),
    val busy: Boolean = false,
    val paused: Boolean = false,
    val finished: Boolean = false,
    val highContrast: Boolean = false,
    val banner: BannerUi? = null,
    val shakeToken: Int = 0,
    val ribbonToken: Int = 0,
    val columns: Int = 3
) {
    val sealedCount: Int
        get() = seedlings.count { it.link != null }

    val openCount: Int
        get() = seedlings.size - sealedCount

    val active: SeedlingUi?
        get() = seedlings.getOrNull(activeSeedling)

    val canGraft: Boolean
        get() = selected.size == 2 && !busy && !paused && !finished && active?.link == null
}

sealed interface GameEvent {
    data class RoundOver(val summary: RoundSummary) : GameEvent
}
