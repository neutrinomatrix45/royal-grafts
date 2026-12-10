package com.Subhana6.Palhem.data.repository

import com.Subhana6.Palhem.data.local.PreferencesStore
import com.Subhana6.Palhem.domain.model.GameSettings
import com.Subhana6.Palhem.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val store: PreferencesStore) : SettingsRepository {

    override fun load(): GameSettings = GameSettings(
        startingPlot = store.readInt(PreferencesStore.KEY_STARTING_PLOT, 1),
        autoStrike = store.readBoolean(PreferencesStore.KEY_AUTO_STRIKE, false),
        highContrast = store.readBoolean(PreferencesStore.KEY_HIGH_CONTRAST, false)
    )

    override fun save(settings: GameSettings) {
        store.writeInt(PreferencesStore.KEY_STARTING_PLOT, settings.startingPlot)
        store.writeBoolean(PreferencesStore.KEY_AUTO_STRIKE, settings.autoStrike)
        store.writeBoolean(PreferencesStore.KEY_HIGH_CONTRAST, settings.highContrast)
    }
}
