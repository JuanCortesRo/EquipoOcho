package com.equipoocho.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.SavedStateHandle
import com.equipoocho.dogapp.R
import com.equipoocho.dogapp.model.Appointment
import com.equipoocho.dogapp.repository.AppointmentRepository
import com.equipoocho.dogapp.utils.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.doThrow
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

/**
 * Pruebas de [AppointmentDetailViewModel]. El repositorio es un mock de Mockito: no se toca Firestore.
 *
 * Reglas:
 * - InstantTaskExecutorRule: LiveData actualiza su valor en el mismo hilo del test.
 * - MainDispatcherRule: reemplaza Dispatchers.Main (lo usan viewModelScope y liveData()).
 */
class AppointmentDetailViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var appointmentRepository: AppointmentRepository

    private val appointmentId = "a1"
    private val appointment = Appointment(
        id = appointmentId,
        turn = 3,
        petName = "Cory",
        breed = "pug",
        ownerName = "Walter",
        phone = "3045675518",
        symptom = "No come",
        imageUrl = "https://images.dog.ceo/breeds/pug/n02096585_1.jpg"
    )

    @Before
    fun setUp() {
        appointmentRepository = mock(AppointmentRepository::class.java)
    }

    private fun createViewModel() = AppointmentDetailViewModel(
        appointmentRepository,
        SavedStateHandle(mapOf("appointmentId" to appointmentId))
    )

    @Test
    fun `carga la cita que entrega el repositorio`() = runTest {
        // Given
        `when`(appointmentRepository.getAppointment(appointmentId)).thenReturn(appointment)

        // When
        val viewModel = createViewModel()
        viewModel.appointment.observeForever { }

        // Then
        assertEquals(appointment, viewModel.appointment.value)
    }

    @Test
    fun `elimina la cita y navega al home`() = runTest {
        // Given
        `when`(appointmentRepository.getAppointment(appointmentId)).thenReturn(appointment)
        val viewModel = createViewModel()
        viewModel.appointment.observeForever { }

        // When
        viewModel.deleteAppointment()

        // Then
        verify(appointmentRepository).deleteAppointment(appointment)
        assertEquals(true, viewModel.navigateHomeEvent.value)
    }

    @Test
    fun `si Firestore falla al cargar avisa el error sin cerrar la app`() = runTest {
        // Given
        `when`(appointmentRepository.getAppointment(appointmentId))
            .thenThrow(IllegalStateException("UNAVAILABLE"))

        // When
        val viewModel = createViewModel()
        viewModel.appointment.observeForever { }

        // Then
        assertNull(viewModel.appointment.value)
        assertEquals(R.string.error_loading_appointment, viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value == true)
    }

    @Test
    fun `si Firestore falla al eliminar avisa el error y no navega`() = runTest {
        // Given
        `when`(appointmentRepository.getAppointment(appointmentId)).thenReturn(appointment)
        doThrow(IllegalStateException("PERMISSION_DENIED")).`when`(appointmentRepository).deleteAppointment(appointment)
        val viewModel = createViewModel()
        viewModel.appointment.observeForever { }

        // When
        viewModel.deleteAppointment()

        // Then
        assertEquals(R.string.error_deleting_appointment, viewModel.errorMessage.value)
        assertFalse(viewModel.navigateHomeEvent.value == true)
        assertFalse(viewModel.isLoading.value == true)
    }

    @Test
    fun `consumeErrorMessage borra el aviso para no mostrarlo dos veces`() = runTest {
        // Given
        `when`(appointmentRepository.getAppointment(appointmentId))
            .thenThrow(IllegalStateException("UNAVAILABLE"))
        val viewModel = createViewModel()
        viewModel.appointment.observeForever { }

        // When
        viewModel.consumeErrorMessage()

        // Then
        assertNull(viewModel.errorMessage.value)
    }
}
