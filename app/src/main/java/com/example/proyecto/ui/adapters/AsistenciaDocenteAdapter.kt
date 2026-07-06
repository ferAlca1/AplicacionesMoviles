package com.example.proyecto.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.R
import com.example.proyecto.data.model.AsistenciaConUsuario
import com.example.proyecto.databinding.ItemAsistenciaDocenteBinding

class AsistenciaDocenteAdapter : RecyclerView.Adapter<AsistenciaDocenteAdapter.ViewHolder>() {

    private var lista = emptyList<AsistenciaConUsuario>()

    fun submitList(nuevaLista: List<AsistenciaConUsuario>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAsistenciaDocenteBinding.inflate(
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

    class ViewHolder(private val binding: ItemAsistenciaDocenteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(asistencia: AsistenciaConUsuario) {
            // Mostrar nombre completo del estudiante
            val nombreCompleto = "${asistencia.usuarioNombre} ${asistencia.usuarioApellidos}"
            binding.tvNombre.text = nombreCompleto

            // Mostrar tipo de asistencia (Entrada/Salida)
            binding.tvTipo.text = asistencia.tipo.uppercase()

            // Cambiar color según tipo
            val color = if (asistencia.tipo.lowercase() == "entrada") {
                android.R.color.holo_green_light
            } else {
                android.R.color.holo_red_light
            }
            binding.tvTipo.setBackgroundColor(binding.root.context.getColor(color))

            // Mostrar hora
            binding.tvHora.text = asistencia.hora

            // Mostrar ubicación
            val ubicacion = "Lat: ${String.format("%.6f", asistencia.latitud)}, Lon: ${String.format("%.6f", asistencia.longitud)}"
            binding.tvUbicacion.text = ubicacion
        }
    }
}