package com.example.ipcameradomofon

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ipcameradomofon.ui.camera.CameraRoute
import com.example.ipcameradomofon.ui.theme.IpCameraTheme
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.MediaPlayer

@Composable
fun IpCameraDomofonApp(
    mediaPlayer: MediaPlayer,
    libVLC: LibVLC
) {
    IpCameraTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            CameraRoute(
                mediaPlayer = mediaPlayer,
                libVLC = libVLC,
                viewModel = hiltViewModel()
            )
        }
    }
}

