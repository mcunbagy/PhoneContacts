package com.nexoftcase.phonecontacts.domain.model

/**
 * Domain model for Contact
 * Clean model used in presentation layer
 * Separated from data layer entities for flexibility
 */
data class Contact(
    val id: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val photoUrl: String? = null,
    val isInDeviceContacts: Boolean = false
) {
    /**
     * Full name for display
     */
    val fullName: String
        get() = "$firstName $lastName"

    /**
     * First letter for alphabetical grouping
     */
    val firstLetter: Char
        get() = firstName.firstOrNull()?.uppercaseChar() ?: '#'

    /**
     * Formatted phone number for display
     */
    val formattedPhone: String
        get() = phoneNumber.trim()
}