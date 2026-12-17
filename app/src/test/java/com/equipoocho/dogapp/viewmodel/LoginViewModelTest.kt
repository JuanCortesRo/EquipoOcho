package com.equipoocho.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.equipoocho.dogapp.R
import com.equipoocho.dogapp.repository.AuthRepository
import com.equipoocho.dogapp.utils.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

/**
 * Pruebas de [LoginViewModel]. AuthRepository es un mock de Mockito: el test no toca Firebase.
 *
 * Reglas:
 * - InstantTaskExecutorRule: LiveData actualiza su valor en el mismo hilo del test.
 * - MainDispatcherRule: reemplaza Dispatchers.Main (lo usa viewModelScope.launch).
 */
class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    private val email = "prueba@dogapp.test"
    private val password = "123456"

    @Before
    fun setUp() {
        authRepository = mock(AuthRepository::class.java)
        viewModel = LoginViewModel(authRepository)
    }

    /** Llena el formulario como lo haría el two-way binding. */
    private fun fillForm(emailValue: String = email, passwordValue: String = password) {
        viewModel.email.value = emailValue
        viewModel.password.value = passwordValue
    }

    @Test
    fun `el formulario solo es valido con email y password llenos`() {
        // Given: MediatorLiveData solo recalcula si alguien lo observa
        viewModel.isFormValid.observeForever { }

        // Then: vacío = inválido (C8, C12)
        assertFalse(viewModel.isFormValid.value == true)

        // When: solo email
        viewModel.email.value = email
        // Then
        assertFalse(viewModel.isFormValid.value == true)

        // When: password con solo espacios
        viewModel.password.value = "   "
        // Then: cuenta como vacío
        assertFalse(viewModel.isFormValid.value == true)

        // When: ambos campos llenos
        viewModel.password.value = password
        // Then: válido (C9, C13)
        assertTrue(viewModel.isFormValid.value == true)
    }

    @Test
    fun `login exitoso navega al home`() = runTest {
        // Given: Firebase acepta las credenciales; el correo trae espacios accidentales
        `when`(authRepository.login(email, password)).thenReturn(true)
        fillForm(emailValue = "  $email  ")

        // When
        viewModel.onLoginClicked()

        // Then: llamó al repositorio con el correo limpio y navega (C10)
        verify(authRepository).login(email, password)
        assertTrue(viewModel.navigateToHomeEvent.value == true)
        assertNull(viewModel.errorMessageEvent.value)
        assertFalse(viewModel.isLoading.value == true)

        // When: el Fragment consume el evento
        viewModel.consumeNavigateToHomeEvent()

        // Then: no se repite al rotar
        assertFalse(viewModel.navigateToHomeEvent.value == true)
    }

    @Test
    fun `login fallido muestra login incorrecto y no navega`() = runTest {
        // Given: Firebase rechaza las credenciales
        `when`(authRepository.login(email, password)).thenReturn(false)
        fillForm()

        // When
        viewModel.onLoginClicked()

        // Then: Toast "Login incorrecto" (C11)
        assertEquals(R.string.login_error, viewModel.errorMessageEvent.value)
        assertFalse(viewModel.navigateToHomeEvent.value == true)
        assertFalse(viewModel.isLoading.value == true)

        // When: el Fragment consume el evento
        viewModel.consumeErrorMessageEvent()

        // Then
        assertNull(viewModel.errorMessageEvent.value)
    }

    @Test
    fun `registro exitoso navega al home`() = runTest {
        // Given
        `when`(authRepository.register(email, password)).thenReturn(true)
        fillForm()

        // When
        viewModel.onRegisterClicked()

        // Then (C15)
        verify(authRepository).register(email, password)
        assertTrue(viewModel.navigateToHomeEvent.value == true)
        assertNull(viewModel.errorMessageEvent.value)
        assertFalse(viewModel.isLoading.value == true)
    }

    @Test
    fun `registro fallido muestra error en el registro y no navega`() = runTest {
        // Given: correo ya registrado o contraseña de menos de 6 dígitos
        `when`(authRepository.register(email, password)).thenReturn(false)
        fillForm()

        // When
        viewModel.onRegisterClicked()

        // Then: Toast "Error en el registro" (C14)
        assertEquals(R.string.register_error, viewModel.errorMessageEvent.value)
        assertFalse(viewModel.navigateToHomeEvent.value == true)
        assertFalse(viewModel.isLoading.value == true)
    }
}
