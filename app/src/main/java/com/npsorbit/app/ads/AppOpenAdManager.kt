package com.npsorbit.app.ads

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.SystemClock
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner

/**
 * Shows an app open ad when the user comes *back* to the app. Google's guidance is
 * to skip the very first foregrounding (the cold start already shows the splash),
 * so the first `onStart` only warms up the cache.
 */
class AppOpenAdManager(private val application: Application) :
    Application.ActivityLifecycleCallbacks, DefaultLifecycleObserver {

    private companion object {
        const val MIN_GAP_MS = 4 * 60 * 1000L
        const val AD_TTL_MS = 4 * 60 * 60 * 1000L   // app open ads expire after 4 hours
    }

    private val adUnitId = AdIds.appOpen
    private var currentActivity: Activity? = null
    private var ad: AppOpenAd? = null
    private var loadedAt = 0L
    private var loading = false
    private var showing = false
    private var coldStartHandled = false
    private var lastShownAt = 0L

    /** Set while a rewarded/interstitial ad is on screen so two ads never stack. */
    var suppressed: Boolean = false

    fun register() {
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    fun preload() {
        val unit = adUnitId ?: return
        if (loading || isAdAvailable()) return
        loading = true
        AppOpenAd.load(
            application, unit, AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(loaded: AppOpenAd) {
                    ad = loaded
                    loadedAt = SystemClock.elapsedRealtime()
                    loading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    ad = null
                    loading = false
                }
            }
        )
    }

    override fun onStart(owner: LifecycleOwner) {
        if (!coldStartHandled) {
            coldStartHandled = true
            preload()
            return
        }
        showIfAvailable()
    }

    private fun showIfAvailable() {
        val activity = currentActivity ?: return
        val now = SystemClock.elapsedRealtime()
        if (showing || suppressed) return
        if (lastShownAt != 0L && now - lastShownAt < MIN_GAP_MS) return
        val ready = ad ?: run { preload(); return }
        if (!isAdAvailable()) {
            ad = null
            preload()
            return
        }

        ready.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                ad = null
                showing = false
                preload()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                ad = null
                showing = false
                preload()
            }

            override fun onAdShowedFullScreenContent() {
                showing = true
                lastShownAt = SystemClock.elapsedRealtime()
            }
        }
        ready.show(activity)
    }

    private fun isAdAvailable(): Boolean =
        ad != null && SystemClock.elapsedRealtime() - loadedAt < AD_TTL_MS

    override fun onActivityStarted(activity: Activity) { currentActivity = activity }
    override fun onActivityResumed(activity: Activity) { currentActivity = activity }
    override fun onActivityStopped(activity: Activity) {
        if (currentActivity === activity) currentActivity = null
    }
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
