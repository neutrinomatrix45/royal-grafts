package com.Subhana6.Palhem.domain.usecase

import com.Subhana6.Palhem.domain.model.StemAngle
import com.Subhana6.Palhem.domain.model.TraitTriple
import com.Subhana6.Palhem.domain.model.Variety

class InheritTraitsUseCase {

    operator fun invoke(first: Variety, second: Variety): TraitTriple {
        val leaf = if (first.traits.leaf.ordinal >= second.traits.leaf.ordinal) {
            first.traits.leaf
        } else {
            second.traits.leaf
        }
        val stem = if (first.traits.stem == second.traits.stem) {
            first.traits.stem
        } else {
            StemAngle.values().first { it != first.traits.stem && it != second.traits.stem }
        }
        val elder = if (first.vintage <= second.vintage) first else second
        return TraitTriple(leaf, stem, elder.traits.pit)
    }
}
