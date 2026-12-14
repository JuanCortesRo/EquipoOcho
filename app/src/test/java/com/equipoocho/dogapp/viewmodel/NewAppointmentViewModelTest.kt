package com.equipoocho.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.equipoocho.dogapp.model.Appointment
import com.equipoocho.dogapp.repository.AppointmentRepository
import com.equipoocho.dogapp.repository.BreedRepository
import com.equipoocho.dogapp.utils.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`

/**
 * Pruebas de [NewAppointmentViewModel]. Los repositorios son mocks de Mockito: no se toca Firebase
 * ni dog.ceo.
 *
 * Reglas:
 * - InstantTaskExecutorRule: LiveData actualiza su valor en el mismo hilo del test.
 * - MainDispatcherRule: reemplaza Dispatchers.Main (lo usan viewModelScope y viewModelScope.launch).
 */
class NewAppointmentViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var appointmentRepository: AppointmentRepository
    private lateinit var breedRepository: BreedRepository

    private val breeds = listOf("labrador", "pinscher")

    @Before
    fun setUp() {
        appointmentRepository = mock(AppointmentRepository::class.java)
        breedRepository = mock(BreedRepository::class.java)
    }

    private suspend fun createViewModel(): NewAppointmentViewModel {
        `when`(breedRepository.getBreeds()).thenReturn(breeds)
        return NewAppointmentViewModel(appointmentRepository, breedRepository)
    }

    @Test
    fun `precarga la lista de razas al iniciar`() = runTest {
        // Given - When
        val viewModel = createViewModel()

        // Then
        assertEquals(breeds, viewModel.breeds.value)
    }

    @Test
    fun `el formulario solo es valido con los cuatro campos llenos`() = runTest {
        // Given
        val viewModel = createViewModel()
        viewModel.isFormValid.observeForever { }

        // Then: vacío = inválido
        assertFalse(viewModel.isFormValid.value == true)

        // When: faltan campos
        viewModel.petName.value = "Rankas"
        viewModel.breed.value = "pinscher"
        viewModel.ownerName.value = "Jerson"

        // Then
        assertFalse(viewModel.isFormValid.value == true)

        // When: se llenan los cuatro campos
        viewModel.phone.value = "3215451714"

        // Then
        assertTrue(viewModel.isFormValid.value == true)
    }

    @Test
    fun `no guarda y avisa si no se selecciono un sintoma`() = runTest {
        // Given
        val viewModel = createViewModel()
        viewModel.petName.value = "Rankas"
        viewModel.breed.value = "pinscher"
        viewModel.ownerName.value = "Jerson"
        viewModel.phone.value = "3215451714"
        viewModel.symptomPosition.value = 0

        // When
        viewModel.onSaveClicked("Seleccione un síntoma")

        // Then
        assertTrue(viewModel.selectSymptomEvent.value == true)
        assertFalse(viewModel.navigateToHomeEvent.value == true)
        verifyNoInteractions(appointmentRepository)

        // When: se consume el evento
        viewModel.consumeSelectSymptomEvent()

        // Then
        assertFalse(viewModel.selectSymptomEvent.value == true)
    }

    @Test
    fun `guarda la cita con imagen de la raza y navega al home`() = runTest {
        // Given
        val viewModel = createViewModel()
        val imageUrl = "https://images.dog.ceo/breeds/pinscher/foto.jpg"
        `when`(breedRepository.getRandomImageUrl("pinscher")).thenReturn(imageUrl)

        viewModel.petName.value = "  Rankas  "
        viewModel.breed.value = "  pinscher  "
        viewModel.ownerName.value = "  Jerson  "
        viewModel.phone.value = "  3215451714  "
        viewModel.symptomPosition.value = 1

        // When
        viewModel.onSaveClicked("Bota demasiado pelo")

        // Then
        val expected = Appointment(
            petName = "Rankas",
            breed = "pinscher",
            ownerName = "Jerson",
            phone = "3215451714",
            symptom = "Bota demasiado pelo",
            imageUrl = imageUrl
        )
        verify(appointmentRepository).saveAppointment(expected)
        assertTrue(viewModel.navigateToHomeEvent.value == true)
        assertFalse(viewModel.isLoading.value == true)

        // When: se consume el evento de navegación
        viewModel.consumeNavigateToHomeEvent()

        // Then
        assertFalse(viewModel.navigateToHomeEvent.value == true)
    }

    @Test
    fun `guarda la cita aunque la imagen de la raza sea null`() = runTest {
        // Given
        val viewModel = createViewModel()
        `when`(breedRepository.getRandomImageUrl("criollo")).thenReturn(null)

        viewModel.petName.value = "Max"
        viewModel.breed.value = "criollo"
        viewModel.ownerName.value = "Ana"
        viewModel.phone.value = "3001112233"
        viewModel.symptomPosition.value = 2

        // When
        viewModel.onSaveClicked("No quiere comer")

        // Then
        val expected = Appointment(
            petName = "Max",
            breed = "criollo",
            ownerName = "Ana",
            phone = "3001112233",
            symptom = "No quiere comer",
            imageUrl = null
        )
        verify(appointmentRepository).saveAppointment(expected)
        assertTrue(viewModel.navigateToHomeEvent.value == true)
        assertFalse(viewModel.isLoading.value == true)
    }
}
