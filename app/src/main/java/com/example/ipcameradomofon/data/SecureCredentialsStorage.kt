package com.example.ipcameradomofon.data

import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import javax.inject.Inject
import javax.inject.Singleton
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext

@Singleton
class SecureCredentialsStorage @Inject constructor(
    @ApplicationContext context: Context
) {

    private val prefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun read(): CameraSettings? {
        val url = prefs.getString(KEY_RTSP_URL, null) ?: return null
        val username = prefs.getString(KEY_USERNAME, "").orEmpty()
        val password = prefs.getString(KEY_PASSWORD, "").orEmpty()
        return CameraSettings(
            rtspUrl = url,
            username = username,
            password = password
        )
    }

    fun write(settings: CameraSettings) {
        prefs.edit()
            .putString(KEY_RTSP_URL, settings.rtspUrl)
            .putString(KEY_USERNAME, settings.username)
            .putString(KEY_PASSWORD, settings.password)
            .commit()
    }

    fun clear() {
        prefs.edit().clear().commit()
    }

    private companion object {
        const val PREFS_FILE = "secure_credentials"
        const val KEY_RTSP_URL = "rtsp_url"
        const val KEY_USERNAME = "username"
        const val KEY_PASSWORD = "password"
    }
}

