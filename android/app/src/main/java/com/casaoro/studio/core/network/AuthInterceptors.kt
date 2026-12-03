package com.casaoro.studio.core.network

import com.casaoro.studio.core.security.TokenStorage
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

@Singleton
class SessionEventBus @Inject constructor() {
    private val _expired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val expired: SharedFlow<Unit> = _expired.asSharedFlow()

    fun notifyExpired() {
        _expired.tryEmit(Unit)
    }
}

@Singleton
class AuthHeaderInterceptor @Inject constructor(
    private val tokenStorage: TokenStorage,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        if (path.endsWith("auth/login") || path.endsWith("auth/register") || path.endsWith("auth/refresh")) {
            return chain.proceed(original)
        }
        val token = runBlocking { tokenStorage.getAccessToken() } ?: return chain.proceed(original)
        val authed = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authed)
    }
}

@Singleton
class TokenRefreshAuthenticator @Inject constructor(
    private val tokenStorage: TokenStorage,
    private val apiProvider: Provider<CasaOroApi>,
    private val sessionEventBus: SessionEventBus,
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            return null
        }
        val path = response.request.url.encodedPath
        if (path.endsWith("auth/login") || path.endsWith("auth/register") || path.endsWith("auth/refresh")) {
            return null
        }

        synchronized(lock) {
            val currentToken = runBlocking { tokenStorage.getAccessToken() }
            val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            if (currentToken != null && currentToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = runBlocking { tokenStorage.getRefreshToken() }
            if (refreshToken.isNullOrBlank()) {
                runBlocking { tokenStorage.clearSession() }
                sessionEventBus.notifyExpired()
                return null
            }

            val refreshed = runBlocking {
                runCatching {
                    apiProvider.get().refresh(RefreshRequestDto(refreshToken))
                }.getOrNull()
            }

            return if (refreshed != null) {
                runBlocking {
                    tokenStorage.saveSession(
                        accessToken = refreshed.accessToken,
                        refreshToken = refreshed.refreshToken,
                        user = refreshed.user.toDomain(),
                    )
                }
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${refreshed.accessToken}")
                    .build()
            } else {
                runBlocking { tokenStorage.clearSession() }
                sessionEventBus.notifyExpired()
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
