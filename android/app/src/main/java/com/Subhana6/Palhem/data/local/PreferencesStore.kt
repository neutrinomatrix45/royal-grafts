package com.Subhana6.Palhem.data.local

import android.content.Context
import android.content.SharedPreferences

class PreferencesStore(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = preferences.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        preferences.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean =
        preferences.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        preferences.edit().putBoolean(key, value).apply()
    }

    companion object {
        private const val STORE_NAME = "royal_grafts_ledger"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_DEEPEST_PLOT = "deepest_plot"
        const val KEY_TOTAL_LINKS = "total_links"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_STARTING_PLOT = "starting_plot"
        const val KEY_AUTO_STRIKE = "auto_strike"
        const val KEY_HIGH_CONTRAST = "high_contrast"
    }
}
