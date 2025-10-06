package com.example.clinics.utils

import android.content.Context

object SessionManager {
    private const val PREF_NAME = "UserSession"
    private const val KEY_USER_ID = "userId"

    fun saveUser(context: Context, userId: String) {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        sp.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun getUserId(context: Context): String? {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return sp.getString(KEY_USER_ID, null)
    }

    fun clear(context: Context) {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        sp.edit().clear().apply()
    }
}
