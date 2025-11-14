package com.example.ipcameradomofon.ui.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    modifier: Modifier = Modifier,
    state: CameraUiState,
    snackbarHostState: SnackbarHostState,
    mediaPlayer: MediaPlayer,
    onRtspUrlChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRememberChange: (Boolean) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    var showSettings by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (showSettings) {
        ModalBottomSheet(
            onDismissRequest = { showSettings = false },
            sheetState = sheetState,
            dragHandle = null
        ) {
            SettingsSheet(
                state = state,
                onRtspUrlChange = onRtspUrlChange,
                onUsernameChange = onUsernameChange,
                onPasswordChange = onPasswordChange,
                onRememberChange = onRememberChange,
                onConnect = {
                    onConnect()
                },
                onDisconnect = onDisconnect
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.isPlaying) {
                CameraPlayer(
                    modifier = Modifier.fillMaxSize(),
                    mediaPlayer = mediaPlayer
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Нажмите Play, чтобы подключиться к камере",
                        color = Color.White
                    )
                }
            }

            IconButton(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                onClick = { showSettings = true }
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Настройки",
                    tint = Color.White
                )
            }

            val playAlignment = if (state.isPlaying) Alignment.BottomCenter else Alignment.Center
            FloatingActionButton(
                modifier = Modifier
                    .align(playAlignment)
                    .padding(bottom = if (state.isPlaying) 32.dp else 0.dp),
                onClick = {
                    if (state.isConnecting) return@FloatingActionButton
                    if (state.isPlaying) onDisconnect() else onConnect()
                }
            ) {
                if (state.isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = if (state.isPlaying) "Остановить" else "Запустить"
                    )
                }
            }

            if (state.isConnecting) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun SettingsSheet(
    state: CameraUiState,
    onRtspUrlChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRememberChange: (Boolean) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Настройки подключения",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = state.rtspUrl,
            onValueChange = onRtspUrlChange,
            label = { Text("RTSP URL") },
            placeholder = { Text("rtsp://192.168.1.100:554/...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.username,
            onValueChange = onUsernameChange,
            label = { Text("Логин") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = { Text("Пароль") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Запомнить учётные данные")
            Switch(
                checked = state.rememberCredentials,
                onCheckedChange = onRememberChange
            )
        }
        Text(
            text = "Можно использовать плейсхолдеры {username} и {password} внутри URL.",
            style = MaterialTheme.typography.bodySmall
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = onConnect,
                enabled = !state.isConnecting
            ) {
                if (state.isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Подключиться")
                }
            }
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = onDisconnect,
                enabled = state.isPlaying
            ) {
                Text("Отключить")
            }
        }
    }
}

@Composable
fun CameraPlayer(
    modifier: Modifier = Modifier,
    mediaPlayer: MediaPlayer
) {
    val attachedLayout = remember { mutableStateOf<VLCVideoLayout?>(null) }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            VLCVideoLayout(context).also { layout ->
                attachedLayout.value = layout
                mediaPlayer.attachViews(layout, null, false, false)
            }
        },
        update = { layout ->
            if (attachedLayout.value !== layout) {
                mediaPlayer.detachViews()
                mediaPlayer.attachViews(layout, null, false, false)
                attachedLayout.value = layout
            }
        }
    )
    DisposableEffect(mediaPlayer) {
        onDispose {
            mediaPlayer.detachViews()
            attachedLayout.value = null
        }
    }
}

