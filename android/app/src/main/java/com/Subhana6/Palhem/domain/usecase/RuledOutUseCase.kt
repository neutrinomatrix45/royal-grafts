package com.Subhana6.Palhem.domain.usecase

import com.Subhana6.Palhem.domain.model.Variety
import com.Subhana6.Palhem.domain.model.VarietyPair

enum class LedgerNoteKind { RULED_OUT, FORCED }

data class LedgerNote(
    val kind: LedgerNoteKind,
    val varietyId: Int,
    val seedlingIndex: Int
)

class RuledOutUseCase(private val solvePlot: SolvePlotUseCase) {

    operator fun invoke(
        varieties: List<Variety>,
        before: Map<Int, List<VarietyPair>>,
        after: Map<Int, List<VarietyPair>>
    ): List<LedgerNote> {
        val notes = mutableListOf<LedgerNote>()
        for ((seedlingIndex, options) in after) {
            val previous = before[seedlingIndex] ?: continue
            if (options.size == 1 && previous.size > 1) {
                notes.add(LedgerNote(LedgerNoteKind.FORCED, options[0].low, seedlingIndex))
                continue
            }
            val wasOut = solvePlot.ruledOutVarieties(varieties, previous)
            val isOut = solvePlot.ruledOutVarieties(varieties, options)
            val fresh = isOut.filter { !wasOut.contains(it) }.minOrNull() ?: continue
            notes.add(LedgerNote(LedgerNoteKind.RULED_OUT, fresh, seedlingIndex))
        }
        return notes
    }
}
