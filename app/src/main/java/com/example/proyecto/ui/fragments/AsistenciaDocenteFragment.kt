package com.example.proyecto.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.R
import com.example.proyecto.data.model.AsistenciaCompleta
import com.example.proyecto.data.model.ResponseWrapper
import com.example.proyecto.network.RetrofitClient
import com.example.proyecto.ui.adapters.AsistenciaDocenteCompletaAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AsistenciaDocenteFragment : Fragment() {

    private lateinit var adapter: AsistenciaDocenteCompletaAdapter
    private lateinit var tvMensaje: TextView
    private lateinit var tvTotal: TextView
    private lateinit var btnCargar: Button
    private var listaAsistencias = emptyList<AsistenciaCompleta>()
    private var usuarioId: Int = 0

    companion object {
        fun newInstance(usuarioId: Int): AsistenciaDocenteFragment {
            val fragment = AsistenciaDocenteFragment()
            val args = Bundle()
            args.putInt("usuario_id", usuarioId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            usuarioId = it.getInt("usuario_id", 0)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_asistencia_docente, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvMensaje = view.findViewById(R.id.tvMensaje)
        tvTotal = view.findViewById(R.id.tvTotal)
        btnCargar = view.findViewById(R.id.btnCargarAsistencias)

        // Configurar RecyclerView
        val rvAsistencias = view.findViewById<RecyclerView>(R.id.rvAsistencias)
        rvAsistencias.layoutManager = LinearLayoutManager(requireContext())
        adapter = AsistenciaDocenteCompletaAdapter()
        rvAsistencias.adapter = adapter

        btnCargar.setOnClickListener {
            cargarAsistencias()
        }

        // Cargar asistencias al iniciar
        cargarAsistencias()
    }

    private fun cargarAsistencias() {
        tvMensaje.text = "Cargando asistencias..."
        tvTotal.text = ""

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.instance
                    .obtenerTodasAsistencias()
                    .execute()

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        //  Extraer la lista de "data"
                        val wrapper: ResponseWrapper<List<AsistenciaCompleta>> = response.body()!!
                        listaAsistencias = wrapper.data  //  Ahora sí obtenemos la lista
                        adapter.submitList(listaAsistencias)

                        if (listaAsistencias.isEmpty()) {
                            tvMensaje.text = " No hay asistencias registradas"
                            tvTotal.text = "Total: 0 registros"
                        } else {
                            tvMensaje.text = " Asistencias cargadas correctamente"
                            tvTotal.text = "Total: ${listaAsistencias.size} registros"
                        }
                    } else {
                        tvMensaje.text = " Error al cargar asistencias"
                        Toast.makeText(requireContext(), "Error al cargar asistencias", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    tvMensaje.text = " Error de conexión: ${e.message}"
                    Toast.makeText(requireContext(), "Error de conexión: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}