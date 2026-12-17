package com.equipoocho.dogapp.webservice

import com.equipoocho.dogapp.model.BreedImageModelResponse
import com.equipoocho.dogapp.model.BreedListModelResponse
import com.equipoocho.dogapp.utils.Constants.END_POINT_BREEDS
import com.equipoocho.dogapp.utils.Constants.END_POINT_BREED_IMAGE
import retrofit2.http.GET
import retrofit2.http.Path

/** Endpoints de la API dog.ceo consumidos con Retrofit. */
interface ApiService {

    /** Todas las razas, agrupadas con sus sub-razas. */
    @GET(END_POINT_BREEDS)
    suspend fun getAllBreeds(): BreedListModelResponse

    /** URL de una imagen aleatoria de [breed], para que la foto corresponda a la raza elegida. */
    @GET(END_POINT_BREED_IMAGE)
    suspend fun getRandomImageByBreed(@Path("breed") breed: String): BreedImageModelResponse
}
