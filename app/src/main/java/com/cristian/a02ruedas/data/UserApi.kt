package com.cristian.a02ruedas.data

import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path

interface UserApi {
// Traer el perfil del usuario autenticado
    @GET("api/v1/users/me")
    suspend fun getMyProfile(): Response<UserDto>
// Traer las rutas del usuario autenticado
    @GET("api/v1/users/me/routes")
    suspend fun getMyRoutes(): Response<List<RouteDto>>
// Eliminar una ruta por su ID
    @DELETE("api/v1/routes/{id}")
    suspend fun deleteRoute(@Path("id") id: Long): Response<Unit>
// Eliminar la cuenta del usuario autenticado
    @DELETE("api/v1/users/me")
    suspend fun deleteMyAccount(): Response<Unit>

}
