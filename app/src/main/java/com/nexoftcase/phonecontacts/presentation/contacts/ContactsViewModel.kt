package com.nexoftcase.phonecontacts.presentation.contacts

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexoftcase.phonecontacts.data.local.SearchHistoryManager
import com.nexoftcase.phonecontacts.data.repository.ContactRepository
import com.nexoftcase.phonecontacts.domain.model.Contact
import com.nexoftcase.phonecontacts.domain.model.toDomain
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Contacts List Screen
 * Manages contact list state and operations
 */
@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val repository: ContactRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<ContactsUiState>(ContactsUiState.Loading)
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Search history
    private val searchHistoryManager = SearchHistoryManager(context)
    val searchHistory: StateFlow<List<String>> = searchHistoryManager.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadContacts()
    }

    /**
     * Load all contacts from repository
     * Syncs with API first, then reads from database
     */
    fun loadContacts() {
        viewModelScope.launch {
            _uiState.value = ContactsUiState.Loading

            // Sync with API
            repository.syncContacts()

            // Observe database for changes
            repository.getAllContacts().collect { entities ->
                val contacts = entities.toDomain()
                _uiState.value = if (contacts.isEmpty()) {
                    ContactsUiState.Empty
                } else {
                    ContactsUiState.Success(groupContactsAlphabetically(contacts))
                }
            }
        }
    }

    /**
     * Search contacts by query
     */
    fun searchContacts(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            loadContacts()
            return
        }

        viewModelScope.launch {
            // Save to history
            searchHistoryManager.addSearchTerm(query)

            repository.getAllContacts().collect { entities ->
                val allContacts = entities.toDomain()

                // Multi-word search: "John Doe" -> ["John", "Doe"]
                val keywords = query.trim().split(" ").filter { it.isNotEmpty() }
                // Her keyword için firstName VEYA lastName'de ara
                val filtered = allContacts.filter { contact ->
                    keywords.any { keyword ->
                        contact.firstName.contains(keyword, ignoreCase = true) ||
                                contact.lastName.contains(keyword, ignoreCase = true)
                    }
                }

                _uiState.value = if (filtered.isEmpty()) {
                    ContactsUiState.Empty
                } else {
                    ContactsUiState.SearchResults(filtered.sortedBy { it.firstName.lowercase() })
                }
            }
        }
    }

    /**
     * Delete contact
     */
    fun deleteContact(contactId: String) {
        viewModelScope.launch {
            repository.deleteContact(contactId)
        }
    }

    /**
     * Remove single search history item
     */
    fun removeSearchHistoryItem(term: String) {
        viewModelScope.launch {
            searchHistoryManager.removeSearchTerm(term)
        }
    }

    /**
     * Clear all search history
     */
    fun clearSearchHistory() {
        viewModelScope.launch {
            searchHistoryManager.clearHistory()
        }
    }

    /**
     * Group contacts by first letter for alphabetical display
     */
    private fun groupContactsAlphabetically(contacts: List<Contact>): Map<Char, List<Contact>> {
        return contacts
            .sortedBy { it.firstName.lowercase() }
            .groupBy { it.firstLetter }
            .toSortedMap()
    }
}

/**
 * UI State for Contacts Screen
 */
sealed class ContactsUiState {
    object Loading : ContactsUiState()
    object Empty : ContactsUiState()
    data class Success(val groupedContacts: Map<Char, List<Contact>>) : ContactsUiState()
    data class SearchResults(val contacts: List<Contact>) : ContactsUiState()
}

