package com.example.proyecto.data.model

import com.google.gson.annotations.SerializedName

data class AsistenciaCompleta(
    @SerializedName("id")
    val id: Int,

    @SerializedName("usuario_id")
    val usuarioId: Int,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("apellidos")
    val apellidos: String,

    @SerializedName("codigo")
    val codigo: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("carrera_nombre")
    val carreraNombre: String?,

    @SerializedName("aula_codigo")
    val aulaCodigo: String?,

    @SerializedName("sede_nombre")
    val sedeNombre: String,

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