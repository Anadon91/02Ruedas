package com.cristian.a02ruedas.ui.theme



import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cristian.a02ruedas.data.RouteDto
import com.cristian.a02ruedas.data.RouteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class RouteUiState(
    val routes: List<RouteDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class RouteViewModel(
    private val repository: RouteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RouteUiState())
    val state: StateFlow<RouteUiState> = _state

    fun loadRoutes() {

        _state.value = _state.value.copy(isLoading = true)

        viewModelScope.launch {
            val result = repository.getRoutes()

            if (result.isSuccess) {
                _state.value = RouteUiState(routes = result.getOrNull() ?: emptyList())
            } else {
                _state.value = RouteUiState(
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }
}

class RouteViewModelFactory(
    private val repository: RouteRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RouteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RouteViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel")
    }
}
