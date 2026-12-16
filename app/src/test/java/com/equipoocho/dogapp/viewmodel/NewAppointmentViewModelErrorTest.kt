package com.equipoocho.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.equipoocho.dogapp.R
import com.equipoocho.dogapp.repository.AppointmentRepository
import com.equipoocho.dogapp.repository.BreedRepository
import com.equipoocho.dogapp.utils.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.whenever

/**
 * Pruebas cuando Firestore falla al guardar. Los repositorios son mocks
 * de Mockito: no se toca Firebase ni dog.ceo.
 */
class NewAppointmentViewModelErrorTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var appointmentRepository: AppointmentRepository
    private lateinit var breedRepository: BreedRepository

    @Before
    fun setUp() = runTest {
        appointmentRepository = mock(AppointmentRepository::class.java)
        breedRepository = mock(BreedRepository::class.java)
        `when`(breedRepository.getBreeds()).thenReturn(listOf("pug"))
        `when`(breedRepository.getRandomImageUrl("pug")).thenReturn("https://images.dog.ceo/breeds/pug/1.jpg")
    }

    /** ViewModel con el formulario lleno y un síntoma elegido, listo para guardar. */
    private fun createFilledViewModel() = NewAppointmentViewModel(appointmentRepository, breedRepository).apply {
        petName.value = "Cory"
        breed.value = "pug"
        ownerName.value = "Walter"
        phone.value = "3045675518"
        symptomPosition.value = 1
    }

    @Test
    fun `si Firestore falla al guardar avisa el error y no navega`() = runTest {
        // Given
        whenever(appointmentRepository.saveAppointment(any())).doThrow(IllegalStateException("UNAVAILABLE"))
        val viewModel = createFilledViewModel()

        // When
        viewModel.onSaveClicked("No come")

        // Then: se queda en el formulario con lo que escribió el usuario.
        assertEquals(R.string.error_saving_appointment, viewModel.errorMessage.value)
        assertFalse(viewModel.navigateToHomeEvent.value == true)
        assertEquals("Cory", viewModel.petName.value)
        assertFalse(viewModel.isLoading.value == true)
    }

    @Test
    fun `consumeErrorMessage borra el aviso para no mostrarlo dos veces`() = runTest {
        // Given
        whenever(appointmentRepository.saveAppointment(any())).doThrow(IllegalStateException("UNAVAILABLE"))
        val viewModel = createFilledViewModel()
        viewModel.onSaveClicked("No come")

        // When
        viewModel.consumeErrorMessage()

        // Then
        assertNull(viewModel.errorMessage.value)
    }
}
