package com.casaoro.studio.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casaoro.studio.domain.model.AppResult
import com.casaoro.studio.domain.model.UserProfile
import com.casaoro.studio.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isRegisterMode: Boolean = false,
    val email: String = "",
    val password: String = "",
    val fullName: String = "",
    val phone: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val fullNameError: String? = null,
    val bannerError: String? = null,
    val isOffline: Boolean = false,
    val isSubmitting: Boolean = false,
    val authenticatedUser: UserProfile? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _splashChecked = MutableStateFlow<Boolean?>(null)
    val splashAuthenticated: StateFlow<Boolean?> = _splashChecked.asStateFlow()

    fun checkSession() {
        viewModelScope.launch {
            val user = authRepository.restoreSession()
            _uiState.update { it.copy(authenticatedUser = user) }
            _splashChecked.value = user != null
        }
    }

    fun toggleMode() {
        _uiState.update {
            it.copy(
                isRegisterMode = !it.isRegisterMode,
                emailError = null,
                passwordError = null,
                fullNameError = null,
                bannerError = null,
                isOffline = false,
            )
        }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, bannerError = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, bannerError = null) }
    }

    fun onFullNameChanged(value: String) {
        _uiState.update { it.copy(fullName = value, fullNameError = null, bannerError = null) }
    }

    fun onPhoneChanged(value: String) {
        _uiState.update { it.copy(phone = value, bannerError = null) }
    }

    fun submit() {
        val current = _uiState.value
        val emailValid = current.email.trim().contains("@") && current.email.trim().contains(".")
        val passwordValid = current.password.length >= 8
        val nameValid = !current.isRegisterMode || current.fullName.trim().length >= 2

        if (!emailValid || !passwordValid || !nameValid) {
            _uiState.update {
                it.copy(
                    emailError = if (emailValid) null else "Enter a valid email address",
                    passwordError = if (passwordValid) null else "Password must be at least 8 characters",
                    fullNameError = if (nameValid) null else "Enter your full name",
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, bannerError = null, isOffline = false) }
            val result = if (current.isRegisterMode) {
                authRepository.register(
                    email = current.email,
                    password = current.password,
                    fullName = current.fullName,
                    phone = current.phone,
                )
            } else {
                authRepository.login(
                    email = current.email,
                    password = current.password,
                )
            }

            when (result) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        authenticatedUser = result.data.user,
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        isOffline = result.isOffline,
                        bannerError = result.message,
                    )
                }
            }
        }
    }
}
