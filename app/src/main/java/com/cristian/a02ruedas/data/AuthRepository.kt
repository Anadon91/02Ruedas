package com.cristian.a02ruedas.data

/**
 * Clase que se comunica con el backend para autentificar al usuario
 * y maneja el almacenamiento de los tokens de acceso y refresco.
 * Utiliza AuthApi para las llamadas HTTP y TokenStorage para guardar los tokens.
 */

class AuthRepository(
    private val api: AuthApi,               //Interfaz que define las llamadas HTTP
    private val tokenStorage: TokenStorage  //Clase que maneja el almacenamiento de tokens
) {
    /**
     * hace una llamada al backend para autentificar al usuario
     * si el login es exitoso, guarda los tokens en TokenStorage
     *
     */
    suspend fun login(email: String, password: String): Result<Unit> {
        val response = api.login(LoginRequest(email, password)) //llamada al endpoint de login
        return if (response.isSuccessful) { //si la respuesta es exitosa
            response.body()?.let { //obtenemos el cuerpo de la respuesta
                tokenStorage.saveTokens(it.accessToken, it.refreshtoken) //guardamos los tokens
                Result.success(Unit) //devolvemos exito
            } ?: Result.failure(Exception("Empty response body")) //si el cuerpo es nulo, error
        } else {
            Result.failure(Exception("Login failed with code: ${response.code()}")) //si no es exitosa, error
        }
    }

    /**
     * hace una llamada al backend para registrar un nuevo usuario
     * si el registro es exitoso, guarda los tokens en TokenStorage
     *
     */
    suspend fun register(email: String, password: String, username: String): Result<Unit> {
        val response = api.register(
            RegisterRequest(
                email,
                password,
                username
            )
        ) //llamada al endpoint de registro
        return if (response.isSuccessful) { //si la respuesta es exitosa
            response.body()?.let { //obtenemos el cuerpo de la respuesta
                tokenStorage.saveTokens(it.accessToken, it.refreshtoken) //guardamos los tokens
                Result.success(Unit) //devolvemos exito
            } ?: Result.failure(Exception("Empty response body")) //si el cuerpo es nulo, error
        } else {
            Result.failure(Exception("Registration failed with code: ${response.code()}")) //si no es exitosa, error
        }
    }

    /**
     * cierra la sesión del usuario eliminando los tokens almacenados
     */
    fun logout() {
        tokenStorage.clearToken() //elimina los tokens al cerrar sesion
    }

    /**
     * verifica si el usuario está autenticado comprobando si hay un token de acceso almacenado
     */
    fun isLoggedIn(): Boolean {
        return tokenStorage.getAccessToken() != null
    }
}