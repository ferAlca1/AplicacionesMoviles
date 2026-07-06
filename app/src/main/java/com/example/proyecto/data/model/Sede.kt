package com.example.proyecto.data.model

import com.google.gson.annotations.SerializedName

data class Sede(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("latitud")
    val latitud: Double,

    @SerializedName("longitud")
    val longitud: Double,

    @SerializedName("radio_permitido")
    val radioPermitido: Int = 80
)