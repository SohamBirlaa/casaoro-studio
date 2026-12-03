package com.casaoro.studio.domain.model

enum class UserRole(val wireValue: String) {
    CUSTOMER("customer"),
    DESIGNER("designer"),
    ADMIN("admin"),
    ;

    companion object {
        fun fromWire(value: String): UserRole =
            entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: CUSTOMER
    }
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserProfile(
    val id: String,
    val email: String,
    val fullName: String,
    val phone: String?,
    val role: UserRole,
    val isActive: Boolean,
)

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val user: UserProfile,
)

data class Category(
    val id: String,
    val slug: String,
    val name: String,
    val parentGroup: String,
    val sortOrder: Int,
)

data class ItemFinish(
    val id: String,
    val name: String,
    val swatchHex: String,
    val materialTag: String,
    val priceDeltaInr: Int,
    val isDefault: Boolean,
)

data class CatalogItem(
    val id: String,
    val categoryId: String,
    val categorySlug: String,
    val categoryName: String,
    val parentGroup: String,
    val sku: String,
    val name: String,
    val description: String,
    val styleTags: List<String>,
    val widthCm: Int,
    val depthCm: Int,
    val heightCm: Int,
    val materialSummary: String,
    val priceMinInr: Int,
    val priceMaxInr: Int,
    val topViewAsset: String,
    val modelGlbUrl: String,
    val finishes: List<ItemFinish>,
)

data class CatalogLoadResult(
    val categories: List<Category>,
    val items: List<CatalogItem>,
    val fromOfflineCache: Boolean,
)

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(
        val message: String,
        val isOffline: Boolean = false,
        val code: String? = null,
    ) : AppResult<Nothing>
}
