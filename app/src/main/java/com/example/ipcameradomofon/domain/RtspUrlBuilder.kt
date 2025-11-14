package com.example.ipcameradomofon.domain

import android.net.Uri
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Отвечает за построение RTSP URL с аутентификацией.
 * Вынесено из ViewModel для улучшения тестируемости и переиспользования.
 */
@Singleton
class RtspUrlBuilder @Inject constructor() {

    fun buildAuthenticatedUrl(
        baseUrl: String,
        username: String,
        password: String
    ): Result<String> {
        return try {
            val normalized = normalizeUrl(baseUrl)
            val uri = URI(normalized)
            val host = uri.host ?: uri.authority ?: return Result.failure(
                IllegalArgumentException("Invalid host in URL")
            )

            val port = if (uri.port != -1) uri.port else DEFAULT_RTSP_PORT

            val pathTemplate = buildString {
                val rawPath = uri.rawPath.orEmpty().trimStart('/')
                if (rawPath.isNotEmpty()) append(rawPath)
                uri.rawQuery?.takeIf { it.isNotEmpty() }?.let {
                    if (isNotEmpty()) append('?')
                    append(it)
                }
            }.ifEmpty { DEFAULT_STREAM_TEMPLATE }

            val replaced = pathTemplate
                .replace("{username}", Uri.encode(username))
                .replace("{password}", Uri.encode(password))

            val finalUrl = buildString {
                append("rtsp://")
                append(host)
                append(':')
                append(port)
                if (!replaced.startsWith('/')) append('/')
                append(replaced)
            }

            Result.success(finalUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun normalizeUrl(value: String): String {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return trimmed
        return if ("://" in trimmed) trimmed else "rtsp://$trimmed"
    }

    fun validateUrl(value: String): Boolean {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return false
        return try {
            val normalized = normalizeUrl(trimmed)
            val uri = URI(normalized)
            (uri.host != null || uri.authority != null) && 
            (normalized.startsWith("rtsp://") || normalized.startsWith("rtsps://"))
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        private const val DEFAULT_RTSP_PORT = 554
        private const val DEFAULT_STREAM_TEMPLATE =
            "user={username}&password={password}&channel=1&stream=0.sdp"
    }
}

