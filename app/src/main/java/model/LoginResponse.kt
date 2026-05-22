package com.example.pem5.model
// Pembungkus seluruh response dari server saat login
data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: LoginData?    // null jika login gagal
)

// Isi dari field "data" pada response login
data class LoginData(
    val token: String,      // disimpan untuk request berikutnya
    val user: UserData
)

// Data user dari server
data class UserData(
    val id: Int,
    val name: String,
    val email: String
)