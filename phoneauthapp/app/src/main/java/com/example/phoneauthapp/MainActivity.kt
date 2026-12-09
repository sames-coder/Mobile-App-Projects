package com.example.phoneauthapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.phoneauthapp.presentation.auth.AuthViewModel
import com.example.phoneauthapp.ui.theme.PhoneauthappTheme
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val PrimaryGreen = Color(0xFF1BA9BD)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.statusBarColor = PrimaryGreen.toArgb()

        setContent {
            PhoneauthappTheme {

                val systemUiController = rememberSystemUiController()
                SideEffect {
                    systemUiController.setStatusBarColor(
                        color = PrimaryGreen,
                        darkIcons = false
                    )
                }

                val navController = rememberNavController()
                val viewModel: AuthViewModel = hiltViewModel()

                NavGraph(navController, viewModel = viewModel)
            }
        }
    }
}
