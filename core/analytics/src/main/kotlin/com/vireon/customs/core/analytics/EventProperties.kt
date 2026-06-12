// core/analytics/src/main/kotlin/com/vireon/customs/core/analytics/EventProperties.kt
package com.vireon.customs.core.analytics

object EventProperties {
    // User properties
    const val USER_ID = "user_id"
    const val USER_TYPE = "user_type" // individual, business
    const val REGISTRATION_DATE = "registration_date"
    const val KYC_STATUS = "kyc_status"

    // Session properties
    const val SESSION_ID = "session_id"
    const val SCREEN_NAME = "screen_name"
    const val NETWORK_STATE = "network_state" // online, offline
    const val BUILD_TYPE = "build_type" // debug, release

    // Business events
    const val DECLARATION_ID = "declaration_id"
    const val DECLARATION_STATUS = "declaration_status"
    const val ITEMS_COUNT = "items_count"
    const val TOTAL_VALUE_USD = "total_value_usd"
    const val HS_CODE = "hs_code"
    const val PAYMENT_METHOD = "payment_method"
    const val PAYMENT_STATUS = "payment_status"

    // Performance
    const val LOAD_TIME_MS = "load_time_ms"
    const val API_RESPONSE_TIME_MS = "api_response_time_ms"
    const val ERROR_MESSAGE = "error_message"
    const val ERROR_CODE = "error_code"
}

// core/analytics/src/main/kotlin/com/vireon/customs/core/analytics/AnalyticsHelper.kt
package com.vireon.customs.core.analytics

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsHelper @Inject constructor(
    private val tracker: AnalyticsTracker
) {

    fun trackScreen(screenName: String, properties: Map<String, Any> = emptyMap()) {
        tracker.log("screen_view", properties + mapOf(
            EventProperties.SCREEN_NAME to screenName
        ))
    }

    fun trackDeclarationCreated(id: String, itemsCount: Int) {
        tracker.log("declaration_created", mapOf(
            EventProperties.DECLARATION_ID to id,
            EventProperties.ITEMS_COUNT to itemsCount
        ))
    }

    fun trackDeclarationSubmitted(id: String, totalValue: Double, itemsCount: Int) {
        tracker.log("declaration_submitted", mapOf(
            EventProperties.DECLARATION_ID to id,
            EventProperties.TOTAL_VALUE_USD to totalValue,
            EventProperties.ITEMS_COUNT to itemsCount
        ))
    }

    fun trackPaymentInitiated(declarationId: String, amount: Double, method: String) {
        tracker.log("payment_initiated", mapOf(
            EventProperties.DECLARATION_ID to declarationId,
            "amount" to amount,
            EventProperties.PAYMENT_METHOD to method
        ))
    }

    fun trackPaymentCompleted(declarationId: String, amount: Double, method: String) {
        tracker.log("payment_completed", mapOf(
            EventProperties.DECLARATION_ID to declarationId,
            "amount" to amount,
            EventProperties.PAYMENT_METHOD to method
        ))
    }

    fun trackHsSearch(query: String, resultsCount: Int, loadTimeMs: Long) {
        tracker.log("hs_search", mapOf(
            "query_length" to query.length,
            "results_count" to resultsCount,
            EventProperties.LOAD_TIME_MS to loadTimeMs
        ))
    }

    fun trackError(screen: String, errorMessage: String, errorCode: String? = null) {
        tracker.log("error_occurred", mapOf(
            EventProperties.SCREEN_NAME to screen,
            EventProperties.ERROR_MESSAGE to errorMessage,
            EventProperties.ERROR_CODE to (errorCode ?: "unknown")
        ))
    }

    fun trackApiCall(endpoint: String, responseTimeMs: Long, statusCode: Int) {
        tracker.log("api_call", mapOf(
            "endpoint" to endpoint,
            EventProperties.API_RESPONSE_TIME_MS to responseTimeMs,
            "status_code" to statusCode
        ))
    }
}