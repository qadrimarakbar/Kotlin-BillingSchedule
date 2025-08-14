package com.qadri.billingschedule.data.session

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.qadri.billingschedule.model.UserModel

class UserSession(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "secure_user_session",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun setUserSession(user: UserModel, currentTokenFcm: String) {
        prefs.edit().apply {
            putString("uid", user.uid)
            putString("name", user.name)
            putString("email", user.email)
            putString("photoUrl", user.photoUrl)
            putLong("createdAt", user.createdAt)
            putString("tokenFcm", currentTokenFcm)
            apply()
        }
    }

    fun getUserSession(): Map<String, Any?> {
        return mapOf(
            "uid" to prefs.getString("uid", null),
            "name" to prefs.getString("name", null),
            "email" to prefs.getString("email", null),
            "photoUrl" to prefs.getString("photoUrl", null),
            "createdAt" to prefs.getLong("createdAt", 0L),
            "tokenFcm" to prefs.getString("tokenFcm", null)
        )
    }

    fun clearUserSession() {
        prefs.edit().clear().apply()
    }
}
