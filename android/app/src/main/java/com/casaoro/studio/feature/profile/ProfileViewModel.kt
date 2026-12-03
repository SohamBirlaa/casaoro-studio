package com.casaoro.studio.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casaoro.studio.domain.model.AppResult
import com.casaoro.studio.domain.model.AppThemeMode
import com.casaoro.studio.domain.model.UserProfile
import com.casaoro.studio.domain.repository.AuthRepository
import com.casaoro.studio.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserProfile? = null,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val isRefreshing: Boolean = false,
    val statusMessage: String? = null,
    val signedOut: Boolean = false,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

    private val statusState = MutableStateFlow(StatusFlags())

    val uiState: StateFlow<ProfileUiState> = combine(
        authRepository.currentUser,
        userRepository.themeMode,
        statusState,
    ) { user, theme, flags ->
        ProfileUiState(
            user = user,
            themeMode = theme,
            isRefreshing = flags.isRefreshing,
            statusMessage = flags.message,
            signedOut = flags.signedOut,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(),
    )

    fun refresh() {
        viewModelScope.launch {
            statusState.update { it.copy(isRefreshing = true, message = null) }
            when (val res = userRepository.refreshProfile()) {
                is AppResult.Success -> statusState.update { it.copy(isRefreshing = false) }
                is AppResult.Error -> statusState.update {
                    it.copy(isRefreshing = false, message = res.message)
                }
            }
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            userRepository.setThemeMode(mode)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.logout()
            statusState.update { it.copy(signedOut = true) }
        }
    }

    private data class StatusFlags(
        val isRefreshing: Boolean = false,
        val message: String? = null,
        val signedOut: Boolean = false,
    )
}
