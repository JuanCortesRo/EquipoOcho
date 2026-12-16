package com.equipoocho.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.SavedStateHandle
import com.equipoocho.dogapp.R
import com.equipoocho.dogapp.model.Appointment
import com.equipoocho.dogapp.repository.AppointmentRepository
import com.equipoocho.dogapp.repository.BreedRepository
import com.equipoocho.dogapp.utils.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.doThrow
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

/**
 * Pruebas de [EditAppointmentViewModel]. Los repositorios son mocks de Mockito: no se toca Firebase
 * ni dog.ceo.
 *
 * Reglas:
 * - InstantTaskExecutorRule: LiveData actualiza su valor en el mismo hilo del test.
 * - MainDispatcherRule: reemplaza Dispatchers.Main (lo usan viewModelScope y viewModelScope.launch).
 */
class EditAppointmentViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var appointmentRepository: AppointmentRepository
    private lateinit var breedRepository: BreedRepository

    private val appointmentId = "a1"
    private val breeds = listOf("akita", "pug")
    private val original = Appointment(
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
        breedRepository = mock(BreedRepository::class.java)
    }

    /** Deja listos los datos que el ViewModel pide al crearse. */
    private suspend fun stubPreload() {
        `when`(appointmentRepository.getAppointment(appointmentId)).thenReturn(original)
        `when`(breedRepository.getBreeds()).thenReturn(breeds)
    }

    private fun createViewModel() = EditAppointmentViewModel(
        appointmentRepository,
        breedRepository,
        SavedStateHandle(mapOf("appointmentId" to appointmentId))
    )

    @Test
    fun `precarga los datos de la cita en el formulario`() = runTest {
        // Given
        stubPreload()

        // When
        val viewModel = createViewModel()

        // Then
        assertEquals(original.petName, viewModel.petName.value)
        assertEquals(original.breed, viewModel.breed.value)
        assertEquals(original.ownerName, viewModel.ownerName.value)
        assertEquals(original.phone, viewModel.phone.value)
        assertEquals(breeds, viewModel.breeds.value)
    }

    @Test
    fun `el formulario solo es valido con los cuatro campos llenos`() = runTest {
        // Given
        stubPreload()
        val viewModel = createViewModel()
        viewModel.isFormValid.observeForever { }

        // Then: precargado = válido
        assertTrue(viewModel.isFormValid.value == true)

        // When: se vacía un campo
        viewModel.phone.value = ""

        // Then
        assertFalse(viewModel.isFormValid.value == true)

        // When: se vuelve a llenar
        viewModel.phone.value = original.phone

        // Then
        assertTrue(viewModel.isFormValid.value == true)
    }

    @Test
    fun `actualiza conservando el turno y pide imagen nueva si cambia la raza`() = runTest {
        // Given
        stubPreload()
        val newImage = "https://images.dog.ceo/breeds/akita/akita-1.jpg"
        `when`(breedRepository.getRandomImageUrl("akita")).thenReturn(newImage)
        val viewModel = createViewModel()
        viewModel.isFormValid.observeForever { }
        viewModel.breed.value = "akita"

        // When
        viewModel.onEditClicked()

        // Then: se actualiza con la raza y la imagen nuevas, conservando id y turno
        // (el copy parte de la cita original).
        val expected = original.copy(breed = "akita", imageUrl = newImage)
        verify(appointmentRepository).updateAppointment(expected)
        assertEquals(original.turn, expected.turn)
        assertEquals(true, viewModel.navigateToHomeEvent.value)
    }

    @Test
    fun `actualiza sin pedir imagen nueva cuando la raza no cambia`() = runTest {
        // Given
        stubPreload()
        val viewModel = createViewModel()
        viewModel.isFormValid.observeForever { }
        viewModel.petName.value = "Cory Actualizada"

        // When
        viewModel.onEditClicked()

        // Then: cambia solo el nombre; la raza, la imagen y el turno se conservan.
        val expected = original.copy(petName = "Cory Actualizada")
        verify(appointmentRepository).updateAppointment(expected)
        assertEquals(original.imageUrl, expected.imageUrl)
        assertEquals(original.turn, expected.turn)
        assertEquals(true, viewModel.navigateToHomeEvent.value)
    }

    @Test
    fun `si Firestore falla al cargar avisa el error sin cerrar la app`() = runTest {
        // Given
        `when`(appointmentRepository.getAppointment(appointmentId))
            .thenThrow(IllegalStateException("UNAVAILABLE"))

        // When
        val viewModel = createViewModel()

        // Then: el formulario queda vacío, sin loading, y se avisa el error.
        assertEquals("", viewModel.petName.value)
        assertEquals(R.string.error_loading_appointment, viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value == true)
    }

    @Test
    fun `si Firestore falla al guardar avisa el error y no navega`() = runTest {
        // Given
        stubPreload()
        val edited = original.copy(petName = "Cory Actualizada")
        doThrow(IllegalStateException("PERMISSION_DENIED")).`when`(appointmentRepository).updateAppointment(edited)
        val viewModel = createViewModel()
        viewModel.isFormValid.observeForever { }
        viewModel.petName.value = edited.petName

        // When
        viewModel.onEditClicked()

        // Then: se queda en Editar con lo que escribió el usuario.
        assertEquals(R.string.error_editing_appointment, viewModel.errorMessage.value)
        assertFalse(viewModel.navigateToHomeEvent.value == true)
        assertEquals(edited.petName, viewModel.petName.value)
        assertFalse(viewModel.isLoading.value == true)
    }

    @Test
    fun `consumeErrorMessage borra el aviso para no mostrarlo dos veces`() = runTest {
        // Given
        `when`(appointmentRepository.getAppointment(appointmentId))
            .thenThrow(IllegalStateException("UNAVAILABLE"))
        val viewModel = createViewModel()

        // When
        viewModel.consumeErrorMessage()

        // Then
        assertNull(viewModel.errorMessage.value)
    }
}
