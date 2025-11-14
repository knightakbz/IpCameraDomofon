package com.example.ipcameradomofon.ui.camera

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ipcameradomofon.data.CameraSettings
import com.example.ipcameradomofon.data.CameraSettingsRepository
import com.example.ipcameradomofon.domain.CameraError
import com.example.ipcameradomofon.domain.RtspUrlBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val repository: CameraSettingsRepository,
    private val rtspUrlBuilder: RtspUrlBuilder
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.savedSettings.collect { saved ->
                _uiState.update { state ->
                    if (saved != null) {
                        state.copy(
                            rtspUrl = saved.rtspUrl,
                            username = saved.username,
                            password = saved.password,
                            rememberCredentials = true
                        )
                    } else {
                        state.copy(rememberCredentials = false)
                    }
                }
            }
        }
    }

    fun onRtspUrlChange(value: String) {
        _uiState.update { it.copy(rtspUrl = value, errorMessage = null) }
    }

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onRememberCredentialsChange(checked: Boolean) {
        _uiState.update { it.copy(rememberCredentials = checked) }
        if (!checked) {
            viewModelScope.launch {
                repository.clear()
            }
        }
    }

    fun connect() {
        val current = _uiState.value
        if (current.isConnecting) return

        val baseUrl = current.rtspUrl.trim()
        if (baseUrl.isEmpty()) {
            _uiState.update { 
                it.copy(errorMessage = CameraError.EmptyUrl().message) 
            }
            return
        }

        if (!rtspUrlBuilder.validateUrl(baseUrl)) {
            _uiState.update { 
                it.copy(errorMessage = CameraError.InvalidUrl().message) 
            }
            return
        }

        val urlResult = rtspUrlBuilder.buildAuthenticatedUrl(
            baseUrl = baseUrl,
            username = current.username.trim(),
            password = current.password
        )

        val finalUrl = urlResult.getOrElse {
            _uiState.update { 
                it.copy(errorMessage = CameraError.InvalidUrl().message) 
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isConnecting = true, errorMessage = null) }

            withContext(Dispatchers.IO) {
                if (current.rememberCredentials) {
                    repository.save(
                        CameraSettings(
                            rtspUrl = rtspUrlBuilder.normalizeUrl(baseUrl),
                            username = current.username.trim(),
                            password = current.password
                        )
                    )
                } else {
                    repository.clear()
                }
            }

            _uiState.update {
                it.copy(
                    isConnecting = false,
                    isPlaying = true,
                    currentStreamUrl = finalUrl,
                    errorMessage = null
                )
            }
        }
    }

    fun disconnect() {
        _uiState.update {
            it.copy(
                isPlaying = false,
                currentStreamUrl = null
            )
        }
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onPlaybackError(message: String) {
        _uiState.update {
            it.copy(
                isPlaying = false,
                currentStreamUrl = null,
                errorMessage = message
            )
        }
    }
}

