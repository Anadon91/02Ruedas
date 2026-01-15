package com.cristian.a02ruedas.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface RouteApi {

    // Traer todas las rutas
    @GET("/api/v1/routes")
    suspend fun getAllRoutes(): Response<List<RouteDto>>
    // crear nueva ruta
    @POST("/api/v1/routes")
    suspend fun createRoute(
        @Body request: CreateRouteRequest
    ): Response<Unit>
}