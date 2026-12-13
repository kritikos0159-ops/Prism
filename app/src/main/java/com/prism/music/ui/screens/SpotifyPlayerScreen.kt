package com.prism.music.ui.screens

import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import app.myspoti.host.android.WebPlayerHost

/**
 * Full Spotify web player using MySpoti's WebPlayerHost.
 * After sign-in this shows the official player UI (Daily Mix, radio, liked songs, etc.)
 * with the same bridge / ad-block behavior as MySpoti.
 */
@Composable
fun SpotifyPlayerScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val host = remember { WebPlayerHost(context.applicationContext) }

    DisposableEffect(host) {
        onDispose { /* host manages its own lifecycle */ }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = {
            host.view.apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        }
    )
}
