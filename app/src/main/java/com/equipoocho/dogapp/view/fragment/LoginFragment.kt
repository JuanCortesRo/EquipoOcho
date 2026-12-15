package com.equipoocho.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.equipoocho.dogapp.databinding.FragmentLoginBinding
import com.equipoocho.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Login y registro con correo y contraseña (HU 1.0).
 *
 * La vista solo avisa los clics al ViewModel y reacciona a sus eventos:
 * - navigateToHomeEvent -> navega al Home (C10, C15); action_login_to_home saca el Login del
 *   historial, así el botón atrás del Home sale de la app.
 * - errorMessageEvent -> Toast "Login incorrecto" (C11) o "Error en el registro" (C14).
 * La habilitación de los botones (C8, C9, C12, C13) se resuelve con DataBinding en el layout.
 */
@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner   // necesario para que el binding observe los LiveData
        binding.viewModel = loginViewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observerNavigateToHome()
        observerErrorMessage()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener { loginViewModel.onLoginClicked() }
        binding.btnRegister.setOnClickListener { loginViewModel.onRegisterClicked() }
    }

    private fun observerNavigateToHome() {
        loginViewModel.navigateToHomeEvent.observe(viewLifecycleOwner) { shouldNavigate ->
            if (shouldNavigate) {
                // Se consume antes de navegar: al navegar se destruye esta vista.
                loginViewModel.consumeNavigateToHomeEvent()
                findNavController().navigate(LoginFragmentDirections.actionLoginToHome())
            }
        }
    }

    private fun observerErrorMessage() {
        loginViewModel.errorMessageEvent.observe(viewLifecycleOwner) { messageRes ->
            messageRes?.let {
                // El ViewModel envía el id del string; aquí (con Context) se convierte en texto.
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                loginViewModel.consumeErrorMessageEvent()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null   // evita retener la vista cuando el Fragment sale de pantalla
    }
}
