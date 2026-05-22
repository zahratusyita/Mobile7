package com.example.pem5.model

// Data yang dikirim ke server saat login
data class LoginRequest(
    val email: String,
    val password: String
)