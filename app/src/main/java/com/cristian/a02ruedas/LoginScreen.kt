package com.cristian.a02ruedas

import android.R.attr.navigationIcon
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cristian.a02ruedas.data.AuthRepository
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.data.TokenStorage
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

//color principal
private val Orange = Color(0xFFFF7A00)
/**
 * Pantalla de login
 * - El usuario escribe email y contraseña
 * - Se llama al ViewModel para hacer el login
 * - Si es correcto, se pasa a la pantalla principal
 * - Si falla, se muestra un mensaje de error
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit, // Función que se ejecuta cuando el login es correcto
    onBack: () -> Unit
    ) {

    // Creamos el repositorio que se conecta con el backend
    val context =LocalContext.current
    val authRepository = AuthRepository(
        api = NetworkModule.provideAuthApi(context),
        tokenStorage = TokenStorage(LocalContext.current)
    )

    // Creamos el ViewModel pasándole el repositorio
    val viewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(authRepository)
    )

    // Estados para mostrar mensajes tipo aviso
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Estado actual de la pantalla (email, password y loading)
    val state by viewModel.state.collectAsState(initial = LoginUiState())

    // Estructura básica de la pantalla
    Scaffold(
        topBar = {
            TopAppBar(
                title = { },

                // flecha de volver atrás
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        // Caja que centra el contenido
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {

            // Colocamos los elementos uno debajo de otro
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ---------- LOGO DE LA APP ----------
                // El logo debe estar en: res/drawable/logo_02ruedas.png
                Image(
                    painter = painterResource(id = R.drawable.logo_02ruedas),
                    contentDescription = "Logo de la app",
                    modifier = Modifier.size(160.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))
                // Título de la pantalla
                Text(
                    text = "Iniciar Sesión",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Campo para escribir el email
                OutlinedTextField(
                    value = state.email,
                    onValueChange = { viewModel.onEmailChange(it) },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Campo para escribir la contraseña
                OutlinedTextField(
                    value = state.password,
                    onValueChange = { viewModel.onPasswordChange(it) },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Botón para iniciar sesión
                Button(
                    onClick = {
                        // Llamamos al login del ViewModel
                        viewModel.login { success: Boolean, message: String ->

                            // Mostramos el mensaje que devuelve el login
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(message)

                                // Si el login ha sido correcto, pasamos a la siguiente pantalla
                                if (success) onLoginSuccess()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Orange),
                    enabled = !state.isLoading, // se desactiva mientras carga
                    modifier = Modifier.fillMaxWidth()
                ) {

                    // Si está cargando, mostramos un circulito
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
