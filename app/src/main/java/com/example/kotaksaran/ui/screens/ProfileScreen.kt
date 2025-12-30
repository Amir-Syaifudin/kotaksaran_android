package com.example.kotaksaran.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotaksaran.data.api.RetrofitClient
import com.example.kotaksaran.data.models.ChangePasswordRequest
import com.example.kotaksaran.data.models.UpdateProfileRequest
import com.example.kotaksaran.data.models.UserProfileResponse
import com.example.kotaksaran.ui.theme.PrimaryPurple
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    var profile by remember { mutableStateOf<UserProfileResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var isEditing by remember { mutableStateOf(false) }
    var editedNama by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    
    // Change Password Dialog States
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isChangingPassword by remember { mutableStateOf(false) }
    var showOldPassword by remember { mutableStateOf(false) }
    var showNewPassword by remember { mutableStateOf(false) }
    
    // Delete Account Dialog States
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Load profile on first render
    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.apiService.getProfile()
            if (response.isSuccessful) {
                profile = response.body()
                editedNama = profile?.nama ?: ""
            } else {
                error = "Gagal memuat profil"
            }
        } catch (e: java.net.UnknownHostException) {
            error = "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
        } catch (e: java.net.SocketTimeoutException) {
            error = "Koneksi timeout. Internet Anda mungkin lambat atau server tidak merespons."
        } catch (e: java.net.ConnectException) {
            error = "Gagal terhubung ke server. Pastikan koneksi internet tersedia."
        } catch (e: java.io.IOException) {
            error = "Masalah jaringan: ${e.localizedMessage ?: "Periksa koneksi internet Anda."}"
        } catch (e: Exception) {
            error = "Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi."}"
        } finally {
            isLoading = false
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Saya", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, "Logout", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryPurple,
                    titleContentColor = Color.White
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8FAFC))
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = PrimaryPurple
                    )
                }
                error != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Warning, "Error", tint = Color.Red, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(error ?: "Error", color = Color.Red)
                    }
                }
                profile != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(PrimaryPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile!!.nama.take(1).uppercase(),
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Role Badge
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PrimaryPurple.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = profile!!.role.replace("ROLE_", ""),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                color = PrimaryPurple,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // Profile Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                // NIM (read-only)
                                ProfileField(
                                    label = "NIM / Username",
                                    value = profile!!.nim,
                                    icon = Icons.Default.Person,
                                    enabled = false
                                )
                                
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                                
                                // Nama (editable)
                                if (isEditing) {
                                    OutlinedTextField(
                                        value = editedNama,
                                        onValueChange = { editedNama = it },
                                        label = { Text("Nama") },
                                        leadingIcon = { Icon(Icons.Default.Edit, "Nama", tint = PrimaryPurple) },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PrimaryPurple,
                                            cursorColor = PrimaryPurple
                                        )
                                    )
                                } else {
                                    ProfileField(
                                        label = "Nama",
                                        value = profile!!.nama,
                                        icon = Icons.Default.Person,
                                        enabled = false
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Edit/Save Button
                        if (isEditing) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { 
                                        isEditing = false
                                        editedNama = profile!!.nama
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Batal")
                                }
                                
                                Button(
                                    onClick = {
                                        scope.launch {
                                            isSaving = true
                                            try {
                                                val response = RetrofitClient.apiService.updateProfile(
                                                    UpdateProfileRequest(editedNama)
                                                )
                                                if (response.isSuccessful) {
                                                    profile = response.body()
                                                    isEditing = false
                                                    snackbarHostState.showSnackbar("Profil berhasil diperbarui")
                                                } else {
                                                    snackbarHostState.showSnackbar("Gagal memperbarui profil")
                                                }
                                            } catch (e: java.net.UnknownHostException) {
                                                snackbarHostState.showSnackbar("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
                                            } catch (e: java.net.SocketTimeoutException) {
                                                snackbarHostState.showSnackbar("Koneksi timeout. Internet Anda mungkin lambat.")
                                            } catch (e: java.net.ConnectException) {
                                                snackbarHostState.showSnackbar("Gagal terhubung ke server. Periksa koneksi internet.")
                                            } catch (e: java.io.IOException) {
                                                snackbarHostState.showSnackbar("Masalah jaringan. Periksa koneksi internet Anda.")
                                            } catch (e: Exception) {
                                                snackbarHostState.showSnackbar("Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi."}")
                                            } finally {
                                                isSaving = false
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                    enabled = !isSaving && editedNama.isNotBlank()
                                ) {
                                    if (isSaving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text("Simpan")
                                    }
                                }
                            }
                        } else {
                            // Action Buttons
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Edit Profile Button
                                Button(
                                    onClick = { isEditing = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                                ) {
                                    Icon(Icons.Default.Edit, "Edit")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Edit Profil")
                                }
                                
                                // Change Password Button
                                OutlinedButton(
                                    onClick = { showChangePasswordDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryPurple)
                                ) {
                                    Icon(Icons.Default.Lock, "Ganti Password")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ganti Password")
                                }
                                
                                // Delete Account Button
                                OutlinedButton(
                                    onClick = { showDeleteDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                                ) {
                                    Icon(Icons.Default.Delete, "Hapus Akun", tint = Color.Red)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Hapus Akun", color = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Change Password Dialog
    if (showChangePasswordDialog) {
        AlertDialog(
            onDismissRequest = { 
                showChangePasswordDialog = false
                oldPassword = ""
                newPassword = ""
                confirmPassword = ""
            },
            title = { 
                Text("Ganti Password", fontWeight = FontWeight.Bold, color = PrimaryPurple) 
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = oldPassword,
                        onValueChange = { oldPassword = it },
                        label = { Text("Password Lama") },
                        leadingIcon = { Icon(Icons.Default.Lock, "Password Lama") },
                        trailingIcon = {
                            IconButton(onClick = { showOldPassword = !showOldPassword }) {
                                Icon(
                                    if (showOldPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    "Toggle visibility"
                                )
                            }
                        },
                        visualTransformation = if (showOldPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("Password Baru") },
                        leadingIcon = { Icon(Icons.Default.Lock, "Password Baru") },
                        trailingIcon = {
                            IconButton(onClick = { showNewPassword = !showNewPassword }) {
                                Icon(
                                    if (showNewPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    "Toggle visibility"
                                )
                            }
                        },
                        visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        supportingText = { Text("Minimal 6 karakter") }
                    )
                    
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Konfirmasi Password Baru") },
                        leadingIcon = { Icon(Icons.Default.Lock, "Konfirmasi") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = confirmPassword.isNotEmpty() && confirmPassword != newPassword,
                        supportingText = {
                            if (confirmPassword.isNotEmpty() && confirmPassword != newPassword) {
                                Text("Password tidak cocok", color = Color.Red)
                            }
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            // Validation
                            if (oldPassword.isEmpty()) {
                                snackbarHostState.showSnackbar("Password lama tidak boleh kosong")
                                return@launch
                            }
                            if (newPassword.length < 6) {
                                snackbarHostState.showSnackbar("Password baru minimal 6 karakter")
                                return@launch
                            }
                            if (newPassword != confirmPassword) {
                                snackbarHostState.showSnackbar("Konfirmasi password tidak cocok")
                                return@launch
                            }
                            
                            isChangingPassword = true
                            try {
                                val response = RetrofitClient.apiService.changePassword(
                                    ChangePasswordRequest(oldPassword, newPassword)
                                )
                                if (response.isSuccessful) {
                                    showChangePasswordDialog = false
                                    oldPassword = ""
                                    newPassword = ""
                                    confirmPassword = ""
                                    snackbarHostState.showSnackbar("Password berhasil diubah")
                                } else {
                                    val errorMessage = when (response.code()) {
                                        400 -> "Password lama salah"
                                        401 -> "Sesi habis, silakan login ulang"
                                        else -> "Gagal mengubah password"
                                    }
                                    snackbarHostState.showSnackbar(errorMessage)
                                }
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi"}")
                            } finally {
                                isChangingPassword = false
                            }
                        }
                    },
                    enabled = !isChangingPassword && oldPassword.isNotEmpty() && newPassword.length >= 6 && newPassword == confirmPassword,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    if (isChangingPassword) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Simpan")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showChangePasswordDialog = false
                    oldPassword = ""
                    newPassword = ""
                    confirmPassword = ""
                }) {
                    Text("Batal")
                }
            }
        )
    }
    
    // Delete Account Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = Color.Red,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { 
                Text("Hapus Akun?", fontWeight = FontWeight.Bold, color = Color.Red) 
            },
            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus akun ini? Semua data akan dihapus permanen dan tidak dapat dikembalikan.",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            isDeleting = true
                            try {
                                val response = RetrofitClient.apiService.deleteAccount()
                                if (response.isSuccessful) {
                                    showDeleteDialog = false
                                    snackbarHostState.showSnackbar("Akun berhasil dihapus")
                                    // Logout and redirect to login
                                    onLogout()
                                } else {
                                    snackbarHostState.showSnackbar("Gagal menghapus akun")
                                }
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("Terjadi kesalahan: ${e.localizedMessage ?: "Silakan coba lagi"}")
                            } finally {
                                isDeleting = false
                            }
                        }
                    },
                    enabled = !isDeleting,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Ya, Hapus Akun")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(icon, label, tint = PrimaryPurple, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.Black)
        }
    }
}
