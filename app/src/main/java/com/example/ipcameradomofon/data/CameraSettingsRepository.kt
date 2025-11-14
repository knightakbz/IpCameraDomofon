package com.example.ipcameradomofon.data

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface CameraSettingsRepository {
    val savedSettings: Flow<CameraSettings?>
    suspend fun save(settings: CameraSettings)
    suspend fun clear()
}

@Singleton
class CameraSettingsRepositoryImpl @Inject constructor(
    private val storage: SecureCredentialsStorage
) : CameraSettingsRepository {

    private val state = MutableStateFlow(storage.read())

    override val savedSettings: Flow<CameraSettings?> = state.asStateFlow()

    override suspend fun save(settings: CameraSettings) {
        storage.write(settings)
        state.update { settings }
    }

    override suspend fun clear() {
        storage.clear()
        state.update { null }
    }
}

