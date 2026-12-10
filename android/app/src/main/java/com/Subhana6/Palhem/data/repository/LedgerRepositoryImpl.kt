package com.Subhana6.Palhem.data.repository

import com.Subhana6.Palhem.data.local.PreferencesStore
import com.Subhana6.Palhem.domain.model.LedgerRecord
import com.Subhana6.Palhem.domain.repository.LedgerRepository

class LedgerRepositoryImpl(private val store: PreferencesStore) : LedgerRepository {

    override fun load(): LedgerRecord = LedgerRecord(
        bestScore = store.readInt(PreferencesStore.KEY_BEST_SCORE, 0),
        deepestPlot = store.readInt(PreferencesStore.KEY_DEEPEST_PLOT, 0),
        totalLinks = store.readInt(PreferencesStore.KEY_TOTAL_LINKS, 0),
        bestStreak = store.readInt(PreferencesStore.KEY_BEST_STREAK, 0)
    )

    override fun save(record: LedgerRecord) {
        store.writeInt(PreferencesStore.KEY_BEST_SCORE, record.bestScore)
        store.writeInt(PreferencesStore.KEY_DEEPEST_PLOT, record.deepestPlot)
        store.writeInt(PreferencesStore.KEY_TOTAL_LINKS, record.totalLinks)
        store.writeInt(PreferencesStore.KEY_BEST_STREAK, record.bestStreak)
    }
}
