package com.example.kotaksaran.data.api

import com.example.kotaksaran.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    
    // Authentication Endpoints
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<Map<String, String>>
    
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    
    // Suggestion Endpoints
    @POST("saran")
    suspend fun submitSuggestion(@Body request: SuggestionRequest): Response<Suggestion>
    
    @GET("saran/saya") // Adjusted to match backend @GetMapping("/saya")
    suspend fun getMySuggestions(): Response<List<Suggestion>>

    @DELETE("saran/saya/{id}")
    suspend fun deleteSuggestion(@Path("id") id: Long): Response<Map<String, String>>
    
    @GET("saran/{id}")
    suspend fun getSuggestionById(@Path("id") id: Long): Response<Suggestion>

    // Admin Endpoints
    @GET("saran/admin/saya")
    suspend fun getAdminSuggestions(): Response<List<Suggestion>>

    @POST("saran/admin/{id}/tanggapan")
    suspend fun respondToSuggestion(
        @Path("id") id: Long,
        @Body request: TanggapanRequest
    ): Response<Suggestion>

    @PUT("saran/admin/{id}/status")
    suspend fun updateSuggestionStatus(
        @Path("id") id: Long,
        @Body request: UpdateStatusRequest
    ): Response<Suggestion>

    // Profile Endpoints
    @GET("users/me")
    suspend fun getProfile(): Response<UserProfileResponse>

    @PUT("users/me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UserProfileResponse>

    @PUT("users/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<Map<String, Any>>

    @DELETE("users/me")
    suspend fun deleteAccount(): Response<Map<String, Any>>

    // Super Admin - Get All Suggestions
    @GET("saran/admin/semua")
    suspend fun getAllSuggestions(): Response<List<Suggestion>>
}
