package com.npsorbit.app.ads

import com.npsorbit.app.BuildConfig

/**
 * Ad unit ids. Debug builds always use Google's official test units — serving live
 * ads to a debug build counts as invalid traffic and can get the AdMob account
 * suspended.
 *
 * A blank release id means "this format is not enabled yet": the app simply never
 * requests that format instead of falling back to a test unit in production.
 */
object AdIds {

    private const val TEST_BANNER = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_REWARDED = "ca-app-pub-3940256099942544/5224354917"
    private const val TEST_NATIVE = "ca-app-pub-3940256099942544/2247696110"
    private const val TEST_APP_OPEN = "ca-app-pub-3940256099942544/9257395921"

    private const val LIVE_BANNER = "ca-app-pub-8499432704301966/7338357516"
    private const val LIVE_REWARDED = "ca-app-pub-8499432704301966/2803220283"
    private const val LIVE_NATIVE = "ca-app-pub-8499432704301966/7919815591"

    // Create these two units in the AdMob console and paste the ids here to switch
    // the formats on in release builds.
    private const val LIVE_INTERSTITIAL = ""
    private const val LIVE_APP_OPEN = ""

    val banner: String? = pick(TEST_BANNER, LIVE_BANNER)
    val interstitial: String? = pick(TEST_INTERSTITIAL, LIVE_INTERSTITIAL)
    val rewarded: String? = pick(TEST_REWARDED, LIVE_REWARDED)
    val native: String? = pick(TEST_NATIVE, LIVE_NATIVE)
    val appOpen: String? = pick(TEST_APP_OPEN, LIVE_APP_OPEN)

    private fun pick(test: String, live: String): String? =
        if (BuildConfig.DEBUG) test else live.ifBlank { null }
}
