package com.example.utsandroid_pa4_10122323_ghina.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utsandroid_pa4_10122323_ghina.data.*
import com.example.utsandroid_pa4_10122323_ghina.network.TestSubmissionRepository
import com.example.utsandroid_pa4_10122323_ghina.validation.FormValidator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * ViewModel for managing test submission form state
 * Based on PRD requirements for form state management
 */
class TestSubmissionViewModel : ViewModel() {
    
    // Form state
    private val _formState = MutableLiveData(TestSubmissionForm())
    val formState: LiveData<TestSubmissionForm> = _formState
    
    // Form errors
    private val _formErrors = MutableLiveData(FormErrors())
    val formErrors: LiveData<FormErrors> = _formErrors
    
    // Submission state
    private val _submissionState = MutableLiveData<ApiResult<TestSubmissionResponse>>()
    val submissionState: LiveData<ApiResult<TestSubmissionResponse>> = _submissionState
    
    // Loading state
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading
    
    // Repository for API calls
    private val repository = TestSubmissionRepository()
    
    // Date formatter for API
    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    /**
     * Updates test type selection
     */
    fun updateTestType(testType: TestType) {
        val currentForm = _formState.value ?: TestSubmissionForm()
        _formState.value = currentForm.copy(testType = testType)
        clearFieldError("testType")
    }
    
    /**
     * Updates confirmation date
     */
    fun updateConfirmationDate(date: Date) {
        val currentForm = _formState.value ?: TestSubmissionForm()
        _formState.value = currentForm.copy(confirmationDate = date)
        clearFieldError("confirmationDate")
    }
    
    /**
     * Updates NIK
     */
    fun updateNik(nik: String) {
        val currentForm = _formState.value ?: TestSubmissionForm()
        _formState.value = currentForm.copy(nik = nik)
        clearFieldError("nik")
    }
    
    /**
     * Updates name
     */
    fun updateName(name: String) {
        val currentForm = _formState.value ?: TestSubmissionForm()
        _formState.value = currentForm.copy(name = name)
        clearFieldError("name")
    }
    
    /**
     * Updates date of birth
     */
    fun updateDateOfBirth(date: Date) {
        val currentForm = _formState.value ?: TestSubmissionForm()
        _formState.value = currentForm.copy(dateOfBirth = date)
        clearFieldError("dateOfBirth")
    }
    
    /**
     * Updates gender selection
     */
    fun updateGender(gender: Gender) {
        val currentForm = _formState.value ?: TestSubmissionForm()
        _formState.value = currentForm.copy(gender = gender)
        clearFieldError("gender")
    }
    
    /**
     * Updates relationship selection
     */
    fun updateRelationship(relationship: Relationship) {
        val currentForm = _formState.value ?: TestSubmissionForm()
        _formState.value = currentForm.copy(relationship = relationship)
        clearFieldError("relationship")
    }
    
    /**
     * Updates agreement acceptance
     */
    fun updateAgreementAccepted(accepted: Boolean) {
        val currentForm = _formState.value ?: TestSubmissionForm()
        _formState.value = currentForm.copy(agreementAccepted = accepted)
        clearFieldError("agreementAccepted")
    }
    
    /**
     * Validates form and returns validation result
     */
    fun validateForm(): Boolean {
        val form = _formState.value ?: TestSubmissionForm()
        val errors = FormValidator.validateForm(form)
        _formErrors.value = errors
        return !errors.hasErrors()
    }
    
    /**
     * Clears error for specific field
     */
    private fun clearFieldError(fieldName: String) {
        val currentErrors = _formErrors.value ?: FormErrors()
        val updatedErrors = when (fieldName) {
            "testType" -> currentErrors.copy(testType = null)
            "confirmationDate" -> currentErrors.copy(confirmationDate = null)
            "nik" -> currentErrors.copy(nik = null)
            "name" -> currentErrors.copy(name = null)
            "dateOfBirth" -> currentErrors.copy(dateOfBirth = null)
            "gender" -> currentErrors.copy(gender = null)
            "relationship" -> currentErrors.copy(relationship = null)
            "agreementAccepted" -> currentErrors.copy(agreementAccepted = null)
            else -> currentErrors
        }
        _formErrors.value = updatedErrors
    }
    
    /**
     * Submits the form data
     */
    fun submitForm() {
        val form = _formState.value ?: TestSubmissionForm()
        
        if (!FormValidator.isFormValid(form)) {
            validateForm()
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            _submissionState.value = ApiResult.Loading()
            
            try {
                // Convert form to API request
                val request = createApiRequest(form)
                
                // Make API call
                val result = repository.submitTestData(
                    request = request,
                    authToken = "dummy_token", // TODO: Get from session/auth
                    clientVersion = "1.0" // TODO: Get from BuildConfig
                )
                
                _submissionState.value = result
                
            } catch (e: Exception) {
                _submissionState.value = ApiResult.Error(
                    ErrorType.NETWORK,
                    "Terjadi kesalahan pada server. Silakan coba beberapa saat lagi."
                )
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Creates API request from form data
     */
    private fun createApiRequest(form: TestSubmissionForm): TestSubmissionRequest {
        return TestSubmissionRequest(
            testType = form.testType!!.name,
            confirmationDate = dateFormatter.format(form.confirmationDate!!),
            nik = form.nik,
            name = form.name,
            dateOfBirth = dateFormatter.format(form.dateOfBirth!!),
            gender = form.gender!!.name,
            relationship = form.relationship!!.name,
            submittedBy = "current_user_id" // TODO: Get from session/auth
        )
    }
    
    /**
     * Resets form to initial state
     */
    fun resetForm() {
        _formState.value = TestSubmissionForm()
        _formErrors.value = FormErrors()
        _submissionState.value = ApiResult.Loading()
        _isLoading.value = false
    }
    
    /**
     * Gets formatted date string for display
     */
    fun getFormattedDate(date: Date?): String {
        if (date == null) return ""
        val displayFormatter = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))
        return displayFormatter.format(date)
    }
    
    /**
     * Gets formatted date string for Indonesian display
     */
    fun getFormattedDateIndonesian(date: Date?): String {
        if (date == null) return ""
        val displayFormatter = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        return displayFormatter.format(date)
    }
}
