package com.cristian.a02ruedas.data

import retrofit2.Response
import retrofit2.http.GET

interface UserApi {

    @GET("api/v1/users/me")
    suspend fun getMyProfile(): Response<UserDto>

    @GET("api/v1/users/me/routes")
    suspend fun getMyRoutes(): Response<List<RouteDto>>

}
