package com.example.videoexoplayermedia3

import android.widget.VideoView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player

@Composable
fun VideoScreen() {

    // Lista de vídeos (MP4)
    val videos = remember {
        listOf(
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
        )
    }

    var index by remember { mutableStateOf(0) }
    val url = videos[index]

    val exoPlayer = rememberVideoPlayer(url)

    var isBuffering by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }

    // Listener: buffering + playing
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = (state == Player.STATE_BUFFERING)
            }
            override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                isPlaying = isPlayingNow
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Media3 en Compose — Cambiar vídeo",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(8.dp))

        // Mostrar índice / url
        Text(
            text = "Vídeo ${index + 1} de ${videos.size}",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            VideoView(
                exoPlayer = exoPlayer,
                modifier = Modifier.matchParentSize()
            )

            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    index = if (index == 0) videos.lastIndex else index - 1
                }
            ) { Text("Anterior") }

            Button(
                onClick = {
                    index = if (index == videos.lastIndex) 0 else index + 1
                }
            ) { Text("Siguiente") }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play() }
        ) {
            Text(if (isPlaying) "Pause" else "Play")
        }
    }
}


