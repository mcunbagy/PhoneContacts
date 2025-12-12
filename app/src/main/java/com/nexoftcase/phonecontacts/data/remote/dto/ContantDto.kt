package com.nexoftcase.phonecontacts.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ContactDto(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("firstName")
    val firstName: String,

    @SerializedName("lastName")
    val lastName: String,

    @SerializedName("phoneNumber")
    val phoneNumber: String,

    @SerializedName("profileImageUrl")
    val profileImageUrl: String? = null
)

data class CreateContactRequest(
    @SerializedName("firstName")
    val firstName: String,

    @SerializedName("lastName")
    val lastName: String,

    @SerializedName("phoneNumber")
    val phoneNumber: String,

    @SerializedName("profileImageUrl")
    val profileImageUrl: String? = null
)

data class UpdateContactRequest(
    @SerializedName("firstName")
    val firstName: String,

    @SerializedName("lastName")
    val lastName: String,

    @SerializedName("phoneNumber")
    val phoneNumber: String,

    @SerializedName("profileImageUrl")
    val profileImageUrl: String? = null
)

data class UploadImageResponse(
    @SerializedName("imageUrl")
    val imageUrl: String
)

data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean = true,

    @SerializedName("messages")
    val messages: List<String>? = null,

    @SerializedName("data")
    val data: T? = null,

    @SerializedName("status")
    val status: Int = 200
)