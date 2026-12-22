package com.example.suplaihub.data.api

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(
        token: String,
        userId: String,
        email: String,
        fullName: String,
        role: String,
        address: String? = null
    ) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_EMAIL, email)
            .putString(KEY_FULL_NAME, fullName)
            .putString(KEY_ROLE, role.lowercase())
            .apply {
                if (address != null) {
                    putString(KEY_ADDRESS, address)
                }
            }
            .apply()
    }

    fun saveAddress(address: String?) {
        prefs.edit()
            .putString(KEY_ADDRESS, address)
            .apply()
    }

    fun saveAvatarUrl(avatarUrl: String?) {
        prefs.edit()
            .putString(KEY_AVATAR_URL, avatarUrl)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getRole(): String? = prefs.getString(KEY_ROLE, null)

    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun getFullName(): String? = prefs.getString(KEY_FULL_NAME, null)

    fun getAddress(): String? = prefs.getString(KEY_ADDRESS, null)

    fun getAvatarUrl(): String? = prefs.getString(KEY_AVATAR_URL, null)

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "suplaihub_session"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_FULL_NAME = "user_full_name"
        private const val KEY_ROLE = "user_role"
        private const val KEY_ADDRESS = "user_address"
        private const val KEY_AVATAR_URL = "user_avatar_url"
    }
}
