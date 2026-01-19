package com.cristian.a02ruedas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cristian.a02ruedas.data.CommentRepository
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.data.RouteRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailScreen(
    routeId: Long,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val routeRepo = RouteRepository(
        NetworkModule.provideRouteApi(context)
    )

    val commentRepo = CommentRepository(
        NetworkModule.provideCommentApi(context)
    )

    val viewModel: RouteDetailViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return RouteDetailViewModel(routeRepo, commentRepo) as T
            }
        }
    )

    val state by viewModel.state.collectAsState()
    var commentText by remember { mutableStateOf("") }

    LaunchedEffect(routeId) {
        viewModel.load(routeId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ruta") },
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

        when {

            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = state.error ?: "Error")
                }
            }

            else -> {

                val route = state.route

                if (route == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                    return@Scaffold
                }

                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(Color.LightGray)
                    ) {
                        DifficultyBadge(
                            text = route.difficulty,
                            modifier = Modifier.align(Alignment.TopStart)
                        )
                    }

                    Column(modifier = Modifier.padding(12.dp)) {

                        Text(
                            text = route.title,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(text = route.description)

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = "Tipo: ${route.type} · ${route.modality}")
                        Text(text = "Creador: ${route.creator.username}")

                        Divider(modifier = Modifier.padding(vertical = 10.dp))

                        Text(
                            text = "Comentarios",
                            style = MaterialTheme.typography.titleMedium
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f)
                        ) {
                            items(state.comments) { comment ->
                                Text("• ${comment.user.username}: ${comment.text}")
                            }
                        }

                        Row {

                            OutlinedTextField(
                                value = commentText,
                                onValueChange = { commentText = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Escribe un comentario...") }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    if (commentText.isNotBlank()) {
                                        viewModel.sendComment(routeId, commentText)
                                        commentText = ""
                                    }
                                }
                            ) {
                                Text("Enviar")
                            }
                        }
                    }
                }
            }
        }
    }
}
