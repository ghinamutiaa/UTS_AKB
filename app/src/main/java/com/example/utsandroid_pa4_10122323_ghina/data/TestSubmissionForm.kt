package com.example.utsandroid_pa4_10122323_ghina.data

import java.util.Date

/**
 * Data class representing the test submission form state
 * Based on PRD Section 7.1.1 Client-Side Form State
 */
data class TestSubmissionForm(
    val testType: TestType? = null,
    val confirmationDate: Date? = null,
    val nik: String = "",
    val name: String = "",
    val dateOfBirth: Date? = null,
    val gender: Gender? = null,
    val relationship: Relationship? = null,
    val agreementAccepted: Boolean = false
)

/**
 * Enum for test types as specified in PRD
 */
enum class TestType(val displayName: String) {
    RAPID_ANTIGEN("Rapid Antigen"),
    PCR("PCR")
}

/**
 * Enum for gender options as specified in PRD
 */
enum class Gender(val displayName: String) {
    MALE("Laki-laki"),
    FEMALE("Perempuan")
}

/**
 * Enum for relationship options as specified in PRD
 */
enum class Relationship(val displayName: String) {
    PARENT("Orangtua"),
    SPOUSE("Suami/Istri"),
    CHILD("Anak"),
    OTHER_RELATIVE("Kerabat Lainnya")
}

/**
 * Data class for form validation errors
 * Based on PRD Section 7.1.1 FormErrors interface
 */
data class FormErrors(
    val testType: String? = null,
    val confirmationDate: String? = null,
    val nik: String? = null,
    val name: String? = null,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val relationship: String? = null,
    val agreementAccepted: String? = null
) {
    fun hasErrors(): Boolean {
        return testType != null || confirmationDate != null || nik != null || 
               name != null || dateOfBirth != null || gender != null || 
               relationship != null || agreementAccepted != null
    }
    
    fun getFirstErrorField(): String? {
        return when {
            testType != null -> "testType"
            confirmationDate != null -> "confirmationDate"
            nik != null -> "nik"
            name != null -> "name"
            dateOfBirth != null -> "dateOfBirth"
            gender != null -> "gender"
            relationship != null -> "relationship"
            agreementAccepted != null -> "agreementAccepted"
            else -> null
        }
    }
}
