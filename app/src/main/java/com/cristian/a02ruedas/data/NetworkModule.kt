package com.cristian.a02ruedas.data

import android.content.Context
import okhttp3.Interceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object NetworkModule {

    // IP de tu PC donde corre Spring Boot
    private const val BASE_URL = "http://192.168.1.136:8080/"

    // Cliente HTTP con logs (para ver peticiones en Logcat)
    private fun createOkHttpClient(context: Context): OkHttpClient {

        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)

        // interceptor que añade el token a cada request
        val authInterceptor = Interceptor { chain ->

            val tokenStorage = TokenStorage(context)
            val token = tokenStorage.getAccessToken()

            val request = if (token != null) {
                chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $token")
                    .build()
            } else {
                chain.request()
            }

            chain.proceed(request)
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor) // primero el token
            .addInterceptor(logging)         // luego logs
            .build()
    }


    // Retrofit
    private fun provideRetrofit(context: Context): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(createOkHttpClient(context))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // APIs
    fun provideAuthApi(context: Context): AuthApi {
        return provideRetrofit(context).create(AuthApi::class.java)
    }

    fun provideRouteApi(context: Context): RouteApi {
        return provideRetrofit(context).create(RouteApi::class.java)
    }

    fun provideUserApi(context: Context): UserApi {
        return provideRetrofit(context).create(UserApi::class.java)
    }

    fun provideCommentApi(context: Context): CommentApi {
        return provideRetrofit(context).create(CommentApi::class.java)
    }


}