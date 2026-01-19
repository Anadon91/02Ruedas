package com.cristian.a02ruedas


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cristian.a02ruedas.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


// Estado que representa cómo está la pantalla de registro
data class RegisterUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)


class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state


    fun register(
        name: String,
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {

        // Validaciones rápidas de los campos
        if (name.isBlank()) {
            _state.value = RegisterUiState(errorMessage = "El nombre es obligatorio")
            return
        }

        if (!isValidEmail(email)) {
            _state.value = RegisterUiState(errorMessage = "Email no válido")
            return
        }

        if (!isValidPassword(password)) {
            _state.value = RegisterUiState(errorMessage = "La contraseña debe tener al menos 8 caracteres, una mayúscula, un número y un símbolo")
            return
        }
        // Activamos loading
        _state.value = RegisterUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val result = authRepository.register(
                    email = email,
                    password = password,
                    username = name
                )

                if (result.isSuccess) {
                    _state.value= RegisterUiState()
                    onSuccess()
                } else {
                    _state.value = RegisterUiState(
                        errorMessage = result.exceptionOrNull()?.message ?: "Error al registrar"
                    )
                }

            } catch (e: Exception) {
                _state.value = RegisterUiState(
                    errorMessage = e.message ?: "Error inesperado"
                )
            }
        }
    }
}


// Factory para poder pasar el AuthRepository al ViewModel
class RegisterViewModelFactory(
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegisterViewModel(authRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// Función de validación de email
private fun isValidEmail(email: String): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
}
// Función de validación de contraseña
private fun isValidPassword(password: String): Boolean {

    val hasMinLength = password.length >= 8
    val hasUpperCase = password.any { it.isUpperCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSymbol = password.any { !it.isLetterOrDigit() }

    return hasMinLength && hasUpperCase && hasDigit && hasSymbol
}

