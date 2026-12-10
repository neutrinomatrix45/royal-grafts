package com.Subhana6.Palhem.data.sample

import com.Subhana6.Palhem.R
import com.Subhana6.Palhem.domain.model.LeafColour
import com.Subhana6.Palhem.domain.model.PitShape
import com.Subhana6.Palhem.domain.model.StemAngle
import com.Subhana6.Palhem.domain.model.TraitTriple
import com.Subhana6.Palhem.domain.model.Variety

object SampleData {

    val varietyPool: List<Variety> = listOf(
        Variety(0, R.string.variety_coronet_pear, 1702, TraitTriple(LeafColour.JADE, StemAngle.UPRIGHT, PitShape.OVAL)),
        Variety(1, R.string.variety_queens_damson, 1715, TraitTriple(LeafColour.CRIMSON, StemAngle.SLANTED, PitShape.ROUND)),
        Variety(2, R.string.variety_gilded_quince, 1728, TraitTriple(LeafColour.AMBER, StemAngle.ARCHED, PitShape.POINTED)),
        Variety(3, R.string.variety_velvet_medlar, 1741, TraitTriple(LeafColour.JADE, StemAngle.SLANTED, PitShape.ROUND)),
        Variety(4, R.string.variety_crimson_warden, 1757, TraitTriple(LeafColour.CRIMSON, StemAngle.UPRIGHT, PitShape.POINTED)),
        Variety(5, R.string.variety_orchard_sovereign, 1770, TraitTriple(LeafColour.AMBER, StemAngle.UPRIGHT, PitShape.OVAL)),
        Variety(6, R.string.variety_ivory_greengage, 1783, TraitTriple(LeafColour.JADE, StemAngle.ARCHED, PitShape.POINTED)),
        Variety(7, R.string.variety_regent_nectarine, 1796, TraitTriple(LeafColour.AMBER, StemAngle.SLANTED, PitShape.ROUND))
    )

    val almanacVarieties: List<Variety> = varietyPool.take(6)

    val almanacPair: Pair<Int, Int> = 0 to 2
}
