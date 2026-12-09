package com.example.budilnikapp.AppNavHost


import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.BlendMode.Companion.Screen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.budilnikapp.view.AlarmListScreen
import com.example.budilnikapp.view.AlarmViewModel
import com.example.budilnikapp.view.SettingScreen

@Composable
fun MainNavHost(viewModel: AlarmViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            AlarmListScreen(viewModel,navController)
        }
        composable("setting") {
            SettingScreen(navController)
        }
    }
}
