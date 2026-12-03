package com.casaoro.studio.core.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CasaOroApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): TokenResponseDto

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): TokenResponseDto

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequestDto): TokenResponseDto

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutRequestDto)

    @GET("users/me")
    suspend fun getMe(): UserProfileDto

    @PATCH("users/me")
    suspend fun updateMe(@Body body: UpdateMeRequestDto): UserProfileDto

    @GET("catalog/categories")
    suspend fun listCategories(): List<CategoryDto>

    @GET("catalog/items")
    suspend fun listItems(
        @Query("category") category: String? = null,
        @Query("group") group: String? = null,
        @Query("q") query: String? = null,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): CatalogItemListResponseDto

    @GET("catalog/items/{itemId}")
    suspend fun getItem(@Path("itemId") itemId: String): CatalogItemDto
}
