package com.cristian.a02ruedas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.data.RouteRepository
import com.cristian.a02ruedas.ui.theme.RouteViewModel
import com.cristian.a02ruedas.ui.theme.RouteViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit
) {

    val context = LocalContext.current

    // Creamos repositorio de rutas
    val repository = RouteRepository(
        api = NetworkModule.provideRouteApi(context)
    )

    // Creamos ViewModel
    val viewModel: RouteViewModel = viewModel(
        factory = RouteViewModelFactory(repository)
    )

    // Estado que viene del ViewModel
    val state by viewModel.state.collectAsState()

    // Cargar rutas al entrar en la pantalla
    LaunchedEffect(Unit) {
        viewModel.loadRoutes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rutas disponibles") },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Salir")
                    }
                }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                state.error != null -> {
                    Text(
                        text = state.error ?: "Error",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        items(state.routes) { route ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(route.title, style = MaterialTheme.typography.titleMedium)
                                    Text(route.description)
                                    Text("Tipo: ${route.type} - ${route.modality}")
                                    Text("Creador: ${route.creator.username}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
