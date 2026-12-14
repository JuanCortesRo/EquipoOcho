package com.equipoocho.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.equipoocho.dogapp.databinding.FragmentAppointmentDetailBinding
import com.equipoocho.dogapp.viewmodel.AppointmentDetailViewModel
import dagger.hilt.android.AndroidEntryPoint

/** Detalle de una cita: datos completos, eliminar y navegar a Editar. */
@AndroidEntryPoint
class AppointmentDetailFragment : Fragment() {

    private val args: AppointmentDetailFragmentArgs by navArgs()

    private var _binding: FragmentAppointmentDetailBinding? = null
    private val binding get() = _binding!!

    private val appointmentDetailViewModel: AppointmentDetailViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAppointmentDetailBinding.inflate(inflater, container, false)
        binding.viewModel = appointmentDetailViewModel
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
        binding.fabDelete.setOnClickListener {
            appointmentDetailViewModel.deleteAppointment()
        }
        binding.fabEdit.setOnClickListener {
            findNavController().navigate(
                AppointmentDetailFragmentDirections.actionDetailToEdit(args.appointmentId)
            )
        }
    }

    private fun observadorViewModel() {
        appointmentDetailViewModel.navigateHomeEvent.observe(viewLifecycleOwner) { navigate ->
            if (navigate == true) {
                findNavController().navigate(AppointmentDetailFragmentDirections.actionDetailToHome())
                appointmentDetailViewModel.consumeNavigateHomeEvent()
            }
        }
        observerErrorMessage()
    }

    private fun observerErrorMessage() {
        appointmentDetailViewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                appointmentDetailViewModel.consumeErrorMessage()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
