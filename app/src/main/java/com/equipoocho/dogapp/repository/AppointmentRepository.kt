package com.equipoocho.dogapp.repository

import com.equipoocho.dogapp.model.Appointment
import com.equipoocho.dogapp.utils.Constants
import com.equipoocho.dogapp.utils.Constants.COLLECTION_APPOINTMENTS
import com.equipoocho.dogapp.utils.Constants.COLLECTION_COUNTERS
import com.equipoocho.dogapp.utils.Constants.DOCUMENT_APPOINTMENTS_COUNTER
import com.equipoocho.dogapp.utils.Constants.FIELD_LAST_TURN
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

    suspend fun saveAppointment(appointment: Appointment) {
        val counterRef = firestore
            .collection(COLLECTION_COUNTERS)
            .document(DOCUMENT_APPOINTMENTS_COUNTER)
        val newAppointmentRef = appointmentsCollection.document()

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(counterRef)
            val currentTurn = snapshot.getLong(FIELD_LAST_TURN)?.toInt() ?: 0
            val nextTurn = currentTurn + 1

            if (snapshot.exists()) {
                transaction.update(counterRef, FIELD_LAST_TURN, nextTurn)
            } else {
                transaction.set(counterRef, mapOf(FIELD_LAST_TURN to nextTurn))
            }

            val appointmentToSave = appointment.copy(
                id = "",
                turn = nextTurn
            )
            transaction.set(newAppointmentRef, appointmentToSave)
            nextTurn
        }.await()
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
