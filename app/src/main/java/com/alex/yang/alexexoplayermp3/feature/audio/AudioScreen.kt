package com.alex.yang.alexexoplayermp3.feature.audio

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.alex.yang.alexexoplayermp3.feature.player.MiniPlayingBar
import kotlin.time.Duration.Companion.milliseconds

/**
 * Created by AlexYang on 2025/10/29.
 *
 *
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioScreen(
    modifier: Modifier = Modifier,
    viewModel: AudioViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Box(
        Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        TopAppBar(
            modifier = Modifier.align(Alignment.TopCenter),
            title = {
                Text("ExoPlayer MP3 DEMO")
            }
        )

        MiniPlayingBar(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(16.dp),
            title = state.title,
            durationLabel = formatTime(state.positionMs),
            isPlaying = state.isPlaying,
            isEnded = state.isEnded,
            onPlayPause = viewModel::onPlayPause,
            onClose = viewModel::onPlayPause
        )
    }
}

private fun formatTime(ms: Long): String {
    val total = (ms.milliseconds).inWholeSeconds.coerceAtLeast(0)
    val m = total / 60
    val s = total % 60
    return "%d:%02d".format(m, s)
}