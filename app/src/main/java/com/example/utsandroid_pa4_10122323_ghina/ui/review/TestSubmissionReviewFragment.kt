package com.example.utsandroid_pa4_10122323_ghina.ui.review

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.example.utsandroid_pa4_10122323_ghina.R
import com.example.utsandroid_pa4_10122323_ghina.analytics.AnalyticsTracker
import com.example.utsandroid_pa4_10122323_ghina.data.*
import com.example.utsandroid_pa4_10122323_ghina.databinding.FragmentTestSubmissionReviewBinding
import com.example.utsandroid_pa4_10122323_ghina.viewmodel.TestSubmissionViewModel

/**
 * Fragment for Screen 2: Confirmation/Review Screen
 * Based on PRD Section 4.2 Screen 2: Confirmation/Review Screen
 */
class TestSubmissionReviewFragment : Fragment() {

    private var _binding: FragmentTestSubmissionReviewBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TestSubmissionViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTestSubmissionReviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AnalyticsTracker.trackReviewScreenViewed("form_submit")
        setupUI()
        observeViewModel()
        displayFormData()
    }

    private fun setupUI() {
        // Primary action button - Submit data
        binding.buttonGetAccess.setOnClickListener {
            val formData = viewModel.formState.value!!
            AnalyticsTracker.trackSubmissionStarted(
                formData.testType?.name ?: "",
                formData.relationship?.name ?: ""
            )
            viewModel.submitForm()
        }

        // Secondary action button - Edit data
        binding.buttonEdit.setOnClickListener {
            AnalyticsTracker.trackEditButtonClicked("review")
            // Navigate back to form with current data
            findNavController().navigateUp()
        }
    }

    private fun observeViewModel() {
        // Observe submission state
        viewModel.submissionState.observe(viewLifecycleOwner, Observer { result ->
            when (result) {
                is ApiResult.Loading -> {
                    binding.buttonGetAccess.isEnabled = false
                    binding.buttonGetAccess.text = "Mengirim..."
                }
                is ApiResult.Success -> {
                    binding.buttonGetAccess.isEnabled = true
                    binding.buttonGetAccess.text = "Dapatkan Akses"
                    // Track successful submission
                    val formData = viewModel.formState.value!!
                    AnalyticsTracker.trackSubmissionSuccess(
                        formData.testType?.name ?: "",
                        System.currentTimeMillis() // TODO: Calculate actual time to complete
                    )
                    // Navigate to success screen
                    showSuccessModal()
                }
                is ApiResult.Error -> {
                    binding.buttonGetAccess.isEnabled = true
                    binding.buttonGetAccess.text = "Dapatkan Akses"
                    // Track submission error
                    AnalyticsTracker.trackSubmissionError(result.error.name, result.message)
                    showErrorDialog(result.error, result.message)
                }
            }
        })

        // Observe loading state
        viewModel.isLoading.observe(viewLifecycleOwner, Observer { isLoading ->
            binding.buttonGetAccess.isEnabled = !isLoading
        })
    }

    private fun displayFormData() {
        val formData = viewModel.formState.value ?: TestSubmissionForm()
        
        // Display test type
        binding.textTestTypeValue.text = formData.testType?.displayName ?: ""

        // Display confirmation date
        binding.textConfirmationDateValue.text = viewModel.getFormattedDateIndonesian(formData.confirmationDate)

        // Display NIK
        binding.textNikValue.text = formData.nik

        // Display name
        binding.textNameValue.text = formData.name

        // Display date of birth
        binding.textDateOfBirthValue.text = viewModel.getFormattedDateIndonesian(formData.dateOfBirth)

        // Display gender
        binding.textGenderValue.text = formData.gender?.displayName ?: ""

        // Display relationship
        binding.textRelationshipValue.text = formData.relationship?.displayName ?: ""
    }

    private fun showSuccessModal() {
        // Navigate to success modal
        findNavController().navigate(R.id.action_review_to_success)
    }

    private fun showErrorDialog(errorType: ErrorType, message: String) {
        val errorTitle = when (errorType) {
            ErrorType.NETWORK -> "Koneksi Internet Terputus"
            ErrorType.SERVER -> "Terjadi Kesalahan pada Server"
            ErrorType.DUPLICATE -> "Data Sudah Pernah Dilaporkan"
            ErrorType.VALIDATION -> "Data Tidak Valid"
            ErrorType.AUTHENTICATION -> "Sesi Berakhir"
            ErrorType.TIMEOUT -> "Waktu Habis"
        }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(errorTitle)
            .setMessage(message)
            .setPositiveButton("Coba Lagi") { _, _ ->
                viewModel.submitForm()
            }
            .setNegativeButton("Kembali") { _, _ ->
                findNavController().navigateUp()
            }
            .setCancelable(false)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
