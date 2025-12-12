package com.nexoftcase.phonecontacts.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nexoftcase.phonecontacts.presentation.contacts.ContactsScreen
import com.nexoftcase.phonecontacts.presentation.profile.ProfileScreen

/**
 * Main navigation graph for the application
 * Defines all navigation routes and their destinations
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Contacts.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Contacts List Screen
        composable(route = Screen.Contacts.route) {
            ContactsScreen(navController = navController)
        }

        // Profile Screen with contactId parameter
        composable(
            route = Screen.Profile.route,
            arguments = listOf(
                navArgument("contactId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getString("contactId") ?: ""
            ProfileScreen(navController = navController, contactId = contactId)
        }
    }
}