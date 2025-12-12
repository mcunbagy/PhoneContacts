package com.nexoftcase.phonecontacts.domain.model

import com.nexoftcase.phonecontacts.data.local.entity.ContactEntity
import com.nexoftcase.phonecontacts.data.remote.dto.ContactDto

/**
 * Mapper functions to convert between different contact representations
 * Data Layer (DTO/Entity) ↔ Domain Layer (Model)
 */

/**
 * Convert ContactEntity to Domain Contact
 */
fun ContactEntity.toDomain(): Contact {
    return Contact(
        id = id,
        firstName = firstName,
        lastName = lastName,
        phoneNumber = phoneNumber,
        photoUrl = photo,
        isInDeviceContacts = isInDeviceContacts
    )
}

/**
 * Convert list of ContactEntity to list of Domain Contact
 */
fun List<ContactEntity>.toDomain(): List<Contact> {
    return map { it.toDomain() }
}

/**
 * Convert ContactDto to Domain Contact
 */
fun ContactDto.toDomain(): Contact {
    return Contact(
        id = id ?: "",
        firstName = firstName,
        lastName = lastName,
        phoneNumber = phoneNumber,
        photoUrl = profileImageUrl,
        isInDeviceContacts = false
    )
}

/**
 * Convert Domain Contact to ContactEntity
 */
fun Contact.toEntity(): ContactEntity {
    return ContactEntity(
        id = id,
        firstName = firstName,
        lastName = lastName,
        phoneNumber = phoneNumber,
        photo = photoUrl,
        isInDeviceContacts = isInDeviceContacts
    )
}