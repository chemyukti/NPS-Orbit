package com.npsorbit.app.ads

import android.app.Activity
import android.content.Context
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.npsorbit.app.BuildConfig
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Google User Messaging Platform (UMP). AdMob requires a certified consent message
 * for users in the EEA/UK before any ad request, so the Mobile Ads SDK is only
 * initialised once [ConsentInformation.canRequestAds] is true.
 */
class ConsentManager(context: Context) {

    private val consentInformation: ConsentInformation =
        UserMessagingPlatform.getConsentInformation(context)

    private val notified = AtomicBoolean(false)

    val isPrivacyOptionsRequired: Boolean
        get() = consentInformation.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    /** Runs [onCanRequestAds] at most once, as soon as ads may be requested. */
    fun gatherConsent(activity: Activity, onCanRequestAds: () -> Unit) {
        val builder = ConsentRequestParameters.Builder()
        if (BuildConfig.DEBUG) {
            builder.setConsentDebugSettings(
                ConsentDebugSettings.Builder(activity)
                    .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                    .build()
            )
        }
        consentInformation.requestConsentInfoUpdate(
            activity,
            builder.build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    // formError is ignored on purpose: a failed form must not stop
                    // the app, it only means ads stay non-personalised.
                    notifyIfAllowed(onCanRequestAds)
                }
            },
            { notifyIfAllowed(onCanRequestAds) }
        )
        // Consent from a previous session is already on disk.
        notifyIfAllowed(onCanRequestAds)
    }

    /** Re-opens the consent form so users can change their choice at any time. */
    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) {}
    }

    private fun notifyIfAllowed(onCanRequestAds: () -> Unit) {
        if (consentInformation.canRequestAds() && notified.compareAndSet(false, true)) {
            onCanRequestAds()
        }
    }
}
