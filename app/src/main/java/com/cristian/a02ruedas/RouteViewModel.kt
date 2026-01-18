package com.cristian.a02ruedas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cristian.a02ruedas.data.RouteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Estado sencillo de la pantalla de crear ruta
data class CreateRouteUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class CreateRouteViewModel(
    private val repository: RouteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CreateRouteUiState())
    val state: StateFlow<CreateRouteUiState> = _state

    fun createRoute(
        title: String,
        description: String,
        type: String,
        modality: String,
        difficulty: String,
        onSuccess: () -> Unit
    ) {

        // validación rápida para no mandar cosas vacías
        if (title.isBlank() || description.isBlank()) {
            _state.value = CreateRouteUiState(error = "Rellena todos los campos")
            return
        }

        _state.value = CreateRouteUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val result = repository.createRoute(
                    title = title,
                    description = description,
                    type = type,
                    modality = modality,
                    difficulty = difficulty
                )

                if (result.isSuccess) {
                    onSuccess()
                } else {
                    _state.value = CreateRouteUiState(
                        error = result.exceptionOrNull()?.message ?: "Error al crear la ruta"
                    )
                }

            } catch (e: Exception) {
                _state.value = CreateRouteUiState(
                    error = e.message ?: "Error inesperado"
                )
            }
        }
    }
}

// Factory para poder pasar el repository al ViewModel
class CreateRouteViewModelFactory(
    private val repository: RouteRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreateRouteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CreateRouteViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
