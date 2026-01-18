package com.cristian.a02ruedas.data

class UserRepository (
    private val api: UserApi
){
    //funcion obtener perfil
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
    //funcion obtener rutas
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
    //funcion eliminar ruta
    suspend fun deleteRoute(id: Long): Result<Unit> {

        val response = api.deleteRoute(id)

        return if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Error al borrar ruta: ${response.code()}"))
        }
    }
    //funcion eliminar cuenta
    suspend fun deleteAccount(): Result<Unit> {

        val response = api.deleteMyAccount()

        return if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Error al borrar cuenta: ${response.code()}"))
        }
    }


}