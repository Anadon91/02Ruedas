package com.cristian.a02ruedas.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CommentApi {

    @GET("api/v1/routes/{id}/comments")
    suspend fun getComments(@Path("id") id: Long): List<CommentDto>

    @POST("api/v1/routes/{id}/comments")
    suspend fun postComment(
        @Path("id") id: Long,
        @Body body: CreateCommentRequest
    )
}

data class CreateCommentRequest(val text: String)
