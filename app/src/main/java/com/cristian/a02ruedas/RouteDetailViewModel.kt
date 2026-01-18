package com.cristian.a02ruedas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cristian.a02ruedas.data.CommentDto
import com.cristian.a02ruedas.data.CommentRepository
import com.cristian.a02ruedas.data.RouteDto
import com.cristian.a02ruedas.data.RouteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RouteDetailState(
    val isLoading: Boolean = false,
    val route: RouteDto? = null,
    val comments: List<CommentDto> = emptyList(),
    val error: String? = null
)

class RouteDetailViewModel(
    private val routeRepo: RouteRepository,
    private val commentRepo: CommentRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RouteDetailState())
    val state = _state.asStateFlow()

    fun load(routeId: Long) = viewModelScope.launch {
        try {
            _state.update { it.copy(isLoading = true, error = null) }

            //Pedimos rutas al backend
            val result = routeRepo.getRoutes()

            if (result.isSuccess) {

                // Sacamos la lista
                val routes = result.getOrNull() ?: emptyList()

                // Buscamos la ruta por id
                val route = routes.firstOrNull { it.id == routeId }

                if (route == null) {
                    _state.value = RouteDetailState(error = "Ruta no encontrada")
                    return@launch
                }

                // Cargamos comentarios
                val comments = commentRepo.getComments(routeId)

                // Actualizamos estado
                _state.value = RouteDetailState(
                    route = route,
                    comments = comments
                )

            } else {
                _state.value = RouteDetailState(
                    error = result.exceptionOrNull()?.message ?: "Error cargando rutas"
                )
            }

        } catch (e: Exception) {
            _state.value = RouteDetailState(
                error = e.message ?: "Error inesperado"
            )
        }
    }

    fun sendComment(routeId: Long, text: String) = viewModelScope.launch {
        try {
            commentRepo.postComment(routeId, text)
            load(routeId)
        } catch (e: Exception) {
            _state.update { it.copy(error = e.message) }
        }
    }
}
