package com.Subhana6.Palhem.domain.usecase

import com.Subhana6.Palhem.domain.model.Plot
import com.Subhana6.Palhem.domain.model.Seedling
import com.Subhana6.Palhem.domain.model.TraitCatalog
import com.Subhana6.Palhem.domain.model.Variety
import com.Subhana6.Palhem.domain.model.VarietyPair
import kotlin.random.Random

class GeneratePlotUseCase(
    private val pool: List<Variety>,
    private val inheritTraits: InheritTraitsUseCase,
    private val solvePlot: SolvePlotUseCase,
    private val maxAttempts: Int
) {

    operator fun invoke(plotIndex: Int): Plot {
        val seedlingCount = seedlingCountFor(plotIndex)
        val varietyCount = minOf(seedlingCount + 2, pool.size)
        var relaxed: Plot? = null
        var unique: Plot? = null
        for (attempt in 1..maxAttempts) {
            val seed = plotIndex.toLong() * 7919L xor (attempt.toLong() * 104729L)
            val plot = build(plotIndex, seed, seedlingCount, varietyCount) ?: continue
            if (relaxed == null) relaxed = plot
            if (solvePlot.countAssignments(plot.varieties, plot.seedlings, 2) != 1) continue
            if (unique == null) unique = plot
            if (producesLedgerNote(plot)) return plot
        }
        return unique ?: relaxed ?: fallback(plotIndex, seedlingCount, varietyCount)
    }

    fun seedlingCountFor(plotIndex: Int): Int = when {
        plotIndex <= 1 -> 4
        plotIndex == 2 -> 5
        else -> 6
    }

    private fun build(
        plotIndex: Int,
        seed: Long,
        seedlingCount: Int,
        varietyCount: Int
    ): Plot? {
        val random = Random(seed)
        val names = pool.shuffled(random).take(varietyCount)
        val triples = TraitCatalog.allTriples.shuffled(random).take(varietyCount)
        val varieties = names.mapIndexed { index, source ->
            Variety(
                id = index,
                nameRes = source.nameRes,
                vintage = source.vintage,
                traits = triples[index]
            )
        }
        val available = solvePlot.allPairs(varieties).shuffled(random)
        val chosen = mutableListOf<VarietyPair>()
        val uncovered = varieties.map { it.id }.toMutableSet()

        while (chosen.size < seedlingCount && uncovered.isNotEmpty()) {
            val best = available.firstOrNull { pair ->
                !chosen.contains(pair) && newlyCovered(pair, uncovered) == 2
            } ?: available.firstOrNull { pair ->
                !chosen.contains(pair) && newlyCovered(pair, uncovered) == 1
            } ?: return null
            chosen.add(best)
            uncovered.remove(best.low)
            uncovered.remove(best.high)
        }
        if (uncovered.isNotEmpty()) return null
        while (chosen.size < seedlingCount) {
            val extra = available.firstOrNull { !chosen.contains(it) } ?: return null
            chosen.add(extra)
        }

        val ordered = chosen.shuffled(random)
        val seedlings = ordered.mapIndexed { index, pair ->
            Seedling(
                index = index,
                traits = inheritTraits(
                    solvePlot.varietyById(varieties, pair.low),
                    solvePlot.varietyById(varieties, pair.high)
                )
            )
        }
        val solution = ordered.mapIndexed { index, pair -> index to pair }.toMap()
        return Plot(plotIndex, seed, varieties, seedlings, solution)
    }

    private fun fallback(plotIndex: Int, seedlingCount: Int, varietyCount: Int): Plot {
        val varieties = pool.take(varietyCount).mapIndexed { index, source ->
            Variety(
                id = index,
                nameRes = source.nameRes,
                vintage = source.vintage,
                traits = TraitCatalog.allTriples[index * 3 % TraitCatalog.allTriples.size]
            )
        }
        val pairs = solvePlot.allPairs(varieties)
        val chosen = mutableListOf<VarietyPair>()
        val uncovered = varieties.map { it.id }.toMutableSet()
        for (pair in pairs) {
            if (chosen.size >= seedlingCount) break
            if (newlyCovered(pair, uncovered) == 2) {
                chosen.add(pair)
                uncovered.remove(pair.low)
                uncovered.remove(pair.high)
            }
        }
        for (pair in pairs) {
            if (chosen.size >= seedlingCount) break
            if (!chosen.contains(pair)) chosen.add(pair)
        }
        val seedlings = chosen.mapIndexed { index, pair ->
            Seedling(
                index = index,
                traits = inheritTraits(
                    solvePlot.varietyById(varieties, pair.low),
                    solvePlot.varietyById(varieties, pair.high)
                )
            )
        }
        val solution = chosen.mapIndexed { index, pair -> index to pair }.toMap()
        return Plot(plotIndex, 0L, varieties, seedlings, solution)
    }

    private fun producesLedgerNote(plot: Plot): Boolean {
        var links = mapOf<Int, VarietyPair>()
        var before = solvePlot.candidates(plot.varieties, plot.seedlings, links)
        for (seedling in plot.seedlings) {
            val pair = plot.solution[seedling.index] ?: return false
            links = links + (seedling.index to pair)
            val after = solvePlot.candidates(plot.varieties, plot.seedlings, links)
            for ((index, options) in after) {
                val previous = before[index] ?: continue
                if (options.size == 1 && previous.size > 1) return true
                val wasOut = solvePlot.ruledOutVarieties(plot.varieties, previous)
                val isOut = solvePlot.ruledOutVarieties(plot.varieties, options)
                if (isOut.any { !wasOut.contains(it) }) return true
            }
            before = after
        }
        return false
    }

    private fun newlyCovered(pair: VarietyPair, uncovered: Set<Int>): Int {
        var count = 0
        if (uncovered.contains(pair.low)) count += 1
        if (uncovered.contains(pair.high)) count += 1
        return count
    }
}
