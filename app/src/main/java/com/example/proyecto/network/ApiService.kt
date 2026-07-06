package com.example.proyecto.network

import com.example.proyecto.data.model.*
import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    // ============= AUTENTICACIÓN =============
    @POST("api/login")
    fun login(@Body loginRequest: LoginRequest): Call<LoginResponse>

    @POST("api/registro")
    fun registrar(@Body registroRequest: RegistroRequest): Call<LoginResponse>

    // ============= USUARIOS =============
    @GET("api/usuarios")
    fun obtenerUsuarios(): Call<List<Usuario>>

    @GET("api/usuarios/{id}")
    fun obtenerUsuario(@Path("id") id: Int): Call<Usuario>

    @GET("api/usuarios/aula/{aulaId}")
    fun obtenerUsuariosPorAula(@Path("aulaId") aulaId: Int): Call<List<Usuario>>

    // ============= CARRERAS Y AULAS =============
    @GET("api/carreras")
    fun obtenerCarreras(): Call<ResponseWrapper<List<Carrera>>>

    @GET("api/aulas")
    fun obtenerAulas(): Call<ResponseWrapper<List<Aula>>>

    // ============= ASISTENCIAS =============
    @POST("api/asistencia")
    fun registrarAsistencia(@Body asistencia: Asistencia): Call<Void>

    @GET("api/asistencia/historial/{usuarioId}")
    fun obtenerHistorial(@Path("usuarioId") usuarioId: Int): Call<List<Asistencia>>

    @GET("api/asistencia/aula/{aulaId}/fecha/{fecha}")
    fun obtenerAsistenciasPorAulaYFecha(
        @Path("aulaId") aulaId: Int,
        @Path("fecha") fecha: String
    ): Call<List<AsistenciaConUsuario>>

    //  NUEVOS ENDPOINTS PARA DOCENTES - CORREGIDO CON ResponseWrapper
    @GET("api/asistencia/todas")
    fun obtenerTodasAsistencias(): Call<ResponseWrapper<List<AsistenciaCompleta>>>  //  CAMBIADO

    @GET("api/asistencia/fecha/{fecha}")
    fun obtenerAsistenciasPorFecha(@Path("fecha") fecha: String): Call<ResponseWrapper<List<AsistenciaCompleta>>>  //  CAMBIADO

    @GET("api/asistencia/pendientes")
    fun obtenerPendientes(): Call<List<Asistencia>>

    @PUT("api/asistencia/sincronizar/{id}")
    fun sincronizarAsistencia(@Path("id") id: Int): Call<Void>

    // ============= SEDES =============
    @GET("api/sedes")
    fun obtenerSedes(): Call<List<Sede>>
}