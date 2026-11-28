package com.learn.imajireborn.utils

import android.content.Context

object SharedPrefUtils {
    fun getUserId(context: Context): String {
        val prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
        return prefs.getString("user_id", "") ?: ""
    }

    fun saveUserId(context: Context, userId: String) {
        val prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
        prefs.edit().putString("user_id", userId).apply()
    }
}
