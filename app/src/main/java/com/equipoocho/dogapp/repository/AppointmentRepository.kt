package com.equipoocho.dogapp.repository

import com.equipoocho.dogapp.model.Appointment
import com.equipoocho.dogapp.utils.Constants
import com.equipoocho.dogapp.utils.Constants.COLLECTION_APPOINTMENTS
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Única puerta de entrada de los ViewModels a las citas guardadas en Firestore.
 *
 * Todas las citas viven en la colección [COLLECTION_APPOINTMENTS] y las ve cualquier usuario que haya
 * iniciado sesión. Las funciones suspend esperan la Task de Firebase con await()
 * (kotlinx-coroutines-play-services), así que se llaman desde viewModelScope sin bloquear la UI.
 */
class AppointmentRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val appointmentsCollection get() = firestore.collection(COLLECTION_APPOINTMENTS)

    /**
     * Todas las citas, ordenadas por turno. Es un Flow: vuelve a emitir cada vez que la colección
     * cambia, así quien lo observa recibe la lista actualizada al crear, editar o eliminar.
     * En el ViewModel: repository.getAppointments().asLiveData()
     */
    fun getAppointments(): Flow<List<Appointment>> = callbackFlow {
        val registration = appointmentsCollection
            .orderBy(Constants.FIELD_TURN, Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Cierra el Flow con el error (p. ej., PERMISSION_DENIED sin sesión);
                    // quien lo recolecta decide cómo mostrarlo.
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) trySend(snapshot.toObjects(Appointment::class.java))
            }
        // Deja de escuchar Firestore cuando nadie recolecta el Flow (p. ej., al salir del Home).
        awaitClose { registration.remove() }
    }

    /** Una cita por el ID de su documento, o null si no existe. */
    suspend fun getAppointment(id: String): Appointment? =
        appointmentsCollection.document(id).get().await().toObject(Appointment::class.java)

    /**
     * Guarda una cita nueva con el siguiente turno. El [Appointment.id] y el [Appointment.turn] que
     * traiga se ignoran: el ID lo genera Firestore y el turno sale del contador.
     */
    suspend fun saveAppointment(appointment: Appointment) {
        TODO("En una transacción: leer counters/appointments, sumar 1 a lastTurn y crear la cita con ese turno")
    }

    /**
     * Reemplaza los datos de una cita existente (busca el documento por [Appointment.id]).
     * El [Appointment.turn] se conserva porque el ViewModel arma la cita con original.copy(...)
     * a partir de la cita ya guardada.
     */
    suspend fun updateAppointment(appointment: Appointment) {
        appointmentsCollection.document(appointment.id).set(appointment).await()
    }

    /** Elimina una cita (busca el documento por [Appointment.id]). */
    suspend fun deleteAppointment(appointment: Appointment) {
        appointmentsCollection.document(appointment.id).delete().await()
    }
}
