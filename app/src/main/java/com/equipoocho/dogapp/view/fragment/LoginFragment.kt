package com.equipoocho.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.equipoocho.dogapp.databinding.FragmentLoginBinding
import com.equipoocho.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Login y registro con correo y contraseña (Firebase Authentication).
 * Los listeners y la navegación al Home se agregan junto con el formulario.
 */
@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = loginViewModel
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null   // evita retener la vista cuando el Fragment sale de pantalla
    }
}
