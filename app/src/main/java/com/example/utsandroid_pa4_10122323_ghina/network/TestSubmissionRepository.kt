package com.example.utsandroid_pa4_10122323_ghina.network

import com.example.utsandroid_pa4_10122323_ghina.data.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Network configuration and API client setup
 * Based on PRD Section 7.2 API Endpoints requirements
 */
object NetworkConfig {
    
    // Base URL - should be configured per environment
    private const val BASE_URL = "https://api.example.com/" // TODO: Replace with actual API URL
    
    // Timeout configurations as per PRD
    private const val CONNECT_TIMEOUT_SECONDS = 30L
    private const val READ_TIMEOUT_SECONDS = 30L
    private const val WRITE_TIMEOUT_SECONDS = 30L
    
    /**
     * Creates OkHttpClient with logging and timeout configuration
     */
    private fun createOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }
    
    /**
     * Creates Retrofit instance with Gson converter
     */
    private fun createRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(createOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    /**
     * API service instance
     */
    val apiService: TestSubmissionApiService by lazy {
        createRetrofit().create(TestSubmissionApiService::class.java)
    }
}

/**
 * Repository class for handling API calls and error handling
 * Based on PRD Section 7.5 Error Handling Strategy
 */
class TestSubmissionRepository {
    
    private val apiService = NetworkConfig.apiService
    
    /**
     * Submits test data with comprehensive error handling
     */
    suspend fun submitTestData(
        request: TestSubmissionRequest,
        authToken: String,
        clientVersion: String
    ): ApiResult<TestSubmissionResponse> {
        return try {
            val response = apiService.submitTestData(
                authToken = "Bearer $authToken",
                clientVersion = clientVersion,
                request = request
            )
            
            when {
                response.isSuccessful -> {
                    val responseBody = response.body()
                    if (responseBody?.success == true) {
                        ApiResult.Success(responseBody)
                    } else {
                        ApiResult.Error(
                            ErrorType.VALIDATION,
                            responseBody?.message ?: "Terjadi kesalahan pada server"
                        )
                    }
                }
                response.code() == 400 -> {
                    // Bad Request - validation error
                    ApiResult.Error(
                        ErrorType.VALIDATION,
                        "Data yang dimasukkan tidak valid. Mohon periksa kembali."
                    )
                }
                response.code() == 401 -> {
                    // Unauthorized - authentication error
                    ApiResult.Error(
                        ErrorType.AUTHENTICATION,
                        "Sesi Anda telah berakhir. Silakan login kembali."
                    )
                }
                response.code() == 409 -> {
                    // Conflict - duplicate submission
                    ApiResult.Error(
                        ErrorType.DUPLICATE,
                        "Data tes untuk orang ini sudah pernah dilaporkan sebelumnya."
                    )
                }
                response.code() in 500..599 -> {
                    // Server error
                    ApiResult.Error(
                        ErrorType.SERVER,
                        "Terjadi kesalahan pada server. Silakan coba beberapa saat lagi."
                    )
                }
                else -> {
                    ApiResult.Error(
                        ErrorType.NETWORK,
                        "Terjadi kesalahan yang tidak diketahui. Silakan coba lagi."
                    )
                }
            }
        } catch (e: java.net.SocketTimeoutException) {
            ApiResult.Error(
                ErrorType.TIMEOUT,
                "Waktu habis. Silakan periksa koneksi internet Anda dan coba lagi."
            )
        } catch (e: java.net.UnknownHostException) {
            ApiResult.Error(
                ErrorType.NETWORK,
                "Koneksi internet terputus. Silakan coba lagi."
            )
        } catch (e: Exception) {
            ApiResult.Error(
                ErrorType.NETWORK,
                "Terjadi kesalahan pada server. Silakan coba beberapa saat lagi."
            )
        }
    }
    
    /**
     * Validates NIK (optional pre-validation)
     */
    suspend fun validateNik(nik: String, authToken: String): ApiResult<NikValidationResponse> {
        return try {
            val response = apiService.validateNik(
                authToken = "Bearer $authToken",
                nik = nik
            )
            
            if (response.isSuccessful) {
                val responseBody = response.body()
                if (responseBody != null) {
                    ApiResult.Success(responseBody)
                } else {
                    ApiResult.Error(
                        ErrorType.VALIDATION,
                        "NIK tidak valid"
                    )
                }
            } else {
                ApiResult.Error(
                    ErrorType.VALIDATION,
                    "NIK tidak terdaftar dalam sistem"
                )
            }
        } catch (e: Exception) {
            ApiResult.Error(
                ErrorType.NETWORK,
                "Terjadi kesalahan saat memvalidasi NIK. Silakan coba lagi."
            )
        }
    }
}
