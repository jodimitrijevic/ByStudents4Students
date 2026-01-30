package com.example.bystudents4students.data.helpers
import android.content.Context
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val _logoutEvent = MutableSharedFlow<Unit>(replay = 0)
    val logoutEvent = _logoutEvent.asSharedFlow()

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPrefs = EncryptedSharedPreferences.create(
        context,
        "secure_auth_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    companion object {
        private const val ACCESS_TOKEN = "access_token"
        private const val REFRESH_TOKEN = "refresh_token"
        private const val USER_ID = "user_id"
    }
    fun saveTokens(accessToken: String, refreshToken: String, userId: Int) {
        sharedPrefs.edit().apply {
            putString(ACCESS_TOKEN, accessToken)
            putString(REFRESH_TOKEN, refreshToken)
            putInt(USER_ID, userId)
            apply()
        }
    }
    fun getAccessToken(): String? = sharedPrefs.getString(ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = sharedPrefs.getString(REFRESH_TOKEN, null)

    fun getUserId(): Int = sharedPrefs.getInt(USER_ID, -1)

//    fun clearData() {
//        sharedPrefs.edit().clear().apply()
//        _logoutEvent.tryEmit(Unit)
//    }

    fun clearData() {
        sharedPrefs.edit().clear().apply()

        // Koristimo CoroutineScope da osiguramo da signal sigurno ode
        CoroutineScope(Dispatchers.Main).launch {
            _logoutEvent.emit(Unit)
            Log.d("AUTH", "Signal za logout poslat putem EMIT-a")
        }
    }
}