package com.example.utsandroid_pa4_10122323_ghina.data

import com.google.gson.annotations.SerializedName
import java.util.Date

/**
 * API request payload for test submission
 * Based on PRD Section 7.1.2 API Request Payload
 */
data class TestSubmissionRequest(
    @SerializedName("testType")
    val testType: String,
    @SerializedName("confirmationDate")
    val confirmationDate: String, // ISO 8601 format (YYYY-MM-DD)
    @SerializedName("nik")
    val nik: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("dateOfBirth")
    val dateOfBirth: String, // ISO 8601 format (YYYY-MM-DD)
    @SerializedName("gender")
    val gender: String,
    @SerializedName("relationship")
    val relationship: String,
    @SerializedName("submittedBy")
    val submittedBy: String
)

/**
 * API success response
 * Based on PRD Section 7.1.3 API Success Response
 */
data class TestSubmissionResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("data")
    val data: SubmissionData?,
    @SerializedName("message")
    val message: String
)

data class SubmissionData(
    @SerializedName("submissionId")
    val submissionId: String,
    @SerializedName("submittedAt")
    val submittedAt: String,
    @SerializedName("status")
    val status: String
)

/**
 * API error response
 * Based on PRD Section 7.1.4 API Error Response
 */
data class TestSubmissionErrorResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("error")
    val error: ErrorData
)

data class ErrorData(
    @SerializedName("code")
    val code: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("details")
    val details: ErrorDetails?
)

data class ErrorDetails(
    @SerializedName("field")
    val field: String?,
    @SerializedName("reason")
    val reason: String?
)

/**
 * Error types for handling different scenarios
 * Based on PRD Section 7.5.1 Error Categories
 */
enum class ErrorType {
    VALIDATION,
    NETWORK,
    SERVER,
    AUTHENTICATION,
    DUPLICATE,
    TIMEOUT
}

/**
 * Result wrapper for API calls
 */
sealed class ApiResult<T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error<T>(val error: ErrorType, val message: String) : ApiResult<T>()
    class Loading<T> : ApiResult<T>()
}
