package app.myspoti.host.android

import android.webkit.CookieManager
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

/**
 * Injects a small document-start script on accounts.spotify.com that forces
 * X-Requested-With: XMLHttpRequest on the login endpoints Spotify checks.
 * This matches the behavior that worked in the Revera dev build.
 */
internal class LoginTransport(
    private val view: WebView,
    @Suppress("UNUSED_PARAMETER") private val cookies: () -> CookieManager
) {
    fun install() {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return
        WebViewCompat.addDocumentStartJavaScript(view, SCRIPT, setOf(ORIGIN))
    }

    companion object {
        private const val ORIGIN = "https://accounts.spotify.com"
        private val SCRIPT = """
            (function(){try{
            if(location.origin!=='https://accounts.spotify.com'||window.__reveraLogin)return;
            window.__reveraLogin=true;
            var mark=function(h){try{h.set('X-Requested-With','XMLHttpRequest');}catch(e){}};
            var hit=function(u){try{var x=new URL(u,location.href);return x.origin==='https://accounts.spotify.com'&&(x.pathname==='/login/enterprise/discover'||x.pathname==='/login/code/send');}catch(e){return false;}};
            if(typeof fetch==='function'){var of=fetch;window.fetch=function(input,init){try{var u=(typeof input==='string')?input:(input&&input.url);if(hit(u)){init=init||{};var h=new Headers((init.headers)||(input&&input.headers)||undefined);mark(h);init.headers=h;}}catch(e){}return of.apply(this,arguments);};}
            if(window.XMLHttpRequest){var open=XMLHttpRequest.prototype.open,set=XMLHttpRequest.prototype.setRequestHeader;XMLHttpRequest.prototype.open=function(m,u){this.__revera=hit(u);return open.apply(this,arguments);};XMLHttpRequest.prototype.setRequestHeader=function(k,v){if(this.__revera&&String(k).toLowerCase()==='x-requested-with')v='XMLHttpRequest';return set.call(this,k,v);};}
            }catch(e){}})();
        """.trimIndent()
    }
}
