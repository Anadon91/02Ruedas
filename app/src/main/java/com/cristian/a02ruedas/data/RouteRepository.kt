package com.cristian.a02ruedas.data

/**
 * se encarga de obtener las rutas desde el backend
 * utiliza RouteApi para hacer las llamadas HTTP
 */
class RouteRepository(
    private val api: RouteApi
) {

    /**
     * Obtiene todas las rutas del backend
     */
    //funcion obtener rutas
    suspend fun getRoutes(): Result<List<RouteDto>> {
        val response = api.getAllRoutes()

        return if (response.isSuccessful) {
            response.body()?.let { routes ->
                Result.success(routes)
            } ?: Result.failure(Exception("Respuesta vacía del servidor"))
        } else {
            Result.failure(Exception("Error al cargar rutas: ${response.code()}"))
        }
    }
    //funcion crear ruta
    suspend fun createRoute(
        title: String,
        description: String,
        type: String,
        modality: String,
        difficulty: String,
    ): Result<Unit> {

        val response = api.createRoute(
            CreateRouteRequest(
                title = title,
                description = description,
                type = type,
                difficulty = difficulty,
                modality = modality


            )
        )

        return if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Error ${response.code()} al crear ruta"))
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


}


