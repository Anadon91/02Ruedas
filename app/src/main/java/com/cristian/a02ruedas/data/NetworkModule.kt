package com.cristian.a02ruedas.data

//Conectarnos al Backend, decirle a retrofit donde esta nuestro servidor


//clases necesarias
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient


/**
 * NetworkModule se encarga de crear el obj retrofit que +
 * conecta con el backend
 * configuramos:
 * - la url del backend
 * -un cliente http con un interceptor para ver las peticiones
 * -un conversor json a objetos kotlin
 */
object NetworkModule {
    //base url del backend
    //http://10.0.2.2:8080/ para el emulador android studio
    private const val BASE_URL = "http://192.168.1.136:8080/"


    //creamos un http client con un interceptor
    //el interceptor nos permite ver las peticiones que se hacen
private fun createOkHttpClient(): OkHttpClient {
        val logging = okhttp3.logging.HttpLoggingInterceptor()
        logging.setLevel(okhttp3.logging.HttpLoggingInterceptor.Level.BODY)
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }
    //creamos el obj retrofit, usa la base url, el cliente http y el conversor gson
    private fun provideRetrofit(): Retrofit{
        return Retrofit.Builder().baseUrl(BASE_URL)
            .client(createOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    //instancia de AuthApi, la interfaz que define los endpoints
    //de autenticación (login y registro)
    val authApi: AuthApi = provideRetrofit().create(AuthApi::class.java)
}