package com.example.proyecto.data.model

import com.google.gson.annotations.SerializedName

data class AsistenciaConUsuario(
    @SerializedName("id")
    val id: Int,

    @SerializedName("usuario_id")
    val usuarioId: Int,

    @SerializedName("nombre")
    val usuarioNombre: String,

    @SerializedName("apellidos")
    val usuarioApellidos: String,

    @SerializedName("fecha")
    val fecha: String,

    @SerializedName("hora")
    val hora: String,

    @SerializedName("tipo")
    val tipo: String,

    @SerializedName("latitud")
    val latitud: Double,

    @SerializedName("longitud")
    val longitud: Double
)