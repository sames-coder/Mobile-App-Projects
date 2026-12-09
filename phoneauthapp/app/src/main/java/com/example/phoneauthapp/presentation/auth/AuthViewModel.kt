package com.example.phoneauthapp.presentation.auth

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneauthapp.data.datastore.UserPreferences
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class AuthState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    // Foydalanuvchi rolini saqlash uchun StateFlow
    private val _currentRole = MutableStateFlow<String?>(null)
    val currentRole: StateFlow<String?> = _currentRole.asStateFlow()

    // Foydalanuvchi kirganligini tekshirish uchun Flow
    val isUserLoggedIn: Flow<Boolean> = _currentRole.map { role ->
        // Rol mavjud VA Firebase foydalanuvchisi kirgan VA Email tasdiqlangan bo'lsa
        !role.isNullOrEmpty() && auth.currentUser != null && auth.currentUser?.isEmailVerified == true
    }

    val currentUser get() = auth.currentUser

    init {
        // ViewModel ishga tushganda rolni yuklashga urinish
        loadUserRole()
    }

    // ✨ YANGILANDI: DataStore'dan rolni yuklash (getRole() orqali)
    fun loadUserRole() {
        viewModelScope.launch {
            // getRole() Flow'ni to'xtatib, qiymatni tezda olib beradi
            val role = userPreferences.getRole()
            _currentRole.value = role
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun signUp(email: String, password: String, role: String, context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthState(isLoading = true)
            try {
                auth.createUserWithEmailAndPassword(email, password).await()
                auth.currentUser?.sendEmailVerification()?.await()

                // 1. Rolni DataStore'da saqlaymiz
                userPreferences.saveRole(role)

                // 2. Rolni ViewModel'dagi StateFlow'ga o'rnatamiz
                _currentRole.value = role

                Toast.makeText(context, "Tasdiqlash uchun email yuborildi.", Toast.LENGTH_LONG).show()

                _state.value = _state.value.copy(isLoading = false)
            } catch (e: Exception) {

                val errorMessage = if (e is com.google.firebase.auth.FirebaseAuthUserCollisionException) {
                    "Bu email bilan foydalanuvchi allaqachon ro‘yxatdan o‘tgan!"
                } else {
                    e.message ?: "Ro'yxatdan o'tishda noma'lum xatolik!"
                }

                _state.value = AuthState(errorMessage = errorMessage, isLoading = false)
            }
        }
    }


    fun login(email: String, password: String,context: Context, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            _state.value = AuthState(isLoading = true)
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                val user = result.user

                if (user != null) {
                    when {
                        !user.isEmailVerified -> {
                            _state.value = AuthState(errorMessage = "Email hali tasdiqlanmagan. Iltimos, emailingizni tekshiring!", isLoading = false)
                            auth.signOut()
                            userPreferences.clearRole()
                        }
                        else -> {
                            // ✨ YANGILANDI: getRole() orqali rolni olamiz
                            val role = userPreferences.getRole()
                            if (role != null) {
                                _currentRole.value = role
                                onSuccess(role)
                                _state.value = _state.value.copy(isLoading = false)
                            } else {
                                _state.value = AuthState(errorMessage = "Role ma'lumot topilmadi!", isLoading = false)
                            }
                        }
                    }
                } else {
                    _state.value = AuthState(errorMessage = "Kirishda xatolik! Foydalanuvchi topilmadi.", isLoading = false)
                }
            } catch (e: Exception) {

                val errorMessage = when (e) {
                    is com.google.firebase.auth.FirebaseAuthInvalidUserException -> "Bunday foydalanuvchi mavjud emas. Iltimos, ro‘yxatdan o‘ting."
                    is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException -> "Email yoki parol noto‘g‘ri!"
                    else -> e.localizedMessage ?: "Kirishda noma’lum xatolik yuz berdi!"
                }

                _state.value = AuthState(errorMessage = errorMessage, isLoading = false)
            }
        }
    }

    fun logout() {
        auth.signOut()
        viewModelScope.launch {
            _currentRole.value = null
        }
    }
}