package com.example.utsandroid_pa4_10122323_ghina.validation

import com.example.utsandroid_pa4_10122323_ghina.data.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.*

/**
 * Unit tests for FormValidator
 * Based on PRD Section 9.1.1 Form Validation Tests
 */
class FormValidatorTest {

    private lateinit var validForm: TestSubmissionForm
    private lateinit var emptyForm: TestSubmissionForm

    @Before
    fun setUp() {
        val today = Date()
        val ninetyDaysAgo = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, -90)
        }.time
        val thirtyYearsAgo = Calendar.getInstance().apply {
            add(Calendar.YEAR, -30)
        }.time

        validForm = TestSubmissionForm(
            testType = TestType.RAPID_ANTIGEN,
            confirmationDate = ninetyDaysAgo,
            nik = "1234567890123456",
            name = "John Doe",
            dateOfBirth = thirtyYearsAgo,
            gender = Gender.MALE,
            relationship = Relationship.CHILD,
            agreementAccepted = true
        )

        emptyForm = TestSubmissionForm()
    }

    @Test
    fun `validateForm with valid data should return no errors`() {
        val errors = FormValidator.validateForm(validForm)
        assertFalse("Valid form should have no errors", errors.hasErrors())
    }

    @Test
    fun `validateForm with empty data should return all errors`() {
        val errors = FormValidator.validateForm(emptyForm)
        assertTrue("Empty form should have errors", errors.hasErrors())
        assertNotNull("Test type error should be present", errors.testType)
        assertNotNull("Confirmation date error should be present", errors.confirmationDate)
        assertNotNull("NIK error should be present", errors.nik)
        assertNotNull("Name error should be present", errors.name)
        assertNotNull("Date of birth error should be present", errors.dateOfBirth)
        assertNotNull("Gender error should be present", errors.gender)
        assertNotNull("Relationship error should be present", errors.relationship)
        assertNotNull("Agreement error should be present", errors.agreementAccepted)
    }

    @Test
    fun `validateNik with invalid format should return error`() {
        val formWithInvalidNik = validForm.copy(nik = "12345")
        val errors = FormValidator.validateForm(formWithInvalidNik)
        assertNotNull("Invalid NIK should return error", errors.nik)
        assertEquals("NIK harus berisi 16 angka", errors.nik)
    }

    @Test
    fun `validateNik with non-numeric characters should return error`() {
        val formWithInvalidNik = validForm.copy(nik = "123456789012345a")
        val errors = FormValidator.validateForm(formWithInvalidNik)
        assertNotNull("Non-numeric NIK should return error", errors.nik)
    }

    @Test
    fun `validateName with too short name should return error`() {
        val formWithShortName = validForm.copy(name = "A")
        val errors = FormValidator.validateForm(formWithShortName)
        assertNotNull("Short name should return error", errors.name)
        assertEquals("Nama minimal 2 karakter", errors.name)
    }

    @Test
    fun `validateName with invalid characters should return error`() {
        val formWithInvalidName = validForm.copy(name = "John123")
        val errors = FormValidator.validateForm(formWithInvalidName)
        assertNotNull("Invalid name characters should return error", errors.name)
    }

    @Test
    fun `validateConfirmationDate with future date should return error`() {
        val futureDate = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }.time
        val formWithFutureDate = validForm.copy(confirmationDate = futureDate)
        val errors = FormValidator.validateForm(formWithFutureDate)
        assertNotNull("Future confirmation date should return error", errors.confirmationDate)
        assertEquals("Tanggal terkonfirmasi tidak boleh di masa depan", errors.confirmationDate)
    }

    @Test
    fun `validateConfirmationDate with too old date should return error`() {
        val oldDate = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, -91)
        }.time
        val formWithOldDate = validForm.copy(confirmationDate = oldDate)
        val errors = FormValidator.validateForm(formWithOldDate)
        assertNotNull("Too old confirmation date should return error", errors.confirmationDate)
        assertEquals("Tanggal terkonfirmasi harus dalam 90 hari terakhir", errors.confirmationDate)
    }

    @Test
    fun `validateDateOfBirth with future date should return error`() {
        val futureDate = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }.time
        val formWithFutureBirthDate = validForm.copy(dateOfBirth = futureDate)
        val errors = FormValidator.validateForm(formWithFutureBirthDate)
        assertNotNull("Future birth date should return error", errors.dateOfBirth)
        assertEquals("Tanggal lahir tidak boleh di masa depan", errors.dateOfBirth)
    }

    @Test
    fun `validateDateOfBirth with today date should return error`() {
        val today = Date()
        val formWithTodayBirthDate = validForm.copy(dateOfBirth = today)
        val errors = FormValidator.validateForm(formWithTodayBirthDate)
        assertNotNull("Today birth date should return error", errors.dateOfBirth)
        assertEquals("Tanggal lahir tidak boleh hari ini", errors.dateOfBirth)
    }

    @Test
    fun `isFormValid with valid form should return true`() {
        assertTrue("Valid form should be valid", FormValidator.isFormValid(validForm))
    }

    @Test
    fun `isFormValid with invalid form should return false`() {
        assertFalse("Invalid form should not be valid", FormValidator.isFormValid(emptyForm))
    }
}
