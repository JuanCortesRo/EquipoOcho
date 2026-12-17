package com.equipoocho.dogapp.utils

/** Valores fijos de la app: Firestore y API dog.ceo. */
object Constants {
    /** Colección de Firestore con un documento por cita. */
    const val COLLECTION_APPOINTMENTS = "appointments"

    /** Colección de Firestore con los contadores de la app. */
    const val COLLECTION_COUNTERS = "counters"

    /**
     * Documento de [COLLECTION_COUNTERS] con el último turno asignado (campo [FIELD_LAST_TURN]).
     * Se incrementa en una transacción al guardar cada cita, así dos citas nunca reciben el mismo turno.
     */
    const val DOCUMENT_APPOINTMENTS_COUNTER = "appointments"
    const val FIELD_LAST_TURN = "lastTurn"

    /** Campo por el que se ordena la lista de citas. */
    const val FIELD_TURN = "turn"

    /** Debe terminar en "/": Retrofit resuelve los endpoints relativos a esta URL. */
    const val BASE_URL = "https://dog.ceo/api/"

    /** Lista de todas las razas. */
    const val END_POINT_BREEDS = "breeds/list/all"

    /** Imagen aleatoria de una raza; {breed} se reemplaza por la raza, en minúscula. */
    const val END_POINT_BREED_IMAGE = "breed/{breed}/images/random"
}
