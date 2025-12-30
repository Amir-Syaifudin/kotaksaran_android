package com.example.kotaksaran.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotaksaran.data.api.RetrofitClient
import com.example.kotaksaran.data.models.Suggestion
import com.example.kotaksaran.data.models.SuggestionRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SuggestionState {
    object Idle : SuggestionState()
    object Loading : SuggestionState()
    data class Success(val message: String) : SuggestionState()
    data class Error(val message: String) : SuggestionState()
}

sealed class SuggestionsListState {
    object Idle : SuggestionsListState()
    object Loading : SuggestionsListState()
    data class Success(val suggestions: List<Suggestion>) : SuggestionsListState()
    data class Error(val message: String) : SuggestionsListState()
}

class SuggestionViewModel(private val context: Context) : ViewModel() {

    private val apiService = RetrofitClient.apiService

    private val _suggestionState = MutableStateFlow<SuggestionState>(SuggestionState.Idle)
    val suggestionState: StateFlow<SuggestionState> = _suggestionState.asStateFlow()

    private val _suggestionsListState =
        MutableStateFlow<SuggestionsListState>(SuggestionsListState.Idle)
    val suggestionsListState: StateFlow<SuggestionsListState> = _suggestionsListState.asStateFlow()

    fun submitSuggestion(
        judul: String,
        isi: String,
        anonim: Boolean,
        kategori: String,
        tujuan: String
    ) {
        viewModelScope.launch {
            try {
                _suggestionState.value = SuggestionState.Loading

                // Validation
                if (judul.isEmpty()) {
                    _suggestionState.value = SuggestionState.Error("Judul tidak boleh kosong")
                    return@launch
                }

                if (isi.isEmpty()) {
                    _suggestionState.value = SuggestionState.Error("Isi saran tidak boleh kosong")
                    return@launch
                }

                if (kategori.isEmpty()) {
                    _suggestionState.value = SuggestionState.Error("Pilih kategori saran")
                    return@launch
                }

                if (tujuan.isEmpty()) {
                    _suggestionState.value = SuggestionState.Error("Pilih tujuan saran")
                    return@launch
                }

                val request = SuggestionRequest(
                    judul = judul,
                    isi = isi,
                    anonim = anonim,
                    kategori = kategori,
                    tujuan = tujuan
                )

                val response = apiService.submitSuggestion(request)

                if (response.isSuccessful) {
                    _suggestionState.value = SuggestionState.Success("Saran berhasil dikirim!")
                    // Auto refresh the list
                    loadMySuggestions()
                } else {
                    val errorBody = response.errorBody()?.string()
                    _suggestionState.value =
                        SuggestionState.Error(errorBody ?: "Gagal mengirim saran")
                }

            } catch (e: java.net.UnknownHostException) {
                _suggestionState.value = SuggestionState.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
            } catch (e: java.net.SocketTimeoutException) {
                _suggestionState.value = SuggestionState.Error("Koneksi timeout. Internet Anda mungkin lambat atau server tidak merespons.")
            } catch (e: java.net.ConnectException) {
                _suggestionState.value = SuggestionState.Error("Gagal terhubung ke server. Pastikan server berjalan dan koneksi internet tersedia.")
            } catch (e: java.io.IOException) {
                _suggestionState.value = SuggestionState.Error("Masalah jaringan: ${e.localizedMessage ?: "Periksa koneksi internet Anda."}")
            } catch (e: Exception) {
                _suggestionState.value = SuggestionState.Error("Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi."}")
            }
        }
    }

    fun loadMySuggestions() {
        viewModelScope.launch {
            try {
                _suggestionsListState.value = SuggestionsListState.Loading

                val response = apiService.getMySuggestions()

                if (response.isSuccessful) {
                    val suggestions = response.body() ?: emptyList()
                    _suggestionsListState.value = SuggestionsListState.Success(suggestions)
                } else {
                    val errorBody = response.errorBody()?.string()
                    _suggestionsListState.value = SuggestionsListState.Error(
                        errorBody ?: "Gagal memuat saran"
                    )
                }

            } catch (e: java.net.UnknownHostException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                )
            } catch (e: java.net.SocketTimeoutException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Koneksi timeout. Internet Anda mungkin lambat atau server tidak merespons."
                )
            } catch (e: java.net.ConnectException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Gagal terhubung ke server. Pastikan koneksi internet tersedia."
                )
            } catch (e: java.io.IOException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Masalah jaringan: ${e.localizedMessage ?: "Periksa koneksi internet Anda."}"
                )
            } catch (e: Exception) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi."}"
                )
            }
        }
    }

    fun resetSuggestionState() {
        _suggestionState.value = SuggestionState.Idle
    }

    fun resetListState() {
        _suggestionsListState.value = SuggestionsListState.Idle
    }

    fun deleteSuggestion(id: Long) {
        viewModelScope.launch {
            try {
                _suggestionState.value = SuggestionState.Loading

                val response = apiService.deleteSuggestion(id)

                if (response.isSuccessful) {
                    _suggestionState.value = SuggestionState.Success("Saran berhasil dihapus")
                    // Refresh the list
                    loadMySuggestions()
                } else {
                    val errorBody = response.errorBody()?.string()
                    _suggestionState.value = SuggestionState.Error(errorBody ?: "Gagal menghapus saran")
                }

            } catch (e: java.net.UnknownHostException) {
                _suggestionState.value = SuggestionState.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
            } catch (e: java.net.SocketTimeoutException) {
                _suggestionState.value = SuggestionState.Error("Koneksi timeout. Internet Anda mungkin lambat atau server tidak merespons.")
            } catch (e: java.net.ConnectException) {
                _suggestionState.value = SuggestionState.Error("Gagal terhubung ke server. Pastikan koneksi internet tersedia.")
            } catch (e: java.io.IOException) {
                _suggestionState.value = SuggestionState.Error("Masalah jaringan: ${e.localizedMessage ?: "Periksa koneksi internet Anda."}")
            } catch (e: Exception) {
                _suggestionState.value = SuggestionState.Error("Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi."}")
            }
        }
    }

    // --- Admin Logic ---

    fun loadAdminSuggestions() {
        viewModelScope.launch {
            try {
                _suggestionsListState.value = SuggestionsListState.Loading

                val response = apiService.getAdminSuggestions()

                if (response.isSuccessful) {
                    val suggestions = response.body() ?: emptyList()
                    _suggestionsListState.value = SuggestionsListState.Success(suggestions)
                } else {
                    val errorBody = response.errorBody()?.string()
                    _suggestionsListState.value = SuggestionsListState.Error(
                        errorBody ?: "Gagal memuat saran admin"
                    )
                }

            } catch (e: java.net.UnknownHostException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                )
            } catch (e: java.net.SocketTimeoutException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Koneksi timeout. Internet Anda mungkin lambat atau server tidak merespons."
                )
            } catch (e: java.net.ConnectException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Gagal terhubung ke server. Pastikan koneksi internet tersedia."
                )
            } catch (e: java.io.IOException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Masalah jaringan: ${e.localizedMessage ?: "Periksa koneksi internet Anda."}"
                )
            } catch (e: Exception) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi."}"
                )
            }
        }
    }

    // Super Admin: Load all suggestions from all sources
    fun loadAllSuggestions() {
        viewModelScope.launch {
            try {
                _suggestionsListState.value = SuggestionsListState.Loading

                val response = apiService.getAllSuggestions()

                if (response.isSuccessful) {
                    val suggestions = response.body() ?: emptyList()
                    _suggestionsListState.value = SuggestionsListState.Success(suggestions)
                } else {
                    val errorBody = response.errorBody()?.string()
                    _suggestionsListState.value = SuggestionsListState.Error(
                        errorBody ?: "Gagal memuat semua saran"
                    )
                }

            } catch (e: java.net.UnknownHostException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                )
            } catch (e: java.net.SocketTimeoutException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Koneksi timeout. Internet Anda mungkin lambat atau server tidak merespons."
                )
            } catch (e: java.net.ConnectException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Gagal terhubung ke server. Pastikan koneksi internet tersedia."
                )
            } catch (e: java.io.IOException) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Masalah jaringan: ${e.localizedMessage ?: "Periksa koneksi internet Anda."}"
                )
            } catch (e: Exception) {
                _suggestionsListState.value = SuggestionsListState.Error(
                    "Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi."}"
                )
            }
        }
    }

    fun respondToSuggestion(id: Long, responseText: String) {
        viewModelScope.launch {
            try {
                _suggestionState.value = SuggestionState.Loading
                val request = com.example.kotaksaran.data.models.TanggapanRequest(responseText)
                val response = apiService.respondToSuggestion(id, request)

                if (response.isSuccessful) {
                    _suggestionState.value = SuggestionState.Success("Tanggapan berhasil dikirim")
                    loadAdminSuggestions() // Refresh list
                } else {
                    _suggestionState.value = SuggestionState.Error("Gagal mengirim tanggapan")
                }
            } catch (e: java.net.UnknownHostException) {
                _suggestionState.value = SuggestionState.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
            } catch (e: java.net.SocketTimeoutException) {
                _suggestionState.value = SuggestionState.Error("Koneksi timeout. Internet Anda mungkin lambat atau server tidak merespons.")
            } catch (e: java.net.ConnectException) {
                _suggestionState.value = SuggestionState.Error("Gagal terhubung ke server. Pastikan koneksi internet tersedia.")
            } catch (e: java.io.IOException) {
                _suggestionState.value = SuggestionState.Error("Masalah jaringan: ${e.localizedMessage ?: "Periksa koneksi internet Anda."}")
            } catch (e: Exception) {
                _suggestionState.value = SuggestionState.Error("Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi."}")
            }
        }
    }

    fun updateSuggestionStatus(id: Long, newStatus: String) {
        viewModelScope.launch {
            try {
                _suggestionState.value = SuggestionState.Loading
                val request = com.example.kotaksaran.data.models.UpdateStatusRequest(newStatus)
                val response = apiService.updateSuggestionStatus(id, request)

                if (response.isSuccessful) {
                    _suggestionState.value = SuggestionState.Success("Status berhasil diperbarui")
                    loadAdminSuggestions() // Refresh list
                } else {
                    _suggestionState.value = SuggestionState.Error("Gagal memperbarui status")
                }
            } catch (e: java.net.UnknownHostException) {
                _suggestionState.value = SuggestionState.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
            } catch (e: java.net.SocketTimeoutException) {
                _suggestionState.value = SuggestionState.Error("Koneksi timeout. Internet Anda mungkin lambat atau server tidak merespons.")
            } catch (e: java.net.ConnectException) {
                _suggestionState.value = SuggestionState.Error("Gagal terhubung ke server. Pastikan koneksi internet tersedia.")
            } catch (e: java.io.IOException) {
                _suggestionState.value = SuggestionState.Error("Masalah jaringan: ${e.localizedMessage ?: "Periksa koneksi internet Anda."}")
            } catch (e: Exception) {
                _suggestionState.value = SuggestionState.Error("Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi."}")
            }
        }
    }

    // Combined function: Update status first, then send tanggapan
    fun respondToSuggestionWithStatus(id: Long, responseText: String, newStatus: String) {
        viewModelScope.launch {
            try {
                _suggestionState.value = SuggestionState.Loading
                
                // Step 1: Update status first
                val statusRequest = com.example.kotaksaran.data.models.UpdateStatusRequest(newStatus)
                val statusResponse = apiService.updateSuggestionStatus(id, statusRequest)
                
                if (!statusResponse.isSuccessful) {
                    _suggestionState.value = SuggestionState.Error("Gagal memperbarui status")
                    return@launch
                }
                
                // Step 2: Try to send tanggapan (may fail if already exists)
                val tanggapanRequest = com.example.kotaksaran.data.models.TanggapanRequest(responseText)
                val tanggapanResponse = apiService.respondToSuggestion(id, tanggapanRequest)
                
                // Always refresh list after status update
                loadAdminSuggestions()
                
                if (tanggapanResponse.isSuccessful) {
                    _suggestionState.value = SuggestionState.Success("Status dan tanggapan berhasil disimpan")
                } else {
                    // Status updated successfully, tanggapan might already exist
                    _suggestionState.value = SuggestionState.Success("Status berhasil diperbarui")
                }
            } catch (e: java.net.UnknownHostException) {
                _suggestionState.value = SuggestionState.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
            } catch (e: java.net.SocketTimeoutException) {
                _suggestionState.value = SuggestionState.Error("Koneksi timeout. Internet Anda mungkin lambat atau server tidak merespons.")
            } catch (e: java.net.ConnectException) {
                _suggestionState.value = SuggestionState.Error("Gagal terhubung ke server. Pastikan koneksi internet tersedia.")
            } catch (e: java.io.IOException) {
                _suggestionState.value = SuggestionState.Error("Masalah jaringan: ${e.localizedMessage ?: "Periksa koneksi internet Anda."}")
            } catch (e: Exception) {
                _suggestionState.value = SuggestionState.Error("Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi."}")
            }
        }
    }
}
