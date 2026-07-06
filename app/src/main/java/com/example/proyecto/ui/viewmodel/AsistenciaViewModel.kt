package com.example.proyecto.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.data.model.Asistencia
import com.example.proyecto.data.repository.AsistenciaRepository
import com.example.proyecto.utils.Constants  //  IMPORTAR CORRECTAMENTE
import kotlinx.coroutines.launch

class AsistenciaViewModel(private val repository: AsistenciaRepository) : ViewModel() {

    private val _historial = MutableLiveData<List<Asistencia>>()
    val historial: LiveData<List<Asistencia>> = _historial

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> = _mensaje

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    fun registrarAsistencia(asistencia: Asistencia) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                repository.registrarAsistencia(asistencia)
                _mensaje.value = " Asistencia registrada correctamente"
            } catch (e: Exception) {
                _mensaje.value = " Error: ${e.message}"
            }
            _cargando.value = false
        }
    }

    fun cargarHistorial(usuarioId: Int) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                val lista = repository.obtenerHistorial(usuarioId)
                _historial.value = lista
                if (lista.isEmpty()) {
                    _mensaje.value = " No hay asistencias registradas"
                }
            } catch (e: Exception) {
                _mensaje.value = " Error al cargar historial: ${e.message}"
            }
            _cargando.value = false
        }
    }

    fun sincronizarPendientes() {
        viewModelScope.launch {
            try {
                repository.sincronizarPendientes()
                _mensaje.value = " Datos sincronizados correctamente"
                // Recargar historial
                cargarHistorial(Constants.USUARIO_ID)  //  AHORA FUNCIONA
            } catch (e: Exception) {
                _mensaje.value = " Error al sincronizar: ${e.message}"
            }
        }
    }
}