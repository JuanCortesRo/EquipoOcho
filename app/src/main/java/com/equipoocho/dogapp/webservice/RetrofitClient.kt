package com.equipoocho.dogapp.webservice

import com.equipoocho.dogapp.utils.Constants.BASE_URL
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Construye el cliente Retrofit de la API dog.ceo.
 *
 * Crear Retrofit (y su OkHttpClient interno) es costoso: se construye una sola vez, la primera vez que
 * se pide, y luego se reutiliza. GsonConverterFactory convierte el JSON en las clases de `model`.
 */
object RetrofitClient {

    private val retrofitInstance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun getRetrofit(): Retrofit = retrofitInstance
}
