package com.equipoocho.dogapp.di

import com.equipoocho.dogapp.webservice.ApiService
import com.equipoocho.dogapp.webservice.ApiUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dependencias que Hilt no puede construir solo porque no tienen un constructor con @Inject:
 * los clientes de Firebase y el servicio de Retrofit. Hay una sola instancia de cada una en toda la app.
 *
 * Los repositorios no aparecen aquí: tienen @Inject en su constructor y Hilt los arma con estas piezas.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideApiService(): ApiService = ApiUtils.getApiService()
}
