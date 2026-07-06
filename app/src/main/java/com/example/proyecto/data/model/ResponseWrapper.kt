package com.example.proyecto.data.model

import com.google.gson.annotations.SerializedName

data class ResponseWrapper<T>(
    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: T
)