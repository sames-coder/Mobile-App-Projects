package com.example.phoneauthapp.presentation.auth.SignUp

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneauthapp.presentation.auth.AuthViewModel
import com.google.android.recaptcha.RecaptchaAction

/**
 * Ro'yxatdan o'tish sahifasi uchun asosiy Composable.
 */
@Composable
fun SignUpScreen(
    viewModel: AuthViewModel,
    onSignUpSuccess: (String) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("worker") }


    // ❗ Xatoliklarni ko'rsatish va tozalash
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { rawMessage ->
            val userFriendlyMessage = when {
                // 1. Parol talabini tekshirish
                rawMessage.contains("Password should be at least 6 characters", ignoreCase = true) ->
                    "Parol kamida 6 belgidan iborat bo'lishi kerak. Iltimos, tekshiring."

                // 2. Foydalanuvchi mavjudligini tekshirish (SignUp uchun odatiy)
                rawMessage.contains("user with this email already exists", ignoreCase = true) ->
                    "Ushbu email bilan hisob allaqachon mavjud. Iltimos, kirish qiling."

                // 3. Umumiy Firebase Authentication xatolarini foydalanuvchiga moslashtirish
                rawMessage.contains("The email address is badly formatted", ignoreCase = true) ->
                    "Email manzili noto'g'ri formatda kiritilgan."

                // Boshqa xatoliklar uchun asl xabarni ishlatish
                else -> rawMessage
            }

            // Foydalanuvchiga tushunarli xabarni ko'rsatish
            Toast.makeText(context, userFriendlyMessage, Toast.LENGTH_LONG).show()

            // Xatolikni ko'rsatgandan so'ng tozalash
            viewModel.clearError()
        }
    }

    RegisterCard(
        modifier = Modifier.fillMaxSize(), // Ekranni to'liq qoplash
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        confirmPassword = confirmPassword,
        onConfirmPasswordChange = { confirmPassword = it },
        selectedRole = selectedRole,
        onRoleChange = { selectedRole = it },
        onBackClick = onNavigateToLogin,
        onSignUpClick = {
            when {
                email.isBlank() || password.isBlank() || confirmPassword.isBlank() -> {
                    Toast.makeText(context, "Iltimos, barcha maydonlarni to‘ldiring!", Toast.LENGTH_LONG).show()
                }
                password != confirmPassword -> {
                    Toast.makeText(context, "Parollar mos kelmadi!", Toast.LENGTH_LONG).show()
                }
                else -> {
                    viewModel.signUp(email, password, selectedRole, context) {
                        onSignUpSuccess(selectedRole)
                    }
                }
            }
        },
        onNavigateToLogin = onNavigateToLogin,
        isLoading = state.isLoading
    )
}

// --------------------------------------------------------------------------------------
// --- Composable'larga ajratish ---

/**
 * Ekrandagi asosiy kontentni ushlab turuvchi Card.
 */
@Composable
fun RegisterCard(
    modifier: Modifier,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    selectedRole: String,
    onRoleChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onNavigateToLogin: () -> Unit,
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
            RegisterHeader(onBackClick)
            Spacer(Modifier.height(36.dp))

            RegisterForm(
                email = email,
                onEmailChange = onEmailChange,
                password = password,
                onPasswordChange = onPasswordChange,
                confirmPassword = confirmPassword,
                onConfirmPasswordChange = onConfirmPasswordChange,
                selectedRole = selectedRole,
                onRoleChange = onRoleChange,
                onSignUpClick = onSignUpClick,
                isLoading = isLoading
            )

            Spacer(Modifier.height(24.dp))
            AlreadyHaveAccountSection(onNavigateToLogin)
        }
    }
}

/**
 * Sarlavha qismi (ArrowBack ikonka va matnlar).
 */
@Composable
fun RegisterHeader(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(top = 20.dp),
        horizontalAlignment = Alignment.Start

    ) {
        // Orqaga qaytish tugmasi
        IconButton(onClick = onBackClick) {
            Icon(
                Icons.Filled.ArrowBack,
                contentDescription = "Orqaga",
                Modifier.size(32.dp),
                tint = Color.Black
            )
        }

        Spacer(Modifier.height(16.dp))

        Column {
            Text(
                "Register Account",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                "Fill your details or continue \nwith social media",
                fontSize = 16.sp,
                color = Color.Gray
            )
        }
    }
}


/**
 * Kirish maydonlari, Rol tanlash va "Sign Up" tugmasi.
 */
@Composable
fun RegisterForm(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    selectedRole: String,
    onRoleChange: (String) -> Unit,
    onSignUpClick: () -> Unit,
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

        // 1. Parol maydoni
        PasswordTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = "Password"
        )

        Spacer(Modifier.height(16.dp))

        // 2. Parolni tasdiqlash maydoni
        PasswordTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = "Confirm Password"
        )

        Spacer(Modifier.height(24.dp))

        // --- Rol Tanlash Qismi ---
        RoleSelection(selectedRole = selectedRole, onRoleChange = onRoleChange)
        Spacer(Modifier.height(24.dp))
        // --- Rol Tanlash Qismi tugadi ---

        val isFormValid =  email.isNotBlank() && password.isNotBlank() &&
                confirmPassword.isNotBlank() && password == confirmPassword

        Button(
            onClick = onSignUpClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp)),
            enabled = !isLoading && isFormValid,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("SIGN UP", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Rol tanlash Composable'i (Worker/Employer).
 */
@Composable
fun RoleSelection(selectedRole: String, onRoleChange: (String) -> Unit) {

    val radioColors = RadioButtonDefaults.colors(
        selectedColor = MaterialTheme.colorScheme.primary,
        unselectedColor = Color.Gray
    )

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
        Text("Selected role:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selectedRole == "worker",
                    onClick = { onRoleChange("worker") },
                    colors = radioColors
                )
                Text("Worker", fontSize = 14.sp)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selectedRole == "employer",
                    onClick = { onRoleChange("employer") },
                    colors = radioColors
                )
                Text("Employer", fontSize = 14.sp)
            }
        }
    }
}


/**
 * "Already Have Account? Log in" qismi.
 */
@Composable
fun AlreadyHaveAccountSection(onNavigateToLogin: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text("Already Have Account?", fontSize = 12.sp, color = Color.Gray)
        Spacer(Modifier.width(4.dp))
        TextButton(onClick = onNavigateToLogin, contentPadding = PaddingValues(0.dp)) {
            Text(
                "Log in",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Umumiy matn kiritish maydoni (Chegarasiz va fonga ega).
 */
@Composable
fun CustomOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 14.sp, color = Color.Gray) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            // Chegaralarni olib tashlash
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            // Fon rangini berish
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor =  MaterialTheme.colorScheme.surfaceVariant,

            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = Color.Gray,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedLeadingIconColor = Color.Gray
        )
    )
}

/**
 * Parol kiritish maydoni (Ko'rinishni o'zgartirish ikonkalari bilan).
 */
@Composable
fun PasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Password"
) {
    var passwordVisibility by remember { mutableStateOf(false) }

    CustomOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        visualTransformation = if (passwordVisibility) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            val image = if (passwordVisibility) Icons.Filled.Visibility else Icons.Filled.VisibilityOff

            IconButton(onClick = { passwordVisibility = !passwordVisibility }) {
                Icon(imageVector = image, contentDescription = "Parol ko'rinishi", tint = Color.Gray)
            }
        }
    )
}