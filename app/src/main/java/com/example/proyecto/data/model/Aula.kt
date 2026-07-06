package com.example.proyecto.data.model

import com.google.gson.annotations.SerializedName

data class Aula(
    @SerializedName("id")
    val id: Int,

    @SerializedName("codigo")
    val codigo: String,

    @SerializedName("descripcion")
    val descripcion: String? = null
)