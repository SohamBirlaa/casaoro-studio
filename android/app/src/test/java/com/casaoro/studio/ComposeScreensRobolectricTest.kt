package com.casaoro.studio

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.casaoro.studio.domain.model.AppThemeMode
import com.casaoro.studio.feature.auth.AuthScreen
import com.casaoro.studio.feature.auth.AuthUiState
import com.casaoro.studio.feature.catalog.CatalogBrowseScreen
import com.casaoro.studio.feature.catalog.CatalogUiState
import com.casaoro.studio.feature.profile.ProfileScreen
import com.casaoro.studio.feature.profile.ProfileUiState
import com.casaoro.studio.feature.projects.StudioHomeScreen
import com.casaoro.studio.ui.theme.CasaOroTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ComposeScreensRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun authScreenShowsBrandHeaderAndToggleWorks() {
        var toggled = false
        composeRule.setContent {
            CasaOroTheme(forceReducedMotion = true) {
                AuthScreen(
                    state = AuthUiState(isRegisterMode = false),
                    onEmailChanged = {},
                    onPasswordChanged = {},
                    onFullNameChanged = {},
                    onPhoneChanged = {},
                    onToggleMode = { toggled = true },
                    onSubmit = {},
                    onAuthenticated = {},
                )
            }
        }

        composeRule.onNodeWithText("Welcome back to CasaOro").assertIsDisplayed()
        composeRule.onNodeWithText("Sign Up").performClick()
        assertTrue(toggled)
    }

    @Test
    fun homeScreenDisplaysFourStepProcessAndCredibility() {
        composeRule.setContent {
            CasaOroTheme(forceReducedMotion = true) {
                StudioHomeScreen(
                    user = sampleCustomer(),
                    onExploreCatalog = {},
                    onOpenProfile = {},
                )
            }
        }

        composeRule.onNodeWithText("Designing your dream spaces").assertIsDisplayed()
        composeRule.onNodeWithText("21+ Years").assertIsDisplayed()
        composeRule.onNodeWithText("01").assertIsDisplayed()
        composeRule.onNodeWithText("Initial Consultation").assertIsDisplayed()
        composeRule.onNodeWithText("Final Review").assertIsDisplayed()
    }

    @Test
    fun catalogBrowseShowsOfflineBannerAndItems() {
        val fakeItems = FakeCatalogRepository().items
        val fakeCats = FakeCatalogRepository().categories

        composeRule.setContent {
            CasaOroTheme(forceReducedMotion = true) {
                CatalogBrowseScreen(
                    state = CatalogUiState(
                        isLoading = false,
                        categories = fakeCats,
                        items = fakeItems,
                        fromOfflineCache = true,
                    ),
                    onSelectGroup = {},
                    onSelectCategory = {},
                    onSearchChanged = {},
                    onClearFilters = {},
                    onRetry = {},
                    onItemClick = {},
                )
            }
        }

        composeRule.onNodeWithText("Offline — showing cached CasaOro catalog").assertIsDisplayed()
        composeRule.onNodeWithText("CasaOro L-Shape Modular Kitchen Island Set").assertIsDisplayed()
    }

    @Test
    fun profileScreenShowsVerifiedShowroomAndFactoryDetails() {
        composeRule.setContent {
            CasaOroTheme(darkTheme = true, forceReducedMotion = true) {
                ProfileScreen(
                    state = ProfileUiState(
                        user = sampleCustomer(),
                        themeMode = AppThemeMode.DARK,
                    ),
                    onSelectTheme = {},
                    onSignOut = {},
                    onSignedOutNav = {},
                )
            }
        }

        composeRule.onNodeWithText("Neha Sharma").assertIsDisplayed()
        composeRule.onNodeWithText("Phone & WhatsApp: +91-9990984545").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Factory: Plot No - 52, Bajghera, Sector-112, Gurugram - 122017",
        ).assertIsDisplayed()
    }
}
