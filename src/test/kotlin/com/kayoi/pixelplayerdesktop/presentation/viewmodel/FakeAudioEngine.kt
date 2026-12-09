package com.kayoi.pixelplayerdesktop.presentation.viewmodel

import com.kayoi.pixelplayerdesktop.domain.player.AudioEngine
import com.kayoi.pixelplayerdesktop.domain.player.PlaybackState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Deterministic, native-library-free audio engine for unit tests.
 * Keeps tests independent from the host OS and the libmpv installation.
 */
internal class FakeAudioEngine : AudioEngine {
    private val state = MutableStateFlow(PlaybackState.IDLE)
    private val position = MutableStateFlow(0L)
    private val duration = MutableStateFlow(0L)
    private val currentVolume = MutableStateFlow(1.0f)
    private val muted = MutableStateFlow(false)
    private val speed = MutableStateFlow(1.0f)

    override val playbackState: StateFlow<PlaybackState> = state
    override val currentPositionMs: StateFlow<Long> = position
    override val durationMs: StateFlow<Long> = duration
    override val volume: StateFlow<Float> = currentVolume
    override val isMuted: StateFlow<Boolean> = muted
    override val playbackSpeed: StateFlow<Float> = speed
    override val errorEvents: SharedFlow<String> = MutableSharedFlow()
    override val completionEvents: SharedFlow<Unit> = MutableSharedFlow()

    override var currentTrackPath: String? = null
        private set

    private var closed = false

    override fun play(mediaPathOrUri: String) {
        currentTrackPath = mediaPathOrUri
        state.value = PlaybackState.PLAYING
    }

    override fun play() {
        state.value = PlaybackState.PLAYING
    }

    override fun pause() {
        state.value = PlaybackState.PAUSED
    }

    override fun stop() {
        state.value = PlaybackState.IDLE
        position.value = 0L
    }

    override fun seekTo(positionMs: Long) {
        position.value = positionMs.coerceAtLeast(0L)
    }

    override fun setVolume(volume: Float) {
        currentVolume.value = volume.coerceIn(0.0f, 1.0f)
    }

    override fun setMute(muted: Boolean) {
        this.muted.value = muted
    }

    override fun setPlaybackSpeed(speed: Float) {
        this.speed.value = speed
    }

    override fun setReplayGain(enabled: Boolean, mode: String) = Unit

    override fun release() {
        stop()
        closed = true
    }

    override fun isClosed(): Boolean = closed
}
