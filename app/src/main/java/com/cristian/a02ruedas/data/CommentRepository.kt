package com.cristian.a02ruedas.data

class CommentRepository(private val api: CommentApi) {

    suspend fun getComments(routeId: Long) =
        api.getComments(routeId)

    suspend fun postComment(routeId: Long, text: String) =
        api.postComment(routeId, CreateCommentRequest(text))
}
