package com.cristian.a02ruedas.data

class UserRepository (
    private val api: UserApi
){
    suspend fun getMyProfile(): Result<UserDto>{
        val response = api.getMyProfile()

        return if(response.isSuccessful){
            response.body()?.let { user ->
                Result.success(user)
            } ?: Result.failure(Exception("Respuesta vacía del servidor"))
        } else {
            Result.failure(Exception("Error al cargar perfil: ${response.code()}"))
        }
    }
    suspend fun getMyRoutes(): Result<List<RouteDto>> {

        val response = api.getMyRoutes()

        return if (response.isSuccessful) {
            response.body()?.let { routes ->
                Result.success(routes)
            } ?: Result.failure(Exception("Lista vacía"))
        } else {
            Result.failure(Exception("Error al cargar rutas: ${response.code()}"))
        }
    }

}