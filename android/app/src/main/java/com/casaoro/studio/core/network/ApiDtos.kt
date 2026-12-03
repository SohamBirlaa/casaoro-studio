package com.casaoro.studio.core.network

import com.casaoro.studio.domain.model.AuthSession
import com.casaoro.studio.domain.model.CatalogItem
import com.casaoro.studio.domain.model.Category
import com.casaoro.studio.domain.model.ItemFinish
import com.casaoro.studio.domain.model.UserProfile
import com.casaoro.studio.domain.model.UserRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequestDto(
    val email: String,
    val password: String,
    @SerialName("full_name") val fullName: String,
    val phone: String? = null,
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class RefreshRequestDto(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class LogoutRequestDto(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class UpdateMeRequestDto(
    @SerialName("full_name") val fullName: String? = null,
    val phone: String? = null,
)

@Serializable
data class UserProfileDto(
    val id: String,
    val email: String,
    @SerialName("full_name") val fullName: String,
    val phone: String? = null,
    val role: String,
    @SerialName("is_active") val isActive: Boolean = true,
) {
    fun toDomain(): UserProfile = UserProfile(
        id = id,
        email = email,
        fullName = fullName,
        phone = phone,
        role = UserRole.fromWire(role),
        isActive = isActive,
    )
}

@Serializable
data class TokenResponseDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("token_type") val tokenType: String = "bearer",
    @SerialName("expires_in_seconds") val expiresInSeconds: Int = 900,
    val user: UserProfileDto,
) {
    fun toDomain(): AuthSession = AuthSession(
        accessToken = accessToken,
        refreshToken = refreshToken,
        user = user.toDomain(),
    )
}

@Serializable
data class CategoryDto(
    val id: String,
    val slug: String,
    val name: String,
    @SerialName("parent_group") val parentGroup: String,
    @SerialName("sort_order") val sortOrder: Int,
) {
    fun toDomain(): Category = Category(
        id = id,
        slug = slug,
        name = name,
        parentGroup = parentGroup,
        sortOrder = sortOrder,
    )
}

@Serializable
data class ItemFinishDto(
    val id: String,
    val name: String,
    @SerialName("swatch_hex") val swatchHex: String,
    @SerialName("material_tag") val materialTag: String,
    @SerialName("price_delta_inr") val priceDeltaInr: Int,
    @SerialName("is_default") val isDefault: Boolean,
) {
    fun toDomain(): ItemFinish = ItemFinish(
        id = id,
        name = name,
        swatchHex = swatchHex,
        materialTag = materialTag,
        priceDeltaInr = priceDeltaInr,
        isDefault = isDefault,
    )
}

@Serializable
data class CatalogItemDto(
    val id: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("category_slug") val categorySlug: String,
    @SerialName("category_name") val categoryName: String,
    @SerialName("parent_group") val parentGroup: String,
    val sku: String,
    val name: String,
    val description: String,
    @SerialName("style_tags") val styleTags: List<String> = emptyList(),
    @SerialName("width_cm") val widthCm: Int,
    @SerialName("depth_cm") val depthCm: Int,
    @SerialName("height_cm") val heightCm: Int,
    @SerialName("material_summary") val materialSummary: String,
    @SerialName("price_min_inr") val priceMinInr: Int,
    @SerialName("price_max_inr") val priceMaxInr: Int,
    @SerialName("top_view_asset") val topViewAsset: String,
    @SerialName("model_glb_url") val modelGlbUrl: String,
    @SerialName("is_active") val isActive: Boolean = true,
    val finishes: List<ItemFinishDto> = emptyList(),
) {
    fun toDomain(): CatalogItem = CatalogItem(
        id = id,
        categoryId = categoryId,
        categorySlug = categorySlug,
        categoryName = categoryName,
        parentGroup = parentGroup,
        sku = sku,
        name = name,
        description = description,
        styleTags = styleTags,
        widthCm = widthCm,
        depthCm = depthCm,
        heightCm = heightCm,
        materialSummary = materialSummary,
        priceMinInr = priceMinInr,
        priceMaxInr = priceMaxInr,
        topViewAsset = topViewAsset,
        modelGlbUrl = modelGlbUrl,
        finishes = finishes.map { it.toDomain() },
    )
}

@Serializable
data class CatalogItemListResponseDto(
    val items: List<CatalogItemDto>,
    val total: Int,
    val limit: Int,
    val offset: Int,
)

@Serializable
data class ErrorDetailDto(
    val field: String? = null,
    val issue: String,
)

@Serializable
data class ErrorBodyDto(
    val code: String,
    val message: String,
    val details: List<ErrorDetailDto> = emptyList(),
)

@Serializable
data class ErrorEnvelopeDto(
    val error: ErrorBodyDto,
)
