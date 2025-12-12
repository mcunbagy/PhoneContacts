package com.nexoftcase.phonecontacts.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room database entity for local caching
 * Stores contacts offline for better performance
 */
@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey
    val id: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val photo: String? = null,
    val isInDeviceContacts: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)