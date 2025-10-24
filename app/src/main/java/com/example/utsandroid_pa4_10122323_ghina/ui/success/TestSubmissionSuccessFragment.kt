package com.example.utsandroid_pa4_10122323_ghina.ui.success

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.utsandroid_pa4_10122323_ghina.analytics.AnalyticsTracker
import com.example.utsandroid_pa4_10122323_ghina.databinding.FragmentTestSubmissionSuccessBinding

/**
 * Fragment for Screen 3: Success Modal
 * Based on PRD Section 4.3 Screen 3: Success Modal
 */
class TestSubmissionSuccessFragment : Fragment() {

    private var _binding: FragmentTestSubmissionSuccessBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTestSubmissionSuccessBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AnalyticsTracker.trackSuccessModalViewed()
        setupUI()
    }

    private fun setupUI() {
        // OK button - dismisses modal and navigates to next screen
        binding.buttonOk.setOnClickListener {
            AnalyticsTracker.trackSuccessModalDismissed()
            // Navigate to main activity or next appropriate screen
            // For now, just finish the current flow
            requireActivity().finish()
        }

        // Prevent dismissal by tapping outside (as per PRD requirements)
        binding.root.setOnClickListener {
            // Do nothing - modal cannot be dismissed by tapping outside
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
