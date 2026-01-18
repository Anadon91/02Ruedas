package com.cristian.a02ruedas.data

data class RouteDto(
    val id: Long,
    val title: String,
    val description: String,
    val type: String,
    val modality: String,
    val creator: UserDto,
    val difficulty: String
)

data class UserDto(
    val id: Long,
    val username: String,
    val email: String
)
data class CreateRouteRequest(
    val title: String,
    val description: String,
    val type: String,
    val modality: String,
    val difficulty: String
)