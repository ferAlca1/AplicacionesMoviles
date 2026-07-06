package com.example.proyecto.data.model

import com.google.gson.annotations.SerializedName

data class Carrera(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nombre")
    val nombre: String
)