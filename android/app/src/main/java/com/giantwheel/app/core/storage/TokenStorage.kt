
package com.giantwheel.app.core.storage

import android.content.Context

class TokenStorage(context: Context) {

    private val preferences = context.getSharedPreferences(
        "giant_wheel_auth",
        Context.MODE_PRIVATE
    )

    fun saveAccessToken(token: String) {
        preferences.edit()
            .putString("access_token", token)
            .apply()
    }

    fun getAccessToken(): String? {
        return preferences.getString("access_token", null)
    }

    fun saveRefreshToken(token: String) {
        preferences.edit()
            .putString("refresh_token", token)
            .apply()
    }

    fun getRefreshToken(): String? {
        return preferences.getString("refresh_token", null)
    }

    fun clearTokens() {
        preferences.edit().clear().apply()
    }
}