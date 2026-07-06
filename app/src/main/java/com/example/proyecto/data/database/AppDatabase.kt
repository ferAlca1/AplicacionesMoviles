package com.example.proyecto.data.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.proyecto.data.model.Asistencia

class AppDatabase(context: Context) : SQLiteOpenHelper(
    context,
    "geotask_db",
    null,
    1
) {
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = AppDatabase(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS asistencias (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                usuarioId INTEGER,
                sedeId INTEGER,
                fecha TEXT,
                hora TEXT,
                latitud REAL,
                longitud REAL,
                foto TEXT,
                sincronizado INTEGER DEFAULT 0,
                tipo TEXT
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS asistencias")
        onCreate(db)
    }

    fun insertar(asistencia: Asistencia): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("usuarioId", asistencia.usuarioId)
            put("sedeId", asistencia.sedeId)
            put("fecha", asistencia.fecha)
            put("hora", asistencia.hora)
            put("latitud", asistencia.latitud)
            put("longitud", asistencia.longitud)
            put("foto", asistencia.foto)
            put("sincronizado", if (asistencia.sincronizado) 1 else 0)
            put("tipo", asistencia.tipo)
        }
        return db.insert("asistencias", null, values)
    }

    fun obtenerHistorial(usuarioId: Int): List<Asistencia> {
        val db = readableDatabase
        val cursor = db.query(
            "asistencias",
            null,
            "usuarioId = ?",
            arrayOf(usuarioId.toString()),
            null,
            null,
            "fecha DESC, hora DESC"
        )
        val lista = mutableListOf<Asistencia>()
        while (cursor.moveToNext()) {
            lista.add(
                Asistencia(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    usuarioId = cursor.getInt(cursor.getColumnIndexOrThrow("usuarioId")),
                    sedeId = cursor.getInt(cursor.getColumnIndexOrThrow("sedeId")),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha")),
                    hora = cursor.getString(cursor.getColumnIndexOrThrow("hora")),
                    latitud = cursor.getDouble(cursor.getColumnIndexOrThrow("latitud")),
                    longitud = cursor.getDouble(cursor.getColumnIndexOrThrow("longitud")),
                    foto = cursor.getString(cursor.getColumnIndexOrThrow("foto")),
                    sincronizado = cursor.getInt(cursor.getColumnIndexOrThrow("sincronizado")) == 1,
                    tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"))
                )
            )
        }
        cursor.close()
        return lista
    }

    fun obtenerPendientes(): List<Asistencia> {
        val db = readableDatabase
        val cursor = db.query(
            "asistencias",
            null,
            "sincronizado = 0",
            null,
            null,
            null,
            null
        )
        val lista = mutableListOf<Asistencia>()
        while (cursor.moveToNext()) {
            lista.add(
                Asistencia(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    usuarioId = cursor.getInt(cursor.getColumnIndexOrThrow("usuarioId")),
                    sedeId = cursor.getInt(cursor.getColumnIndexOrThrow("sedeId")),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha")),
                    hora = cursor.getString(cursor.getColumnIndexOrThrow("hora")),
                    latitud = cursor.getDouble(cursor.getColumnIndexOrThrow("latitud")),
                    longitud = cursor.getDouble(cursor.getColumnIndexOrThrow("longitud")),
                    foto = cursor.getString(cursor.getColumnIndexOrThrow("foto")),
                    sincronizado = false,
                    tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"))
                )
            )
        }
        cursor.close()
        return lista
    }

    fun marcarSincronizado(id: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("sincronizado", 1)
        }
        db.update("asistencias", values, "id = ?", arrayOf(id.toString()))
    }
}