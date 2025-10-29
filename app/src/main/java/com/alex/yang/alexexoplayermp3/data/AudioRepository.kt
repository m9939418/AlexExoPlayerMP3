package com.alex.yang.alexexoplayermp3.data

import com.alex.yang.alexexoplayermp3.data.Track
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/10/28.
 *
 *
 */
@Singleton
class AudioRepository @Inject constructor() {
    fun getTrack(): Track = Track(
        id = "6724323",
        title = "6724323 | 6724323 | 6724323 | 6724323",
        url = "https://storage.googleapis.com/prod-news-video/post_news/6724323/6724323.mp3"
    )
}