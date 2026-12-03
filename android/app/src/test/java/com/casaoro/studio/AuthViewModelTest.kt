package com.casaoro.studio

import com.casaoro.studio.domain.model.AppResult
import com.casaoro.studio.feature.auth.AuthViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun submitWithInvalidEmailAndShortPasswordSetsFieldErrors() {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        vm.onEmailChanged("bad-email")
        vm.onPasswordChanged("123")
        vm.submit()

        val state = vm.uiState.value
        assertNotNull(state.emailError)
        assertNotNull(state.passwordError)
        assertNull(state.authenticatedUser)
    }

    @Test
    fun loginSuccessUpdatesAuthenticatedUser() {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)

        vm.onEmailChanged("customer@casaoro.demo")
        vm.onPasswordChanged("ChangeMeCustomer123!")
        vm.submit()

        val state = vm.uiState.value
        assertFalse(state.isSubmitting)
        assertEquals("customer@casaoro.demo", state.authenticatedUser?.email)
    }

    @Test
    fun offlineErrorSetsOfflineFlagAndBanner() {
        val repo = FakeAuthRepository().apply {
            loginResult = AppResult.Error("Offline", isOffline = true, code = "OFFLINE")
        }
        val vm = AuthViewModel(repo)

        vm.onEmailChanged("customer@casaoro.demo")
        vm.onPasswordChanged("ChangeMeCustomer123!")
        vm.submit()

        assertTrue(vm.uiState.value.isOffline)
        assertEquals("Offline", vm.uiState.value.bannerError)
    }

    @Test
    fun checkSessionRestoresExistingUser() {
        val repo = FakeAuthRepository().apply {
            restoredUser = sampleCustomer()
        }
        val vm = AuthViewModel(repo)
        vm.checkSession()

        assertEquals(true, vm.splashAuthenticated.value)
        assertEquals("Neha Sharma", vm.uiState.value.authenticatedUser?.fullName)
    }
}
