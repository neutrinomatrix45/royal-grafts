package com.Subhana6.Palhem.domain.usecase

import com.Subhana6.Palhem.domain.model.Seedling
import com.Subhana6.Palhem.domain.model.Variety
import com.Subhana6.Palhem.domain.model.VarietyPair

class SolvePlotUseCase(private val inheritTraits: InheritTraitsUseCase) {

    fun allPairs(varieties: List<Variety>): List<VarietyPair> {
        val pairs = mutableListOf<VarietyPair>()
        for (i in varieties.indices) {
            for (j in i + 1 until varieties.size) {
                pairs.add(VarietyPair.of(varieties[i].id, varieties[j].id))
            }
        }
        return pairs
    }

    fun varietyById(varieties: List<Variety>, id: Int): Variety =
        varieties.first { it.id == id }

    fun childOf(varieties: List<Variety>, pair: VarietyPair) =
        inheritTraits(varietyById(varieties, pair.low), varietyById(varieties, pair.high))

    fun matchingPairs(
        varieties: List<Variety>,
        pairs: List<VarietyPair>,
        seedling: Seedling
    ): List<VarietyPair> = pairs.filter { childOf(varieties, it) == seedling.traits }

    fun countAssignments(
        varieties: List<Variety>,
        seedlings: List<Seedling>,
        limit: Int
    ): Int = countAssignments(varieties, seedlings, emptyMap(), limit)

    fun countAssignments(
        varieties: List<Variety>,
        seedlings: List<Seedling>,
        fixed: Map<Int, VarietyPair>,
        limit: Int
    ): Int {
        val allIds = varieties.map { it.id }.toSet()
        val taken = fixed.values.toSet()
        val covered = mutableSetOf<Int>()
        taken.forEach { covered.add(it.low); covered.add(it.high) }
        if (taken.size != fixed.size) return 0

        val pairs = allPairs(varieties)
        val open = seedlings.filter { !fixed.containsKey(it.index) }
        if (open.isEmpty()) return if (covered.size == allIds.size) 1 else 0

        val options = open
            .map { seedling -> matchingPairs(varieties, pairs, seedling).filter { !taken.contains(it) } }
            .sortedBy { it.size }
        if (options.any { it.isEmpty() }) return 0

        var found = 0
        val used = mutableListOf<VarietyPair>()

        fun walk(depth: Int) {
            if (found >= limit) return
            val remaining = options.size - depth
            if (allIds.size - covered.size > 2 * remaining) return
            if (depth == options.size) {
                if (covered.size == allIds.size) found += 1
                return
            }
            for (candidate in options[depth]) {
                if (used.contains(candidate)) continue
                val addedLow = covered.add(candidate.low)
                val addedHigh = covered.add(candidate.high)
                used.add(candidate)
                walk(depth + 1)
                used.removeAt(used.size - 1)
                if (addedLow) covered.remove(candidate.low)
                if (addedHigh) covered.remove(candidate.high)
                if (found >= limit) return
            }
        }

        walk(0)
        return found
    }

    fun isConsistent(
        varieties: List<Variety>,
        seedlings: List<Seedling>,
        sealedLinks: Map<Int, VarietyPair>,
        seedlingIndex: Int,
        pair: VarietyPair
    ): Boolean {
        if (sealedLinks.containsKey(seedlingIndex)) return false
        if (sealedLinks.values.contains(pair)) return false
        val seedling = seedlings.firstOrNull { it.index == seedlingIndex } ?: return false
        if (childOf(varieties, pair) != seedling.traits) return false
        val extended = sealedLinks.toMutableMap()
        extended[seedlingIndex] = pair
        return countAssignments(varieties, seedlings, extended, 1) > 0
    }

    fun candidates(
        varieties: List<Variety>,
        seedlings: List<Seedling>,
        sealedLinks: Map<Int, VarietyPair>
    ): Map<Int, List<VarietyPair>> {
        val pairs = allPairs(varieties)
        val allIds = varieties.map { it.id }
        val taken = sealedLinks.values.toSet()
        val sealedCover = mutableSetOf<Int>()
        taken.forEach { sealedCover.add(it.low); sealedCover.add(it.high) }
        val open = seedlings.filter { !sealedLinks.containsKey(it.index) }
        if (open.isEmpty()) return emptyMap()

        val base = mutableMapOf<Int, List<VarietyPair>>()
        for (seedling in open) {
            base[seedling.index] = matchingPairs(varieties, pairs, seedling)
                .filter { !taken.contains(it) }
                .filter { candidate -> fitsCoverage(allIds, sealedCover, candidate, open.size - 1) }
        }
        return base
    }

    fun ruledOutVarieties(
        varieties: List<Variety>,
        options: List<VarietyPair>
    ): Set<Int> {
        val alive = mutableSetOf<Int>()
        options.forEach { alive.add(it.low); alive.add(it.high) }
        return varieties.map { it.id }.filter { !alive.contains(it) }.toSet()
    }

    private fun fitsCoverage(
        allIds: List<Int>,
        covered: Set<Int>,
        candidate: VarietyPair,
        remainingSeedlings: Int
    ): Boolean {
        val stillOpen = allIds.count { !covered.contains(it) && !candidate.contains(it) }
        return stillOpen <= 2 * remainingSeedlings
    }

}
