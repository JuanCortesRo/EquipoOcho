package com.equipoocho.dogapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application de la app. [HiltAndroidApp] crea el contenedor de dependencias de Hilt; los módulos
 * están en el paquete di y los ViewModel reciben los repositorios por constructor.
 */
@HiltAndroidApp
class DogApp : Application()
