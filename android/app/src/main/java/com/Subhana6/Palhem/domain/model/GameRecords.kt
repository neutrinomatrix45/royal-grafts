package com.Subhana6.Palhem.domain.model

data class GameSettings(
    val startingPlot: Int = 1,
    val autoStrike: Boolean = false,
    val highContrast: Boolean = false
)

data class LedgerRecord(
    val bestScore: Int = 0,
    val deepestPlot: Int = 0,
    val totalLinks: Int = 0,
    val bestStreak: Int = 0
)

enum class RoundOutcome { SEALS_SPENT, LANTERN_OUT }

data class RoundSummary(
    val outcome: RoundOutcome,
    val score: Int,
    val linksSealed: Int,
    val bestLine: Int,
    val plotIndex: Int,
    val seed: Long,
    val newRecord: Boolean
)
