package com.example.ipcameradomofon.di

import android.content.Context
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.MediaPlayer
import com.example.ipcameradomofon.data.CameraSettingsRepository
import com.example.ipcameradomofon.data.CameraSettingsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCameraSettingsRepository(
        impl: CameraSettingsRepositoryImpl
    ): CameraSettingsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object PlayerModule {

    @Provides
    @Singleton
    fun provideLibVlc(
        @ApplicationContext context: Context
    ): LibVLC {
        val args = arrayListOf(
            "--network-caching=800",
            "--file-caching=800",
            "--rtsp-tcp",
            "--no-drop-late-frames",
            "--no-skip-frames"
        )
        return LibVLC(context, args)
    }

    @Provides
    fun provideMediaPlayer(libVLC: LibVLC): MediaPlayer = MediaPlayer(libVLC)
}

