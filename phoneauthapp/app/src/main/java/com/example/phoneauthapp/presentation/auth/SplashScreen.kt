package com.example.phoneauthapp.presentation.auth


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: AuthViewModel,
    onNavigate: (String) -> Unit // Keyingi ekranga o'tish funksiyasi
) {
    // 1. Foydalanuvchi ma'lumotlarini tezda olish
    val isLoggedIn by viewModel.isUserLoggedIn.collectAsState(initial = false)
    val currentRole by viewModel.currentRole.collectAsState()

    LaunchedEffect(key1 = true) {
        // Ma'lumotlarni yuklash uchun biroz vaqt berish (opsional, lekin tavsiya etiladi)
        delay(500)

        val nextRoute = when {
            // Tizimga kirgan VA Role aniqlangan bo'lsa, Home ga o'tamiz
            isLoggedIn && currentRole != null -> {
                if (currentRole == "worker") "worker_home" else "employer_home"
            }
            // Aks holda, Welcome ekraniga o'tamiz (Tizimga kirmagan)
            else -> "welcome"
        }

        // Keyingi ekranga yo'naltiramiz
        onNavigate(nextRoute)
    }

    // 2. Yuklanish animatsiyasini ko'rsatish
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary), // O'zingizning asosiy rangingizni kiriting
        contentAlignment = Alignment.Center
    ) {
        // Oq rangli progress indikatori (yoki ilova logosi)
        CircularProgressIndicator(color = Color.White)
    }
}