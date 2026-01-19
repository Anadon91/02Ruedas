package com.cristian.a02ruedas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cristian.a02ruedas.data.RouteDto
import com.cristian.a02ruedas.data.UserDto
import com.cristian.a02ruedas.data.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: UserDto? = null,
    val routes: List<RouteDto> = emptyList(),
    val error: String? = null
)

class ProfileViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state

    fun loadProfile() {

        _state.value = ProfileUiState(isLoading = true)

        viewModelScope.launch {
            try {

                val userResult = repository.getMyProfile()
                val routesResult = repository.getMyRoutes()

                if (userResult.isSuccess && routesResult.isSuccess) {

                    _state.value = ProfileUiState(
                        user = userResult.getOrNull(),
                        routes = routesResult.getOrNull() ?: emptyList()
                    )

                } else {
                    _state.value = ProfileUiState(
                        error = "Error cargando datos del perfil"
                    )
                }

            } catch (e: Exception) {
                _state.value = ProfileUiState(error = e.message)
            }
        }
    }
    // función para eliminar una ruta
    fun deleteRoute(routeId: Long) {

        viewModelScope.launch {
            try {
                val result = repository.deleteRoute(routeId)

                if (result.isSuccess) {
                    // volvemos a cargar perfil y rutas
                    loadProfile()
                } else {
                    _state.value = _state.value.copy(
                        error = result.exceptionOrNull()?.message
                    )
                }

            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
    // función para eliminar la cuenta
    fun deleteMyAccount(onSucces:() -> Unit) {
        viewModelScope.launch {
            try{
                val result = repository.deleteAccount()

                if(result.isSuccess){
                    onSucces()
                } else {
                    _state.value = _state.value.copy(
                        error = result.exceptionOrNull()?.message
                    )
                }

            } catch (e: Exception){
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }


}

class ProfileViewModelFactory(
    private val repository: UserRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel")
    }
}

