package com.cristian.a02ruedas.data

/**
 * Clase que se comunica con el backend para autentificar al usuario
 * y se encarga de guardar el token cuando el login o el registro son correctos.
 * Usa AuthApi para las llamadas HTTP y TokenStorage para guardar el token.
 */
class AuthRepository(
    private val api: AuthApi,               // Interfaz con los endpoints del backend
    private val tokenStorage: TokenStorage  // Clase que guarda el token en el móvil
) {

    /**
     * Llama al backend para iniciar sesión.
     * Si el login es correcto, se guarda el token.
     */
    suspend fun login(email: String, password: String): Result<Unit> {
        val response = api.login(LoginRequest(email, password))

        return if (response.isSuccessful) {
            response.body()?.let { authResponse ->
                // Guardamos el token que devuelve el backend
                tokenStorage.saveTokens(authResponse.token)
                Result.success(Unit)
            } ?: Result.failure(Exception("Respuesta vacía del servidor"))
        } else {
            Result.failure(Exception("Login fallido. Código: ${response.code()}"))
        }
    }

    /**
     * Llama al backend para registrar un nuevo usuario.
     * Si el registro es correcto, también se guarda el token.
     */
    suspend fun register(email: String, password: String, username: String): Result<Unit> {
        val response = api.register(
            RegisterRequest(
                email = email,
                password = password,
                username = username
            )
        )

        return if (response.isSuccessful) {
            response.body()?.let { authResponse ->
                // Guardamos el token después del registro
                tokenStorage.saveTokens(authResponse.token)
                Result.success(Unit)
            } ?: Result.failure(Exception("Respuesta vacía del servidor"))
        } else {
            Result.failure(Exception("Registro fallido. Código: ${response.code()}"))
        }
    }

    /**
     * Cierra sesión borrando el token guardado.
     */
    fun logout() {
        tokenStorage.clearToken()
    }

    /**
     * Comprueba si hay un token guardado para saber si el usuario está logueado.
     */
    fun isLoggedIn(): Boolean {
        return tokenStorage.getAccessToken() != null
    }
}
