package com.example.phoneauthapp.presentation.auth.LogIn

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneauthapp.R
import com.example.phoneauthapp.presentation.auth.AuthViewModel
import com.example.phoneauthapp.presentation.auth.SignUp.CustomOutlinedTextField
import com.example.phoneauthapp.presentation.auth.SignUp.PasswordTextField

/**
 * Kirish sahifasi uchun asosiy Composable.
 */
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (String) -> Unit,
    onNavigateToSignUp: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // ❗ YANGILANGAN: Xatolik xabarini ko'rsatish va tozalash
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            viewModel.clearError() // Xatolikni ko'rsatgandan so'ng tozalaymiz
        }
    }

    LoginCard(
        modifier = Modifier.fillMaxSize(), // Ekranni to'liq qoplaydi
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        onLoginClick = {
            viewModel.login(email, password, context, onLoginSuccess)
        },
        onNavigateToSignUp = onNavigateToSignUp,
        isLoading = state.isLoading
    )
}
/**
 * Ekrandagi asosiy kontentni ushlab turuvchi Card.
 */
@Composable
fun LoginCard(
    modifier: Modifier = Modifier.fillMaxSize(),
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    isLoading: Boolean
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(64.dp))
            LoginHeader()
            Spacer(Modifier.height(12.dp))

            Image(
                painter = painterResource(id = R.drawable.ic_login), // Rasmni o'zgartiring!
                contentDescription = "Find a Perfect Job Match Illustration",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxHeight(0.2f) // Yuqori maydonning 80% qismini egallaydi
                    .aspectRatio(1f, matchHeightConstraintsFirst = false)
                    .clip(RoundedCornerShape(12.dp)) // Kvadrat nisbatini saqlaydi
                    .background(Color.Transparent),


                )

            Spacer(Modifier.height(24.dp))

            LoginForm(
                email = email,
                onEmailChange = onEmailChange,
                password = password,
                onPasswordChange = onPasswordChange,
                onLoginClick = onLoginClick,
                isLoading = isLoading
            )

            Spacer(Modifier.height(24.dp))

            // Hisobingiz yo'qmi qismi (SignUp'dan olingan)
            DoNotHaveAccountSection(onNavigateToSignUp)
        }
    }
}


/**
 * Sarlavha qismi.
 */
@Composable
fun LoginHeader() {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(top = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(){
            Text(
                "Welcome to Login",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                "Sign in to continue your journey",
                fontSize = 16.sp,
                color = Color.Gray
            )
        }
    }
}


/**
 * Email va Parol kiritish maydonlari hamda "Log In" tugmasi.
 */
@Composable
fun LoginForm(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    isLoading: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        // Email maydoni
        CustomOutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Email-Address",
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        )

        Spacer(Modifier.height(16.dp))

        // Parol maydoni
        PasswordTextField(
            value = password,
            onValueChange = onPasswordChange
        )

        // Parolni unutish
        ForgotPasswordSection()

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp)),
            enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("LOG IN", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}


/**
 * Parolni unutish qismi.
 */
@Composable
fun ForgotPasswordSection() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = { /* Parolni tiklash logikasi bu yerga qo'shiladi */ }, contentPadding = PaddingValues(0.dp)) {
            Text(
                "Forgot Password?",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}


/**
 * "Don't Have Account? Sign up" qismi.
 * (Bu funksiya SignUp paketidan import qilinishi mumkin, ammo to'liqlik uchun bu yerda saqlandi)
 */
@Composable
fun DoNotHaveAccountSection(onNavigateToSignUp: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text("Don't Have Account?", fontSize = 12.sp, color = Color.Gray)
        Spacer(Modifier.width(4.dp))
        TextButton(onClick = onNavigateToSignUp, contentPadding = PaddingValues(0.dp)) {
            Text(
                "Sign up",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}