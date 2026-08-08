package com.npsorbit.app

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.material.snackbar.Snackbar
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

class MainActivity : AppCompatActivity() {

    private lateinit var web: WebView
    private lateinit var adContainer: FrameLayout
    private var adView: AdView? = null

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private lateinit var appUpdateManager: AppUpdateManager
    private val UPDATE_REQUEST_CODE = 4711

    // AdMob App ID is set in AndroidManifest.xml (ca-app-pub-8499432704301966~5291878755).
    //
    // Google Play policy: never let live ads run in a debug/test build (that is
    // "invalid traffic"). So DEBUG builds use Google's official TEST ad unit and
    // RELEASE builds use your real unit. Real units come from the AdMob console:
    //   Banner:           ca-app-pub-8499432704301966/7338357516
    //   Rewarded:         ca-app-pub-8499432704301966/2803220283
    //   Native advanced:  ca-app-pub-8499432704301966/7919815591
    private val bannerAdUnitId =
        if (BuildConfig.DEBUG) "ca-app-pub-3940256099942544/6300978111"
        else "ca-app-pub-8499432704301966/7338357516"

    private val privacyPolicyUrl = "https://chemyukti.github.io/nps-orbit/privacy-policy.html"

    // A flexible in-app update finished downloading -> prompt the user to restart.
    private val updateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) showUpdateReadySnackbar()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        // Show the splash screen, then continue into the app
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // Draw behind the system bars (edge-to-edge)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_main)
        web = findViewById(R.id.web)
        adContainer = findViewById(R.id.adContainer)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = false
            displayZoomControls = false
        }
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(AndroidBridge(), "AndroidBridge")
        web.loadUrl("file:///android_asset/index.html")

        // Text-to-speech engine (real device voice — WebView can't speak on its own)
        tts = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) { notifySpeechDone() }
                @Deprecated("deprecated") override fun onError(id: String?) { notifySpeechDone() }
            })
        }

        // Pass the real system-bar insets into the web page so the UI can stay
        // edge-to-edge without hiding content behind the notch / gesture bar.
        val density = resources.displayMetrics.density
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val top = (bars.top / density).toInt()
            val left = (bars.left / density).toInt()
            val right = (bars.right / density).toInt()
            val js = "document.documentElement.style.setProperty('--ins-top','${top}px');" +
                     "document.documentElement.style.setProperty('--ins-left','${left}px');" +
                     "document.documentElement.style.setProperty('--ins-right','${right}px');"
            web.evaluateJavascript(js, null)
            adContainer.setPadding(0, 0, 0, bars.bottom)
            insets
        }

        // Initialise AdMob and load a banner
        MobileAds.initialize(this) {}
        loadBanner()

        // In-app updates (Google Play). Checks Play for a newer version and, if
        // available, offers a background "flexible" update.
        appUpdateManager = AppUpdateManagerFactory.create(this)
        appUpdateManager.registerListener(updateListener)
        checkForUpdate()
    }

    private fun checkForUpdate() {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            val available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
            if (available && info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                try {
                    appUpdateManager.startUpdateFlowForResult(
                        info, AppUpdateType.FLEXIBLE, this, UPDATE_REQUEST_CODE
                    )
                } catch (e: Exception) { /* ignore — user can update from Play later */ }
            }
        }
    }

    private fun showUpdateReadySnackbar() {
        Snackbar.make(
            findViewById(R.id.root),
            "An update has been downloaded.",
            Snackbar.LENGTH_INDEFINITE
        ).setAction("RESTART") { appUpdateManager.completeUpdate() }.show()
    }

    private fun notifySpeechDone() {
        runOnUiThread { web.evaluateJavascript("window.__onSpeechDone && window.__onSpeechDone()", null) }
    }

    private fun loadBanner() {
        val ad = AdView(this)
        ad.adUnitId = bannerAdUnitId
        ad.setAdSize(adaptiveBannerSize())
        adContainer.removeAllViews()
        adContainer.addView(ad)
        ad.loadAd(AdRequest.Builder().build())
        adView = ad
    }

    private fun adaptiveBannerSize(): AdSize {
        val display = resources.displayMetrics
        val adWidth = (display.widthPixels / display.density).toInt()
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, adWidth)
    }

    // ----- map our language codes -----
    private fun ttsLocale(code: String): Locale = when (code) {
        "hi" -> Locale("hi", "IN"); "bn" -> Locale("bn", "IN"); "ta" -> Locale("ta", "IN")
        "te" -> Locale("te", "IN"); "mr" -> Locale("mr", "IN"); "gu" -> Locale("gu", "IN")
        "kn" -> Locale("kn", "IN"); "pa" -> Locale("pa", "IN"); else -> Locale("en", "IN")
    }

    private fun mlkitLang(code: String): String? = when (code) {
        "hi" -> TranslateLanguage.HINDI
        "bn" -> TranslateLanguage.BENGALI
        "ta" -> TranslateLanguage.TAMIL
        "te" -> TranslateLanguage.TELUGU
        "mr" -> TranslateLanguage.MARATHI
        "gu" -> TranslateLanguage.GUJARATI
        "kn" -> TranslateLanguage.KANNADA
        else -> null   // ML Kit has no Punjabi model; it falls back to the built-in dictionary
    }

    inner class AndroidBridge {

        // Called from the web page's "Download / Save as PDF" button.
        @JavascriptInterface
        fun savePdf() {
            runOnUiThread {
                val printManager = getSystemService(Context.PRINT_SERVICE) as PrintManager
                val adapter = web.createPrintDocumentAdapter("NPS_Orbit_Report")
                printManager.print("NPS Orbit Report", adapter, PrintAttributes.Builder().build())
            }
        }

        // Speak the given text in the chosen language.
        @JavascriptInterface
        fun speak(text: String, lang: String) {
            runOnUiThread {
                val engine = tts ?: return@runOnUiThread
                if (!ttsReady) return@runOnUiThread
                val res = engine.setLanguage(ttsLocale(lang))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.language = Locale("en", "IN")
                }
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "npsorbit")
            }
        }

        @JavascriptInterface
        fun stopSpeak() { runOnUiThread { tts?.stop() } }

        // Open an external link (e.g. the hosted privacy policy) in the browser.
        @JavascriptInterface
        fun openUrl(url: String) {
            runOnUiThread {
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (e: Exception) {}
            }
        }

        // The privacy-policy URL, so the web page can show/link it.
        @JavascriptInterface
        fun privacyUrl(): String = privacyPolicyUrl

        // Translate a batch of English strings into the chosen language (offline,
        // on-device). Result is delivered back via window.__onTranslated.
        @JavascriptInterface
        fun translateBatch(jsonArray: String, lang: String, reqId: String) {
            val target = mlkitLang(lang) ?: run { deliver(reqId, JSONObject()); return }
            val arr = try { JSONArray(jsonArray) } catch (e: Exception) { deliver(reqId, JSONObject()); return }
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(target)
                .build()
            val translator: Translator = Translation.getClient(options)
            val conditions = DownloadConditions.Builder().build()
            translator.downloadModelIfNeeded(conditions)
                .addOnSuccessListener {
                    val n = arr.length()
                    if (n == 0) { deliver(reqId, JSONObject()); translator.close(); return@addOnSuccessListener }
                    val result = JSONObject()
                    val remaining = AtomicInteger(n)
                    for (i in 0 until n) {
                        val src = arr.optString(i)
                        translator.translate(src)
                            .addOnSuccessListener { out ->
                                synchronized(result) { result.put(src, out) }
                                if (remaining.decrementAndGet() == 0) { deliver(reqId, result); translator.close() }
                            }
                            .addOnFailureListener {
                                if (remaining.decrementAndGet() == 0) { deliver(reqId, result); translator.close() }
                            }
                    }
                }
                .addOnFailureListener {
                    // model not downloaded yet (needs internet the first time)
                    deliver(reqId, JSONObject()); translator.close()
                }
        }
    }

    private fun deliver(reqId: String, obj: JSONObject) {
        val json = obj.toString().replace("\\", "\\\\").replace("'", "\\'")
        runOnUiThread { web.evaluateJavascript("window.__onTranslated('$reqId','$json')", null) }
    }

    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onPause() { adView?.pause(); super.onPause() }

    override fun onResume() {
        super.onResume()
        adView?.resume()
        // If an update finished while we were away, prompt to install it.
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.installStatus() == InstallStatus.DOWNLOADED) showUpdateReadySnackbar()
        }
    }

    override fun onDestroy() {
        adView?.destroy()
        tts?.stop(); tts?.shutdown()
        if (::appUpdateManager.isInitialized) appUpdateManager.unregisterListener(updateListener)
        super.onDestroy()
    }
}
