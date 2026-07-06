package com.example.proyecto.data.model

import com.google.gson.annotations.SerializedName

data class Asistencia(
    val id: Int = 0,

    @SerializedName("usuario_id")
    val usuarioId: Int,

    @SerializedName("sede_id")
    val sedeId: Int,

    @SerializedName("fecha")
    val fecha: String,

    @SerializedName("hora")
    val hora: String,

    @SerializedName("latitud")
    val latitud: Double,

    @SerializedName("longitud")
    val longitud: Double,

    @SerializedName("foto")
    val foto: String? = null,

    @SerializedName("sincronizado")
    val sincronizado: Boolean = false,

    @SerializedName("tipo")
    val tipo: String = "entrada"
)