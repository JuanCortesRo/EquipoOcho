package com.equipoocho.dogapp.model

import com.google.firebase.firestore.DocumentId

/**
 * Cita de una mascota, guardada como documento de la colección "appointments" de Firestore.
 *
 * [id] es el ID del documento: Firestore lo asigna al guardar y [DocumentId] lo llena al leer, así
 * que no se escribe como campo. [turn] es el turno que se muestra como "#n"; sale de un contador en
 * Firestore (ver [com.equipoocho.dogapp.utils.Constants.DOCUMENT_APPOINTMENTS_COUNTER]).
 * [imageUrl] es la URL de dog.ceo para la raza, obtenida al crear o editar la cita.
 *
 * Todos los campos tienen valor por defecto: Firestore necesita un constructor sin argumentos para
 * convertir los documentos con toObject().
 */
data class Appointment(
    @DocumentId val id: String = "",
    val turn: Int = 0,
    val petName: String = "",   // máximo 15 caracteres
    val breed: String = "",
    val ownerName: String = "", // máximo 30 caracteres
    val phone: String = "",     // solo números, máximo 10
    val symptom: String = "",
    val imageUrl: String? = null
)
