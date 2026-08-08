package com.npsorbit.app.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * Rewarded ads are always opt-in: the web UI shows what the user gets and they can
 * decline, so nothing in the app is ever locked behind an ad they must watch.
 */
class RewardedAdManager(private val context: Context) {

    private val adUnitId = AdIds.rewarded
    private var ad: RewardedAd? = null
    private var loading = false

    val isReady: Boolean get() = ad != null

    fun preload() {
        val unit = adUnitId ?: return
        if (loading || ad != null) return
        loading = true
        RewardedAd.load(
            context, unit, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(loaded: RewardedAd) {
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

    /** Calls [onFinished] with true only when the reward was actually earned. */
    fun show(activity: Activity, onFinished: (Boolean) -> Unit) {
        val ready = ad ?: run {
            preload()
            onFinished(false)
            return
        }
        var earned = false
        ready.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                ad = null
                preload()
                onFinished(earned)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                ad = null
                preload()
                onFinished(false)
            }
        }
        ad = null
        ready.show(activity) { earned = true }
    }
}
