package com.example.data.remote.supabase

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "gamearena_auth_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"

        @Volatile
        private var INSTANCE: SessionManager? = null

        fun getInstance(context: Context): SessionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    fun saveSession(
        accessToken: String?,
        refreshToken: String?,
        userId: String,
        email: String? = null
    ) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_EMAIL, email)
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .apply()

        // Sync in-memory SupabaseConfig
        SupabaseConfig.currentAccessToken = accessToken
        SupabaseConfig.currentRefreshToken = refreshToken
        SupabaseConfig.currentAuthUserId = userId
    }

    fun restoreSession(): Boolean {
        val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        val userId = prefs.getString(KEY_USER_ID, null)
        val accessToken = prefs.getString(KEY_ACCESS_TOKEN, null)
        val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null)

        if (isLoggedIn && !userId.isNullOrBlank()) {
            SupabaseConfig.currentAccessToken = accessToken
            SupabaseConfig.currentRefreshToken = refreshToken
            SupabaseConfig.currentAuthUserId = userId
            return true
        }
        return false
    }

    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false) && !getUserId().isNullOrBlank()

    fun clearSession() {
        prefs.edit().clear().apply()
        SupabaseConfig.currentAccessToken = null
        SupabaseConfig.currentRefreshToken = null
        SupabaseConfig.currentAuthUserId = null
    }
}
