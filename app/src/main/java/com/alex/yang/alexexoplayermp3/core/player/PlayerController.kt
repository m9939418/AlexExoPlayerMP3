package com.alex.yang.alexexoplayermp3.core.player

import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/10/28.
 *
 *
 */
@Singleton
class PlayerController @Inject constructor(
    private val player: ExoPlayer
) {
    /** 設定音源 */
    fun setSource(url: String) {
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
    }

    fun play() = player.play()
    fun pause() = player.pause()
    fun seekTo(ms: Long) = player.seekTo(ms)

    fun stopAndReset() {
        pause()
//        seekTo(0L)
    }

    /**
     * 推播播放狀態 + 簡單輪詢進度
     *
     * 把 ExoPlayer 的「播放中 / 暫停 / 進度 / 緩衝」統一封裝成一個 PlaybackState
     */
    fun playbackFlow(tickMs: Long = 300L): Flow<PlaybackState> = callbackFlow {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { trySend(snapshot()) }
            override fun onPlaybackStateChanged(playbackState: Int) { trySend(snapshot()) }
            override fun onEvents(player: Player, events: Player.Events) { trySend(snapshot()) }
        }
        player.addListener(listener)

        val poller = launch(Dispatchers.Main.immediate) {
            while (isActive) {
                trySend(snapshot())
                delay(tickMs)
            }
        }

        awaitClose {
            player.removeListener(listener)
            poller.cancel()
        }
    }.conflate()

    private fun snapshot(): PlaybackState = PlaybackState(
        isPlaying = player.isPlaying,
        isEnded = player.playbackState == Player.STATE_ENDED,
        durationMs = player.duration.coerceAtLeast(0L),
        positionMs = player.currentPosition.coerceAtLeast(0L),
        bufferedMs = player.bufferedPosition.coerceAtLeast(0L)
    )
}