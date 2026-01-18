package com.cristian.a02ruedas.data


data class CommentDto(
    val id: Long,
    val text: String,
    val user: UserDto
)
