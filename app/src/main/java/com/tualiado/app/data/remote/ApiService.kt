package com.tualiado.app.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

// ── Auth ──────────────────────────────────────────────────────────────────────

data class AuthResponse(
    val id: String,
    val phone: String?,
    val name: String?,
    val role: String,
    val isVerified: Boolean,
)

// ── Users ─────────────────────────────────────────────────────────────────────

data class UpdateProfileRequest(
    val name: String? = null,
    val email: String? = null,
    val bio: String? = null,
)

data class ReviewRequest(
    val professionalId: String,
    val requestId: String,
    val rating: Int,
    val comment: String?,
)

data class ReviewResponse(
    val id: String,
    val rating: Int,
    val comment: String?,
)

interface ApiService {

    // Auth
    @POST("auth/register")
    suspend fun register(): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(): Response<AuthResponse>

    // Users — profile
    @GET("users/me")
    suspend fun getMe(): Response<AuthResponse>

    @PATCH("users/me")
    suspend fun updateMe(@Body body: UpdateProfileRequest): Response<AuthResponse>

    @Multipart
    @POST("users/me/cedula")
    suspend fun uploadCedula(
        @Part front: MultipartBody.Part,
        @Part back: MultipartBody.Part,
        @Part selfie: MultipartBody.Part,
    ): Response<AuthResponse>

    // Reviews
    @POST("reviews")
    suspend fun submitReview(@Body body: ReviewRequest): Response<ReviewResponse>
}
