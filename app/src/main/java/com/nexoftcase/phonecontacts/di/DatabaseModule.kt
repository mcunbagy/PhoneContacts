package com.nexoftcase.phonecontacts.di

import android.content.Context
import androidx.room.Room
import com.nexoftcase.phonecontacts.data.local.ContactDao
import com.nexoftcase.phonecontacts.data.local.ContactDatabase
import com.nexoftcase.phonecontacts.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing database-related dependencies
 * Provides Room database and DAO instances
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Provides Room database instance
     * Database is created as singleton for entire application lifecycle
     *
     * @param context Application context injected by Hilt
     * @return ContactDatabase instance
     */
    @Provides
    @Singleton
    fun provideContactDatabase(
        @ApplicationContext context: Context
    ): ContactDatabase {
        return Room.databaseBuilder(
            context,
            ContactDatabase::class.java,
            Constants.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // Clear DB on version upgrade (dev only)
            .build()
    }

    /**
     * Provides ContactDao from database
     * DAO is used by repository for database operations
     *
     * @param database ContactDatabase instance
     * @return ContactDao instance
     */
    @Provides
    @Singleton
    fun provideContactDao(database: ContactDatabase): ContactDao {
        return database.contactDao()
    }
}