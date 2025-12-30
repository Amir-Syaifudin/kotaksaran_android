package com.example.kotaksaran.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kotaksaran.ui.screens.LoginScreen
import com.example.kotaksaran.ui.screens.MainScreen
import com.example.kotaksaran.ui.screens.MySuggestionsScreen
import com.example.kotaksaran.ui.screens.AdminDashboardScreen
import com.example.kotaksaran.ui.screens.ProfileScreen
import com.example.kotaksaran.ui.screens.RegisterScreen
import com.example.kotaksaran.ui.screens.SplashScreen
import com.example.kotaksaran.ui.viewmodel.AuthViewModel
import com.example.kotaksaran.ui.viewmodel.SuggestionViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Main : Screen("main")
    object MySuggestions : Screen("my_suggestions")
    object AdminDashboard : Screen("admin_dashboard")
    object Profile : Screen("profile")
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel,
    suggestionViewModel: SuggestionViewModel,
    startDestination: String = Screen.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess = { role ->
                    // Logic redirect based on role
                    // Admin roles should go to AdminDashboard
                    val isAdmin = role.contains("ADMIN") || 
                                  role.contains("BEM") || 
                                  role.contains("DPM") || 
                                  role.contains("PRODI") || 
                                  role.contains("BAAK") || 
                                  role.contains("BAU") || 
                                  role.contains("STAFF") || 
                                  role.contains("SATPAM")
                    
                    if (isAdmin) {
                        navController.navigate(Screen.AdminDashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Main.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                }
            )
        }
        
        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Main.route) {
            MainScreen(
                suggestionViewModel = suggestionViewModel,
                onNavigateToMySuggestions = {
                    navController.navigate(Screen.MySuggestions.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.MySuggestions.route) {
            MySuggestionsScreen(
                suggestionViewModel = suggestionViewModel,
                onNavigateToMain = {
                    navController.popBackStack()
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AdminDashboard.route) {
            val userRole = authViewModel.userRole.collectAsState().value ?: ""
            AdminDashboardScreen(
                suggestionViewModel = suggestionViewModel,
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                userRole = userRole
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onBack = {
                    navController.popBackStack()
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

