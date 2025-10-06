package com.cristian.a02ruedas.data
//define los endpoints de registro y login
//utiliza Retrofit para realizar las
//llamadas HTTP
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

//interfaz para las llamadas de autenticación
interface AuthApi{

    //endpoint de login
    //@POST indica que es una llamada POST
    //"api/v1/auth/login" ruta del endpoint
    //@Body body: enviamos el cuerpo de la petición
    //Response<AuthResponse> respuesta del servidor
    @POST("api/v1/auth/login")
    suspend fun  login(@Body body: LoginRequest): Response<AuthResponse>

    //endpoint de registro
    //funciona igual que el login, enviamos RegisterRequest y recibimos AuthResponse
    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>
}
