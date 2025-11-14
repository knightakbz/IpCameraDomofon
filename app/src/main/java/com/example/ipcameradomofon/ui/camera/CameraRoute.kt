package com.example.ipcameradomofon.ui.camera

import android.net.Uri
import android.util.Log
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer

@Composable
fun CameraRoute(
    mediaPlayer: MediaPlayer,
    libVLC: LibVLC,
    viewModel: CameraViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    DisposableEffect(mediaPlayer) {
        val listener = MediaPlayer.EventListener { event ->
            when (event.type) {
                MediaPlayer.Event.EncounteredError -> {
                    coroutineScope.launch {
                        mediaPlayer.safeStop()
                        viewModel.onPlaybackError(
                            com.example.ipcameradomofon.domain.CameraError.PlaybackError().message
                        )
                    }
                }
                MediaPlayer.Event.EndReached -> {
                    coroutineScope.launch {
                        viewModel.disconnect()
                    }
                }
            }
        }
        mediaPlayer.setEventListener(listener)
        onDispose {
            mediaPlayer.setEventListener(null)
            mediaPlayer.safeStop()
            val currentMedia = mediaPlayer.media
            mediaPlayer.safeSetMedia(null)
            currentMedia?.release()
        }
    }

    LaunchedEffect(uiState.currentStreamUrl, uiState.isPlaying) {
        if (uiState.currentStreamUrl != null && uiState.isPlaying) {
            try {
                mediaPlayer.safeStop()
                val currentMedia = mediaPlayer.media
                currentMedia?.release()

                val media = Media(libVLC, Uri.parse(uiState.currentStreamUrl)).apply {
                    setHWDecoderEnabled(true, false)
                    addOption(":rtsp-tcp")
                }
                mediaPlayer.safeSetMedia(media)
                mediaPlayer.safePlay()
            } catch (e: Exception) {
                Log.e("CameraRoute", "Failed to start playback", e)
                viewModel.onPlaybackError(
                    com.example.ipcameradomofon.domain.CameraError.ConnectionError(
                        message = "Ошибка запуска воспроизведения: ${e.message ?: "Неизвестная ошибка"}"
                    ).message
                )
            }
        } else if (!uiState.isPlaying) {
            mediaPlayer.safeStop()
            val currentMedia = mediaPlayer.media
            mediaPlayer.safeSetMedia(null)
            currentMedia?.release()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage
        if (!message.isNullOrEmpty()) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeError()
        }
    }

    CameraScreen(
        state = uiState,
        snackbarHostState = snackbarHostState,
        mediaPlayer = mediaPlayer,
        onRtspUrlChange = viewModel::onRtspUrlChange,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onRememberChange = viewModel::onRememberCredentialsChange,
        onConnect = viewModel::connect,
        onDisconnect = viewModel::disconnect
    )
}

private fun MediaPlayer.safeStop() {
    runCatching { stop() }
        .onFailure { Log.w("CameraRoute", "MediaPlayer stop failed", it) }
}

private fun MediaPlayer.safeSetMedia(media: Media?) {
    runCatching {
        this.media = media
    }.onFailure {
        Log.w("CameraRoute", "MediaPlayer setMedia failed", it)
        media?.release()
    }.onSuccess {
        if (media != null) {
            media.release()
        }
    }
}

private fun MediaPlayer.safePlay() {
    runCatching { play() }
        .onFailure { Log.w("CameraRoute", "MediaPlayer play failed", it) }
}

