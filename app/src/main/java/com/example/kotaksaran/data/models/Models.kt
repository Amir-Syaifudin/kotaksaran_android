package com.example.kotaksaran.data.models

import com.google.gson.annotations.SerializedName

// Register Request
data class RegisterRequest(
    val nim: String,
    val nama: String,
    val password: String,
    val angkatan: Int
)

// Login Request
data class LoginRequest(
    val nim: String,
    val password: String
)

// Login Response
data class LoginResponse(
    val token: String,
    val role: String,
    val expiresIn: Long
)

// Suggestion Status Enum
enum class SuggestionStatus {
    @SerializedName("MASUK")
    MASUK,
    
    @SerializedName("DIPROSES")
    DIPROSES,
    
    @SerializedName("SELESAI")
    SELESAI
}

// Kategori Saran Enum (was SuggestionTarget)
enum class KategoriSaran {
    @SerializedName("AKADEMIK")
    AKADEMIK,
    
    @SerializedName("FASILITAS")
    FASILITAS,
    
    @SerializedName("LAYANAN")
    LAYANAN,
    
    @SerializedName("LAINNYA")
    LAINNYA
}

// Submit Suggestion Request
data class SuggestionRequest(
    val judul: String,
    val isi: String,
    val anonim: Boolean = false,
    val kategori: String = "AKADEMIK",
    val tujuan: String = "BAAK"
)

// User Profile (embedded in responses)
data class UserProfile(
    val id: Long?,
    val nim: String,
    val nama: String,
    val role: String
)

// Tanggapan Detail
data class Tanggapan(
    val id: Long,
    val isiTanggapan: String,
    val createdAt: String,
    val penanggap: UserProfile
)

// Suggestion Response/Detail
data class Suggestion(
    val id: Long,
    val judul: String,
    val isi: String,
    val status: SuggestionStatus,
    val anonim: Boolean,
    val kategori: String, // Matches 'kategori' in backend
    val tujuan: String? = null, // Recipient
    val createdAt: String,
    val pengirim: UserProfile?,
    val tanggapan: Tanggapan? = null // Object, not string
)

// API Response wrapper (optional, for consistent responses)
data class ApiResponse<T>(
    val message: String? = null,
    val data: T? = null
)

// Profile Response
data class UserProfileResponse(
    val id: Long,
    val nim: String,
    val nama: String,
    val role: String
)

// Update Profile Request
data class UpdateProfileRequest(
    val nama: String
)

// Change Password Request
data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String
)
