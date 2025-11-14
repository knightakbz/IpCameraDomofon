package com.example.ipcameradomofon.ui.camera

data class CameraUiState(
    val rtspUrl: String = "",
    val username: String = "",
    val password: String = "",
    val rememberCredentials: Boolean = false,
    val isConnecting: Boolean = false,
    val isPlaying: Boolean = false,
    val currentStreamUrl: String? = null,
    val errorMessage: String? = null
)

