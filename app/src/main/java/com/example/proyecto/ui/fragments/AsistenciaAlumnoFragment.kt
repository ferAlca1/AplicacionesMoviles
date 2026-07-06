package com.example.proyecto.ui.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.R
import com.example.proyecto.data.database.AppDatabase
import com.example.proyecto.data.model.Asistencia
import com.example.proyecto.data.repository.AsistenciaRepository
import com.example.proyecto.network.RetrofitClient
import com.example.proyecto.ui.adapters.AsistenciaAdapter
import com.example.proyecto.ui.viewmodel.AsistenciaViewModel
import com.example.proyecto.utils.Constants
import com.example.proyecto.utils.LocationUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AsistenciaAlumnoFragment : Fragment() {

    private lateinit var viewModel: AsistenciaViewModel
    private lateinit var locationUtils: LocationUtils
    private lateinit var adapter: AsistenciaAdapter
    private lateinit var tvMensaje: TextView

    private var usuarioId: Int = 0

    companion object {
        fun newInstance(usuarioId: Int): AsistenciaAlumnoFragment {
            val fragment = AsistenciaAlumnoFragment()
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
        return inflater.inflate(R.layout.fragment_asistencia_alumno, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar dependencias
        val db = AppDatabase.getInstance(requireContext())
        val api = RetrofitClient.instance
        val repository = AsistenciaRepository(db, api)

        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return AsistenciaViewModel(repository) as T
            }
        }).get(AsistenciaViewModel::class.java)

        locationUtils = LocationUtils(requireContext())
        tvMensaje = view.findViewById(R.id.tvMensaje)

        // Configurar RecyclerView
        val rvHistorial = view.findViewById<RecyclerView>(R.id.rvHistorial)
        if (rvHistorial != null) {
            rvHistorial.layoutManager = LinearLayoutManager(requireContext())
            adapter = AsistenciaAdapter()
            rvHistorial.adapter = adapter

            // Observador para el historial
            viewModel.historial.observe(viewLifecycleOwner) { lista ->
                adapter.submitList(lista)
            }
        }

        // Observador para mensajes
        viewModel.mensaje.observe(viewLifecycleOwner) { mensaje ->
            tvMensaje.text = mensaje
        }

        // Botones
        val btnEntrada = view.findViewById<Button>(R.id.btnMarcarEntrada)
        val btnSalida = view.findViewById<Button>(R.id.btnMarcarSalida)
        val btnHistorial = view.findViewById<Button>(R.id.btnVerHistorial)

        btnEntrada?.setOnClickListener {
            marcarAsistencia("entrada")
        }

        btnSalida?.setOnClickListener {
            marcarAsistencia("salida")
        }

        btnHistorial?.setOnClickListener {
            viewModel.cargarHistorial(usuarioId)
        }

        // Cargar historial al iniciar
        viewModel.cargarHistorial(usuarioId)
        verificarPermisos()
    }

    private fun marcarAsistencia(tipo: String) {
        if (!locationUtils.hasLocationPermissions()) {
            Toast.makeText(requireContext(), "Se necesitan permisos de ubicación", Toast.LENGTH_SHORT).show()
            return
        }

        val location = locationUtils.getLastKnownLocation()
        if (location == null) {
            Toast.makeText(requireContext(), "No se pudo obtener ubicación. Activa el GPS.", Toast.LENGTH_SHORT).show()
            return
        }

        val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val hora = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        val asistencia = Asistencia(
            usuarioId = usuarioId,
            sedeId = Constants.SEDE_ID,
            fecha = fecha,
            hora = hora,
            latitud = location.latitude,
            longitud = location.longitude,
            tipo = tipo,
            sincronizado = false
        )

        viewModel.registrarAsistencia(asistencia)
        viewModel.cargarHistorial(usuarioId)

        Toast.makeText(
            requireContext(),
            " ${tipo.capitalize()} registrada en:\nLat: ${location.latitude}\nLon: ${location.longitude}",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun verificarPermisos() {
        val permisos = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.CAMERA
        )

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), permisos, 100)
        }
    }
}