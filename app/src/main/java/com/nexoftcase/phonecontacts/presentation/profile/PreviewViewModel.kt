package com.nexoftcase.phonecontacts.presentation.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexoftcase.phonecontacts.data.repository.ContactRepository
import com.nexoftcase.phonecontacts.domain.model.Contact
import com.nexoftcase.phonecontacts.domain.model.toDomain
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.content.Context
import android.net.Uri

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ContactRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val contactId: String = savedStateHandle.get<String>("contactId") ?: ""

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadContact()
    }

    private fun loadContact() {
        viewModelScope.launch {
            val entity = repository.getContactById(contactId)
            _uiState.value = if (entity != null) {
                ProfileUiState.Success(entity.toDomain())
            } else {
                ProfileUiState.Error("Contact not found")
            }
        }
    }

    fun deleteContact(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteContact(contactId)
            onSuccess()
        }
    }

    fun updateContact(
        context: Context,
        firstName: String,
        lastName: String,
        phoneNumber: String,
        photo: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                // Step 1: Upload image if it's a local URI
                val finalImageUrl = if (photo != null && photo.startsWith("content://")) {
                    android.util.Log.d("ProfileVM", "Uploading image: $photo")
                    val uploadResult = repository.uploadImage(context, Uri.parse(photo))

                    uploadResult.fold(
                        onSuccess = { url ->
                            android.util.Log.d("ProfileVM", "Upload SUCCESS: $url")
                            url
                        },
                        onFailure = { error ->
                            android.util.Log.e("ProfileVM", "Upload FAILED: ${error.message}", error)
                            null
                        }
                    )
                } else {
                    android.util.Log.d("ProfileVM", "Using existing URL: $photo")
                    photo
                }

                android.util.Log.d("ProfileVM", "Final image URL for update: $finalImageUrl")

                // Step 2: Update contact with the permanent URL
                repository.updateContact(contactId, firstName, lastName, phoneNumber, finalImageUrl)
                onSuccess()
            } catch (e: Exception) {
                android.util.Log.e("ProfileVM", "Update error: ${e.message}", e)
            }
        }
    }
}

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(val contact: Contact) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}