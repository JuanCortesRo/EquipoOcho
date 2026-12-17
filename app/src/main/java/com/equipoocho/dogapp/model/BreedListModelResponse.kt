package com.equipoocho.dogapp.model

/**
 * Respuesta de GET https://dog.ceo/api/breeds/list/all
 * Ejemplo: { "message": { "bulldog": ["boston", "french"], "pug": [] }, "status": "success" }
 */
data class BreedListModelResponse(
    val message: Map<String, List<String>>,
    val status: String
)
