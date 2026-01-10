package com.cristian.a02ruedas.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Clase encargada de guardar y recuperar el token JWT del usuario.
 * Usa SharedPreferences (almacenamiento clave/valor simple del sistema).
 */
class TokenStorage(context: Context) {

    // Archivo interno de la app donde se guarda el token
    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    /**
     * Guarda el token JWT que devuelve el backend al hacer login o register
     */
    fun saveTokens(token: String) {
        prefs.edit {
            putString("access_token", token)
        }
    }

    /**
     * Recupera el token guardado o null si no existe
     */
    fun getAccessToken(): String? =
        prefs.getString("access_token", null)

    /**
     * Borra el token al cerrar sesión
     */
    fun clearToken() {
        prefs.edit {
            clear()
        }
    }
}

