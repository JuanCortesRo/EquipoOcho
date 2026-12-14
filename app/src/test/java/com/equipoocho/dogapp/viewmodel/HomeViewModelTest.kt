package com.equipoocho.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.equipoocho.dogapp.model.Appointment
import com.equipoocho.dogapp.repository.AppointmentRepository
import com.equipoocho.dogapp.utils.MainDispatcherRule
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

/**
 * Pruebas de [HomeViewModel]. El repositorio es un mock de Mockito: el test no toca Firestore.
 *
 * Reglas:
 * - InstantTaskExecutorRule: LiveData actualiza su valor en el mismo hilo del test.
 * - MainDispatcherRule: reemplaza Dispatchers.Main (lo usan viewModelScope y asLiveData()).
 */
class HomeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var appointmentRepository: AppointmentRepository

    private val cory = Appointment(id = "a1", turn = 1, petName = "Cory", breed = "pug", symptom = "No come")
    private val zeus = Appointment(id = "a2", turn = 2, petName = "Zeus", breed = "akita", symptom = "Solo duerme")

    @Before
    fun setUp() {
        appointmentRepository = mock(AppointmentRepository::class.java)
    }

    /** Crea el ViewModel y empieza a observar la lista, como lo hace el Home al abrirse. */
    private fun createObservedViewModel(): HomeViewModel =
        HomeViewModel(appointmentRepository).also { it.appointments.observeForever { } }

    @Test
    fun `appointments expone la lista que entrega el repositorio`() {
        // Given
        val appointments = listOf(cory, zeus)
        `when`(appointmentRepository.getAppointments()).thenReturn(flowOf(appointments))

        // When
        val homeViewModel = createObservedViewModel()

        // Then
        assertEquals(appointments, homeViewModel.appointments.value)
    }

    @Test
    fun `appointments queda vacia si no hay citas guardadas`() {
        // Given
        `when`(appointmentRepository.getAppointments()).thenReturn(flowOf(emptyList()))

        // When
        val homeViewModel = createObservedViewModel()

        // Then
        assertEquals(emptyList<Appointment>(), homeViewModel.appointments.value)
    }

    @Test
    fun `appointments se actualiza cuando la coleccion cambia`() {
        // Given: el Flow simula el listener de Firestore, que vuelve a emitir con cada cambio.
        val firestoreAppointments = MutableStateFlow(listOf(cory))
        `when`(appointmentRepository.getAppointments()).thenReturn(firestoreAppointments)
        val homeViewModel = createObservedViewModel()

        // When: se crea otra cita en Firestore.
        firestoreAppointments.value = listOf(cory, zeus)

        // Then
        assertEquals(listOf(cory, zeus), homeViewModel.appointments.value)
    }

    @Test
    fun `isLoading sigue activo mientras no llega la primera lista`() {
        // Given: un Flow que nunca emite (Firestore todavía no responde).
        `when`(appointmentRepository.getAppointments()).thenReturn(flow { awaitCancellation() })

        // When
        val homeViewModel = createObservedViewModel()

        // Then
        assertTrue(homeViewModel.isLoading.value == true)
    }

    @Test
    fun `isLoading se apaga al recibir la lista`() {
        // Given
        `when`(appointmentRepository.getAppointments()).thenReturn(flowOf(listOf(cory)))

        // When
        val homeViewModel = createObservedViewModel()

        // Then
        assertFalse(homeViewModel.isLoading.value == true)
    }

    @Test
    fun `si Firestore falla la lista queda vacia y se avisa el error sin cerrar la app`() {
        // Given: el repositorio cierra el Flow con un error, como hace con PERMISSION_DENIED.
        `when`(appointmentRepository.getAppointments())
            .thenReturn(flow { throw IllegalStateException("PERMISSION_DENIED") })

        // When
        val homeViewModel = createObservedViewModel()

        // Then
        assertEquals(emptyList<Appointment>(), homeViewModel.appointments.value)
        assertTrue(homeViewModel.loadErrorEvent.value == true)
        assertFalse(homeViewModel.isLoading.value == true)
    }

    @Test
    fun `consumeLoadErrorEvent apaga el aviso para no mostrarlo dos veces`() {
        // Given
        `when`(appointmentRepository.getAppointments())
            .thenReturn(flow { throw IllegalStateException("UNAVAILABLE") })
        val homeViewModel = createObservedViewModel()

        // When
        homeViewModel.consumeLoadErrorEvent()

        // Then
        assertFalse(homeViewModel.loadErrorEvent.value == true)
    }

    @Test
    fun `no hay aviso de error cuando la carga sale bien`() {
        // Given
        `when`(appointmentRepository.getAppointments()).thenReturn(emptyFlow())

        // When
        val homeViewModel = createObservedViewModel()

        // Then
        assertFalse(homeViewModel.loadErrorEvent.value == true)
    }
}
