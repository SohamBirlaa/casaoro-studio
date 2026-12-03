package com.casaoro.studio.core.di

import android.content.Context
import androidx.room.Room
import com.casaoro.studio.BuildConfig
import com.casaoro.studio.core.network.AuthHeaderInterceptor
import com.casaoro.studio.core.network.CasaOroApi
import com.casaoro.studio.core.network.TokenRefreshAuthenticator
import com.casaoro.studio.core.security.EncryptedDataStoreTokenStorage
import com.casaoro.studio.core.security.TokenStorage
import com.casaoro.studio.data.local.CatalogDao
import com.casaoro.studio.data.local.CatalogDatabase
import com.casaoro.studio.data.repository.AuthRepositoryImpl
import com.casaoro.studio.data.repository.CatalogRepositoryImpl
import com.casaoro.studio.data.repository.UserRepositoryImpl
import com.casaoro.studio.domain.repository.AuthRepository
import com.casaoro.studio.domain.repository.CatalogRepository
import com.casaoro.studio.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkAndStorageModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authHeaderInterceptor: AuthHeaderInterceptor,
        tokenRefreshAuthenticator: TokenRefreshAuthenticator,
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(authHeaderInterceptor)
        .authenticator(tokenRefreshAuthenticator)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json; charset=utf-8".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideCasaOroApi(retrofit: Retrofit): CasaOroApi =
        retrofit.create(CasaOroApi::class.java)

    @Provides
    @Singleton
    fun provideCatalogDatabase(
        @ApplicationContext context: Context,
    ): CatalogDatabase = Room.databaseBuilder(
        context,
        CatalogDatabase::class.java,
        "casaoro_catalog.db",
    ).build()

    @Provides
    fun provideCatalogDao(db: CatalogDatabase): CatalogDao = db.catalogDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {

    @Binds
    @Singleton
    abstract fun bindTokenStorage(impl: EncryptedDataStoreTokenStorage): TokenStorage

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
}
