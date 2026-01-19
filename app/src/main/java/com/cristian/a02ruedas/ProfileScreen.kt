package com.cristian.a02ruedas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.data.UserRepository

private val Orange = Color(0xFFFF7A00)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onBack: () -> Unit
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

    // para confirmar borrado de ruta
    var routeToDelete by remember { mutableStateOf<Long?>(null) }

    // para confirmar borrado de cuenta
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    // al entrar en la pantalla pedimos el perfil (y las rutas)
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    // ---------- DIALOG BORRAR RUTA ----------
    if (routeToDelete != null) {
        AlertDialog(
            onDismissRequest = { routeToDelete = null },
            title = { Text("Borrar ruta") },
            text = { Text("¿Seguro que quieres borrar esta ruta?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteRoute(routeToDelete!!)
                        routeToDelete = null
                    }
                ) {
                    Text("Borrar", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { routeToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // ---------- BORRAR CUENTA ----------
    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Eliminar cuenta") },
            text = { Text("Esta acción borrará tu cuenta y todas tus rutas. ¿Seguro?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteMyAccount {
                            onLogout()
                        }
                        showDeleteAccountDialog = false
                    }
                ) {
                    Text("Eliminar", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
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

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // -------- DATOS DEL USUARIO --------
                        item {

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
                                    Text("Bici / Moto (pendiente)")
                                }
                            }

                            Spacer(modifier = Modifier.height(30.dp))

                            Text(
                                text = "Mis rutas",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        // -------- LISTA DE RUTAS --------
                        if (state.routes.isEmpty()) {

                            item {
                                Text("Todavía no has creado ninguna ruta")
                                Spacer(modifier = Modifier.height(30.dp))
                            }

                        } else {

                            items(state.routes) { route ->

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {

                                            Text(
                                                text = route.title,
                                                style = MaterialTheme.typography.titleSmall
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = route.description,
                                                maxLines = 2
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = "Tipo: ${route.type} · ${route.modality}",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }

                                        // BOTÓN BORRAR RUTA
                                        IconButton(
                                            onClick = {
                                                routeToDelete = route.id
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Borrar ruta",
                                                tint = Color.Red
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // -------- BOTONES --------
                        item {

                            Spacer(modifier = Modifier.height(30.dp))

                            Button(
                                onClick = onLogout,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Orange)
                            ) {
                                Text("Cerrar sesión", color = Color.White)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { showDeleteAccountDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                            ) {
                                Text("Darse de baja", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
