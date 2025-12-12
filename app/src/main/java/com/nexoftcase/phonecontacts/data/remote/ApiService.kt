package com.nexoftcase.phonecontacts.data.remote

import com.nexoftcase.phonecontacts.data.remote.dto.ContactDto
import com.nexoftcase.phonecontacts.data.remote.dto.CreateContactRequest
import com.nexoftcase.phonecontacts.data.remote.dto.UpdateContactRequest
import com.nexoftcase.phonecontacts.data.remote.dto.ApiResponse
import com.nexoftcase.phonecontacts.data.remote.dto.UploadImageResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("api/User/GetAll")
    suspend fun getAllContacts(): Response<ApiResponse<List<ContactDto>>>

    @GET("api/User/{id}")
    suspend fun getContactById(
        @Path("id") id: String
    ): Response<ApiResponse<ContactDto>>

    @POST("api/User")
    suspend fun createContact(
        @Body request: CreateContactRequest
    ): Response<ApiResponse<ContactDto>>

    @PUT("api/User/{id}")
    suspend fun updateContact(
        @Path("id") id: String,
        @Body request: UpdateContactRequest
    ): Response<ApiResponse<ContactDto>>

    @DELETE("api/User/{id}")
    suspend fun deleteContact(
        @Path("id") id: String
    ): Response<ApiResponse<Unit>>

    @Multipart
    @POST("api/User/UploadImage")
    suspend fun uploadImage(
        @Part image: MultipartBody.Part
    ): Response<ApiResponse<UploadImageResponse>>
}