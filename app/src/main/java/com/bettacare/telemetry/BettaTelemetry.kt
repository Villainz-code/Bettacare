package com.bettacare.telemetry

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

object BettaTelemetry {

    private const val TAG = "BettaTelemetry"
    private var firebaseAnalytics: FirebaseAnalytics? = null
    private var crashlytics: FirebaseCrashlytics? = null

    fun initialize(context: Context) {
        try {
            firebaseAnalytics = FirebaseAnalytics.getInstance(context)
            crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics?.setCustomKey("app_name", "BettaCare")
            crashlytics?.setCustomKey("environment", "production")
            Log.d(TAG, "Telemetry initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Telemetry", e)
        }
    }

    fun logScreenView(screenName: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, "BettaCareApp")
        }
        firebaseAnalytics?.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        crashlytics?.log("Navigated to screen: $screenName")
    }

    fun logFishDetailViewed(fishId: String, fishName: String, category: String, grade: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, fishId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, fishName)
            putString(FirebaseAnalytics.Param.ITEM_CATEGORY, category)
            putString("fish_grade", grade)
        }
        firebaseAnalytics?.logEvent(FirebaseAnalytics.Event.VIEW_ITEM, bundle)
        crashlytics?.setCustomKey("last_viewed_fish", fishName)
    }

    fun logFavoriteToggled(fishId: String, fishName: String, isFavorite: Boolean) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, fishId)
            putString(FirebaseAnalytics.Param.ITEM_NAME, fishName)
            putBoolean("is_favorite", isFavorite)
        }
        firebaseAnalytics?.logEvent("toggle_favorite", bundle)
    }

    fun logTailCategoryClicked(categoryName: String) {
        val bundle = Bundle().apply {
            putString("category_name", categoryName)
        }
        firebaseAnalytics?.logEvent("select_tail_category", bundle)
    }

    fun logArticleViewed(articleId: String, title: String, category: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, articleId)
            putString("article_title", title)
            putString(FirebaseAnalytics.Param.ITEM_CATEGORY, category)
        }
        firebaseAnalytics?.logEvent("view_education_article", bundle)
    }
}
