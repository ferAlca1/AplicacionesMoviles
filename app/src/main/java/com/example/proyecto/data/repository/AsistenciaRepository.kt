package com.example.proyecto.data.repository

import com.example.proyecto.data.database.AppDatabase
import com.example.proyecto.data.model.Asistencia
import com.example.proyecto.network.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AsistenciaRepository(
    private val db: AppDatabase,
    private val api: ApiService
) {

    // ✅ REGISTRAR ASISTENCIA (guardar local y subir a MySQL)
    suspend fun registrarAsistencia(asistencia: Asistencia) {
        withContext(Dispatchers.IO) {
            // 1. Guardar en SQLite (local)
            val id = db.insertar(asistencia)

            // 2. Intentar subir a MySQL (servidor)
            try {
                val response = api.registrarAsistencia(asistencia).execute()

                // ✅ LOG para ver qué pasa
                println("📤 Subiendo asistencia a MySQL...")
                println("📥 Código respuesta: ${response.code()}")
                println("📥 Mensaje: ${response.message()}")

                if (response.isSuccessful) {
                    // ✅ Si subió bien, marcar como sincronizado en SQLite
                    db.marcarSincronizado(id.toInt())
                    println("✅ Asistencia sincronizada con MySQL")
                } else {
                    val errorBody = response.errorBody()?.string()
                    println("❌ Error al subir: $errorBody")
                }
            } catch (e: Exception) {
                // ❌ Sin conexión, queda pendiente en SQLite
                println("❌ Error de conexión: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    // ✅ OBTENER HISTORIAL (desde SQLite local)
    suspend fun obtenerHistorial(usuarioId: Int): List<Asistencia> {
        return withContext(Dispatchers.IO) {
            db.obtenerHistorial(usuarioId)
        }
    }

    // ✅ SINCRONIZAR PENDIENTES (cuando vuelve internet)
    suspend fun sincronizarPendientes() {
        withContext(Dispatchers.IO) {
            val pendientes = db.obtenerPendientes()

            if (pendientes.isEmpty()) {
                println("ℹ️ No hay asistencias pendientes")
                return@withContext
            }

            println("📤 Sincronizando ${pendientes.size} asistencias pendientes...")

            for (asistencia in pendientes) {
                try {
                    val response = api.registrarAsistencia(asistencia).execute()

                    if (response.isSuccessful) {
                        db.marcarSincronizado(asistencia.id)
                        println("✅ Asistencia ${asistencia.id} sincronizada")
                    } else {
                        println("❌ Error al sincronizar ${asistencia.id}: ${response.code()}")
                    }
                } catch (e: Exception) {
                    println("❌ Error de conexión: ${e.message}")
                }
            }
        }
    }
}