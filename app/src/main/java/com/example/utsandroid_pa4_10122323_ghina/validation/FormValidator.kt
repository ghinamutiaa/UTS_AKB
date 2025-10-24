package com.example.utsandroid_pa4_10122323_ghina.validation

import com.example.utsandroid_pa4_10122323_ghina.data.FormErrors
import com.example.utsandroid_pa4_10122323_ghina.data.TestSubmissionForm
import com.example.utsandroid_pa4_10122323_ghina.data.TestType
import com.example.utsandroid_pa4_10122323_ghina.data.Gender
import com.example.utsandroid_pa4_10122323_ghina.data.Relationship
import java.util.Date
import java.util.Calendar

/**
 * Form validation logic based on PRD Section 7.4.1 Client-Side Validation Rules
 */
object FormValidator {
    
    /**
     * Validates the entire form and returns FormErrors
     */
    fun validateForm(form: TestSubmissionForm): FormErrors {
        return FormErrors(
            testType = validateTestType(form.testType),
            confirmationDate = validateConfirmationDate(form.confirmationDate),
            nik = validateNik(form.nik),
            name = validateName(form.name),
            dateOfBirth = validateDateOfBirth(form.dateOfBirth),
            gender = validateGender(form.gender),
            relationship = validateRelationship(form.relationship),
            agreementAccepted = validateAgreement(form.agreementAccepted)
        )
    }
    
    /**
     * Validates test type selection
     */
    private fun validateTestType(testType: TestType?): String? {
        return if (testType == null) {
            "Jenis tes wajib dipilih"
        } else null
    }
    
    /**
     * Validates confirmation date
     * Must be within 90 days in the past to today
     */
    private fun validateConfirmationDate(date: Date?): String? {
        if (date == null) {
            return "Tanggal terkonfirmasi wajib diisi"
        }
        
        val today = Date()
        val ninetyDaysAgo = Calendar.getInstance().apply {
            time = today
            add(Calendar.DAY_OF_MONTH, -90)
        }.time
        
        return when {
            date.after(today) -> "Tanggal terkonfirmasi tidak boleh di masa depan"
            date.before(ninetyDaysAgo) -> "Tanggal terkonfirmasi harus dalam 90 hari terakhir"
            else -> null
        }
    }
    
    /**
     * Validates NIK format
     * Must be exactly 16 numeric digits
     */
    private fun validateNik(nik: String): String? {
        return when {
            nik.isBlank() -> "NIK wajib diisi"
            !nik.matches(Regex("^\\d{16}$")) -> "NIK harus berisi 16 angka"
            else -> null
        }
    }
    
    /**
     * Validates name field
     * Must be 2-100 characters, alphabetic with spaces, hyphens, apostrophes
     */
    private fun validateName(name: String): String? {
        return when {
            name.isBlank() -> "Nama wajib diisi"
            name.length < 2 -> "Nama minimal 2 karakter"
            name.length > 100 -> "Nama maksimal 100 karakter"
            !name.matches(Regex("^[a-zA-Z\\s\\-']+$")) -> "Nama hanya boleh berisi huruf, spasi, tanda hubung, dan apostrof"
            else -> null
        }
    }
    
    /**
     * Validates date of birth
     * Must be valid past date (not future, not today)
     */
    private fun validateDateOfBirth(date: Date?): String? {
        if (date == null) {
            return "Tanggal lahir wajib diisi"
        }
        
        val today = Date()
        val yesterday = Calendar.getInstance().apply {
            time = today
            add(Calendar.DAY_OF_MONTH, -1)
        }.time
        
        return when {
            date.after(today) -> "Tanggal lahir tidak boleh di masa depan"
            date.after(yesterday) -> "Tanggal lahir tidak boleh hari ini"
            else -> null
        }
    }
    
    /**
     * Validates gender selection
     */
    private fun validateGender(gender: Gender?): String? {
        return if (gender == null) {
            "Jenis kelamin wajib dipilih"
        } else null
    }
    
    /**
     * Validates relationship selection
     */
    private fun validateRelationship(relationship: Relationship?): String? {
        return if (relationship == null) {
            "Hubungan wajib dipilih"
        } else null
    }
    
    /**
     * Validates agreement checkbox
     */
    private fun validateAgreement(accepted: Boolean): String? {
        return if (!accepted) {
            "Anda harus menyetujui pernyataan di atas"
        } else null
    }
    
    /**
     * Validates if form is complete and ready for submission
     */
    fun isFormValid(form: TestSubmissionForm): Boolean {
        val errors = validateForm(form)
        return !errors.hasErrors()
    }
}
