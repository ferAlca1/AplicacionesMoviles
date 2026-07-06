package com.example.proyecto.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.R
import com.example.proyecto.data.model.Asistencia
import com.example.proyecto.databinding.ItemAsistenciaBinding

class AsistenciaAdapter : RecyclerView.Adapter<AsistenciaAdapter.ViewHolder>() {

    private var lista = emptyList<Asistencia>()

    fun submitList(nuevaLista: List<Asistencia>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAsistenciaBinding.inflate(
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

    class ViewHolder(private val binding: ItemAsistenciaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(asistencia: Asistencia) {
            binding.tvFecha.text = asistencia.fecha
            binding.tvHora.text = asistencia.hora
            binding.tvTipo.text = asistencia.tipo.uppercase()

            // Cambiar color según tipo
            val color = if (asistencia.tipo == "entrada") {
                android.R.color.holo_green_light
            } else {
                android.R.color.holo_red_light
            }
            binding.tvTipo.setBackgroundColor(binding.root.context.getColor(color))

            // Estado de sincronización
            binding.tvEstado.text = if (asistencia.sincronizado) "" else ""
        }
    }
}