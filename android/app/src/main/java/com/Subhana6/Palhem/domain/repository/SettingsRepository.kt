package com.Subhana6.Palhem.domain.repository

import com.Subhana6.Palhem.domain.model.GameSettings

interface SettingsRepository {
    fun load(): GameSettings
    fun save(settings: GameSettings)
}
