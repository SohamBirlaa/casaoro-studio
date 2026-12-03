package com.casaoro.studio.domain.repository

import com.casaoro.studio.domain.model.AppResult
import com.casaoro.studio.domain.model.AppThemeMode
import com.casaoro.studio.domain.model.AuthSession
import com.casaoro.studio.domain.model.CatalogItem
import com.casaoro.studio.domain.model.CatalogLoadResult
import com.casaoro.studio.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<UserProfile?>
    val sessionExpiredEvents: Flow<Unit>

    suspend fun restoreSession(): UserProfile?
    suspend fun login(email: String, password: String): AppResult<AuthSession>
    suspend fun register(
        email: String,
        password: String,
        fullName: String,
        phone: String?,
    ): AppResult<AuthSession>

    suspend fun logout(): Unit
}

interface CatalogRepository {
    suspend fun loadCatalog(
        group: String? = null,
        categorySlug: String? = null,
        query: String? = null,
    ): AppResult<CatalogLoadResult>

    suspend fun getItemDetail(itemId: String): AppResult<CatalogItem>
}

interface UserRepository {
    val themeMode: Flow<AppThemeMode>

    suspend fun setThemeMode(mode: AppThemeMode)
    suspend fun refreshProfile(): AppResult<UserProfile>
    suspend fun updateProfile(fullName: String, phone: String?): AppResult<UserProfile>
}
