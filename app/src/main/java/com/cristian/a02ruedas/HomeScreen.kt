
package com.cristian.a02ruedas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.data.RouteDto
import com.cristian.a02ruedas.data.RouteRepository
import com.cristian.a02ruedas.ui.theme.RouteViewModel
import com.cristian.a02ruedas.ui.theme.RouteViewModelFactory

private val Orange = Color(0xFFFF7A00)


/**
 * ---------------- HOME SCREEN ----------------
 * Pantalla principal donde se muestran las rutas
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onCreateRoute: () -> Unit
) {

    // Obtenemos el contexto de Android
    val context = LocalContext.current

    // Creamos el repositorio de rutas (se comunica con el backend)
    val repository = RouteRepository(
        api = NetworkModule.provideRouteApi(context)
    )

    // Creamos el ViewModel (para poder pasarle el repositorio)
    val viewModel: RouteViewModel = viewModel(
        factory = RouteViewModelFactory(repository)
    )

    val state by viewModel.state.collectAsState()


    //cargar las rutas desde el backend
    LaunchedEffect(Unit) {
        viewModel.loadRoutes()
    }

    // Scaffold es la estructura de la pantalla

    Scaffold { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Column(modifier = Modifier.padding(12.dp)) {


                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "02Ruedas",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Buscador
                    OutlinedTextField(
                        value = "",
                        onValueChange = {},
                        placeholder = { Text("Buscar rutas...") },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Botón de perfil
                    IconButton(onClick = { /* TODO: navegar a perfil */ }) {
                        Icon(Icons.Default.Person, contentDescription = "Perfil")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // crear ruta
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    //filtrado de rutas
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip("Todos")
                        FilterChip("Moto")
                        FilterChip("Bici")
                    }

                    // Botón crear ruta
                    Button(
                        onClick = onCreateRoute,
                        colors = ButtonDefaults.buttonColors(containerColor = Orange)
                    ) {
                        Text("Crear ruta", color = Color.White)
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {

                when {

                    state.isLoading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    // Si hay error
                    state.error != null -> {
                        Text(
                            text = state.error ?: "Error",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    // Si hay datos, mostramos lista
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            items(state.routes) { route ->
                                RouteFeedCard(route)
                            }
                        }
                    }
                }
            }
        }
    }
}


/**
 *  filtros (Todos, Moto, Bici)
 */
@Composable
fun FilterChip(text: String) {
    AssistChip(
        onClick = { },
        label = { Text(text) }
    )
}


/**
 * Card que representa una ruta
 */
@Composable
fun RouteFeedCard(route: RouteDto) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        shape = RoundedCornerShape(16.dp)
    ) {

        Column {

            // IMAGEN

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color.LightGray)
            ) {
                DifficultyBadge("Moderado", Modifier.align(Alignment.TopStart))
            }

            // TEXTO
            Column(modifier = Modifier.padding(12.dp)) {

                Text(
                    text = route.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(route.description)

                Spacer(modifier = Modifier.height(8.dp))

                Text("Tipo: ${route.type} · ${route.modality}")
                Text("Creador: ${route.creator.username}")

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { /* TODO: ir a detalle de ruta */ },
                    colors = ButtonDefaults.buttonColors(containerColor = Orange),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Ver ruta", color = Color.White)
                }
            }
        }
    }
}


/**
 * Etiqueta de dificultad (Moderado, Difícil, Fácil...)
 */
@Composable
fun DifficultyBadge(text: String, modifier: Modifier = Modifier) {

    Surface(
        color = Orange,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.padding(8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = Color.White,
            style = MaterialTheme.typography.labelMedium
        )
    }
}
