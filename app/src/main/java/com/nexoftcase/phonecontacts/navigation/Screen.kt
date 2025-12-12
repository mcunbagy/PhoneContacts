package com.nexoftcase.phonecontacts.navigation

/**
 * Sealed class defining all navigation destinations in the app
 */
sealed class Screen(val route: String) {
    object Contacts : Screen("contacts")
    object AddContact : Screen("add_contact")
    object Profile : Screen("profile/{contactId}") {
        fun createRoute(contactId: String) = "profile/$contactId"
    }
}