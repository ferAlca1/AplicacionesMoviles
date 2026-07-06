package com.example.proyecto.ui

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.proyecto.R
import com.example.proyecto.data.model.Aula
import com.example.proyecto.data.model.Carrera
import com.example.proyecto.data.model.RegistroRequest
import com.example.proyecto.data.model.ResponseWrapper
import com.example.proyecto.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegistroActivity : AppCompatActivity() {

    private lateinit var etCodigo: EditText
    private lateinit var etNombre: EditText
    private lateinit var etApellidos: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var spinnerCarrera: Spinner
    private lateinit var spinnerAula: Spinner
    private lateinit var spinnerRol: Spinner
    private lateinit var btnRegistrar: Button
    private lateinit var tvIrALogin: TextView

    // Layouts para ocultar/mostrar
    private lateinit var layoutCarrera: View
    private lateinit var layoutAula: View

    private var listaCarreras = listOf<Carrera>()
    private var listaAulas = listOf<Aula>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        inicializarVistas()
        cargarCarrerasYAulas()

        tvIrALogin.setOnClickListener {
            finish()
        }
    }

    private fun inicializarVistas() {
        etCodigo = findViewById(R.id.etCodigo)
        etNombre = findViewById(R.id.etNombre)
        etApellidos = findViewById(R.id.etApellidos)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        spinnerCarrera = findViewById(R.id.spinnerCarrera)
        spinnerAula = findViewById(R.id.spinnerAula)
        spinnerRol = findViewById(R.id.spinnerRol)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        tvIrALogin = findViewById(R.id.tvIrALogin)

        // Referencias a los layouts de Carrera y Aula
        layoutCarrera = findViewById(R.id.layoutCarrera)
        layoutAula = findViewById(R.id.layoutAula)

        // Configurar Rol (datos fijos)
        val roles = arrayOf("alumno", "docente")
        val adapterRoles = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapterRoles.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRol.adapter = adapterRoles

        // Listener para ocultar/mostrar campos según el rol seleccionado
        spinnerRol.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val rolSeleccionado = parent?.getItemAtPosition(position).toString()
                if (rolSeleccionado == "docente") {
                    // Ocultar Carrera y Aula
                    layoutCarrera.visibility = View.GONE
                    layoutAula.visibility = View.GONE
                } else {
                    // Mostrar Carrera y Aula
                    layoutCarrera.visibility = View.VISIBLE
                    layoutAula.visibility = View.VISIBLE
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // No hacer nada
            }
        }

        btnRegistrar.setOnClickListener {
            registrarUsuario()
        }
    }

    private fun cargarCarrerasYAulas() {
        println("Cargando carreras y aulas...")

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // ============= CARGAR CARRERAS =============
                println("Solicitando carreras...")
                val carrerasResponse = RetrofitClient.instance.obtenerCarreras().execute()
                println("Carreras - Código: ${carrerasResponse.code()}")

                if (carrerasResponse.isSuccessful && carrerasResponse.body() != null) {
                    val wrapper: ResponseWrapper<List<Carrera>> = carrerasResponse.body()!!
                    listaCarreras = wrapper.data
                    println(" Carreras cargadas: ${listaCarreras.size}")

                    withContext(Dispatchers.Main) {
                        val nombresCarreras = mutableListOf("Seleccionar carrera")
                        nombresCarreras.addAll(listaCarreras.map { it.nombre })

                        val adapterCarreras = ArrayAdapter(
                            this@RegistroActivity,
                            android.R.layout.simple_spinner_item,
                            nombresCarreras
                        )
                        adapterCarreras.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerCarrera.adapter = adapterCarreras
                    }
                } else {
                    println(" Error en carreras")
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@RegistroActivity, "Error al cargar carreras", Toast.LENGTH_SHORT).show()
                    }
                }

                // ============= CARGAR AULAS =============
                println("Solicitando aulas...")
                val aulasResponse = RetrofitClient.instance.obtenerAulas().execute()
                println("Aulas - Código: ${aulasResponse.code()}")

                if (aulasResponse.isSuccessful && aulasResponse.body() != null) {
                    val wrapper: ResponseWrapper<List<Aula>> = aulasResponse.body()!!
                    listaAulas = wrapper.data
                    println(" Aulas cargadas: ${listaAulas.size}")

                    withContext(Dispatchers.Main) {
                        val codigosAulas = mutableListOf("Seleccionar aula")
                        codigosAulas.addAll(listaAulas.map { it.codigo })

                        val adapterAulas = ArrayAdapter(
                            this@RegistroActivity,
                            android.R.layout.simple_spinner_item,
                            codigosAulas
                        )
                        adapterAulas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerAula.adapter = adapterAulas
                    }
                } else {
                    println(" Error en aulas")
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@RegistroActivity, "Error al cargar aulas", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                println(" Excepción: ${e.message}")
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@RegistroActivity, "Error de conexión: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun registrarUsuario() {
        val codigo = etCodigo.text.toString().trim()
        val nombre = etNombre.text.toString().trim()
        val apellidos = etApellidos.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val rol = spinnerRol.selectedItem.toString()

        // Si es docente, no usar carrera ni aula
        val carreraIndex = if (rol == "docente") -1 else spinnerCarrera.selectedItemPosition - 1
        val aulaIndex = if (rol == "docente") -1 else spinnerAula.selectedItemPosition - 1

        if (codigo.isEmpty() || nombre.isEmpty() || apellidos.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        // Validar solo si es alumno
        if (rol == "alumno" && (carreraIndex < 0 || aulaIndex < 0 || listaCarreras.isEmpty() || listaAulas.isEmpty())) {
            Toast.makeText(this, "Selecciona una carrera y aula válidas", Toast.LENGTH_SHORT).show()
            return
        }

        // Si es docente, carrera_id y aula_id se envían como 0 (el servidor lo manejará como NULL)
        val carreraId = if (rol == "docente") 0 else listaCarreras[carreraIndex].id
        val aulaId = if (rol == "docente") 0 else listaAulas[aulaIndex].id

        println("Registrando usuario:")
        println("   - Código: $codigo")
        println("   - Nombre: $nombre")
        println("   - Apellidos: $apellidos")
        println("   - Email: $email")
        println("   - Rol: $rol")
        println("   - Carrera ID: $carreraId")
        println("   - Aula ID: $aulaId")

        val registroRequest = RegistroRequest(
            codigo = codigo,
            nombre = nombre,
            apellidos = apellidos,
            email = email,
            password = password,
            rol = rol,
            carreraId = carreraId,
            aulaId = aulaId
        )

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.instance.registrar(registroRequest).execute()
                println("Registro - Código: ${response.code()}")

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@RegistroActivity, " Usuario registrado correctamente", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        val errorBody = response.errorBody()?.string()
                        println(" Error: $errorBody")
                        Toast.makeText(this@RegistroActivity, " Error al registrar: ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                println(" Excepción: ${e.message}")
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@RegistroActivity, " Error de conexión: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}