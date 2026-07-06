package com.example.proyecto.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.R
import com.example.proyecto.data.model.AsistenciaCompleta
import com.example.proyecto.databinding.ItemAsistenciaDocenteCompletaBinding

class AsistenciaDocenteCompletaAdapter : RecyclerView.Adapter<AsistenciaDocenteCompletaAdapter.ViewHolder>() {

    private var lista = emptyList<AsistenciaCompleta>()

    fun submitList(nuevaLista: List<AsistenciaCompleta>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAsistenciaDocenteCompletaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = lista[position]
        holder.bind(item)
    }

    override fun getItemCount(): Int = lista.size

    class ViewHolder(private val binding: ItemAsistenciaDocenteCompletaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(asistencia: AsistenciaCompleta) {
            // Nombre completo del alumno
            val nombreCompleto = "${asistencia.nombre} ${asistencia.apellidos}"
            binding.tvNombre.text = nombreCompleto

            // Código del alumno
            binding.tvCodigo.text = "${asistencia.codigo}"

            // Carrera
            binding.tvCarrera.text = asistencia.carreraNombre ?: "Sin carrera"

            // Aula
            binding.tvAula.text = asistencia.aulaCodigo ?: "Sin aula"

            // Sede
            binding.tvSede.text = "${asistencia.sedeNombre}"

            // Hora
            binding.tvHora.text = asistencia.hora

            // Tipo de asistencia (Entrada/Salida)
            binding.tvTipo.text = asistencia.tipo.uppercase()
            val color = if (asistencia.tipo.lowercase() == "entrada") {
                android.R.color.holo_green_light
            } else {
                android.R.color.holo_red_light
            }
            binding.tvTipo.setBackgroundColor(binding.root.context.getColor(color))

            // Ubicación
            val ubicacion = "Lat: ${String.format("%.6f", asistencia.latitud)}, Lon: ${String.format("%.6f", asistencia.longitud)}"
            binding.tvUbicacion.text = ubicacion
        }
    }
}