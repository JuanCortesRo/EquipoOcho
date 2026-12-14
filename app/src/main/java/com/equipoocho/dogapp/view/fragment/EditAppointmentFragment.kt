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
import com.equipoocho.dogapp.databinding.FragmentEditAppointmentBinding
import com.equipoocho.dogapp.viewmodel.EditAppointmentViewModel
import dagger.hilt.android.AndroidEntryPoint

/** Formulario para editar una cita, precargado con sus datos. */
@AndroidEntryPoint
class EditAppointmentFragment : Fragment() {

    private var _binding: FragmentEditAppointmentBinding? = null
    private val binding get() = _binding!!

    private val editAppointmentViewModel: EditAppointmentViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditAppointmentBinding.inflate(inflater, container, false)
        binding.viewModel = editAppointmentViewModel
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
        binding.btnEditAppointment.setOnClickListener {
            editAppointmentViewModel.onEditClicked()
        }
    }

    private fun observadorViewModel() {
        observerNavigateToHome()
        observerBreeds()
        observerErrorMessage()
    }

    private fun observerErrorMessage() {
        editAppointmentViewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                editAppointmentViewModel.consumeErrorMessage()
            }
        }
    }

    private fun observerNavigateToHome() {
        editAppointmentViewModel.navigateToHomeEvent.observe(viewLifecycleOwner) { shouldNavigate ->
            if (shouldNavigate == true) {
                findNavController().navigate(EditAppointmentFragmentDirections.actionEditToHome())
                editAppointmentViewModel.consumeNavigateToHomeEvent()
            }
        }
    }

    private fun observerBreeds() {
        editAppointmentViewModel.breeds.observe(viewLifecycleOwner) { breeds ->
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
