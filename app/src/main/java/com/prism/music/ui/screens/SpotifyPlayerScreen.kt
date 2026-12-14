package com.prism.music.ui.screens

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Official Spotify web player, full screen.
 * Desktop Chrome user-agent: a phone UA only offers "open the app" and never shows
 * Daily Mix, radio, liked songs or Spotify's own menu.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SpotifyPlayerScreen(onBack: () -> Unit = {}) {
    var web by remember { mutableStateOf<WebView?>(null) }
    var loading by remember { mutableStateOf(true) }
    BackHandler {
        val view = web
        if (view != null && view.canGoBack()) view.goBack() else onBack()
    }
    Box(Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    setBackgroundColor(Color.parseColor("#121212"))
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        mediaPlaybackRequiresUserGesture = false
                        loadsImagesAutomatically = true
                        javaScriptCanOpenWindowsAutomatically = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        userAgentString = DESKTOP_UA
                    }
                    val cookies = CookieManager.getInstance()
                    cookies.setAcceptCookie(true)
                    cookies.setAcceptThirdPartyCookies(this, true)
                    cookies.flush()
                    webChromeClient = object : WebChromeClient() {
                        override fun onPermissionRequest(request: PermissionRequest) {
                            request.grant(request.resources)
                        }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            val scheme = request.url.scheme ?: return true
                            return scheme != "http" && scheme != "https"
                        }

                        override fun onPageFinished(view: WebView, url: String) {
                            loading = false
                            view.evaluateJavascript(DISMISS_APP_WALL, null)
                        }
                    }
                    loadUrl("https://open.spotify.com/")
                    web = this
                }
            },
        )
        if (loading) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
        TextButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(4.dp),
        ) {
            Text("Prism", color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

private const val DESKTOP_UA =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

/** Clicks through Spotify's "open the app" wall so the real web player (and its menu) shows. */
private const val DISMISS_APP_WALL = """
(function(){
  try {
    var nodes = document.querySelectorAll('button, a');
    for (var i = 0; i < nodes.length; i++) {
      var t = (nodes[i].innerText || nodes[i].textContent || '').toLowerCase();
      if (t.indexOf('web player') >= 0 || t.indexOf('continue to the web') >= 0 || t.indexOf('play in browser') >= 0) {
        nodes[i].click();
        break;
      }
    }
  } catch (e) {}
})();
"""
