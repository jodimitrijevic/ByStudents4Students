package com.example.bystudents4students.data.helpers


import com.example.bystudents4students.data.api.AuthApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager,
    private val authApi: AuthApi
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        if (originalRequest.url.encodedPath.contains("/auth/login") ||
            originalRequest.url.encodedPath.contains("/auth/register")) {
            return chain.proceed(originalRequest)
        }

        val token = runBlocking {
            tokenManager.getAccessToken().first()
        }

        if (token.isNullOrEmpty()) {
            return chain.proceed(originalRequest)
        }

        val newRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        val response = chain.proceed(newRequest)

        if (response.code == 401) {
            response.close()

            synchronized(this) {

                val currentToken = runBlocking {
                    tokenManager.getAccessToken().first()
                }

                if (currentToken != token) {

                    val retryRequest = originalRequest.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                    return chain.proceed(retryRequest)
                }

                val refreshToken = runBlocking {
                    tokenManager.getRefreshToken().first()
                }

                if (!refreshToken.isNullOrEmpty()) {
                    val userId = getUserIdFromToken(token)

                    return runBlocking {
                        try {
                            val refreshResponse = authApi.refreshToken(
                                RefreshTokenRequest(userId, refreshToken)
                            )
                            tokenManager.saveTokens(
                                refreshResponse.accessToken,
                                refreshResponse.refreshToken
                            )

                            val retryRequest = originalRequest.newBuilder()
                                .header("Authorization", "Bearer ${refreshResponse.accessToken}")
                                .build()
                            chain.proceed(retryRequest)

                        } catch (e: Exception) {
                            tokenManager.clearTokens()
                            chain.proceed(originalRequest)
                        }
                    }
                }
            }
        }
        return response
    }

    private fun getUserIdFromToken(token: String): Int {
        val parts = token.split(".")
        if (parts.size != 3) return -1

        val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE))
        return -1
    }
}