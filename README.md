# 🎧 AlexExoPlayerMP3

以 **Kotlin + Jetpack Compose + Hilt + ExoPlayer 3** 為核心架構，打造的輕量音訊播放器範例。  
此專案展示如何在 **Clean Architecture** 架構下，實作播放、暫停、結束、重播等行為，並結合宣告式 UI 狀態更新與 Material3 設計。

---

## 🧩 專案架構

```
com.alex.yang.alexexoplayermp3/
├── core/player/
│   ├── PlayerController.kt     # 控制 ExoPlayer 播放行為、狀態輪詢
│   ├── PlaybackState.kt        # 播放進度資料模型
│
├── data/
│   ├── AudioRepository.kt      # 提供音訊來源（測試資料）
│   ├── Track.kt                # 音軌資料模型
│
├── di/
│   ├── PlayerModule.kt         # Hilt DI 提供 ExoPlayer + MediaSession
│
├── feature/audio/
│   ├── AudioScreen.kt          # 主畫面 UI（TopAppBar + 播放控制列）
│   ├── AudioViewModel.kt       # 狀態管理與播放控制邏輯
│   ├── AudioUiState.kt         # Compose 狀態模型
│
├── feature/player/
│   ├── MiniPlayingBar.kt       # 膠囊型播放器控制列 UI
│
└── MainActivity.kt             # 應用入口，啟用 Hilt 與 Compose 主體
```

---

## 🚀 技術重點

| 模組 | 技術說明 |
|------|-----------|
| **Media Core** | 使用 `androidx.media3.exoplayer.ExoPlayer` 建立音訊播放器 |
| **DI 架構** | 使用 `Hilt` 管理 `ExoPlayer` 與 `MediaSession` 生命週期 |
| **UI 層** | 採用 Jetpack Compose + Material3，包含跑馬燈文字與自訂控制列 |
| **狀態管理** | `StateFlow` + `collectAsState()` 進行 UI 即時更新 |
| **播放監控** | `callbackFlow` + `Player.Listener` 結合輪詢機制回報 `PlaybackState` |
| **Clean Code** | ViewModel 與 Controller 明確分層、狀態單向流動 |
| **UX 細節** | 點擊「X」立即停止並顯示「已結束」，再次播放可重播；播放中顯示時間動態更新。 |

---

## 🔧 主要流程說明

### 1. ExoPlayer 初始化與依賴注入
於 `PlayerModule.kt` 建立 DI 模組：
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object PlayerModule {
    @Provides @Singleton
    fun provideExoPlayer(app: Application): ExoPlayer =
        ExoPlayer.Builder(app)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(), true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
}
```

### 2. 播放控制邏輯
在 `PlayerController.kt` 中以 `callbackFlow` 統一封裝播放狀態：
```kotlin
fun playbackFlow(tickMs: Long = 300L): Flow<PlaybackState> = callbackFlow {
    val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) = trySend(snapshot())
        override fun onPlaybackStateChanged(state: Int) = trySend(snapshot())
    }
    player.addListener(listener)
    val poller = launch(Dispatchers.Main) {
        while (isActive) { trySend(snapshot()); delay(tickMs) }
    }
    awaitClose { player.removeListener(listener); poller.cancel() }
}
```

### 3. ViewModel 狀態處理
`AudioViewModel.kt` 管理播放邏輯與 UI 狀態：
```kotlin
fun onPlayPause() {
    val state = uiState.value
    if (state.isEnded) {
        controller.seekTo(0L)
        controller.play()
    } else if (state.isPlaying) controller.pause() else controller.play()
}
```

### 4. UI 結構
`AudioScreen.kt` 負責整合 `MiniPlayingBar` 控制列：
```kotlin
MiniPlayingBar(
    title = state.title,
    durationLabel = formatTime(state.positionMs),
    isPlaying = state.isPlaying,
    isEnded = state.isEnded,
    onPlayPause = viewModel::onPlayPause,
    onClose = viewModel::onClose
)
```

---

## 🧠 播放狀態行為

| 狀態 | 行為描述 |
|------|-----------|
| ▶️ 播放中 | ExoPlayer `isPlaying = true`，時間動態更新 |
| ⏸ 暫停 | 使用者點擊暫停鍵，`controller.pause()` |
| 🔁 已結束 | 播放完畢自動顯示「已結束」，再次播放會重頭開始 |
| ❌ 關閉 | 點擊「X」後停止播放 |

---

## 🎨 MiniPlayingBar UI 特點
- 背景採用 **漸層膠囊造型**
- **跑馬燈** 效果顯示長標題  
- 動態文字顯示狀態：「播放中」「已暫停」「已結束」  
- 音樂進度以秒數顯示（`mm:ss` 格式）

---

## 🧪 測試資料
目前音源由 `AudioRepository.kt` 提供，示例音檔：
```kotlin
Track(
    id = "6724323",
    title = "6724323 | 6724323 | 6724323 | 6724323",
    url = "https://storage.googleapis.com/prod-news-video/post_news/6724323/6724323.mp3"
)
```

---

## 🛠️ 開發環境
- Android Studio Ladybug | 2025.1+
- Kotlin 2.x
- Compose BOM 2025.08+
- Hilt 2.52+
- Media3 ExoPlayer 1.4+
- minSdk 24 / targetSdk 35

---
