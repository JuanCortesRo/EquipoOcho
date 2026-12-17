package com.equipoocho.dogapp.webservice

/** Punto de acceso al [ApiService]: una sola implementación generada por Retrofit para toda la app. */
object ApiUtils {

    private val apiServiceInstance: ApiService by lazy {
        RetrofitClient.getRetrofit().create(ApiService::class.java)
    }

    fun getApiService(): ApiService = apiServiceInstance
}
