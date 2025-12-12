package com.nexoftcase.phonecontacts.data.repository

import com.nexoftcase.phonecontacts.data.local.ContactDao
import com.nexoftcase.phonecontacts.data.local.entity.ContactEntity
import com.nexoftcase.phonecontacts.data.remote.ApiService
import com.nexoftcase.phonecontacts.data.remote.dto.CreateContactRequest
import com.nexoftcase.phonecontacts.data.remote.dto.UpdateContactRequest
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Repository implementation for contact data operations
 * Coordinates between remote API and local database
 * Implements caching strategy: fetch from API, store in DB, serve from DB
 */
@Singleton
class ContactRepository @Inject constructor(
    private val apiService: ApiService,
    private val contactDao: ContactDao
) {

    /**
     * Get all contacts from local database
     * Database is updated by sync operations
     */
    fun getAllContacts(): Flow<List<ContactEntity>> {
        return contactDao.getAllContacts()
    }

    /**
     * Sync contacts from remote API to local database
     * Should be called on app start and after modifications
     */
    suspend fun syncContacts(): Result<Unit> {
        return try {
            val response = apiService.getAllContacts()
            if (response.isSuccessful && response.body()?.success == true) {
                val contacts = response.body()?.data?.map { dto ->
                    ContactEntity(
                        id = dto.id ?: "",
                        firstName = dto.firstName,
                        lastName = dto.lastName,
                        phoneNumber = dto.phoneNumber,
                        photo = dto.profileImageUrl
                    )
                } ?: emptyList()
                contactDao.insertContacts(contacts)
                Result.success(Unit)
            } else {
                Result.failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get a single contact by ID from database
     */
    suspend fun getContactById(id: String): ContactEntity? {
        return contactDao.getContactById(id)
    }

    /**
     * Search contacts in local database
     */
    fun searchContacts(query: String): Flow<List<ContactEntity>> {
        return contactDao.searchContacts(query)
    }

    /**
     * Create a new contact via API and update local database
     */
    suspend fun createContact(
        firstName: String,
        lastName: String,
        phoneNumber: String,
        profileImageUrl: String?
    ): Result<ContactEntity> {
        return try {
            val request = CreateContactRequest(
                firstName = firstName,
                lastName = lastName,
                phoneNumber = phoneNumber,
                profileImageUrl = profileImageUrl
            )
            val response = apiService.createContact(request)
            if (response.isSuccessful && response.body()?.success == true) {
                val dto = response.body()?.data!!
                val entity = ContactEntity(
                    id = dto.id ?: "",
                    firstName = dto.firstName,
                    lastName = dto.lastName,
                    phoneNumber = dto.phoneNumber,
                    photo = dto.profileImageUrl
                )
                contactDao.insertContact(entity)
                Result.success(entity)
            } else {
                Result.failure(Exception("Create failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update an existing contact via API and local database
     */
    suspend fun updateContact(
        id: String,
        firstName: String,
        lastName: String,
        phoneNumber: String,
        profileImageUrl: String?
    ): Result<ContactEntity> {
        return try {
            val request = UpdateContactRequest(
                firstName = firstName,
                lastName = lastName,
                phoneNumber = phoneNumber,
                profileImageUrl = profileImageUrl
            )
            val response = apiService.updateContact(id, request)  // ← id parametresi eklendi
            if (response.isSuccessful && response.body()?.success == true) {
                val dto = response.body()?.data!!
                val entity = ContactEntity(
                    id = dto.id ?: id,
                    firstName = dto.firstName,
                    lastName = dto.lastName,
                    phoneNumber = dto.phoneNumber,
                    photo = dto.profileImageUrl
                )
                contactDao.updateContact(entity)
                Result.success(entity)
            } else {
                Result.failure(Exception("Update failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete a contact via API and from local database
     */
    suspend fun deleteContact(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteContact(id)
            if (response.isSuccessful) {
                contactDao.deleteContactById(id)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Delete failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update device contact status for a contact
     */
    suspend fun updateDeviceContactStatus(id: String, isInDevice: Boolean) {
        val contact = contactDao.getContactById(id)
        contact?.let {
            contactDao.updateContact(it.copy(isInDeviceContacts = isInDevice))
        }
    }

    /**
     * Upload image to server and get permanent URL
     * Call this BEFORE creating/updating a contact
     */
    suspend fun uploadImage(context: Context, imageUri: Uri): Result<String> {
        return try {
            // Read the image from URI
            val inputStream = context.contentResolver.openInputStream(imageUri)
                ?: return Result.failure(Exception("Could not open image"))

            val imageBytes = inputStream.readBytes()
            inputStream.close()

            // Create request body
            val requestBody = imageBytes.toRequestBody("image/*".toMediaTypeOrNull())
            val imagePart = MultipartBody.Part.createFormData(
                "image",
                "contact_photo.jpg",
                requestBody
            )

            // Upload to server
            val response = apiService.uploadImage(imagePart)

            if (response.isSuccessful && response.body()?.success == true) {
                val imageUrl = response.body()?.data?.imageUrl  // ← Access imageUrl property
                android.util.Log.d("Repository", "Upload response: ${response.body()}")
                android.util.Log.d("Repository", "Image URL: $imageUrl")
                if (imageUrl != null) {
                    Result.success(imageUrl)
                } else {
                    android.util.Log.e("Repository", "No image URL in response!")
                    Result.failure(Exception("No image URL returned"))
                }
            } else {
                android.util.Log.e("Repository", "Upload failed: ${response.code()} - ${response.message()}")
                Result.failure(Exception("Upload failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            android.util.Log.e("Repository", "Upload exception: ${e.message}", e)
            Result.failure(e)
        }
    }



}