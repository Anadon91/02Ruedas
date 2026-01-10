package com.cristian.a02ruedas.data

import android.R

//define los datos que se envían y reciben del backend
//para las llamadas de autenticación
data class LoginRequest(
    val email: String,      //datos enviados al backend para login
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,   //registro de usuario en el backend, datos enviados
    val username: String
)

data class AuthResponse(
    val token: String
)
