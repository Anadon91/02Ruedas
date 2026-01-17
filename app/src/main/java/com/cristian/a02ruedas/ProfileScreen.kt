package com.cristian.a02ruedas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.data.UserRepository

private val Orange = Color(0xFFFF7A00)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit
) {

    val context = LocalContext.current

    // repositorio para hablar con el backend
    val repository = UserRepository(
        api = NetworkModule.provideUserApi(context)
    )

    // viewmodel con el repo
    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(repository)
    )

    // estado de la pantalla
    val state by viewModel.state.collectAsState()

    // al entrar en la pantalla pedimos el perfil
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {

            when {

                state.isLoading -> {
                    CircularProgressIndicator()
                }

                state.error != null -> {
                    Text("Error: ${state.error}")
                }

                state.user != null -> {

                    val user = state.user!!

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // avatar cutre pero resultón 😅
                        Surface(
                            shape = MaterialTheme.shapes.extraLarge,
                            color = Orange,
                            modifier = Modifier.size(90.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("👤", style = MaterialTheme.typography.headlineLarge)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(user.username, style = MaterialTheme.typography.titleLarge)
                        Text(user.email, style = MaterialTheme.typography.bodyMedium)

                        Spacer(modifier = Modifier.height(24.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Preferencia", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Bici / Moto (pendiente)") // luego lo conectamos
                            }
                        }

                        Spacer(modifier = Modifier.height(40.dp))

                        Button(
                            onClick = onLogout,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Orange)
                        ) {
                            Text("Cerrar sesión", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
