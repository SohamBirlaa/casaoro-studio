package com.casaoro.studio.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.casaoro.studio.domain.model.UserProfile
import com.casaoro.studio.domain.model.UserRole
import com.casaoro.studio.domain.repository.AuthRepository
import com.casaoro.studio.feature.auth.AuthScreen
import com.casaoro.studio.feature.auth.AuthViewModel
import com.casaoro.studio.feature.auth.SplashScreen
import com.casaoro.studio.feature.catalog.CatalogBrowseScreen
import com.casaoro.studio.feature.catalog.CatalogItemDetailScreen
import com.casaoro.studio.feature.catalog.CatalogViewModel
import com.casaoro.studio.feature.profile.ProfileScreen
import com.casaoro.studio.feature.profile.ProfileViewModel
import com.casaoro.studio.feature.projects.StudioHomeScreen
import com.casaoro.studio.ui.components.CasaOroEmptyState
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Splash : Route

    @Serializable
    data object Auth : Route

    @Serializable
    data object Home : Route

    @Serializable
    data object Catalog : Route

    @Serializable
    data class ItemDetail(val itemId: String) : Route

    @Serializable
    data object Admin : Route

    @Serializable
    data object Profile : Route
}

private data class TopTab(
    val route: Route,
    val label: String,
    val icon: ImageVector,
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CasaOroNavHost(
    authRepository: AuthRepository,
) {
    val navController = rememberNavController()
    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(authRepository) {
        authRepository.sessionExpiredEvents.collect {
            navController.navigate(Route.Auth) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val showBottomBar = currentDest?.let { dest ->
        dest.hasRoute<Route.Home>() ||
            dest.hasRoute<Route.Catalog>() ||
            dest.hasRoute<Route.Admin>() ||
            dest.hasRoute<Route.Profile>()
    } ?: false

    val tabs = remember(currentUser?.role) {
        buildList {
            add(TopTab(Route.Home, "Home", Icons.Rounded.Home))
            add(TopTab(Route.Catalog, "Catalog", Icons.Rounded.Category))
            if (currentUser?.role == UserRole.ADMIN || currentUser?.role == UserRole.DESIGNER) {
                add(TopTab(Route.Admin, "Admin", Icons.Rounded.AdminPanelSettings))
            }
            add(TopTab(Route.Profile, "Profile", Icons.Rounded.Person))
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        val selected = when (tab.route) {
                            Route.Home -> currentDest?.hasRoute<Route.Home>() == true
                            Route.Catalog -> currentDest?.hasRoute<Route.Catalog>() == true
                            Route.Admin -> currentDest?.hasRoute<Route.Admin>() == true
                            Route.Profile -> currentDest?.hasRoute<Route.Profile>() == true
                            else -> false
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        SharedTransitionLayout {
            NavHost(
                navController = navController,
                startDestination = Route.Splash,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                composable<Route.Splash> {
                    val vm: AuthViewModel = hiltViewModel()
                    val splashAuthed by vm.splashAuthenticated.collectAsState()
                    SplashScreen(
                        splashAuthenticated = splashAuthed,
                        onStartCheck = vm::checkSession,
                        onNavigateAuth = {
                            navController.navigate(Route.Auth) {
                                popUpTo<Route.Splash> { inclusive = true }
                            }
                        },
                        onNavigateHome = {
                            navController.navigate(Route.Home) {
                                popUpTo<Route.Splash> { inclusive = true }
                            }
                        },
                    )
                }

                composable<Route.Auth> {
                    val vm: AuthViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsState()
                    AuthScreen(
                        state = state,
                        onEmailChanged = vm::onEmailChanged,
                        onPasswordChanged = vm::onPasswordChanged,
                        onFullNameChanged = vm::onFullNameChanged,
                        onPhoneChanged = vm::onPhoneChanged,
                        onToggleMode = vm::toggleMode,
                        onSubmit = vm::submit,
                        onAuthenticated = {
                            navController.navigate(Route.Home) {
                                popUpTo<Route.Auth> { inclusive = true }
                            }
                        },
                    )
                }

                composable<Route.Home> {
                    StudioHomeScreen(
                        user = currentUser,
                        onExploreCatalog = {
                            navController.navigate(Route.Catalog) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                            }
                        },
                        onOpenProfile = {
                            navController.navigate(Route.Profile) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable<Route.Catalog> {
                    val vm: CatalogViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsState()
                    CatalogBrowseScreen(
                        state = state,
                        onSelectGroup = vm::selectGroup,
                        onSelectCategory = vm::selectCategory,
                        onSearchChanged = vm::onSearchChanged,
                        onClearFilters = vm::clearFilters,
                        onRetry = vm::loadCatalog,
                        onItemClick = { itemId ->
                            navController.navigate(Route.ItemDetail(itemId))
                        },
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@composable,
                    )
                }

                composable<Route.ItemDetail> { entry ->
                    val route = entry.toRoute<Route.ItemDetail>()
                    val vm: CatalogViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsState()
                    CatalogItemDetailScreen(
                        itemId = route.itemId,
                        state = state,
                        onLoadItem = vm::loadItemDetail,
                        onBack = { navController.popBackStack() },
                        onAddToPlanNotice = { name ->
                            scope.launch {
                                snackbarHostState.showSnackbar("$name queued for Phase 7 2D Planner")
                            }
                        },
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@composable,
                    )
                }

                composable<Route.Admin> {
                    AdminPreviewGate(user = currentUser)
                }

                composable<Route.Profile> {
                    val vm: ProfileViewModel = hiltViewModel()
                    val state by vm.uiState.collectAsState()
                    ProfileScreen(
                        state = state,
                        onSelectTheme = vm::setThemeMode,
                        onSignOut = vm::signOut,
                        onSignedOutNav = {
                            navController.navigate(Route.Auth) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminPreviewGate(user: UserProfile?) {
    val allowed = user?.role == UserRole.ADMIN || user?.role == UserRole.DESIGNER
    Box(modifier = Modifier.fillMaxSize()) {
        if (allowed) {
            CasaOroEmptyState(
                title = "CasaOro Coordinator Desk",
                subtitle = "Leads, consultation calendar, catalog CRUD, and role management " +
                    "will activate here in Phase 11.",
            )
        } else {
            CasaOroEmptyState(
                title = "Coordinator Access Only",
                subtitle = "This area is restricted to CasaOro Designers and Admins.",
            )
        }
    }
}
