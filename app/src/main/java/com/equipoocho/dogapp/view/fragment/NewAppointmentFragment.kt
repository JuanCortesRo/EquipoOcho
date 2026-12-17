package com.equipoocho.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.equipoocho.dogapp.R
import com.equipoocho.dogapp.databinding.FragmentNewAppointmentBinding
import com.equipoocho.dogapp.viewmodel.NewAppointmentViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint

/** Formulario para crear una cita. */
@AndroidEntryPoint
class NewAppointmentFragment : Fragment() {

    private var _binding: FragmentNewAppointmentBinding? = null
    private val binding get() = _binding!!

    private val newAppointmentViewModel: NewAppointmentViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNewAppointmentBinding.inflate(inflater, container, false)
        binding.viewModel = newAppointmentViewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        controladores()
        observadorViewModel()
    }

    private fun controladores() {
        binding.toolbar.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.btnSaveAppointment.setOnClickListener {
            val selectedSymptom = binding.spinnerSymptoms.selectedItem?.toString().orEmpty()
            newAppointmentViewModel.onSaveClicked(selectedSymptom)
        }
    }

    private fun observadorViewModel() {
        observerSelectSymptom()
        observerNavigateToHome()
        observerBreeds()
        observerErrorMessage()
    }

    private fun observerErrorMessage() {
        newAppointmentViewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                newAppointmentViewModel.consumeErrorMessage()
            }
        }
    }

    private fun observerSelectSymptom() {
        newAppointmentViewModel.selectSymptomEvent.observe(viewLifecycleOwner) { show ->
            if (show == true) {
                Snackbar.make(binding.root, getString(R.string.select_symptom), Snackbar.LENGTH_SHORT)
                    .setAnchorView(binding.btnSaveAppointment)
                    .show()
                newAppointmentViewModel.consumeSelectSymptomEvent()
            }
        }
    }

    private fun observerNavigateToHome() {
        newAppointmentViewModel.navigateToHomeEvent.observe(viewLifecycleOwner) { shouldNavigate ->
            if (shouldNavigate == true) {
                findNavController().navigate(NewAppointmentFragmentDirections.actionNewAppointmentToHome())
                newAppointmentViewModel.consumeNavigateToHomeEvent()
            }
        }
    }

    private fun observerBreeds() {
        newAppointmentViewModel.breeds.observe(viewLifecycleOwner) { breeds ->
            binding.actvBreed.setAdapter(
                ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, breeds)
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
