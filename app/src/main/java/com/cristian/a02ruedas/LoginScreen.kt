package com.cristian.a02ruedas
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cristian.a02ruedas.data.AuthRepository
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.data.TokenStorage
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
/**
 * Pantalla de login
 * llama al ViewModel para hacer login
 * pide al usuarorio email y password
 * si el login es exitoso, navega a la pantalla principal
 * si falla, muestra un mensaje de error
 */
@Composable
fun LoginScreen(
    onLoginSuccess:()->Unit //Lambda que se ejecuta cuando login es correcto

){
    //creamos el repositorio de autenticación
    val authRepository = AuthRepository(
        api = NetworkModule.authApi,
        tokenStorage = TokenStorage(LocalContext.current)
    )
    //creamos el viewModel pasandole el repositorio
    val viewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(authRepository)
    )
    //contexto actual de android
    val context = LocalContext.current

    //estados para mostrar mensajes
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    //estado panatalla viewModel
    val state by viewModel.state.collectAsState(initial = LoginUiState())

    //crea la estructura basica de la pantalla
    Scaffold  (
        //configura el host para los mensajes
        snackbarHost = { SnackbarHost(snackbarHostState)}

    ){padding ->
        //Box que ocupa toda la pantalla
        Box(
            modifier = Modifier
                .fillMaxSize().padding(padding),
                    contentAlignment =  Alignment.Center
                ) {
            Column(     //organixa los elementos en columna
                modifier = Modifier
                    .fillMaxSize(0.8f), //ocupa el 80% del ancho
                horizontalAlignment = Alignment.CenterHorizontally,

                ) {
                //titulo
                Text("Iniciar Sesión", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(16.dp))
                //campo para email
                OutlinedTextField(
                    value = state.email,
                    onValueChange = { viewModel.onEmailChange(it) },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxSize(0.8f)

                )
                Spacer(modifier = Modifier.height(8.dp))    //espacio entre campos
                //boton de login
                Button(
                    onClick = {
                        viewModel.login { success: Boolean, message: String ->  //llama a login del viewModel
                            //muestra mensaje con el resultado
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(message) //mostrar mensaje
                                if (success) onLoginSuccess()           //si es correcto, navega a la pantalla principal
                            }
                        }
                    },
                    enabled = !state.isLoading,     //deshabilita el boton si está cargando
                ) {
                    //si está cargando, muestra un indicador
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Iniciar Sesión")

                    }
                }
            }
        }
    }
}
