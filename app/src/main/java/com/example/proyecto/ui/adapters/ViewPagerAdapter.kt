package com.example.proyecto.ui.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.proyecto.ui.fragments.AsistenciaAlumnoFragment
import com.example.proyecto.ui.fragments.AsistenciaDocenteFragment
import com.example.proyecto.ui.fragments.MapaFragment

class ViewPagerAdapter(
    fragmentManager: FragmentManager,
    lifecycle: Lifecycle,
    private val usuarioId: Int,
    private val usuarioRol: String,
    private val aulaId: Int  //  Aunque no se usa, se mantiene por si acaso
) : FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> {
                if (usuarioRol == "alumno") {
                    AsistenciaAlumnoFragment.newInstance(usuarioId)
                } else {
                    //  Docente: enviamos usuarioId en lugar de aulaId
                    AsistenciaDocenteFragment.newInstance(usuarioId)
                }
            }
            1 -> MapaFragment()
            else -> MapaFragment()
        }
    }
}