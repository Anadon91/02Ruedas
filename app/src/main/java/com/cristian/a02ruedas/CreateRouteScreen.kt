package com.cristian.a02ruedas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.data.RouteRepository

private val Orange = Color(0xFFFF7A00)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRouteScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    // repositorio
    val repository = RouteRepository(
        api = NetworkModule.provideRouteApi(context)
    )

    // ViewModel
    val viewModel: CreateRouteViewModel = viewModel(
        factory = CreateRouteViewModelFactory(repository)
    )

    val state by viewModel.state.collectAsState()

    // datos del formulario
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    // tipo: BICI o MOTO
    var type by remember { mutableStateOf("BICI") }

    // modalidad
    var modality by remember { mutableStateOf("Carretera") }

    // dificultad
    var difficulty by remember { mutableStateOf("MODERADO") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear nueva ruta") },
                navigationIcon = {
                   IconButton(onClick = onBack) {
                       Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                       )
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

            // TÍTULO
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título de la ruta") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // DESCRIPCIÓN
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // -------- TIPO --------
            Text("Tipo de ruta")

            Spacer(modifier = Modifier.height(8.dp))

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

            Spacer(modifier = Modifier.height(20.dp))

            // -------- MODALIDAD --------
            Text("Modalidad")

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                FilterTypeButton(
                    text = "Carretera",
                    selected = modality == "Carretera",
                    onClick = { modality = "Carretera" }
                )

                FilterTypeButton(
                    text = "Enduro",
                    selected = modality == "Enduro",
                    onClick = { modality = "Enduro" }
                )

                FilterTypeButton(
                    text = "Trail",
                    selected = modality == "Trail",
                    onClick = { modality = "Trail" }
                )
            }
                Spacer(modifier = Modifier.height(20.dp))

                Text("Dificultad")

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    FilterTypeButton(
                        text = "Fácil",
                        selected = difficulty == "FACIL",
                        onClick = { difficulty = "FACIL" }
                    )

                    FilterTypeButton(
                        text = "Moderado",
                        selected = difficulty == "MODERADO",
                        onClick = { difficulty = "MODERADO" }
                    )

                    FilterTypeButton(
                        text = "Difícil",
                        selected = difficulty == "DIFICIL",
                        onClick = { difficulty = "DIFICIL" }
                    )
                }




            Spacer(modifier = Modifier.height(30.dp))

            // -------- CREAR RUTA --------
            Button(
                onClick = {
                    viewModel.createRoute(
                        title = title,
                        description = description,
                        type = type,
                        modality = modality,
                        difficulty = difficulty
                    ) {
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
