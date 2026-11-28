package com.learn.imajireborn.ui.auth

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    fun saveSession(userId: String, token: String, role: String, fullName: String) {
        prefs.edit()
            .putString("user_id", userId)
            .putString("access_token", token)
            .putString("role", role)
            .putString("full_name", fullName)
            .apply()
    }

    fun getUserId(): String? = prefs.getString("user_id", null)
    fun getAccessToken(): String? = prefs.getString("access_token", null)
    fun getRole(): String? = prefs.getString("role", null)
    fun clearSession() = prefs.edit().clear().apply()
}
