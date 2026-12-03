package com.casaoro.studio.data.repository

import com.casaoro.studio.core.network.CasaOroApi
import com.casaoro.studio.core.network.ErrorEnvelopeDto
import com.casaoro.studio.core.network.LoginRequestDto
import com.casaoro.studio.core.network.LogoutRequestDto
import com.casaoro.studio.core.network.RegisterRequestDto
import com.casaoro.studio.core.network.SessionEventBus
import com.casaoro.studio.core.network.UpdateMeRequestDto
import com.casaoro.studio.core.security.TokenStorage
import com.casaoro.studio.data.local.CatalogDao
import com.casaoro.studio.data.local.CatalogItemEntity
import com.casaoro.studio.data.local.CategoryEntity
import com.casaoro.studio.data.local.ItemFinishEntity
import com.casaoro.studio.domain.model.AppResult
import com.casaoro.studio.domain.model.AppThemeMode
import com.casaoro.studio.domain.model.AuthSession
import com.casaoro.studio.domain.model.CatalogItem
import com.casaoro.studio.domain.model.CatalogLoadResult
import com.casaoro.studio.domain.model.UserProfile
import com.casaoro.studio.domain.repository.AuthRepository
import com.casaoro.studio.domain.repository.CatalogRepository
import com.casaoro.studio.domain.repository.UserRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.json.Json
import retrofit2.HttpException

internal fun Throwable.toAppError(json: Json): AppResult.Error {
    return when (this) {
        is IOException -> AppResult.Error(
            message = "Unable to reach CasaOro Studio server. Check your connection.",
            isOffline = true,
            code = "OFFLINE",
        )
        is HttpException -> {
            val raw = response()?.errorBody()?.string()
            val parsed = raw?.let {
                runCatching { json.decodeFromString<ErrorEnvelopeDto>(it) }.getOrNull()
            }
            AppResult.Error(
                message = parsed?.error?.message ?: "Request failed (${code()})",
                isOffline = false,
                code = parsed?.error?.code,
            )
        }
        else -> AppResult.Error(message = message ?: "Unexpected error")
    }
}

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: CasaOroApi,
    private val tokenStorage: TokenStorage,
    private val sessionEventBus: SessionEventBus,
    private val json: Json,
) : AuthRepository {

    override val currentUser: Flow<UserProfile?> = tokenStorage.userFlow
    override val sessionExpiredEvents: Flow<Unit> = sessionEventBus.expired

    override suspend fun restoreSession(): UserProfile? {
        val token = tokenStorage.getAccessToken()
        if (token.isNullOrBlank()) return null
        return tokenStorage.userFlow.firstOrNull()
    }

    override suspend fun login(email: String, password: String): AppResult<AuthSession> {
        return runCatching {
            val dto = api.login(LoginRequestDto(email.trim(), password))
            val session = dto.toDomain()
            tokenStorage.saveSession(session.accessToken, session.refreshToken, session.user)
            session
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { it.toAppError(json) },
        )
    }

    override suspend fun register(
        email: String,
        password: String,
        fullName: String,
        phone: String?,
    ): AppResult<AuthSession> {
        return runCatching {
            val dto = api.register(
                RegisterRequestDto(
                    email = email.trim(),
                    password = password,
                    fullName = fullName.trim(),
                    phone = phone?.trim()?.takeIf { it.isNotEmpty() },
                ),
            )
            val session = dto.toDomain()
            tokenStorage.saveSession(session.accessToken, session.refreshToken, session.user)
            session
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { it.toAppError(json) },
        )
    }

    override suspend fun logout() {
        val refresh = tokenStorage.getRefreshToken()
        if (!refresh.isNullOrBlank()) {
            runCatching { api.logout(LogoutRequestDto(refresh)) }
        }
        tokenStorage.clearSession()
    }
}

@Singleton
class CatalogRepositoryImpl @Inject constructor(
    private val api: CasaOroApi,
    private val dao: CatalogDao,
    private val json: Json,
) : CatalogRepository {

    override suspend fun loadCatalog(
        group: String?,
        categorySlug: String?,
        query: String?,
    ): AppResult<CatalogLoadResult> {
        val networkResult = runCatching {
            val categories = api.listCategories().map { it.toDomain() }
            val itemsResp = api.listItems(
                category = categorySlug,
                group = group,
                query = query?.takeIf { it.isNotBlank() },
                limit = 100,
            )
            val items = itemsResp.items.map { it.toDomain() }
            if (group == null && categorySlug == null && query.isNullOrBlank()) {
                cacheToRoom(categories, items)
            }
            CatalogLoadResult(categories = categories, items = items, fromOfflineCache = false)
        }

        return networkResult.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { err ->
                if (err is IOException) {
                    val cachedCategories = dao.getCategories().map { it.toDomain() }
                    val cachedItems = dao.getItemsWithFinishes().map { it.toDomain() }
                        .filter { item ->
                            (group == null || item.parentGroup.equals(group, ignoreCase = true)) &&
                                (categorySlug == null || item.categorySlug == categorySlug) &&
                                (
                                    query.isNullOrBlank() ||
                                        item.name.contains(query, ignoreCase = true) ||
                                        item.categoryName.contains(query, ignoreCase = true)
                                    )
                        }
                    if (cachedCategories.isNotEmpty() || cachedItems.isNotEmpty()) {
                        return AppResult.Success(
                            CatalogLoadResult(
                                categories = cachedCategories,
                                items = cachedItems,
                                fromOfflineCache = true,
                            ),
                        )
                    }
                }
                err.toAppError(json)
            },
        )
    }

    override suspend fun getItemDetail(itemId: String): AppResult<CatalogItem> {
        return runCatching {
            api.getItem(itemId).toDomain()
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { err ->
                if (err is IOException) {
                    val cached = dao.getItemById(itemId)?.toDomain()
                    if (cached != null) return AppResult.Success(cached)
                }
                err.toAppError(json)
            },
        )
    }

    private suspend fun cacheToRoom(
        categories: List<com.casaoro.studio.domain.model.Category>,
        items: List<CatalogItem>,
    ) {
        val catEntities = categories.map {
            CategoryEntity(it.id, it.slug, it.name, it.parentGroup, it.sortOrder)
        }
        val itemEntities = items.map {
            CatalogItemEntity(
                id = it.id,
                categoryId = it.categoryId,
                categorySlug = it.categorySlug,
                categoryName = it.categoryName,
                parentGroup = it.parentGroup,
                sku = it.sku,
                name = it.name,
                description = it.description,
                styleTagsCsv = it.styleTags.joinToString(","),
                widthCm = it.widthCm,
                depthCm = it.depthCm,
                heightCm = it.heightCm,
                materialSummary = it.materialSummary,
                priceMinInr = it.priceMinInr,
                priceMaxInr = it.priceMaxInr,
                topViewAsset = it.topViewAsset,
                modelGlbUrl = it.modelGlbUrl,
            )
        }
        val finishEntities = items.flatMap { item ->
            item.finishes.map { fin ->
                ItemFinishEntity(
                    id = fin.id,
                    catalogItemId = item.id,
                    name = fin.name,
                    swatchHex = fin.swatchHex,
                    materialTag = fin.materialTag,
                    priceDeltaInr = fin.priceDeltaInr,
                    isDefault = fin.isDefault,
                )
            }
        }
        dao.replaceCatalog(catEntities, itemEntities, finishEntities)
    }
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val api: CasaOroApi,
    private val tokenStorage: TokenStorage,
    private val json: Json,
) : UserRepository {

    override val themeMode: Flow<AppThemeMode> = tokenStorage.themeFlow

    override suspend fun setThemeMode(mode: AppThemeMode) {
        tokenStorage.setThemeMode(mode)
    }

    override suspend fun refreshProfile(): AppResult<UserProfile> {
        return runCatching {
            val profile = api.getMe().toDomain()
            tokenStorage.saveUser(profile)
            profile
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { it.toAppError(json) },
        )
    }

    override suspend fun updateProfile(fullName: String, phone: String?): AppResult<UserProfile> {
        return runCatching {
            val profile = api.updateMe(
                UpdateMeRequestDto(
                    fullName = fullName.trim(),
                    phone = phone?.trim(),
                ),
            ).toDomain()
            tokenStorage.saveUser(profile)
            profile
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { it.toAppError(json) },
        )
    }
}
