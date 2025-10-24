package com.example.utsandroid_pa4_10122323_ghina.ui.form

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.example.utsandroid_pa4_10122323_ghina.R
import com.example.utsandroid_pa4_10122323_ghina.analytics.AnalyticsTracker
import com.example.utsandroid_pa4_10122323_ghina.data.*
import com.example.utsandroid_pa4_10122323_ghina.databinding.FragmentTestSubmissionFormBinding
import com.example.utsandroid_pa4_10122323_ghina.viewmodel.TestSubmissionViewModel
import java.util.*

/**
 * Fragment for Screen 1: Data Entry Form
 * Based on PRD Section 4.1 Screen 1: Data Entry Form
 */
class TestSubmissionFormFragment : Fragment() {

    private var _binding: FragmentTestSubmissionFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TestSubmissionViewModel by viewModels()
    
    private var formStartTime: Long = 0
    
    // Flag to prevent TextWatcher from triggering during programmatic updates
    private var isUpdatingFromViewModel = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTestSubmissionFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        formStartTime = System.currentTimeMillis()
        AnalyticsTracker.trackFormStarted()
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        setupDatePickers()
        setupRadioButtons()
        setupTextInputs()
        setupSaveButton()
    }

    private fun setupDatePickers() {
        // Confirmation Date picker
        binding.editTextConfirmationDate.setOnClickListener {
            showDatePickerDialog { date ->
                viewModel.updateConfirmationDate(date)
                binding.editTextConfirmationDate.setText(viewModel.getFormattedDate(date))
            }
        }

        // Date of Birth picker
        binding.editTextDateOfBirth.setOnClickListener {
            showDatePickerDialog { date ->
                viewModel.updateDateOfBirth(date)
                binding.editTextDateOfBirth.setText(viewModel.getFormattedDate(date))
            }
        }
    }

    private fun showDatePickerDialog(onDateSelected: (Date) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = Calendar.getInstance().apply {
                    set(selectedYear, selectedMonth, selectedDay)
                }.time
                onDateSelected(selectedDate)
            },
            year, month, day
        )

        // Set max date to today for confirmation date
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        
        // Set min date to 90 days ago for confirmation date
        val ninetyDaysAgo = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, -90)
        }.timeInMillis
        datePickerDialog.datePicker.minDate = ninetyDaysAgo

        datePickerDialog.show()
    }

    private fun setupRadioButtons() {
        // Test Type radio buttons
        binding.radioRapidAntigen.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.updateTestType(TestType.RAPID_ANTIGEN)
            }
        }

        binding.radioPCR.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.updateTestType(TestType.PCR)
            }
        }

        // Gender radio buttons
        binding.radioMale.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.updateGender(Gender.MALE)
            }
        }

        binding.radioFemale.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.updateGender(Gender.FEMALE)
            }
        }

        // Relationship radio buttons
        binding.radioParent.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.updateRelationship(Relationship.PARENT)
            }
        }

        binding.radioSpouse.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.updateRelationship(Relationship.SPOUSE)
            }
        }

        binding.radioChild.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.updateRelationship(Relationship.CHILD)
            }
        }

        binding.radioOtherRelative.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.updateRelationship(Relationship.OTHER_RELATIVE)
            }
        }
    }

    private fun setupTextInputs() {
        // NIK input
        binding.editTextNik.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                if (!isUpdatingFromViewModel) {
                    viewModel.updateNik(s.toString())
                }
            }
        })

        // Name input
        binding.editTextName.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                if (!isUpdatingFromViewModel) {
                    viewModel.updateName(s.toString())
                }
            }
        })

        // Agreement checkbox
        binding.checkboxAgreement.setOnCheckedChangeListener { _, isChecked ->
            if (!isUpdatingFromViewModel) {
                viewModel.updateAgreementAccepted(isChecked)
            }
        }
    }

    private fun setupSaveButton() {
        binding.buttonSave.setOnClickListener {
            if (viewModel.validateForm()) {
                // Track form saved event
                val timeSpent = System.currentTimeMillis() - formStartTime
                val formData = viewModel.formState.value!!
                val fieldsFilled = countFilledFields(formData)
                AnalyticsTracker.trackFormSaved(timeSpent, fieldsFilled)
                
                // Navigate to review screen
                findNavController().navigate(R.id.action_form_to_review)
            } else {
                Toast.makeText(requireContext(), "Mohon lengkapi semua field yang wajib diisi", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun countFilledFields(form: TestSubmissionForm): Int {
        var count = 0
        if (form.testType != null) count++
        if (form.confirmationDate != null) count++
        if (form.nik.isNotBlank()) count++
        if (form.name.isNotBlank()) count++
        if (form.dateOfBirth != null) count++
        if (form.gender != null) count++
        if (form.relationship != null) count++
        if (form.agreementAccepted) count++
        return count
    }

    private fun observeViewModel() {
        // Observe form errors
        viewModel.formErrors.observe(viewLifecycleOwner, Observer { errors ->
            displayErrors(errors)
        })

        // Observe form state for pre-populating fields
        viewModel.formState.observe(viewLifecycleOwner, Observer { form ->
            updateUIFromForm(form)
        })
    }

    private fun displayErrors(errors: FormErrors) {
        // Test Type error
        binding.textTestTypeError.text = errors.testType
        binding.textTestTypeError.visibility = if (errors.testType != null) View.VISIBLE else View.GONE

        // Confirmation Date error
        binding.textConfirmationDateError.text = errors.confirmationDate
        binding.textConfirmationDateError.visibility = if (errors.confirmationDate != null) View.VISIBLE else View.GONE

        // NIK error
        binding.textNikError.text = errors.nik
        binding.textNikError.visibility = if (errors.nik != null) View.VISIBLE else View.GONE

        // Name error
        binding.textNameError.text = errors.name
        binding.textNameError.visibility = if (errors.name != null) View.VISIBLE else View.GONE

        // Date of Birth error
        binding.textDateOfBirthError.text = errors.dateOfBirth
        binding.textDateOfBirthError.visibility = if (errors.dateOfBirth != null) View.VISIBLE else View.GONE

        // Gender error
        binding.textGenderError.text = errors.gender
        binding.textGenderError.visibility = if (errors.gender != null) View.VISIBLE else View.GONE

        // Relationship error
        binding.textRelationshipError.text = errors.relationship
        binding.textRelationshipError.visibility = if (errors.relationship != null) View.VISIBLE else View.GONE

        // Agreement error
        binding.textAgreementError.text = errors.agreementAccepted
        binding.textAgreementError.visibility = if (errors.agreementAccepted != null) View.VISIBLE else View.GONE
    }

    private fun updateUIFromForm(form: TestSubmissionForm) {
        // Set flag to prevent TextWatcher from triggering during programmatic updates
        isUpdatingFromViewModel = true
        
        // Update test type radio buttons
        when (form.testType) {
            TestType.RAPID_ANTIGEN -> binding.radioRapidAntigen.isChecked = true
            TestType.PCR -> binding.radioPCR.isChecked = true
            null -> {
                binding.radioRapidAntigen.isChecked = false
                binding.radioPCR.isChecked = false
            }
        }

        // Update confirmation date
        binding.editTextConfirmationDate.setText(viewModel.getFormattedDate(form.confirmationDate))

        // Update NIK
        binding.editTextNik.setText(form.nik)

        // Update name
        binding.editTextName.setText(form.name)

        // Update date of birth
        binding.editTextDateOfBirth.setText(viewModel.getFormattedDate(form.dateOfBirth))

        // Update gender radio buttons
        when (form.gender) {
            Gender.MALE -> binding.radioMale.isChecked = true
            Gender.FEMALE -> binding.radioFemale.isChecked = true
            null -> {
                binding.radioMale.isChecked = false
                binding.radioFemale.isChecked = false
            }
        }

        // Update relationship radio buttons
        when (form.relationship) {
            Relationship.PARENT -> binding.radioParent.isChecked = true
            Relationship.SPOUSE -> binding.radioSpouse.isChecked = true
            Relationship.CHILD -> binding.radioChild.isChecked = true
            Relationship.OTHER_RELATIVE -> binding.radioOtherRelative.isChecked = true
            null -> {
                binding.radioParent.isChecked = false
                binding.radioSpouse.isChecked = false
                binding.radioChild.isChecked = false
                binding.radioOtherRelative.isChecked = false
            }
        }

        // Update agreement checkbox
        binding.checkboxAgreement.isChecked = form.agreementAccepted
        
        // Clear flag after UI updates are complete
        isUpdatingFromViewModel = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
