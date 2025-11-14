package com.example.ipcameradomofon.domain

/**
 * Типизированные ошибки для лучшей обработки и тестирования
 */
sealed class CameraError {
    abstract val message: String

    data class InvalidUrl(override val message: String = "Неверный формат RTSP URL") : CameraError()
    data class EmptyUrl(override val message: String = "Введите RTSP URL") : CameraError()
    data class ConnectionError(override val message: String = "Ошибка подключения к камере") : CameraError()
    data class PlaybackError(override val message: String = "Ошибка воспроизведения") : CameraError()
    data class UnknownError(override val message: String) : CameraError()
}

