package com.example.utsandroid_pa4_10122323_ghina.network

import com.example.utsandroid_pa4_10122323_ghina.data.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * API service interface for test submission
 * Based on PRD Section 7.2 API Endpoints
 */
interface TestSubmissionApiService {
    
    /**
     * Submit test data endpoint
     * Based on PRD Section 7.2.1 Submit Test Data
     */
    @POST("api/v1/health/test-submissions")
    suspend fun submitTestData(
        @Header("Authorization") authToken: String,
        @Header("X-Client-Version") clientVersion: String,
        @Body request: TestSubmissionRequest
    ): Response<TestSubmissionResponse>
    
    /**
     * Validate NIK endpoint (optional pre-validation)
     * Based on PRD Section 7.2.2 Validate NIK
     */
    @POST("api/v1/health/validate-nik")
    suspend fun validateNik(
        @Header("Authorization") authToken: String,
        @Body nik: String
    ): Response<NikValidationResponse>
}

/**
 * Response model for NIK validation
 */
data class NikValidationResponse(
    val valid: Boolean,
    val exists: Boolean,
    val message: String?
)
