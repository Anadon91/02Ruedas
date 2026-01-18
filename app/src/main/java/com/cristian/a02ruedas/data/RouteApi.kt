package com.cristian.a02ruedas.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface RouteApi {

    // Traer todas las rutas
    @GET("/api/v1/routes")
    suspend fun getAllRoutes(): Response<List<RouteDto>>
    // crear nueva ruta
    @POST("/api/v1/routes")
    suspend fun createRoute(
        @Body request: CreateRouteRequest
    ): Response<Unit>
    @DELETE("api/v1/routes/{id}")
    suspend fun deleteRoute(@Path("id") routeId: Long): Response<Unit>

}