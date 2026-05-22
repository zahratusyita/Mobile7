package com.example.pem5.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Base URL API — wajib diakhiri dengan "/"
    private const val BASE_URL = "https://api.pahrul.my.id/api/"

    // Logging untuk debug: tampilkan request & response di Logcat
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    // Instance Retrofit dibuat sekali (lazy) dan dipakai di seluruh aplikasi
    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()) // otomatis konversi JSON <-> Kotlin
            .build()
            .create(ApiService::class.java)
    }
}