package com.example.kotaksaran.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotaksaran.ui.theme.*
import com.example.kotaksaran.ui.viewmodel.SuggestionState
import com.example.kotaksaran.ui.viewmodel.SuggestionViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    suggestionViewModel: SuggestionViewModel,
    onNavigateToMySuggestions: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val suggestionState by suggestionViewModel.suggestionState.collectAsState()
    
    var judul by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }
    var anonim by remember { mutableStateOf(false) }
    var expandedKategori by remember { mutableStateOf(false) }
    var expandedTujuan by remember { mutableStateOf(false) }
    var selectedKategori by remember { mutableStateOf("") }
    var selectedTujuan by remember { mutableStateOf("") }
    
    val kategoriOptions = listOf("AKADEMIK", "FASILITAS", "LAYANAN", "LAINNYA")
    val tujuanOptions = listOf("BAAK", "BAU", "BEM", "DPM", "PRODI_DIVKS", "PRODI_DIVST", "PRODI_DIII", "STAFF", "SATPAM")
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Handle suggestion state
    LaunchedEffect(suggestionState) {
        when (val state = suggestionState) {
            is SuggestionState.Success -> {
                scope.launch {
                    snackbarHostState.showSnackbar(state.message)
                }
                // Clear form
                judul = ""
                isi = ""
                anonim = false
                selectedKategori = ""
                selectedTujuan = ""
                suggestionViewModel.resetSuggestionState()
            }
            is SuggestionState.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar(state.message)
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
                    Text(
                        "Kirim Saran",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                actions = {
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
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Home, "Beranda") },
                    label = { Text("Beranda") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryPurple,
                        selectedTextColor = PrimaryPurple,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = PrimaryPurple.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToMySuggestions,
                    icon = { Icon(Icons.Default.List, "Saran Saya") },
                    label = { Text("Saran Saya") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryPurple,
                        selectedTextColor = PrimaryPurple,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = PrimaryPurple.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToProfile,
                    icon = { Icon(Icons.Default.Person, "Profil") },
                    label = { Text("Profil") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryPurple,
                        selectedTextColor = PrimaryPurple,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = PrimaryPurple.copy(alpha = 0.2f)
                    )
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8FAFC)) // Milky White background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Welcome Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PrimaryPurple
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.MailOutline,
                            "Saran",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            "Sampaikan Aspirasimu!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                
                // Form Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Judul Input
                        OutlinedTextField(
                            value = judul,
                            onValueChange = { judul = it },
                            label = { Text("Judul Saran", color = Color.Gray) },
                            leadingIcon = {
                                Icon(Icons.Default.Edit, "Judul", tint = PrimaryPurple)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = Color.Gray
                            ),
                            singleLine = true,
                            supportingText = {
                                Text(
                                    "Minimal 5 karakter",
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        )
                        
                        // Isi Input
                        OutlinedTextField(
                            value = isi,
                            onValueChange = { isi = it },
                            label = { Text("Isi Saran", color = Color.Gray) },
                            leadingIcon = {
                                Icon(Icons.Default.Create, "Isi", tint = PrimaryPurple)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = Color.Gray
                            ),
                            maxLines = 8,
                            supportingText = {
                                Text(
                                    "Minimal 10 karakter",
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        )
                        
                        // Tujuan Dropdown (Kepada Siapa)
                        ExposedDropdownMenuBox(
                            expanded = expandedTujuan,
                            onExpandedChange = { expandedTujuan = !expandedTujuan }
                        ) {
                            OutlinedTextField(
                                value = if (selectedTujuan.isEmpty()) "Pilih Tujuan" else selectedTujuan,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Kirim Ke", color = Color.Gray) },
                                leadingIcon = {
                                    Icon(Icons.Default.Person, "Tujuan", tint = PrimaryPurple)
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTujuan)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black,
                                    focusedBorderColor = PrimaryPurple,
                                    unfocusedBorderColor = Color.Gray
                                )
                            )
                            
                            ExposedDropdownMenu(
                                expanded = expandedTujuan,
                                onDismissRequest = { expandedTujuan = false }
                            ) {
                                tujuanOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            selectedTujuan = option
                                            expandedTujuan = false
                                        }
                                    )
                                }
                            }
                        }
                        
                        // Kategori Dropdown
                        ExposedDropdownMenuBox(
                            expanded = expandedKategori,
                            onExpandedChange = { expandedKategori = !expandedKategori }
                        ) {
                            OutlinedTextField(
                                value = if (selectedKategori.isEmpty()) "Pilih Kategori" else selectedKategori,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Kategori", color = Color.Gray) },
                                leadingIcon = {
                                    Icon(Icons.Default.List, "Kategori", tint = PrimaryPurple)
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedKategori)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black,
                                    focusedBorderColor = PrimaryPurple,
                                    unfocusedBorderColor = Color.Gray
                                )
                            )
                            
                            ExposedDropdownMenu(
                                expanded = expandedKategori,
                                onDismissRequest = { expandedKategori = false }
                            ) {
                                kategoriOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            selectedKategori = option
                                            expandedKategori = false
                                        }
                                    )
                                }
                            }
                        }
                        
                        // Anonymous Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Lock,
                                    "Anonim",
                                    tint = PrimaryPurple
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Kirim Anonim",
                                    color = Color.Black,
                                    fontSize = 16.sp
                                )
                            }
                            Switch(
                                checked = anonim,
                                onCheckedChange = { anonim = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PrimaryPurple,
                                    checkedTrackColor = PrimaryPurple.copy(0.5f)
                                )
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Submit Button
                        Button(
                            onClick = {
                                suggestionViewModel.submitSuggestion(
                                    judul, isi, anonim, selectedKategori, selectedTujuan
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryPurple
                            ),
                            enabled = suggestionState !is SuggestionState.Loading
                        ) {
                            if (suggestionState is SuggestionState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    Icons.Default.Send,
                                    "Kirim",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "KIRIM SARAN",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
