package com.example.nammakathey1.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "badges")

class BadgeStore(private val context: Context) {

    private val EARNED_BADGES = stringSetPreferencesKey("earned_badges")

    val earnedBadgeIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[EARNED_BADGES] ?: emptySet()
    }

    suspend fun awardBadge(badgeId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[EARNED_BADGES] ?: emptySet()
            prefs[EARNED_BADGES] = current + badgeId
        }
    }
}
