package com.prism.music.ui.screens

import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.prism.music.data.spotify.WebPlayerHost

/**
 * Full Spotify web player hosted in a WebView, using the MySpoti-style WebPlayerHost.
 * After connecting with sp_dc (or normal login), this shows Daily Mix, radio, liked songs,
 * recommendations etc. exactly as the official web player does.
 */
@Composable
fun SpotifyPlayerScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    // Application context so the WebView/host can outlive this composition if needed
    val host = remember { WebPlayerHost(context.applicationContext) }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = {
            host.view.apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                val current = url
                if (current.isNullOrBlank() || current == "about:blank" || !current.contains("spotify.com")) {
                    loadUrl("https://open.spotify.com/")
                }
            }
        }
    )
}
