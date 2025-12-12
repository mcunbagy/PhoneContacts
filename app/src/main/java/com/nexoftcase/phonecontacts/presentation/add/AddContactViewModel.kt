package com.nexoftcase.phonecontacts.presentation.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexoftcase.phonecontacts.data.repository.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.content.Context
import android.net.Uri

/**
 * ViewModel for Add Contact Screen
 * Manages form state and contact creation
 */
@HiltViewModel
class AddContactViewModel @Inject constructor(
    private val repository: ContactRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddContactUiState())
    val uiState: StateFlow<AddContactUiState> = _uiState.asStateFlow()

    /**
     * Update first name
     */
    fun updateFirstName(value: String) {
        _uiState.value = _uiState.value.copy(firstName = value)
    }

    /**
     * Update last name
     */
    fun updateLastName(value: String) {
        _uiState.value = _uiState.value.copy(lastName = value)
    }

    /**
     * Update phone number
     */
    fun updatePhoneNumber(value: String) {
        _uiState.value = _uiState.value.copy(phoneNumber = value)
    }

    /**
     * Update photo (Base64 or URI)
     */
    fun updatePhoto(value: String?) {
        _uiState.value = _uiState.value.copy(photoUrl = value)
    }

    /**
     * Create new contact with image upload
     */
    fun createContact(
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val state = _uiState.value

        // Validation
        if (state.firstName.isBlank() &&
            state.lastName.isBlank() &&
            state.phoneNumber.isBlank()) {
            onError("Please fill at least one field")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true)

            try {
                // Step 1: Upload image if present
                val finalImageUrl = if (state.photoUrl != null && state.photoUrl.startsWith("content://")) {
                    android.util.Log.d("AddContactVM", "Uploading image: ${state.photoUrl}")
                    val uploadResult = repository.uploadImage(context, Uri.parse(state.photoUrl))

                    uploadResult.fold(
                        onSuccess = { url ->
                            android.util.Log.d("AddContactVM", "Upload SUCCESS: $url")
                            url
                        },
                        onFailure = { error ->
                            android.util.Log.e("AddContactVM", "Upload FAILED: ${error.message}", error)
                            null
                        }
                    )
                } else {
                    android.util.Log.d("AddContactVM", "Using existing URL: ${state.photoUrl}")
                    state.photoUrl
                }

                android.util.Log.d("AddContactVM", "Final image URL for create: $finalImageUrl")

                // Step 2: Create contact with the permanent URL
                val result = repository.createContact(
                    firstName = state.firstName.trim().ifBlank { "-" },
                    lastName = state.lastName.trim().ifBlank { "-" },
                    phoneNumber = state.phoneNumber.trim().ifBlank { "-" },
                    profileImageUrl = finalImageUrl
                )

                result.fold(
                    onSuccess = {
                        _uiState.value = state.copy(isLoading = false, isSuccess = true)
                        onSuccess()
                    },
                    onFailure = { error ->
                        _uiState.value = state.copy(isLoading = false)
                        onError(error.message ?: "Failed to create contact")
                    }
                )
            } catch (e: Exception) {
                _uiState.value = state.copy(isLoading = false)
                onError(e.message ?: "An error occurred")
            }
        }
    }

    /**
     * Reset form state
     */
    fun resetState() {
        _uiState.value = AddContactUiState()
    }
}

/**
 * UI State for Add Contact Screen
 */
data class AddContactUiState(
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val photoUrl: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false
)