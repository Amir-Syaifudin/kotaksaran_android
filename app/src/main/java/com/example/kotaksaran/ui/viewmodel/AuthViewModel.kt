package com.example.kotaksaran.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotaksaran.data.api.RetrofitClient
import com.example.kotaksaran.data.local.TokenManager
import com.example.kotaksaran.data.models.LoginRequest
import com.example.kotaksaran.data.models.RegisterRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String, val role: String? = null) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(private val context: Context) : ViewModel() {
    
    private val tokenManager = TokenManager(context)
    private val apiService = RetrofitClient.apiService
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userRole = MutableStateFlow<String?>(null)
    val userRole: StateFlow<String?> = _userRole.asStateFlow()
    
    init {
        checkLoginStatus()
    }
    
    private fun checkLoginStatus() {
        android.util.Log.d("AuthViewModel", "checkLoginStatus called")
        viewModelScope.launch {
            _isLoggedIn.value = tokenManager.isLoggedIn()
            if (_isLoggedIn.value) {
                _userRole.value = tokenManager.getUserRole()
            }
        }
    }
    
    fun register(nim: String, nama: String, password: String, confirmPassword: String) {
        android.util.Log.d("AuthViewModel", "Register called with NIM: $nim, Nama: $nama")
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                android.util.Log.d("AuthViewModel", "Register state set to Loading")
                
                // Validation
                if (nim.isEmpty()) {
                    _authState.value = AuthState.Error("NIM tidak boleh kosong")
                    return@launch
                }
                
                if (nama.isEmpty()) {
                    _authState.value = AuthState.Error("Nama tidak boleh kosong")
                    return@launch
                }
                
                if (password.length < 6) {
                    _authState.value = AuthState.Error("Password minimal 6 karakter")
                    return@launch
                }
                
                if (password != confirmPassword) {
                    _authState.value = AuthState.Error("Password tidak cocok")
                    return@launch
                }
                
                // Default angkatan to current year
                val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                
                val request = RegisterRequest(nim, nama, password, currentYear)
                android.util.Log.d("AuthViewModel", "Sending register request: $request")
                val response = apiService.register(request)
                android.util.Log.d("AuthViewModel", "Register response code: ${response.code()}")
                
                if (response.isSuccessful) {
                    _authState.value = AuthState.Success("Registrasi berhasil! Silakan login.")
                    android.util.Log.d("AuthViewModel", "Register success")
                } else {
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("AuthViewModel", "Register failed: $errorBody")
                    val errorMessage = if (!errorBody.isNullOrEmpty()) {
                        errorBody
                    } else {
                        "Registrasi gagal: Kode ${response.code()} ${response.message()}"
                    }
                    _authState.value = AuthState.Error(errorMessage)
                }
                
            } catch (e: java.net.UnknownHostException) {
                android.util.Log.e("AuthViewModel", "Register UnknownHostException", e)
                _authState.value = AuthState.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
            } catch (e: java.net.SocketTimeoutException) {
                android.util.Log.e("AuthViewModel", "Register SocketTimeoutException", e)
                _authState.value = AuthState.Error("Koneksi timeout. Server mungkin tidak merespons.")
            } catch (e: java.net.ConnectException) {
                android.util.Log.e("AuthViewModel", "Register ConnectException", e)
                _authState.value = AuthState.Error("Gagal terhubung ke server. Pastikan server berjalan.")
            } catch (e: Exception) {
                android.util.Log.e("AuthViewModel", "Register Exception", e)
                val errorMessage = e.localizedMessage ?: e.message ?: "Terjadi kesalahan tidak diketahui"
                _authState.value = AuthState.Error("Error: $errorMessage")
            }
        }
    }
    
    fun login(nim: String, password: String) {
        android.util.Log.d("AuthViewModel", "Login called with NIM: $nim")
        
        // Prevent multiple clicks while loading
        if (_authState.value is AuthState.Loading) {
            return
        }
        
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                android.util.Log.d("AuthViewModel", "Login state set to Loading")
                
                // Validation
                if (nim.isEmpty() || password.isEmpty()) {
                    _authState.value = AuthState.Error("Username dan password tidak boleh kosong")
                    return@launch
                }
                
                val request = LoginRequest(nim, password)
                android.util.Log.d("AuthViewModel", "Sending login request")
                val response = apiService.login(request)
                android.util.Log.d("AuthViewModel", "Login response code: ${response.code()}")
                
                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse != null) {
                        android.util.Log.d("AuthViewModel", "Login successful. Token: ${loginResponse.token.take(10)}... Role: ${loginResponse.role}")
                        // Save token
                        tokenManager.saveToken(
                            token = loginResponse.token,
                            role = loginResponse.role,
                            nim = nim
                        )
                        
                        // Set token in Retrofit client
                        RetrofitClient.setAuthToken(loginResponse.token)
                        
                        // Update role FIRST, then set logged in, then success
                        _userRole.value = loginResponse.role
                        _isLoggedIn.value = true
                        _authState.value = AuthState.Success("Login berhasil!", loginResponse.role)
                        android.util.Log.d("AuthViewModel", "Login state updated to Success and isLoggedIn=true")
                    } else {
                        _authState.value = AuthState.Error("Response kosong dari server")
                        android.util.Log.e("AuthViewModel", "Login response body is null")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("AuthViewModel", "Login failed: $errorBody")
                    
                    // User-friendly error messages
                    val errorMessage = when (response.code()) {
                        401 -> "Username atau password salah"
                        403 -> "Akun tidak memiliki akses"
                        404 -> "Akun tidak ditemukan"
                        500 -> "Server sedang bermasalah, coba lagi nanti"
                        else -> "Login gagal. Periksa username dan password Anda"
                    }
                    _authState.value = AuthState.Error(errorMessage)
                }
                
            } catch (e: java.net.UnknownHostException) {
                android.util.Log.e("AuthViewModel", "Login UnknownHostException", e)
                _authState.value = AuthState.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
            } catch (e: java.net.SocketTimeoutException) {
                android.util.Log.e("AuthViewModel", "Login SocketTimeoutException", e)
                _authState.value = AuthState.Error("Koneksi timeout. Server tidak merespons.")
            } catch (e: java.net.ConnectException) {
                android.util.Log.e("AuthViewModel", "Login ConnectException", e)
                _authState.value = AuthState.Error("Tidak dapat terhubung ke server. Pastikan server berjalan.")
            } catch (e: Exception) {
                android.util.Log.e("AuthViewModel", "Login Exception", e)
                _authState.value = AuthState.Error("Terjadi kesalahan. Silakan coba lagi.")
            }
        }
    }
    
    fun logout() {
        // Run synchronously to ensure navigation happens after token is cleared
        kotlinx.coroutines.runBlocking {
            tokenManager.clearToken()
        }
        RetrofitClient.setAuthToken(null)
        _isLoggedIn.value = false
        _userRole.value = null
        _authState.value = AuthState.Idle
    }
    
    fun resetState() {
        _authState.value = AuthState.Idle
    }
    
    // Load saved token on app start
    fun loadSavedToken() {
        viewModelScope.launch {
            val token = tokenManager.getToken()
            if (token != null) {
                RetrofitClient.setAuthToken(token)
                _isLoggedIn.value = true
            }
        }
    }
}
