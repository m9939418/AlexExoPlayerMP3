package com.alex.yang.alexexoplayermp3.feature.audio

/**
 * Created by AlexYang on 2025/10/29.
 *
 *
 */
data class AudioUiState(
    val title: String = "Audio Player",
    val isPlaying: Boolean = false,
    val isEnded: Boolean = false,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val bufferedMs: Long = 0L
)
