package com.arsene.stockcaisse.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings_prefs")

class SettingsDataStore(private val context: Context) {

    companion object {
        val TAUX_KEY = doublePreferencesKey("taux_change_usd_fc")
        const val DEFAULT_TAUX = 2850.0
    }

    val tauxFlow: Flow<Double> = context.dataStore.data.map { preferences ->
        preferences[TAUX_KEY] ?: DEFAULT_TAUX
    }

    suspend fun saveTaux(taux: Double) {
        context.dataStore.edit { preferences ->
            preferences[TAUX_KEY] = taux
        }
    }
}
