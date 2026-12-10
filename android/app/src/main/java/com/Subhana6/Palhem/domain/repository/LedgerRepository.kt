package com.Subhana6.Palhem.domain.repository

import com.Subhana6.Palhem.domain.model.LedgerRecord

interface LedgerRepository {
    fun load(): LedgerRecord
    fun save(record: LedgerRecord)
}
