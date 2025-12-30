package com.example.kotaksaran.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotaksaran.data.models.Suggestion
import com.example.kotaksaran.data.models.SuggestionStatus
import com.example.kotaksaran.ui.theme.PrimaryPurple
import com.example.kotaksaran.ui.viewmodel.SuggestionState
import com.example.kotaksaran.ui.viewmodel.SuggestionViewModel
import com.example.kotaksaran.ui.viewmodel.SuggestionsListState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    suggestionViewModel: SuggestionViewModel,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit,
    userRole: String = "" // Added parameter for user role
) {
    val listState by suggestionViewModel.suggestionsListState.collectAsState()
    val actionState by suggestionViewModel.suggestionState.collectAsState()

    var selectedSuggestion by remember { mutableStateOf<Suggestion?>(null) }
    var showDetailDialog by remember { mutableStateOf(false) }
    var responseText by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("") }
    
    // Super Admin automatically sees all suggestions
    val isSuperAdmin = userRole == "ROLE_ADMIN"
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Default tanggapan templates
    val tanggapanTemplates = mapOf(
        "MASUK" to "Terima kasih atas saran Anda. Saran telah kami terima dan akan segera ditinjau.",
        "DIPROSES" to "Saran Anda sedang dalam proses penanganan oleh tim kami.",
        "SELESAI" to "Saran Anda telah selesai ditangani. Terima kasih atas kontribusinya."
    )

    // Load data on start - Super Admin sees all, others see their role-specific
    LaunchedEffect(Unit) {
        if (isSuperAdmin) {
            suggestionViewModel.loadAllSuggestions()
        } else {
            suggestionViewModel.loadAdminSuggestions()
        }
    }

    // Handle action state changes
    LaunchedEffect(actionState) {
        when (actionState) {
            is SuggestionState.Success -> {
                scope.launch {
                    snackbarHostState.showSnackbar((actionState as SuggestionState.Success).message)
                }
                // Reload based on user role
                if (isSuperAdmin) {
                    suggestionViewModel.loadAllSuggestions()
                } else {
                    suggestionViewModel.loadAdminSuggestions()
                }
                suggestionViewModel.resetSuggestionState()
            }
            is SuggestionState.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar((actionState as SuggestionState.Error).message)
                }
                suggestionViewModel.resetSuggestionState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Admin Dashboard", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        if (isSuperAdmin) {
                            Text(
                                text = "Super Admin - Semua Saran",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        if (isSuperAdmin) {
                            suggestionViewModel.loadAllSuggestions()
                        } else {
                            suggestionViewModel.loadAdminSuggestions()
                        }
                    }) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = Color.White)
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Person, "Profil", tint = Color.White)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, "Logout", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryPurple,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8FAFC))
        ) {
            
            // Content
            Box(modifier = Modifier.fillMaxSize()) {
                when (val state = listState) {
                    is SuggestionsListState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = PrimaryPurple
                        )
                    }
                    is SuggestionsListState.Error -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Warning, "Error", tint = Color.Red, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Error: ${state.message}", color = Color.Red)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = {
                                if (isSuperAdmin) {
                                    suggestionViewModel.loadAllSuggestions()
                                } else {
                                    suggestionViewModel.loadAdminSuggestions()
                                }
                            }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                    is SuggestionsListState.Success -> {
                        if (state.suggestions.isEmpty()) {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.CheckCircle, "Empty", tint = Color.Gray, modifier = Modifier.size(64.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Belum ada saran masuk.", color = Color.Gray, fontSize = 16.sp)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(state.suggestions) { suggestion ->
                                    AdminSuggestionItem(
                                        suggestion = suggestion,
                                        showTujuan = isSuperAdmin,
                                        onClick = {
                                            selectedSuggestion = suggestion
                                            selectedStatus = suggestion.status.name
                                            responseText = suggestion.tanggapan?.isiTanggapan 
                                                ?: tanggapanTemplates[suggestion.status.name] 
                                                ?: ""
                                            showDetailDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }

    // Detail & Action Dialog
    if (showDetailDialog && selectedSuggestion != null) {
        AlertDialog(
            onDismissRequest = { showDetailDialog = false },
            title = { 
                Text(
                    "Detail Saran",
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                ) 
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Suggestion info
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Judul:", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                selectedSuggestion?.judul ?: "",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text("Isi:", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                selectedSuggestion?.isi ?: "",
                                fontSize = 14.sp
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row {
                                Text("Kategori: ", fontSize = 12.sp, color = Color.Gray)
                                Text(selectedSuggestion?.kategori ?: "", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Tujuan: ", fontSize = 12.sp, color = Color.Gray)
                                Text(selectedSuggestion?.tujuan ?: "", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            
                            // Show pengirim for Super Admin
                            if (isSuperAdmin && selectedSuggestion?.pengirim != null && selectedSuggestion?.anonim == false) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Pengirim: ", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    "${selectedSuggestion?.pengirim?.nama} (${selectedSuggestion?.pengirim?.nim})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Status selection
                    Text("Ubah Status:", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("MASUK", "DIPROSES", "SELESAI").forEach { status ->
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { 
                                    selectedStatus = status
                                    // Update tanggapan template when status changes
                                    responseText = tanggapanTemplates[status] ?: responseText
                                },
                                label = { Text(status, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = when(status) {
                                        "MASUK" -> Color.Gray
                                        "DIPROSES" -> Color(0xFFFFA000)
                                        "SELESAI" -> Color(0xFF43A047)
                                        else -> PrimaryPurple
                                    },
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Tanggapan input
                    Text("Tanggapan:", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = responseText,
                        onValueChange = { responseText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        placeholder = { Text("Tulis tanggapan...") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            cursorColor = PrimaryPurple
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedSuggestion?.id?.let { id ->
                            // Send tanggapan FIRST (includes status update on backend)
                            if (responseText.isNotBlank()) {
                                suggestionViewModel.respondToSuggestionWithStatus(id, responseText, selectedStatus)
                            } else {
                                // Only update status if no tanggapan
                                suggestionViewModel.updateSuggestionStatus(id, selectedStatus)
                            }
                        }
                        showDetailDialog = false
                        responseText = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    enabled = actionState !is SuggestionState.Loading
                ) {
                    if (actionState is SuggestionState.Loading) {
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
                TextButton(onClick = { showDetailDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun AdminSuggestionItem(
    suggestion: Suggestion, 
    onClick: () -> Unit,
    showTujuan: Boolean = true
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Kategori badge
                Surface(
                    color = PrimaryPurple.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = suggestion.kategori,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Status badge
                Surface(
                    color = when (suggestion.status.name) {
                        "MASUK" -> Color.Gray
                        "DIPROSES" -> Color(0xFFFFA000)
                        "SELESAI" -> Color(0xFF43A047)
                        else -> Color.Black
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = suggestion.status.name,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = suggestion.judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = suggestion.isi,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Tujuan info (always show for clarity)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Send, "Tujuan", modifier = Modifier.size(14.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Tujuan: ${suggestion.tujuan ?: "-"}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            
            // Tanggapan indicator
            if (suggestion.tanggapan != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, "Tanggapan", modifier = Modifier.size(14.dp), tint = Color(0xFF43A047))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Sudah ditanggapi",
                        fontSize = 12.sp,
                        color = Color(0xFF43A047)
                    )
                }
            }
        }
    }
}
