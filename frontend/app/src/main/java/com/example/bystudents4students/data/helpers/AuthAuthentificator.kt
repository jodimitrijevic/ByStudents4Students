package com.example.bystudents4students.data.helpers

import android.util.Log
import com.example.bystudents4students.data.api.AuthApi
import com.example.bystudents4students.data.model.TokenResponse
import com.example.bystudents4students.di.AuthRetrofit
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.Authenticator
import javax.inject.Inject
import dagger.Lazy

class AuthAuthentificator @Inject constructor(
        private val tokenManager: TokenManager,
        @AuthRetrofit private val authApi: Lazy<AuthApi>
    ) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {

//        if (countAttempts(response) >= 3) {
//            tokenManager.clearData()
//            return null
//        }

        val path = response.request.url.encodedPath
        Log.d("AUTH_DEBUG", "--------------------------------------------------")
        Log.d("AUTH_DEBUG", "401 UNAUTHORIZED detektovan na: $path")

        if (path.contains("refresh-token")) {
            Log.e("AUTH_DEBUG", "Refresh token je nevažeći ili je istekao na serveru. Prekidam.")
            return null
        }

        val attempts = countAttempts(response)
        Log.d("AUTH_DEBUG", "Pokušaj broj: $attempts")
        if (attempts >= 3) {
            Log.e("AUTH_DEBUG", "Previše neuspešnih pokušaja (3+). Force logout.")
            tokenManager.clearData()
            return null
        }

        synchronized(this) {

        val currentToken = tokenManager.getAccessToken()
        val refreshToken = tokenManager.getRefreshToken()
        val userId = tokenManager.getUserId()

        Log.d("AUTH_DEBUG", "Provera kredencijala: UserID: $userId, HasRefreshToken: ${refreshToken != null}")
        if (refreshToken == null || userId == -1) {
            Log.e("AUTH_DEBUG", "Nema refresh tokena ili UserID-a u memoriji. Logout.")
            tokenManager.clearData()
            return null
        }

        val authHeader = response.request.header("Authorization")
        if (authHeader != "Bearer $currentToken") {
            Log.i("AUTH_DEBUG", "Token je već osvežen u drugom thread-u. Koristim novi token.")
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${tokenManager.getAccessToken()}")
                .build()
        }

        Log.i("AUTH_DEBUG", "Pokrećem sinhroni refresh-token poziv ka serveru...")


            return try {
                val requestBody = RefreshTokenRequest(userId, refreshToken)
                val refreshResponse = authApi.get().refreshTokenSync(requestBody).execute()

                if (refreshResponse.isSuccessful && refreshResponse.body() != null) {
                    val newTokens = refreshResponse.body()!!
                    Log.i("AUTH_DEBUG", "Refresh USPEŠAN. Čuvam nove tokene.")

                    tokenManager.saveTokens(newTokens.accessToken!!, newTokens.refreshToken!!, userId)

                    val newAccessToken = newTokens.accessToken
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${newTokens.accessToken}")
                        .build()
                } else {
                    Log.e("AUTH_DEBUG", "Refresh NEUSPEŠAN. Server vratio: ${refreshResponse.code()}")
                    tokenManager.clearData()
                    null
                }
            } catch (e: Exception) {
                Log.e("AUTH_DEBUG", "Mrežna greška tokom refresh-a: ${e.message}")
                null // Ne brišemo podatke odmah kod mrežne greške, možda je samo do interneta
            }
        }
    }

    private fun countAttempts(response: Response): Int {
        var result = 1
        var lastResponse = response.priorResponse
        while (lastResponse != null) {
            result++
            lastResponse = lastResponse.priorResponse
        }
        return result
    }
}