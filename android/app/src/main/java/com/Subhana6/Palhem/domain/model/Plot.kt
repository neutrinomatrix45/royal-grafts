package com.Subhana6.Palhem.domain.model

data class Variety(
    val id: Int,
    val nameRes: Int,
    val vintage: Int,
    val traits: TraitTriple
)

data class VarietyPair(val low: Int, val high: Int) {

    fun contains(id: Int): Boolean = low == id || high == id

    companion object {
        fun of(a: Int, b: Int): VarietyPair =
            if (a <= b) VarietyPair(a, b) else VarietyPair(b, a)
    }
}

data class Seedling(
    val index: Int,
    val traits: TraitTriple
)

data class Plot(
    val index: Int,
    val seed: Long,
    val varieties: List<Variety>,
    val seedlings: List<Seedling>,
    val solution: Map<Int, VarietyPair>
)
