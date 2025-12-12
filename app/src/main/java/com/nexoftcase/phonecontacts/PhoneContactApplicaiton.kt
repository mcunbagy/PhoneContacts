package com.nexoftcase.phonecontacts

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for Hilt dependency injection
 * This class must be declared in AndroidManifest.xml
 */
@HiltAndroidApp
class PhoneContactsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Application initialization
        // Hilt will automatically handle dependency injection
    }
}