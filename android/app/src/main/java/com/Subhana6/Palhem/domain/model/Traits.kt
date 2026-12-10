package com.Subhana6.Palhem.domain.model

enum class LeafColour { JADE, AMBER, CRIMSON }

enum class StemAngle { UPRIGHT, SLANTED, ARCHED }

enum class PitShape { ROUND, OVAL, POINTED }

data class TraitTriple(
    val leaf: LeafColour,
    val stem: StemAngle,
    val pit: PitShape
)

object TraitCatalog {
    val allTriples: List<TraitTriple> = LeafColour.values().flatMap { leaf ->
        StemAngle.values().flatMap { stem ->
            PitShape.values().map { pit -> TraitTriple(leaf, stem, pit) }
        }
    }
}
