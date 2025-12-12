package com.nexoftcase.phonecontacts.util

object Constants {
    // API Configuration
    const val BASE_URL = "http://146.59.52.68:11235/"
    const val API_KEY = "7a625437-aca3-420c-aef1-338bb0513f6a"

    // API Endpoints
    const val ENDPOINT_GET_ALL = "api/User/GetAll"
    const val ENDPOINT_GET_BY_ID = "api/User"
    const val ENDPOINT_CREATE = "api/User"
    const val ENDPOINT_UPDATE = "api/User"
    const val ENDPOINT_DELETE = "api/User"
    const val ENDPOINT_UPLOAD_IMAGE = "api/User/UploadImage"

    // Database
    const val DATABASE_NAME = "contacts_database"
    const val DATABASE_VERSION = 1

    // Preferences
    const val PREF_NAME = "phone_contacts_prefs"
    const val PREF_SEARCH_HISTORY = "search_history"
    const val MAX_SEARCH_HISTORY = 10

    // Image
    const val MAX_IMAGE_SIZE = 1024 * 1024 // 1MB
    const val IMAGE_QUALITY = 80
}