package com.alex.yang.alexexoplayermp3.feature.audio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alex.yang.alexexoplayermp3.data.AudioRepository
import com.alex.yang.alexexoplayermp3.core.player.PlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/10/29.
 *
 *
 */
@HiltViewModel
class AudioViewModel @Inject constructor(
    repo: AudioRepository,
    private val controller: PlayerController
) : ViewModel() {
    private val _uiState = MutableStateFlow(AudioUiState())
    val uiState: StateFlow<AudioUiState> = _uiState.asStateFlow()

    init {
        val track = repo.getTrack()
        controller.setSource(track.url)

        _uiState.update { it.copy(title = track.title) }

        viewModelScope.launch {
            controller.playbackFlow().collectLatest { playState ->
                _uiState.update {
                    it.copy(
                        isPlaying = playState.isPlaying,
                        isEnded = playState.isEnded,
                        durationMs = playState.durationMs,
                        positionMs = playState.positionMs,
                        bufferedMs = playState.bufferedMs
                    )
                }
            }
        }
    }

    fun onPlayPause() {
        val state = _uiState.value

        if (state.isEnded) {
            controller.seekTo(0L)
            controller.play()
            return
        }

        if (state.isPlaying) controller.pause() else controller.play()
    }

    fun onClose() {
        // 停止播放並歸零
        controller.stopAndReset()

        // 立即同步 UI（不用等下一個 tick）
        _uiState.update {
            it.copy(
                isPlaying = false,
                positionMs = 0L,
//                isEnded = true
            )
        }
    }
}