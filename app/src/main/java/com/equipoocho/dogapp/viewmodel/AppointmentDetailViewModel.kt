package com.equipoocho.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import androidx.lifecycle.viewModelScope
import com.equipoocho.dogapp.R
import com.equipoocho.dogapp.model.Appointment
import com.equipoocho.dogapp.repository.AppointmentRepository
import com.equipoocho.dogapp.view.fragment.AppointmentDetailFragmentArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

/**
 * ViewModel del Detalle de una cita.
 *
 * El appointmentId llega como argumento de navegación (Safe Args) y se lee del SavedStateHandle,
 * que conserva los argumentos del Fragment aunque la pantalla se recree.
 *
 * Si Firestore falla al cargar o eliminar, [errorMessage] avisa a la vista en vez de cerrar la app.
 */
@HiltViewModel
class AppointmentDetailViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val appointmentId = AppointmentDetailFragmentArgs.fromSavedStateHandle(savedStateHandle).appointmentId

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // Mensaje (id de string) cuando Firestore falla; la vista lo muestra y llama a consumeErrorMessage().
    private val _errorMessage = MutableLiveData<Int?>(null)
    val errorMessage: LiveData<Int?> = _errorMessage

    val appointment: LiveData<Appointment?> = liveData {
        _isLoading.value = true
        try {
            emit(appointmentRepository.getAppointment(appointmentId))
        } catch (e: CancellationException) {
            // La cancelación (p. ej., al salir de la pantalla) no es un error: se deja seguir.
            throw e
        } catch (e: Exception) {
            _errorMessage.value = R.string.error_loading_appointment
        } finally {
            _isLoading.value = false
        }
    }

    private val _navigateHomeEvent = MutableLiveData(false)
    val navigateHomeEvent: LiveData<Boolean> = _navigateHomeEvent

    fun deleteAppointment() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                appointment.value?.let { appointmentRepository.deleteAppointment(it) }
                _navigateHomeEvent.value = true
            } catch (e: CancellationException) {
                // La cancelación (p. ej., al salir de la pantalla) no es un error: se deja seguir.
                throw e
            } catch (e: Exception) {
                _errorMessage.value = R.string.error_deleting_appointment
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun consumeNavigateHomeEvent() {
        _navigateHomeEvent.value = false
    }

    fun consumeErrorMessage() {
        _errorMessage.value = null
    }
}
