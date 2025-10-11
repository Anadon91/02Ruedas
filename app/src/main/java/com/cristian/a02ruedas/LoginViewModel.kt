package com.cristian.a02ruedas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cristian.a02ruedas.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Estado de la UI del login
 * Contiene los campos que se muestran en pantalla y el indicador de carga
 */
data class LoginUiState(
    val email: String = "",      // email que escribe el usuario
    val password: String = "",   // contraseña que escribe el usuario
    val isLoading: Boolean = false // true si se está intentando iniciar sesión
)

/**
 * ViewModel que maneja el estado del login y la lógica de autenticación
 */
class LoginViewModel(
    private val authRepository: AuthRepository // repositorio que maneja login y tokens
) : ViewModel() {

    // Estado mutable interno, solo lo puede modificar el ViewModel
    private val _state = MutableStateFlow(LoginUiState())

    // Estado observable por la UI (Compose) de solo lectura
    val state: StateFlow<LoginUiState> = _state

    /**
     * Actualiza el email cuando el usuario escribe en el campo correspondiente
     * newEmail: valor que el usuario escribe
     */
    fun onEmailChange(newEmail: String) {
        // Copiamos el estado actual y cambiamos solo el email
        _state.value = _state.value.copy(email = newEmail)
    }

    /**
     * Actualiza la contraseña cuando el usuario escribe en el campo correspondiente
     * newPassword: valor que el usuario escribe
     */
    fun onPasswordChange(newPassword: String) {
        // Copiamos el estado actual y cambiamos solo la contraseña
        _state.value = _state.value.copy(password = newPassword)
    }

    /**
     * Función de login
     * Llama al repositorio para autenticar y gestiona el estado de carga
     * onResult: lambda que devuelve un Boolean y un mensaje de éxito o error
     */
    fun login(onResult: (Boolean, String) -> Unit) {
        val email = _state.value.email.trim()       // quitamos espacios al email
        val password = _state.value.password.trim() // quitamos espacios a la contraseña

        // Validación simple: si campos vacíos, devolvemos error
        if (email.isEmpty() || password.isEmpty()) {
            onResult(false, "Por favor completa todos los campos")
            return
        }

        // Indicamos que estamos en estado de carga
        _state.value = _state.value.copy(isLoading = true)

        // Lanzamos una corutina dentro del ViewModelScope
        viewModelScope.launch {
            try {
                // Llamamos al repositorio, que devuelve Result<Unit>
                val result = authRepository.login(email, password)

                // Si la llamada fue exitosa
                if (result.isSuccess) {
                    onResult(true, "Inicio de sesión exitoso")
                } else {
                    // Si falló, mostramos mensaje de error
                    onResult(false, result.exceptionOrNull()?.message ?: "Credenciales incorrectas")
                }
            } catch (e: Exception) {
                // Capturamos cualquier excepción inesperada
                onResult(false, "Error: ${e.message}")
            } finally {
                // Terminamos la carga, aunque haya fallado o haya éxito
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }
}

/**
 * Factory para crear el ViewModel con dependencias
 * Necesario porque nuestro ViewModel recibe un repositorio en el constructor
 */
class LoginViewModelFactory(
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Verificamos si la clase solicitada es LoginViewModel
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(authRepository) as T // Creamos instancia del ViewModel
        }
        // Si la clase no coincide, lanzamos error
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
