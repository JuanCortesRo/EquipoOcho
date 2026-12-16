package com.equipoocho.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipoocho.dogapp.R
import com.equipoocho.dogapp.model.Appointment
import com.equipoocho.dogapp.repository.AppointmentRepository
import com.equipoocho.dogapp.repository.BreedRepository
import com.equipoocho.dogapp.view.fragment.EditAppointmentFragmentArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

/**
 * ViewModel de Editar Cita.
 *
 * El appointmentId llega como argumento de navegación (Safe Args) y se lee del SavedStateHandle. Los
 * campos usan two-way binding (@={}) y se precargan con la cita; al guardar solo se pide una imagen
 * nueva si cambió la raza.
 *
 * Si Firestore falla al cargar o guardar, [errorMessage] avisa a la vista en vez de cerrar la app;
 * al fallar el guardado no se navega, así el usuario conserva lo que escribió.
 */
@HiltViewModel
class EditAppointmentViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository,
    private val breedRepository: BreedRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val appointmentId = EditAppointmentFragmentArgs.fromSavedStateHandle(savedStateHandle).appointmentId

    val petName = MutableLiveData("")
    val breed = MutableLiveData("")
    val ownerName = MutableLiveData("")
    val phone = MutableLiveData("")

    private val _isFormValid = MediatorLiveData<Boolean>().apply {
        value = false
        addSource(petName) { value = checkFormValid() }
        addSource(breed) { value = checkFormValid() }
        addSource(ownerName) { value = checkFormValid() }
        addSource(phone) { value = checkFormValid() }
    }
    val isFormValid: LiveData<Boolean> = _isFormValid

    private val _breeds = MutableLiveData<List<String>>(emptyList())
    val breeds: LiveData<List<String>> = _breeds

    private val _navigateToHomeEvent = MutableLiveData(false)
    val navigateToHomeEvent: LiveData<Boolean> = _navigateToHomeEvent

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // Mensaje (id de string) cuando Firestore falla; la vista lo muestra y llama a consumeErrorMessage().
    private val _errorMessage = MutableLiveData<Int?>(null)
    val errorMessage: LiveData<Int?> = _errorMessage

    private var originalAppointment: Appointment? = null

    init {
        loadAppointmentAndBreeds()
    }

    /** Carga la cita (Firestore) y las razas (dog.ceo) mostrando el indicador. */
    private fun loadAppointmentAndBreeds() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                originalAppointment = appointmentRepository.getAppointment(appointmentId)
                originalAppointment?.let { appointment ->
                    petName.value = appointment.petName
                    breed.value = appointment.breed
                    ownerName.value = appointment.ownerName
                    phone.value = appointment.phone
                }
                _breeds.value = breedRepository.getBreeds()
            } catch (e: CancellationException) {
                // La cancelación (p. ej., al salir de la pantalla) no es un error: se deja seguir.
                throw e
            } catch (e: Exception) {
                _errorMessage.value = R.string.error_loading_appointment
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun checkFormValid(): Boolean =
        !petName.value.isNullOrBlank() &&
            !breed.value.isNullOrBlank() &&
            !ownerName.value.isNullOrBlank() &&
            !phone.value.isNullOrBlank()

    fun onEditClicked() {
        if (isFormValid.value != true) return
        val original = originalAppointment ?: return

        val cleanPetName = petName.value.orEmpty().trim()
        val cleanBreed = breed.value.orEmpty().trim()
        val cleanOwnerName = ownerName.value.orEmpty().trim()
        val cleanPhone = phone.value.orEmpty().trim()

        _isLoading.value = true
        viewModelScope.launch {
            try {
                val imageUrl = if (cleanBreed.equals(original.breed.trim(), ignoreCase = true)) {
                    original.imageUrl
                } else {
                    breedRepository.getRandomImageUrl(cleanBreed)
                }

                appointmentRepository.updateAppointment(
                    original.copy(
                        petName = cleanPetName,
                        breed = cleanBreed,
                        ownerName = cleanOwnerName,
                        phone = cleanPhone,
                        imageUrl = imageUrl
                    )
                )
                _navigateToHomeEvent.value = true
            } catch (e: CancellationException) {
                // La cancelación (p. ej., al salir de la pantalla) no es un error: se deja seguir.
                throw e
            } catch (e: Exception) {
                _errorMessage.value = R.string.error_editing_appointment
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun consumeNavigateToHomeEvent() {
        _navigateToHomeEvent.value = false
    }

    fun consumeErrorMessage() {
        _errorMessage.value = null
    }
}
