package com.cristian.a02ruedas.data

import retrofit2.Response
import retrofit2.http.GET

interface RouteApi {

    // Traer todas las rutas
    @GET("/api/v1/routes")
    suspend fun getAllRoutes(): Response<List<RouteDto>>
}