package com.example.pem5.network

import com.example.pem5.model.LoginRequest
import com.example.pem5.model.LoginResponse
import com.example.pem5.model.PasienResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {

    // Endpoint login → POST https://api.pahrul.my.id/api/login
    // Kirim email & password, terima token + data user
    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Endpoint data pasien → GET https://api.pahrul.my.id/api/pasien
    // Wajib kirim token lewat header: Authorization: Bearer {token}
    @GET("pasien")
    suspend fun getPasien(
        @Header("Authorization") token: String
    ): Response<PasienResponse>
}