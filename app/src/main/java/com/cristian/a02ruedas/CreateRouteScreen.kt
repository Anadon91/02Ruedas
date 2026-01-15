package com.cristian.a02ruedas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.data.RouteRepository



private val Orange = Color(0xFFFF7A00)


// Pantalla para crear una nueva ruta
@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun CreateRouteScreen(
    onBack: () -> Unit   // para volver a la pantalla anterior
) {
    val context = LocalContext.current

// creamos el repositorio
    val repository = RouteRepository(
        api = NetworkModule.provideRouteApi(context)
    )
    var modality by remember { mutableStateOf("Montaña") }

// creamos el ViewModel
    val viewModel: CreateRouteViewModel = viewModel(
        factory = CreateRouteViewModelFactory(repository)
    )

// estado del ViewModel
    val state by viewModel.state.collectAsState()

    // variables donde guardamos lo que escribe el usuario
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    // por defecto ponemos BICI
    var type by remember { mutableStateOf("BICI") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear nueva ruta") },
                navigationIcon = {
                    // botón para volver atrás
                    TextButton(onClick = onBack) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            // título
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título de la ruta") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            //descripción
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // elegir tipo
            Text("Tipo de ruta")

            Spacer(modifier = Modifier.height(8.dp))

            // botones para elegir si es de bici o moto
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                FilterTypeButton(
                    text = "Bici",
                    selected = type == "BICI",
                    onClick = { type = "BICI" }
                )

                FilterTypeButton(
                    text = "Moto",
                    selected = type == "MOTO",
                    onClick = { type = "MOTO" }
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // botón para crear la ruta
            Button(
                onClick = {
                    viewModel.createRoute(
                        title = title,
                        description = description,
                        type = type,
                        modality = modality){
                        onBack()
                    }

                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Orange)
            ) {
                Text("Crear ruta", color = Color.White)
            }
        }
    }
}



@Composable
fun FilterTypeButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    OutlinedButton(
        onClick = onClick,
        colors = if (selected) {
            ButtonDefaults.outlinedButtonColors(containerColor = Orange)
        } else {
            ButtonDefaults.outlinedButtonColors()
        }
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else Color.Black
        )
    }
}
