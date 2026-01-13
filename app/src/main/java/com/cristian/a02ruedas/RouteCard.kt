package com.cristian.a02ruedas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cristian.a02ruedas.data.RouteDto

@Composable
fun RouteCard(route: RouteDto) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = route.title,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = route.description,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tipo: ${route.type} · ${route.modality}",
                style = MaterialTheme.typography.labelMedium
            )

            Text(
                text = "Creador: ${route.creator.username}",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
