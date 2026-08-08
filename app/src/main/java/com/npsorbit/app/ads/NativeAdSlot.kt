package com.npsorbit.app.ads

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.npsorbit.app.R

/**
 * One native advanced ad rendered as a real Android view between the WebView and
 * the banner. The host decides when it is visible ([setVisible]) so it only appears
 * on content screens — never over the calculator inputs or the bottom nav.
 */
class NativeAdSlot(private val context: Context, private val container: FrameLayout) {

    private val adUnitId = AdIds.native
    private var nativeAd: NativeAd? = null
    private var loading = false
    private var wanted = false

    fun preload() {
        val unit = adUnitId ?: return
        if (loading || nativeAd != null) return
        loading = true
        AdLoader.Builder(context, unit)
            .forNativeAd { ad ->
                loading = false
                nativeAd?.destroy()
                nativeAd = ad
                if (wanted) render(ad)
            }
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .build()
            )
            .build()
            .loadAd(AdRequest.Builder().build())
    }

    fun setVisible(visible: Boolean) {
        wanted = visible
        if (!visible) {
            container.removeAllViews()
            container.visibility = View.GONE
            return
        }
        val ad = nativeAd
        if (ad == null) preload() else render(ad)
    }

    fun destroy() {
        container.removeAllViews()
        nativeAd?.destroy()
        nativeAd = null
    }

    private fun render(ad: NativeAd) {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.native_ad, container, false) as NativeAdView

        val headline = view.findViewById<TextView>(R.id.ad_headline)
        headline.text = ad.headline
        view.headlineView = headline

        val body = view.findViewById<TextView>(R.id.ad_body)
        body.text = ad.body.orEmpty()
        body.visibility = if (ad.body.isNullOrBlank()) View.GONE else View.VISIBLE
        view.bodyView = body

        val icon = view.findViewById<ImageView>(R.id.ad_icon)
        val iconDrawable = ad.icon?.drawable
        if (iconDrawable == null) {
            icon.visibility = View.GONE
        } else {
            icon.setImageDrawable(iconDrawable)
            icon.visibility = View.VISIBLE
        }
        view.iconView = icon

        val media = view.findViewById<MediaView>(R.id.ad_media)
        val mediaContent = ad.mediaContent
        if (mediaContent == null) {
            media.visibility = View.GONE
        } else {
            media.mediaContent = mediaContent
            media.visibility = View.VISIBLE
        }
        view.mediaView = media

        val cta = view.findViewById<Button>(R.id.ad_call_to_action)
        cta.text = ad.callToAction.orEmpty()
        cta.visibility = if (ad.callToAction.isNullOrBlank()) View.GONE else View.VISIBLE
        view.callToActionView = cta

        view.setNativeAd(ad)
        container.removeAllViews()
        container.addView(view)
        container.visibility = View.VISIBLE
    }
}
