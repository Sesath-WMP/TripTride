// app/src/main/java/com/triptide3/app/data/SessionManager.kt
package com.triptide3.app.data

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    fun saveUser(id: Long, name: String, email: String) {
        prefs.edit()
            .putLong(KEY_ID, id)
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email.lowercase())
            .apply()
    }

    fun userId(): Long = prefs.getLong(KEY_ID, -1L)
    fun userName(): String? = prefs.getString(KEY_NAME, null)
    fun userEmail(): String? = prefs.getString(KEY_EMAIL, null)
    fun isLoggedIn(): Boolean = userId() > 0 && !userEmail().isNullOrEmpty()

    fun clear() { prefs.edit().clear().apply() }

    private companion object {
        const val KEY_ID = "user_id"
        const val KEY_NAME = "user_name"
        const val KEY_EMAIL = "user_email"
    }
}
