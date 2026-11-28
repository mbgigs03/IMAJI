package com.learn.imajireborn.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.learn.imajireborn.connect.RetrofitClient
import com.learn.imajireborn.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val prefs = application.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = RetrofitClient.api.loginUser(LoginRequest(email, password))
                val user = response.user
                val accessToken = response.access_token
                val metadata = user.user_metadata ?: emptyMap()

                val role = metadata["role"]?.toString() ?: "user"
                val fullName = metadata["name"]?.toString() ?: email.substringBefore("@")

                prefs.edit()
                    .putString("user_id", user.id)
                    .putString("email", email)
                    .putString("access_token", accessToken)
                    .putString("role", role)
                    .putString("full_name", fullName)
                    .apply()

                _authState.value = AuthState.Success(role)

            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login gagal")
            }
        }
    }

    fun register(email: String, password: String, fullName: String, role: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val registerResponse = RetrofitClient.api.registerUser(
                    RegisterRequest(
                        email = email,
                        password = password,
                        data = mapOf(
                            "role" to role,
                            "name" to fullName
                        )
                    )
                )

                val userId = registerResponse.user.id

                val profile = UserProfile(
                    id = userId,
                    full_name = fullName,
                    photo_url = null
                )
                RetrofitClient.api.createUserProfile(profile)

                prefs.edit()
                    .putString("user_id", userId)
                    .putString("role", role)
                    .putString("full_name", fullName)
                    .apply()

                _authState.value = AuthState.Success(role)

            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registrasi gagal")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
    fun getCurrentUserId(): String? {
        return prefs.getString("user_id", null)
    }

    sealed class AuthState {
        data object Idle : AuthState()
        data object Loading : AuthState()
        data class Success(val role: String) : AuthState()
        data class Error(val message: String) : AuthState()
    }
}
