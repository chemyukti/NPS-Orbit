package com.npsorbit.app.ads

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * Interstitials are only shown at natural breaks (a finished report, a finished
 * calculation) and are throttled so they can never feel like a wall: at most one
 * every [MIN_GAP_MS] and [MAX_PER_SESSION] for the whole session.
 */
class InterstitialAdManager(private val context: Context) {

    private companion object {
        const val MIN_GAP_MS = 3 * 60 * 1000L
        const val MAX_PER_SESSION = 3
        const val WARM_UP_MS = 60 * 1000L   // never during the first minute of use
    }

    private val adUnitId = AdIds.interstitial
    private val sessionStart = SystemClock.elapsedRealtime()

    private var ad: InterstitialAd? = null
    private var loading = false
    private var shownCount = 0
    private var lastShownAt = 0L

    fun preload() {
        val unit = adUnitId ?: return
        if (loading || ad != null || shownCount >= MAX_PER_SESSION) return
        loading = true
        InterstitialAd.load(
            context, unit, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(loaded: InterstitialAd) {
                    ad = loaded
                    loading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    ad = null
                    loading = false
                }
            }
        )
    }

    /** @return true when an ad was actually shown. */
    fun maybeShow(activity: Activity): Boolean {
        val now = SystemClock.elapsedRealtime()
        if (now - sessionStart < WARM_UP_MS) return false
        if (shownCount >= MAX_PER_SESSION) return false
        if (lastShownAt != 0L && now - lastShownAt < MIN_GAP_MS) return false
        val ready = ad ?: run { preload(); return false }

        ready.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                ad = null
                preload()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                ad = null
                preload()
            }
        }
        ad = null
        shownCount++
        lastShownAt = now
        ready.show(activity)
        return true
    }
}
