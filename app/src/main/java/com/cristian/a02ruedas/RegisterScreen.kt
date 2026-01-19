package com.cristian.a02ruedas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.cristian.a02ruedas.data.AuthRepository
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.data.TokenStorage


@Composable
fun RegisterScreen(
    onGoToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
)
{

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var preference by remember { mutableStateOf("Moto") }


    val context = LocalContext.current

    val authRepository = AuthRepository(
        api = NetworkModule.provideAuthApi(context),
        tokenStorage = TokenStorage(context)
    )


    val viewModel: RegisterViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = RegisterViewModelFactory(authRepository)
    )

    val state by viewModel.state.collectAsState()

    // Colores principales (como tu diseño)
    val orange = Color(0xFFFF6A00)
    val lightBackground = Color(0xFFFFF7F0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(lightBackground),
        contentAlignment = Alignment.TopCenter
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp)
        ) {

            // ---------- LOGO ----------
            Image(
                painter = painterResource(id = R.drawable.logo_02ruedas),
                contentDescription = "Logo 02Ruedas",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "02Ruedas",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Encuentra compañeros para rutas en moto o bici",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ---------- TARJETA DEL FORMULARIO ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {

                TextButton(
                    onClick = onGoToLogin,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("¿Ya tienes cuenta? Inicia sesión", color = orange)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Preferencia")

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PreferenceButton("Moto", preference, orange) { preference = "Moto" }
                    PreferenceButton("Bici", preference, orange) { preference = "Bici" }
                    PreferenceButton("Ambos", preference, orange) { preference = "Ambos" }
                }

                Spacer(modifier = Modifier.height(20.dp))
                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage!!,
                        color = Color.Red,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Button(
                    onClick = {
                        viewModel.register(
                            name = name,
                            email = email,
                            password = password,
                            onSuccess = onRegisterSuccess
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = orange)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Crear cuenta", color = Color.White)
                    }

                }
            }
        }
    }
}


@Composable
private fun PreferenceButton(
    text: String,
    selected: String,
    orange: Color,
    onClick: () -> Unit
) {

    val isSelected = text == selected

    OutlinedButton(
        onClick = onClick,
        colors = if (isSelected)
            ButtonDefaults.outlinedButtonColors(containerColor = orange)
        else
            ButtonDefaults.outlinedButtonColors()
    ) {
        Text(
            text,
            color = if (isSelected) Color.White else Color.Black
        )
    }
}
