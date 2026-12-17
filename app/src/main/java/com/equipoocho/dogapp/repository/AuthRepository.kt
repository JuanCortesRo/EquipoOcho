package com.equipoocho.dogapp.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * Inicio de sesión y registro con Firebase Authentication (correo y contraseña).
 *
 * Errores: ningún método lanza excepciones; devuelven false si Firebase rechaza la operación
 * (credenciales incorrectas, correo ya registrado, contraseña de menos de 6 caracteres o sin red).
 *
 * Hilos: Firebase hace la red en sus propios hilos y await() solo suspende, así que no hace falta
 * withContext(Dispatchers.IO).
 */
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth   // Hilt lo inyecta desde AppModule.provideFirebaseAuth()
) {

    /** @return true si el correo y la contraseña corresponden a un usuario registrado. */
    suspend fun login(email: String, password: String): Boolean =
        safeAuthCall("login") {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
        }

    /** @return true si se creó el usuario (Firebase también deja la sesión iniciada). */
    suspend fun register(email: String, password: String): Boolean =
        safeAuthCall("register") {
            firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        }

    /**
     * Ejecuta [block] y traduce el resultado a Boolean.
     * Centraliza el try/catch para no repetirlo en login y register.
     */
    private suspend fun safeAuthCall(operation: String, block: suspend () -> Unit): Boolean =
        try {
            block()        // si await() no lanza nada, Firebase aceptó la operación
            true
        } catch (e: CancellationException) {
            throw e        // cancelación de la corrutina: no es un error de login, se relanza
        } catch (e: Exception) {
            // FirebaseAuthInvalidCredentialsException, FirebaseAuthUserCollisionException,
            // FirebaseNetworkException, etc. El motivo queda en Logcat (filtrar por "AuthRepository").
            Log.e(TAG, "$operation failed", e)
            false
        }

    private companion object {
        const val TAG = "AuthRepository"
    }
}
