package app.myspoti.host.android

/**
 * Minimal stub for login error recording (kept for compatibility with WebPlayerHost).
 */
object LoginErrorDetails {
    fun record(kind: String, code: Any? = null) {
        Logbook.log("login-error: $kind${code?.let { " ($it)" } ?: ""}")
    }
}
