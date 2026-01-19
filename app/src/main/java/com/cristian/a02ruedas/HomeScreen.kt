package com.cristian.a02ruedas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    onCreateRoute: () -> Unit,
    onGoToProfile: () -> Unit,
    onRouteClick: (Long) -> Unit
) {

    val context = LocalContext.current

    val repository = RouteRepository(
        api = NetworkModule.provideRouteApi(context)
    )

    val viewModel: RouteViewModel = viewModel(
        factory = RouteViewModelFactory(repository)
    )

    val state by viewModel.state.collectAsState()

    // cargar rutas
    LaunchedEffect(Unit) {
        viewModel.loadRoutes()
    }

    // ---------- FILTRO ----------
    var selectedFilter by remember { mutableStateOf("Todos") }

    //Buscador
    var searchQuery by remember { mutableStateOf("") }


    Scaffold { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Column(modifier = Modifier.padding(12.dp)) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Text(
                        text = "02Ruedas",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {searchQuery = it},
                        placeholder = { Text("Buscar rutas...") },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(onClick = onGoToProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Perfil")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    // ----------- CHIPS FILTRO -----------
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        FilterChip(
                            text = "Todos",
                            selected = selectedFilter == "Todos",
                            onClick = { selectedFilter = "Todos" }
                        )

                        FilterChip(
                            text = "Moto",
                            selected = selectedFilter == "Moto",
                            onClick = { selectedFilter = "Moto" }
                        )

                        FilterChip(
                            text = "Bici",
                            selected = selectedFilter == "Bici",
                            onClick = { selectedFilter = "Bici" }
                        )
                    }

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

                    state.error != null -> {
                        Text(
                            text = state.error ?: "Error",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    else -> {

                        // ----------- RUTAS FILTRADAS -----------
                        val filteredRoutes = state.routes
                            .filter { route ->

                                // filtro por tipo
                                val matchesType = when (selectedFilter) {
                                    "Moto" -> route.type.equals("moto", true)
                                    "Bici" -> route.type.equals("bici", true) || route.type.equals("bike", true)
                                    else -> true
                                }

                                // filtro por texto
                                val matchesSearch =
                                    route.title.contains(searchQuery, ignoreCase = true) ||
                                            route.description.contains(searchQuery, ignoreCase = true)

                                matchesType && matchesSearch
                            }


                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            items(filteredRoutes) { route ->
                                RouteFeedCard(route= route, onClick = {
                                    onRouteClick(route.id)
                                })
                            }
                        }
                    }
                }
            }
        }
    }

}

/**
 *  Chip de filtro
 */
@Composable
fun FilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { Text(text) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (selected) Orange else Color(0xFFE0E0E0),
            labelColor = if (selected) Color.White else Color.Black
        )
    )
}

/**
 * Card que representa una ruta
 */
@Composable
fun RouteFeedCard(route: RouteDto, onClick: () -> Unit) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        shape = RoundedCornerShape(16.dp)
    ) {

        Column {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color.LightGray)
            ) {
                DifficultyBadge(route.difficulty, modifier = Modifier.align(Alignment.TopStart))
            }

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
                    onClick = onClick ,
                    colors = ButtonDefaults.buttonColors(containerColor = Orange),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Ver ruta", color = Color.White)
                }
            }
        }
    }
}


// Etiqueta de dificultad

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
