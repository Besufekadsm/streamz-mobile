package com.streamz

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.streamz.ui.theme.StreamzTheme

class VideoPlayerActivity : ComponentActivity() {
    
    private var exoPlayer: ExoPlayer? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Keep screen on during video playback
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        // Set landscape orientation
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        
        val streamUrl = intent.getStringExtra("stream_url") ?: ""
        val streamTitle = intent.getStringExtra("stream_title") ?: "Stream"
        
        setContent {
            StreamzTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    VideoPlayerScreen(
                        streamUrl = streamUrl,
                        streamTitle = streamTitle,
                        onBackPressed = { finish() },
                        onPlayerCreated = { player -> exoPlayer = player }
                    )
                }
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        exoPlayer?.release()
        exoPlayer = null
    }
    
    override fun onPause() {
        super.onPause()
        exoPlayer?.pause()
    }
    
    override fun onResume() {
        super.onResume()
        exoPlayer?.play()
    }
}

@Composable
fun VideoPlayerScreen(
    streamUrl: String,
    streamTitle: String,
    onBackPressed: () -> Unit,
    onPlayerCreated: (ExoPlayer) -> Unit
) {
    val context = LocalContext.current
    
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                val player = ExoPlayer.Builder(ctx).build()
                
                val mediaItem = MediaItem.fromUri(streamUrl)
                player.setMediaItem(mediaItem)
                player.prepare()
                player.play()
                
                this.player = player
                this.useController = true
                
                // Notify the activity about the created player
                onPlayerCreated(player)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
