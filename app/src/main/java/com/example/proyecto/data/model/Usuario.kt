package com.example.proyecto.data.model

import com.google.gson.annotations.SerializedName

data class Usuario(
    @SerializedName("id")
    val id: Int,

    @SerializedName("codigo")
    val codigo: String,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("apellidos")
    val apellidos: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("rol")
    val rol: String,

    @SerializedName("carrera_id")
    val carreraId: Int,

    @SerializedName("aula_id")
    val aulaId: Int,

    @SerializedName("created_at")
    val createdAt: String? = null
)

data class LoginRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String
)

data class LoginResponse(
    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: Usuario? = null
)

data class RegistroRequest(
    @SerializedName("codigo")
    val codigo: String,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("apellidos")
    val apellidos: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("rol")
    val rol: String,

    @SerializedName("carrera_id")
    val carreraId: Int,

    @SerializedName("aula_id")
    val aulaId: Int
)