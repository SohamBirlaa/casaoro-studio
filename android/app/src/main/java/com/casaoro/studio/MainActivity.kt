package com.casaoro.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.casaoro.studio.domain.model.AppThemeMode
import com.casaoro.studio.domain.repository.AuthRepository
import com.casaoro.studio.domain.repository.UserRepository
import com.casaoro.studio.ui.navigation.CasaOroNavHost
import com.casaoro.studio.ui.theme.CasaOroTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by userRepository.themeMode.collectAsState(initial = AppThemeMode.SYSTEM)
            val darkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            CasaOroTheme(darkTheme = darkTheme) {
                CasaOroNavHost(authRepository = authRepository)
            }
        }
    }
}
