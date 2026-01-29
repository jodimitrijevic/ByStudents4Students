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

        if (countAttempts(response) >= 3) {
            tokenManager.clearData()
            return null
        }
        val refreshToken = tokenManager.getRefreshToken()
        val userId = tokenManager.getUserId()

        if (refreshToken == null || userId == -1) {
            tokenManager.clearData()
            return null
        }
        Log.d("AUTH1", "${refreshToken}")
        val requestBody = RefreshTokenRequest(userId, refreshToken)
        val refreshResponse = authApi.get().refreshTokenSync(requestBody).execute()

        return if (refreshResponse.isSuccessful && refreshResponse.body() != null) {
            val newTokens : TokenResponse = refreshResponse.body()!!


            tokenManager.saveTokens(newTokens.accessToken!!, newTokens.refreshToken!!, userId)

            response.request.newBuilder()
                .header("Authorization", "Bearer ${newTokens.accessToken}")
                .build()
        } else {
            tokenManager.clearData()
            null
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