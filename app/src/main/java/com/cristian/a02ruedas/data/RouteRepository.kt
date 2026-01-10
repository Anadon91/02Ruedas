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
}


