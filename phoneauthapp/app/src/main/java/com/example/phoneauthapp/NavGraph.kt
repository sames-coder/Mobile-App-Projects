package com.example.phoneauthapp

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import com.example.phoneauthapp.presentation.auth.AuthViewModel
import com.example.phoneauthapp.presentation.auth.LogIn.LoginScreen
import com.example.phoneauthapp.presentation.auth.SignUp.SignUpScreen
import com.example.phoneauthapp.presentation.auth.SplashScreen
import com.example.phoneauthapp.presentation.auth.WelcomeScreen
import com.example.phoneauthapp.presentation.home.EmployerHomeScreen
import com.example.phoneauthapp.presentation.home.WorkerHomeScreen
/**
 * Ilovadagi barcha navigatsiya manzillari.
 */
sealed class Screen(val route: String) {
    object Splash : Screen("splash") // Har doim birinchi boshlanish nuqtasi
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object WorkerHome : Screen("worker_home")
    object EmployerHome : Screen("employer_home")
}

@Composable
fun NavGraph(navController: NavHostController, viewModel: AuthViewModel) {

    // Eslatma: Role va login holatini tekshirish endi asosan SplashScreen ichida amalga oshiriladi.
    // NavHost esa har doim SplashScreen dan boshlanadi.
    val startDestination = Screen.Splash.route

    NavHost(navController = navController, startDestination = startDestination) {

        // 1. ✨ SPLASH SCREEN: Asosiy kirish nuqtasi. Login holatini tekshiradi.
        composable(Screen.Splash.route) {
            SplashScreen(
                viewModel = viewModel,
                onNavigate = { route ->
                    // Ma'lumotlar yuklangach, kerakli ekranga o'tamiz
                    navController.navigate(route) {
                        // Splash screen'ni stackdan olib tashlaymiz
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // 2. WELCOME SCREEN: Tizimga kirmagan foydalanuvchilar uchun birinchi ekran.
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onGetStartedClick = {
                    // Loginga o'tamiz va Welcome'ni stackdan olib tashlaymiz
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        // 3. LOGIN SCREEN
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { role ->
                    // Kirish muvaffaqiyatli bo'lsa, Home screen'ga o'tamiz
                    val homeRoute = if(role == "worker") Screen.WorkerHome.route else Screen.EmployerHome.route
                    navController.navigate(homeRoute) {
                        popUpTo(Screen.Login.route) { inclusive = true } // Login'ni stackdan tozalaymiz
                    }
                },
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) }
            )
        }

        // 4. SIGN UP SCREEN
        composable(Screen.SignUp.route) {
            SignUpScreen(
                viewModel = viewModel,
                onSignUpSuccess = { role ->
                    // Ro'yxatdan o'tish muvaffaqiyatli bo'lsa, Home screen'ga o'tamiz
                    val homeRoute = if(role == "worker") Screen.WorkerHome.route else Screen.EmployerHome.route
                    navController.navigate(homeRoute) {
                        popUpTo(Screen.SignUp.route) { inclusive = true } // SignUp'ni stackdan tozalaymiz
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        // 5. WORKER HOME SCREEN
        composable(Screen.WorkerHome.route) {
            WorkerHomeScreen(
                viewModel = viewModel,
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Screen.Splash.route) { // Chiqib ketgach, Splash orqali Welcome/Login ga qaytamiz
                        popUpTo(0) // Butun stackni tozalash
                    }
                }
            )
        }

        // 6. EMPLOYER HOME SCREEN
        composable(Screen.EmployerHome.route) {
            EmployerHomeScreen(
                viewModel = viewModel,
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Screen.Splash.route) { // Chiqib ketgach, Splash orqali Welcome/Login ga qaytamiz
                        popUpTo(0)
                    }
                }
            )
        }
    }
}