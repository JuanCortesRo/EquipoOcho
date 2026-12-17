package com.equipoocho.dogapp.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipoocho.dogapp.R
import com.equipoocho.dogapp.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/**
 * ViewModel del Login y Registro (HU 1.0).
 *
 * - [email] y [password] usan two-way binding (@={}) desde fragment_login.xml.
 * - [isFormValid] habilita los botones Login y Regístrate cuando ambos campos tienen texto (C9, C13).
 * - Al autenticar emite un evento de navegación al Home (C10, C15) o un mensaje de error
 *   para un Toast (C11, C14). Los eventos se consumen para no repetirse al rotar la pantalla.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository   // Hilt lo construye (tiene @Inject en su constructor)
) : ViewModel() {

    // Campos del formulario (two-way binding)
    val email = MutableLiveData("")
    val password = MutableLiveData("")

    // Se recalcula cada vez que cambia email o password
    private val _isFormValid = MediatorLiveData<Boolean>().apply {
        value = false
        addSource(email) { value = checkFormValid() }
        addSource(password) { value = checkFormValid() }
    }
    val isFormValid: LiveData<Boolean> = _isFormValid

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // Evento: true = navegar al Home
    private val _navigateToHomeEvent = MutableLiveData(false)
    val navigateToHomeEvent: LiveData<Boolean> = _navigateToHomeEvent

    // Evento: id del string a mostrar en un Toast; null = no hay nada que mostrar
    private val _errorMessageEvent = MutableLiveData<Int?>(null)
    val errorMessageEvent: LiveData<Int?> = _errorMessageEvent

    /** C10 / C11: inicia sesión con Firebase. */
    fun onLoginClicked() {
        authenticate(R.string.login_error) { email, password ->
            authRepository.login(email, password)
        }
    }

    /** C14 / C15: registra un usuario nuevo en Firebase. */
    fun onRegisterClicked() {
        authenticate(R.string.register_error) { email, password ->
            authRepository.register(email, password)
        }
    }

    fun consumeNavigateToHomeEvent() {
        _navigateToHomeEvent.value = false
    }

    fun consumeErrorMessageEvent() {
        _errorMessageEvent.value = null
    }

    /**
     * Flujo común de login y registro.
     * @param errorMessage string que se muestra si Firebase rechaza la operación.
     * @param action la llamada al repositorio; recibe (email, password) y devuelve true si tuvo éxito.
     */
    private fun authenticate(
        @StringRes errorMessage: Int,
        action: suspend (email: String, password: String) -> Boolean
    ) {
        // El correo se limpia de espacios accidentales; la contraseña se envía tal cual.
        val cleanEmail = email.value.orEmpty().trim()
        val currentPassword = password.value.orEmpty()

        _isLoading.value = true
        viewModelScope.launch {
            try {
                if (action(cleanEmail, currentPassword)) {
                    _navigateToHomeEvent.value = true
                } else {
                    _errorMessageEvent.value = errorMessage
                }
            } finally {
                // Se oculta la carga pase lo que pase (éxito, error o cancelación).
                _isLoading.value = false
            }
        }
    }

    // isNullOrBlank: un campo con solo espacios cuenta como vacío.
    private fun checkFormValid(): Boolean =
        !email.value.isNullOrBlank() && !password.value.isNullOrBlank()
}
