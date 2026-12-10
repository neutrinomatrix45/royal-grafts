package com.Subhana6.Palhem.domain.usecase

import kotlin.math.roundToInt

class ScoreLinkUseCase(
    private val multipliers: List<Float>,
    private val linkPoints: Int
) {

    fun tier(streak: Int): Int = streak.coerceIn(0, multipliers.size - 1)

    fun multiplier(streak: Int): Float = multipliers[tier(streak)]

    fun points(streak: Int): Int = (linkPoints * multiplier(streak)).roundToInt()
}
