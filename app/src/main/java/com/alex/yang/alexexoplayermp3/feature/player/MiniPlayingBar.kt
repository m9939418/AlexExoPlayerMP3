package com.alex.yang.alexexoplayermp3.feature.player

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Created by AlexYang on 2025/10/29.
 *
 *
 */
@Composable
fun MiniPlayingBar(
    modifier: Modifier = Modifier,
    title: String,
    durationLabel: String,
    isPlaying: Boolean,
    isEnded: Boolean,
    onPlayPause: () -> Unit,
    onClose: () -> Unit
) {
    // 膠囊背景與陰影
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(40.dp),
        color = Color(0xFF121212),
        shadowElevation = 16.dp,
        tonalElevation = 0.dp
    ) {
        Box(
            Modifier
                .background(
                    brush = Brush.verticalGradient(
                        0f to Color(0xFF1A1A1A),
                        1f to Color(0xFF0F0F0F)
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {

                // 頭像
                Box(
                    modifier = Modifier
                        .background(Color.White, shape = CircleShape)
                        .size(32.dp)
                )

                Spacer(Modifier.width(10.dp))

                // 文字區（中：標題）
                Column {
                    Text(
                        text = when {
                            isEnded -> "已結束"
                            isPlaying -> "播放中…"
                            else -> "已暫停"
                        },
                        style = TextStyle(
                            fontSize = 10.sp,
                            color = Color.Yellow
                        )
                    )

                    Spacer(Modifier.width(10.dp))

                    // 00:00 時長
                    Text(
                        modifier = Modifier.padding(top = 4.dp),
                        text = durationLabel,
                        style = TextStyle(
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    )
                }

                Spacer(Modifier.width(8.dp))

                // 標題
                Text(
                    modifier = Modifier
                        .weight(1f)
                        .basicMarquee(),
                    text = title,
                    maxLines = 1,
                    style = TextStyle(
                        fontSize = 16.sp,
                        color = Color.White
                    )
                )

                Spacer(Modifier.width(8.dp))

                // 暫停 / 播放（黃色）
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.Transparent, CircleShape)
                ) {
                    val icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.Yellow
                    )
                }

                // 關閉
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "close",
                        tint = Color(0xFFDCDCDC)
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    name = "Light Mode"
)
@Preview(
    showBackground = true,
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Dark Mode"
)
@Composable
fun MiniNowPlayingBarPreview() {
    MiniPlayingBar(
        title = "示範音訊標題示範音訊標題示範音訊標題",
        durationLabel = "03:45",
        isPlaying = true,
        isEnded = false,
        onPlayPause = {},
        onClose = {}
    )
}