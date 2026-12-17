package com.equipoocho.dogapp.model

/**
 * Respuesta de GET https://dog.ceo/api/breed/{raza}/images/random
 * Ejemplo: { "message": "https://images.dog.ceo/breeds/akita/512.jpg", "status": "success" }
 */
data class BreedImageModelResponse(
    val message: String,
    val status: String
)
