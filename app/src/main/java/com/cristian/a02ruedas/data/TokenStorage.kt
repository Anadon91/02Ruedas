package com.cristian.a02ruedas.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**clase encargada de guardar y recuper Tokens
 * de autentificación del usuario.
 * SharedPreferences, sistema para guardar claves/valor
 */

class TokenStorage (context : Context){
    //creamos un archivo interno (auth_prefs) solo puede ser leido por nuestra app
    private val prefs: SharedPreferences= context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    /**
     * saveTokens guarda los tokens que recibimos del backend
     * @param access -> token de acceso
     * @param refresh -> token de refresco(nuevo acceso)
     *
     */
    fun saveTokens(access: String, refresh: String){
        prefs.edit{
            putString("access_token", access)//guarda el token de acceso
            putString("refresh_token", refresh)//guarda el refresh
        }
    }

    /**
     * getAccessToken recupera el token de acceso o null si no existe
     *
     */

    fun getAccessToken(): String? = prefs.getString("access_token", null)

    /**
     * getRefreshToken recupera el token de refresco o null si no existe
     *
     */

    fun getRefreshToken(): String? =prefs.getString("refresh_token", null)

    /**
     * clearTokens elimina los tokens guardados
     * al cerrar sesion
     */
    fun clearToken() {
        prefs.edit{
            clear()
        }
    }
}


