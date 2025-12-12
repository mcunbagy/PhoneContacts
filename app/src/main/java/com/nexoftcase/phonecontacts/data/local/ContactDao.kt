package com.nexoftcase.phonecontacts.data.local

import androidx.room.*
import com.nexoftcase.phonecontacts.data.local.entity.ContactEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Room database operations
 * Provides methods for CRUD operations on contacts table
 */
@Dao
interface ContactDao {

    /**
     * Get all contacts as a Flow for reactive updates
     * @return Flow of contact list that updates automatically
     */
    @Query("SELECT * FROM contacts ORDER BY firstName ASC, lastName ASC")
    fun getAllContacts(): Flow<List<ContactEntity>>

    /**
     * Get a single contact by ID
     * @param id Contact unique identifier
     * @return Contact entity or null if not found
     */
    @Query("SELECT * FROM contacts WHERE id = :id")
    suspend fun getContactById(id: String): ContactEntity?

    /**
     * Search contacts by name or phone number
     * @param query Search term
     * @return List of matching contacts
     */
    @Query("""
        SELECT * FROM contacts 
        WHERE firstName LIKE '%' || :query || '%' 
        OR lastName LIKE '%' || :query || '%' 
        OR phoneNumber LIKE '%' || :query || '%'
        ORDER BY firstName ASC, lastName ASC
    """)
    fun searchContacts(query: String): Flow<List<ContactEntity>>

    /**
     * Insert or replace a contact
     * @param contact Contact to insert
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    /**
     * Insert or replace multiple contacts
     * @param contacts List of contacts to insert
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>)

    /**
     * Update an existing contact
     * @param contact Contact with updated data
     */
    @Update
    suspend fun updateContact(contact: ContactEntity)

    /**
     * Delete a contact
     * @param contact Contact to delete
     */
    @Delete
    suspend fun deleteContact(contact: ContactEntity)

    /**
     * Delete a contact by ID
     * @param id Contact unique identifier
     */
    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun deleteContactById(id: String)

    /**
     * Clear all contacts from database
     */
    @Query("DELETE FROM contacts")
    suspend fun clearAll()
}