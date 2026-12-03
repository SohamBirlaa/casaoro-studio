package com.casaoro.studio

import com.casaoro.studio.domain.model.AppResult
import com.casaoro.studio.domain.model.AuthSession
import com.casaoro.studio.domain.model.CatalogItem
import com.casaoro.studio.domain.model.CatalogLoadResult
import com.casaoro.studio.domain.model.Category
import com.casaoro.studio.domain.model.ItemFinish
import com.casaoro.studio.domain.model.UserProfile
import com.casaoro.studio.domain.model.UserRole
import com.casaoro.studio.domain.repository.AuthRepository
import com.casaoro.studio.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAuthRepository : AuthRepository {
    val userState = MutableStateFlow<UserProfile?>(null)
    val expiredFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    var restoredUser: UserProfile? = null
    var loginResult: AppResult<AuthSession> = AppResult.Success(
        AuthSession(
            accessToken = "acc",
            refreshToken = "ref",
            user = sampleCustomer(),
        ),
    )
    var registerResult: AppResult<AuthSession> = loginResult

    override val currentUser: Flow<UserProfile?> = userState
    override val sessionExpiredEvents: Flow<Unit> = expiredFlow

    override suspend fun restoreSession(): UserProfile? = restoredUser

    override suspend fun login(email: String, password: String): AppResult<AuthSession> {
        if (loginResult is AppResult.Success) {
            userState.value = (loginResult as AppResult.Success).data.user
        }
        return loginResult
    }

    override suspend fun register(
        email: String,
        password: String,
        fullName: String,
        phone: String?,
    ): AppResult<AuthSession> {
        if (registerResult is AppResult.Success) {
            userState.value = (registerResult as AppResult.Success).data.user
        }
        return registerResult
    }

    override suspend fun logout() {
        userState.value = null
    }
}

class FakeCatalogRepository : CatalogRepository {
    var categories = listOf(
        Category("cat-1", "modular-kitchen", "Modular Kitchen", "Home Furniture", 1),
        Category("cat-2", "director-table", "Director Table", "Office", 10),
    )
    var items = listOf(
        CatalogItem(
            id = "item-1",
            categoryId = "cat-1",
            categorySlug = "modular-kitchen",
            categoryName = "Modular Kitchen",
            parentGroup = "Home Furniture",
            sku = "CO-MK-L240",
            name = "CasaOro L-Shape Modular Kitchen Island Set",
            description = "Crafted in Gurugram with BWR marine ply and quartz counter.",
            styleTags = listOf("modern", "luxury"),
            widthCm = 240,
            depthCm = 180,
            heightCm = 215,
            materialSummary = "BWR Marine Ply, Quartz Countertop",
            priceMinInr = 165000,
            priceMaxInr = 285000,
            topViewAsset = "top_modular_kitchen_l",
            modelGlbUrl = "models/modular_kitchen_l.glb",
            finishes = listOf(
                ItemFinish("fin-1", "Warm Alabaster Matte", "#EAE2D6", "matte_pu", 0, true),
                ItemFinish("fin-2", "Smoked Walnut", "#5C4033", "walnut", 22000, false),
            ),
        ),
        CatalogItem(
            id = "item-2",
            categoryId = "cat-2",
            categorySlug = "director-table",
            categoryName = "Director Table",
            parentGroup = "Office",
            sku = "CO-OF-DT220",
            name = "CasaOro Prestige Director Table",
            description = "Executive desk with integrated credenza.",
            styleTags = listOf("executive"),
            widthCm = 220,
            depthCm = 180,
            heightCm = 76,
            materialSummary = "Natural Veneer, Leatherette Inlay",
            priceMinInr = 68000,
            priceMaxInr = 125000,
            topViewAsset = "top_director_table",
            modelGlbUrl = "models/director_table.glb",
            finishes = listOf(
                ItemFinish("fin-3", "Imperial Walnut", "#4A3228", "walnut_veneer", 0, true),
            ),
        ),
    )
    var offlineMode = false
    var failWithError: AppResult.Error? = null

    override suspend fun loadCatalog(
        group: String?,
        categorySlug: String?,
        query: String?,
    ): AppResult<CatalogLoadResult> {
        failWithError?.let { return it }
        val filtered = items.filter { item ->
            (group == null || item.parentGroup == group) &&
                (categorySlug == null || item.categorySlug == categorySlug) &&
                (query.isNullOrBlank() || item.name.contains(query, ignoreCase = true))
        }
        return AppResult.Success(
            CatalogLoadResult(
                categories = categories,
                items = filtered,
                fromOfflineCache = offlineMode,
            ),
        )
    }

    override suspend fun getItemDetail(itemId: String): AppResult<CatalogItem> {
        failWithError?.let { return it }
        val found = items.firstOrNull { it.id == itemId }
            ?: return AppResult.Error("Catalog item not found")
        return AppResult.Success(found)
    }
}

fun sampleCustomer() = UserProfile(
    id = "user-1",
    email = "customer@casaoro.demo",
    fullName = "Neha Sharma",
    phone = "+91-9811001122",
    role = UserRole.CUSTOMER,
    isActive = true,
)
