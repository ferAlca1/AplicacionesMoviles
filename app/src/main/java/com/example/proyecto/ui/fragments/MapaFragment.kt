package com.example.proyecto.ui.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.example.proyecto.R
import com.example.proyecto.utils.Constants
import com.example.proyecto.utils.LocationUtils
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

class MapaFragment : Fragment() {

    private lateinit var mapView: MapView
    private lateinit var locationUtils: LocationUtils
    private lateinit var tvInfoMapa: TextView
    private lateinit var myLocationOverlay: MyLocationNewOverlay

    // Coordenadas de Lima - Peru
    private val LIMA_LAT = -12.046374
    private val LIMA_LON = -77.042793

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Configuration.getInstance().load(requireContext(), requireContext().getSharedPreferences("osmdroid", 0))
        return inflater.inflate(R.layout.fragment_mapa, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        locationUtils = LocationUtils(requireContext())

        mapView = view.findViewById(R.id.mapView)
        tvInfoMapa = view.findViewById(R.id.tvInfoMapa)
        val btnCentrar = view.findViewById<ImageButton>(R.id.btnCentrarUbicacion)

        // FORZAR LIMA PRIMERO
        forzarLima()

        configurarMapa()
        agregarSedes()

        btnCentrar.setOnClickListener {
            centrarEnUbicacionActual()
        }

        tvInfoMapa.text = "Sedes disponibles: 3"
    }

    // METODO PARA FORZAR LIMA
    private fun forzarLima() {
        val lima = GeoPoint(LIMA_LAT, LIMA_LON)
        mapView.controller.setZoom(14.0)
        mapView.controller.setCenter(lima)
        mapView.invalidate()

        Toast.makeText(requireContext(), "Mostrando Lima - Peru", Toast.LENGTH_SHORT).show()
    }

    private fun configurarMapa() {
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.setBuiltInZoomControls(true)
        mapView.setMinZoomLevel(5.0)
        mapView.setMaxZoomLevel(19.0)

        // FORZAR LIMA NUEVAMENTE
        forzarLima()

        // Intentar obtener ubicacion real si hay permisos
        if (locationUtils.hasLocationPermissions()) {
            try {
                myLocationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(requireContext()), mapView)
                myLocationOverlay.enableMyLocation()
                myLocationOverlay.isDrawAccuracyEnabled = true
                mapView.overlays.add(myLocationOverlay)

                val location = locationUtils.getLastKnownLocation()
                if (location != null) {
                    val geoPoint = GeoPoint(location.latitude, location.longitude)
                    mapView.controller.setZoom(16.0)
                    mapView.controller.setCenter(geoPoint)
                    Toast.makeText(requireContext(), "Ubicacion actual detectada", Toast.LENGTH_SHORT).show()
                } else {
                    // Si no hay ubicacion, mantener Lima
                    forzarLima()
                }
            } catch (e: SecurityException) {
                e.printStackTrace()
                forzarLima()
            }
        } else {
            // Si no hay permisos, mantener Lima
            forzarLima()
        }
    }

    private fun centrarEnUbicacionActual() {
        if (!locationUtils.hasLocationPermissions()) {
            Toast.makeText(requireContext(), "Se necesitan permisos de ubicacion", Toast.LENGTH_SHORT).show()
            forzarLima()
            return
        }

        try {
            val location = locationUtils.getLastKnownLocation()
            if (location != null) {
                val geoPoint = GeoPoint(location.latitude, location.longitude)
                mapView.controller.animateTo(geoPoint)
                mapView.controller.setZoom(16.0)
                Toast.makeText(requireContext(), "Centrando en tu ubicacion", Toast.LENGTH_SHORT).show()
            } else {
                forzarLima()
                Toast.makeText(requireContext(), "No se pudo obtener ubicacion. Mostrando Lima", Toast.LENGTH_SHORT).show()
            }
        } catch (e: SecurityException) {
            forzarLima()
            Toast.makeText(requireContext(), "Error de ubicacion. Mostrando Lima", Toast.LENGTH_SHORT).show()
        }
    }

    private fun agregarSedes() {
        val sedePrincipal = GeoPoint(Constants.SEDE_LATITUD, Constants.SEDE_LONGITUD)
        agregarMarcador(sedePrincipal, "Sede Principal", "Lima - Centro\nRadio: ${Constants.RADIO_PERMITIDO_METROS}m")

        val sedeNorte = GeoPoint(-11.9850, -77.0700)
        agregarMarcador(sedeNorte, "Sede Norte", "Los Olivos\nRadio: 80m")

        val sedeSur = GeoPoint(-12.1700, -76.9400)
        agregarMarcador(sedeSur, "Sede Sur", "San Juan de Miraflores\nRadio: 80m")
    }

    private fun agregarMarcador(geoPoint: GeoPoint, titulo: String, descripcion: String) {
        val marker = Marker(mapView)
        marker.position = geoPoint
        marker.title = titulo
        marker.snippet = descripcion

        marker.setOnMarkerClickListener { _, _ ->
            tvInfoMapa.text = "$titulo\n$descripcion"
            true
        }

        mapView.overlays.add(marker)
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        // FORZAR LIMA AL VOLVER
        forzarLima()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (::myLocationOverlay.isInitialized) {
                myLocationOverlay.disableMyLocation()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}