package com.example.utsandroid_pa4_10122323_ghina.analytics

import android.util.Log
import java.util.*

/**
 * Analytics tracking utility for test submission flow
 * Based on PRD Section 10.2 Event Tracking
 */
object AnalyticsTracker {
    
    private const val TAG = "AnalyticsTracker"
    
    /**
     * Track form started event
     */
    fun trackFormStarted() {
        val event = AnalyticsEvent(
            name = "form_started",
            properties = mapOf(
                "screen" to "test_submission_form",
                "timestamp" to System.currentTimeMillis()
            )
        )
        logEvent(event)
    }
    
    /**
     * Track field filled event
     */
    fun trackFieldFilled(fieldName: String, fieldType: String) {
        val event = AnalyticsEvent(
            name = "field_filled",
            properties = mapOf(
                "field_name" to fieldName,
                "field_type" to fieldType
            )
        )
        logEvent(event)
    }
    
    /**
     * Track validation error event
     */
    fun trackValidationError(fieldName: String, errorType: String) {
        val event = AnalyticsEvent(
            name = "validation_error",
            properties = mapOf(
                "field_name" to fieldName,
                "error_type" to errorType
            )
        )
        logEvent(event)
    }
    
    /**
     * Track form saved event
     */
    fun trackFormSaved(timeSpent: Long, fieldsFilled: Int) {
        val event = AnalyticsEvent(
            name = "form_saved",
            properties = mapOf(
                "time_spent" to timeSpent,
                "fields_filled" to fieldsFilled
            )
        )
        logEvent(event)
    }
    
    /**
     * Track review screen viewed event
     */
    fun trackReviewScreenViewed(source: String) {
        val event = AnalyticsEvent(
            name = "review_screen_viewed",
            properties = mapOf(
                "source" to source
            )
        )
        logEvent(event)
    }
    
    /**
     * Track edit button clicked event
     */
    fun trackEditButtonClicked(screen: String) {
        val event = AnalyticsEvent(
            name = "edit_button_clicked",
            properties = mapOf(
                "screen" to screen
            )
        )
        logEvent(event)
    }
    
    /**
     * Track submission started event
     */
    fun trackSubmissionStarted(testType: String, relationship: String) {
        val event = AnalyticsEvent(
            name = "submission_started",
            properties = mapOf(
                "test_type" to testType,
                "relationship" to relationship
            )
        )
        logEvent(event)
    }
    
    /**
     * Track submission success event
     */
    fun trackSubmissionSuccess(testType: String, timeToComplete: Long) {
        val event = AnalyticsEvent(
            name = "submission_success",
            properties = mapOf(
                "test_type" to testType,
                "time_to_complete" to timeToComplete
            )
        )
        logEvent(event)
    }
    
    /**
     * Track submission error event
     */
    fun trackSubmissionError(errorType: String, errorMessage: String) {
        val event = AnalyticsEvent(
            name = "submission_error",
            properties = mapOf(
                "error_type" to errorType,
                "error_message" to errorMessage
            )
        )
        logEvent(event)
    }
    
    /**
     * Track success modal viewed event
     */
    fun trackSuccessModalViewed() {
        val event = AnalyticsEvent(
            name = "success_modal_viewed",
            properties = emptyMap()
        )
        logEvent(event)
    }
    
    /**
     * Track success modal dismissed event
     */
    fun trackSuccessModalDismissed() {
        val event = AnalyticsEvent(
            name = "success_modal_dismissed",
            properties = emptyMap()
        )
        logEvent(event)
    }
    
    /**
     * Track form abandonment event
     */
    fun trackFormAbandonment(lastFieldFilled: String, timeSpent: Long) {
        val event = AnalyticsEvent(
            name = "form_abandonment",
            properties = mapOf(
                "last_field_filled" to lastFieldFilled,
                "time_spent" to timeSpent
            )
        )
        logEvent(event)
    }
    
    /**
     * Log event to console (in production, this would send to analytics service)
     */
    private fun logEvent(event: AnalyticsEvent) {
        Log.d(TAG, "Analytics Event: ${event.name}")
        Log.d(TAG, "Properties: ${event.properties}")
        
        // TODO: In production, send to actual analytics service (Firebase, Mixpanel, etc.)
        // Example: FirebaseAnalytics.getInstance().logEvent(event.name, bundle)
    }
}

/**
 * Data class for analytics events
 */
data class AnalyticsEvent(
    val name: String,
    val properties: Map<String, Any>
)
