package com.Subhana6.Palhem.core.di

import android.content.Context
import com.Subhana6.Palhem.core.config.GameConfig
import com.Subhana6.Palhem.data.local.PreferencesStore
import com.Subhana6.Palhem.data.repository.LedgerRepositoryImpl
import com.Subhana6.Palhem.data.repository.SettingsRepositoryImpl
import com.Subhana6.Palhem.data.sample.SampleData
import com.Subhana6.Palhem.domain.repository.LedgerRepository
import com.Subhana6.Palhem.domain.repository.SettingsRepository
import com.Subhana6.Palhem.domain.usecase.GeneratePlotUseCase
import com.Subhana6.Palhem.domain.usecase.InheritTraitsUseCase
import com.Subhana6.Palhem.domain.usecase.RuledOutUseCase
import com.Subhana6.Palhem.domain.usecase.ScoreLinkUseCase
import com.Subhana6.Palhem.domain.usecase.SolvePlotUseCase

object ServiceLocator {

    private var ledger: LedgerRepository? = null
    private var settings: SettingsRepository? = null

    val inheritTraits: InheritTraitsUseCase by lazy { InheritTraitsUseCase() }
    val solvePlot: SolvePlotUseCase by lazy { SolvePlotUseCase(inheritTraits) }
    val ruledOut: RuledOutUseCase by lazy { RuledOutUseCase(solvePlot) }
    val scoreLink: ScoreLinkUseCase by lazy {
        ScoreLinkUseCase(GameConfig.MULTIPLIERS, GameConfig.LINK_POINTS)
    }
    val generatePlot: GeneratePlotUseCase by lazy {
        GeneratePlotUseCase(
            SampleData.varietyPool,
            inheritTraits,
            solvePlot,
            GameConfig.MAX_GEN_ATTEMPTS
        )
    }

    fun init(context: Context) {
        if (ledger != null && settings != null) return
        val store = PreferencesStore(context.applicationContext)
        ledger = LedgerRepositoryImpl(store)
        settings = SettingsRepositoryImpl(store)
    }

    fun ledgerRepository(): LedgerRepository = ledger ?: error(NOT_READY)

    fun settingsRepository(): SettingsRepository = settings ?: error(NOT_READY)

    private const val NOT_READY = "ServiceLocator.init has not been called"
}
