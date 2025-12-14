package com.example.kotaksaran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.rememberNavController
import com.example.kotaksaran.ui.navigation.AppNavigation
import com.example.kotaksaran.ui.navigation.Screen
import com.example.kotaksaran.ui.theme.KotakSaranTheme
import com.example.kotaksaran.ui.viewmodel.AuthViewModel
import com.example.kotaksaran.ui.viewmodel.SuggestionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KotakSaranTheme {
                val context = LocalContext.current
                val authViewModel = AuthViewModel(context)
                val suggestionViewModel = SuggestionViewModel(context)
                val navController = rememberNavController()
                
                // Load saved token on app start
                LaunchedEffect(Unit) {
                    authViewModel.loadSavedToken()
                }
                
                val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
                
                // Navigate to main if already logged in
                LaunchedEffect(isLoggedIn) {
                    if (isLoggedIn) {
                        navController.navigate(Screen.Main.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
                
                AppNavigation(
                    navController = navController,
                    authViewModel = authViewModel,
                    suggestionViewModel = suggestionViewModel,
                    startDestination = Screen.Splash.route
                )
            }
        }
    }
}