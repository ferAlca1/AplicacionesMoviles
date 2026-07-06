package com.example.proyecto.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.proyecto.R
import com.example.proyecto.ui.adapters.ViewPagerAdapter
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {

    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2
    private lateinit var adapter: ViewPagerAdapter
    private lateinit var ivCerrarSesion: ImageView

    private var usuarioId: Int = 0
    private var usuarioRol: String = ""
    private var usuarioAulaId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Obtener datos del usuario
        usuarioId = intent.getIntExtra("usuario_id", 0)
        usuarioRol = intent.getStringExtra("usuario_rol") ?: "alumno"
        usuarioAulaId = intent.getIntExtra("usuario_aula_id", 0)

        println("MainActivity - usuarioId: $usuarioId")
        println("MainActivity - usuarioRol: $usuarioRol")
        println("MainActivity - usuarioAulaId: $usuarioAulaId")

        if (usuarioId == 0) {
            Toast.makeText(this, " Sesión no válida. Inicia sesión nuevamente.", Toast.LENGTH_LONG).show()
            irALogin()
            return
        }

        inicializarVistas()
        configurarTabs()
        configurarCerrarSesion()
        configurarOnBackPressed()
    }

    private fun inicializarVistas() {
        tabLayout = findViewById(R.id.tabLayout)
        viewPager = findViewById(R.id.viewPager)
        ivCerrarSesion = findViewById(R.id.ivCerrarSesion)

        adapter = ViewPagerAdapter(
            supportFragmentManager,
            lifecycle,
            usuarioId,
            usuarioRol,
            usuarioAulaId
        )
        viewPager.adapter = adapter
    }

    private fun configurarTabs() {
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = if (usuarioRol == "alumno") "Mi Asistencia" else "Registros"
                1 -> tab.text = "Mapa"
            }
        }.attach()
    }

    private fun configurarCerrarSesion() {
        ivCerrarSesion.setOnClickListener {
            mostrarDialogoCerrarSesion()
        }
    }

    private fun configurarOnBackPressed() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                mostrarDialogoCerrarSesion()
            }
        })
    }

    private fun mostrarDialogoCerrarSesion() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Estás seguro de que quieres cerrar sesión?")
            .setPositiveButton("Sí") { _, _ ->
                cerrarSesion()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun cerrarSesion() {
        irALogin()
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
    }

    private fun irALogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}