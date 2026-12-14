package com.prism.music.data.spotify

import android.content.Context
import android.webkit.CookieManager

/**
 * Plants an `sp_dc` session cookie the way MySpoti does, then remembers that
 * Prism should open on Spotify's own web player (Daily Mix, radio, library).
 */
object SpotifyCookies {
    const val PREFS = "prism_spotify_shell"
    private const val KEY = "on"

    /** Pulls the cookie value out of a raw paste (`sp_dc=…`, a header, or the value alone). */
    fun extract(raw: String): String? {
        var t = raw.trim().trim('"').trim()
        if (t.isEmpty()) return null
        val marker = "sp_dc="
        val i = t.indexOf(marker, ignoreCase = true)
        if (i >= 0) t = t.substring(i + marker.length)
        t = t.substringBefore(';').substringBefore(' ').substringBefore('\n').substringBefore('\r').trim()
        if (t.length < 8 || t.any { it.isWhitespace() }) return null
        return t
    }

    fun shellOn(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, false)

    fun setShell(context: Context, on: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY, on).apply()
    }

    /** Writes `sp_dc` for Spotify's hosts. Returns false when the paste isn't a cookie. */
    fun plant(raw: String): Boolean {
        val value = extract(raw) ?: return false
        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        val cookie = "sp_dc=$value; Path=/; Secure; SameSite=None"
        val hosts = listOf(
            "https://open.spotify.com",
            "https://accounts.spotify.com",
            "https://www.spotify.com",
            "https://spotify.com",
            "https://api-partner.spotify.com",
        )
        for (host in hosts) {
            cm.setCookie(host, cookie)
            cm.setCookie(host, "$cookie; Domain=.spotify.com")
        }
        cm.flush()
        return true
    }
}
