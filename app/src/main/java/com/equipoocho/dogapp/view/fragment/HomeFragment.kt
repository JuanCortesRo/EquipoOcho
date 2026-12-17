package com.equipoocho.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.equipoocho.dogapp.R
import com.equipoocho.dogapp.databinding.FragmentHomeBinding
import com.equipoocho.dogapp.view.adapter.AppointmentAdapter
import com.equipoocho.dogapp.viewmodel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Home: lista de citas.
 *
 * Botón atrás: este Fragment no lo intercepta a propósito. La acción action_login_to_home saca el Login
 * del historial (popUpTo inclusive en nav_graph.xml), así que el Home es la primera pantalla y atrás
 * cierra la app en vez de volver al Login.
 */
@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val homeViewModel: HomeViewModel by viewModels()

    private val appointmentAdapter = AppointmentAdapter { appointment ->
        findNavController().navigate(HomeFragmentDirections.actionHomeToDetail(appointment.id))
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = homeViewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvAppointments.adapter = appointmentAdapter
        controladores()
        observadorViewModel()
    }

    private fun controladores() {
        binding.fabAddAppointment.setOnClickListener {
            findNavController().navigate(HomeFragmentDirections.actionHomeToNewAppointment())
        }
    }

    private fun observadorViewModel() {
        homeViewModel.appointments.observe(viewLifecycleOwner) { appointments ->
            appointmentAdapter.submitList(appointments)
        }
        homeViewModel.loadErrorEvent.observe(viewLifecycleOwner) { hasError ->
            if (hasError) {
                Toast.makeText(requireContext(), R.string.error_loading_appointments, Toast.LENGTH_LONG).show()
                homeViewModel.consumeLoadErrorEvent()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Suelta la referencia del RecyclerView al adapter: el adapter vive tanto como el Fragment,
        // pero la vista se destruye antes (p. ej., al ir a otra pantalla), y así no se retiene.
        binding.rvAppointments.adapter = null
        _binding = null
    }
}
