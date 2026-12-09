package com.rkdevstudios.medisave.util

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import java.util.UUID

object AnalyticsHelper {
    private var firebaseAnalytics: FirebaseAnalytics? = null

    fun initialize(context: Context) {
        if (firebaseAnalytics == null) {
            firebaseAnalytics = FirebaseAnalytics.getInstance(context.applicationContext)
        }
    }

    private fun logEvent(eventName: String, params: Bundle? = null) {
        firebaseAnalytics?.logEvent(eventName, params)
    }

    // 1. Screen View tracking
    fun logScreenView(screenName: String) {
        val params = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
        }
        logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params)
    }

    // 2. Authentication Events
    fun logSignupSuccess() {
        logEvent("signup_success")
    }

    fun logLoginSuccess() {
        logEvent("login_success")
    }

    fun logGoogleSigninSuccess() {
        logEvent("google_signin_success")
    }

    fun logAccountDeleted() {
        logEvent("account_deleted")
    }

    // 3. Reminder Creation (Privacy-safe: no medication names, dosage, or notes)
    fun logReminderCreated() {
        logEvent("reminder_created")
    }

    // 4. Medication Adherence Notification Events (Privacy-safe: no medication/user details)
    fun logReminderNotificationShown() {
        logEvent("reminder_notification_shown")
    }

    fun logReminderNotificationOpened() {
        logEvent("reminder_notification_opened")
    }

    fun logReminderNotificationTaken() {
        logEvent("reminder_notification_taken")
    }

    fun logReminderNotificationMissed() {
        logEvent("reminder_notification_missed")
    }

    // 5. Family Connection Events
    fun logFamilyConnectionInitiated() {
        logEvent("family_connection_initiated")
    }

    fun logFamilyConnectionAccepted() {
        logEvent("family_connection_accepted")
    }

    // 6. Pharmacy Search Events (Privacy-safe: no query text)
    fun logPharmacySearch() {
        logEvent("pharmacy_search")
    }
}
