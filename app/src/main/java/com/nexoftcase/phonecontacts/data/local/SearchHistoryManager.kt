// data/local/SearchHistoryManager.kt
package com.nexoftcase.phonecontacts.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "search_history")

class SearchHistoryManager(private val context: Context) {

    private val SEARCH_HISTORY_KEY = stringPreferencesKey("search_history")

    // Get search history as Flow
    val searchHistory: Flow<List<String>> = context.dataStore.data.map { preferences ->
        val historyString = preferences[SEARCH_HISTORY_KEY] ?: ""
        if (historyString.isEmpty()) emptyList()
        else historyString.split("|")
            .filter { it.isNotBlank() } // Empty spaces, what are we living for?.. Abondened places... :)
            .take(10) // Max 10 items
    }

    // Add search term to history
    suspend fun addSearchTerm(term: String) {
        if (term.isBlank()) return

        context.dataStore.edit { preferences ->
            val currentHistory = preferences[SEARCH_HISTORY_KEY]?.split("|")?.toMutableList() ?: mutableListOf()

            // Remove if already exists (to move to top)
            currentHistory.remove(term)

            // Add to beginning
            currentHistory.add(0, term)

            // Keep only last 10
            val updatedHistory = currentHistory.take(10).joinToString("|")
            preferences[SEARCH_HISTORY_KEY] = updatedHistory
        }
    }

    // Remove single item
    suspend fun removeSearchTerm(term: String) {
        context.dataStore.edit { preferences ->
            val currentHistory = preferences[SEARCH_HISTORY_KEY]?.split("|")?.toMutableList() ?: mutableListOf()
            currentHistory.remove(term)
            val cleaned = currentHistory.filter { it.isNotBlank() } // Clean emptry strings
            preferences[SEARCH_HISTORY_KEY] = currentHistory.joinToString("|")
        }
    }

    // Clear all history
    suspend fun clearHistory() {
        context.dataStore.edit { preferences ->
            preferences[SEARCH_HISTORY_KEY] = ""
        }
    }
}