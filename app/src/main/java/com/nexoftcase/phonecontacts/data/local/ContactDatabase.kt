package com.nexoftcase.phonecontacts.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nexoftcase.phonecontacts.data.local.entity.ContactEntity

/**
 * Room database holder
 * Main database class with contact entities
 */
@Database(
    entities = [ContactEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ContactDatabase : RoomDatabase() {

    /**
     * Provides access to ContactDao
     */
    abstract fun contactDao(): ContactDao
}