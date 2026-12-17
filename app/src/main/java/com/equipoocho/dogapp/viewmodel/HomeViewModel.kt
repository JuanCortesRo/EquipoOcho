package com.equipoocho.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.equipoocho.dogapp.model.Appointment
import com.equipoocho.dogapp.repository.AppointmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart

/**
 * ViewModel del Home: expone las citas guardadas en Firestore.
 *
 * [appointments] viene del Flow del repositorio convertido a LiveData: el repositorio vuelve a emitir
 * cada vez que la colección cambia, así que la lista se actualiza sola al crear, editar o eliminar una cita, sin
 * recargarla a mano. La consulta corre en segundo plano y solo mientras haya un observador activo.
 *
 * Si Firestore falla (sin conexión, sin permisos), la lista queda vacía y [loadErrorEvent] avisa a la
 * vista para que muestre el mensaje, en vez de que la excepción cierre la app.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: AppointmentRepository
) : ViewModel() {

    // true mientras llega la primera lista de Firestore y cada vez que hay que esperar de nuevo.
    private val _isLoading = MutableLiveData(true)
    val isLoading: LiveData<Boolean> = _isLoading

    // onStart/onEach actualizan el indicador al empezar a escuchar y en la primera emisión, sin
    // abrir una segunda consulta a Firestore.
    // El evento se declara antes que appointments: asLiveData() puede empezar a recolectar apenas se
    // observa, y el catch necesita que _loadErrorEvent ya exista.
    private val _loadErrorEvent = MutableLiveData(false)
    val loadErrorEvent: LiveData<Boolean> = _loadErrorEvent

    val appointments: LiveData<List<Appointment>> = repository.getAppointments()
        .onStart { _isLoading.postValue(true) }
        .onEach { _isLoading.postValue(false) }
        .catch {
            _isLoading.postValue(false)
            _loadErrorEvent.postValue(true)
            emit(emptyList())
        }
        .asLiveData()

    fun consumeLoadErrorEvent() {
        _loadErrorEvent.value = false
    }
}
