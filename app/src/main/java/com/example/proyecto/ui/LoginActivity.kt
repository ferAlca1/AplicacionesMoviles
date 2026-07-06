package com.example.proyecto.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.proyecto.R
import com.example.proyecto.data.model.LoginRequest
import com.example.proyecto.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegistro: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegistro = findViewById(R.id.tvRegistro)

        //  Precargar datos de prueba
        etEmail.setText("")
        etPassword.setText("")

        btnLogin.setOnClickListener {
            realizarLogin()
        }

        tvRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }

    private fun realizarLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        println("Enviando login - Email: $email, Password: $password")

        val loginRequest = LoginRequest(email, password)

        //  Ejecutar en hilo IO para peticiones de red
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.instance.login(loginRequest).execute()
                withContext(Dispatchers.Main) {

                }
                println("Código respuesta: ${response.code()}")
                println("Respuesta: ${response.message()}")

                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!
                    println("LoginResponse: $loginResponse")

                    if (loginResponse.data != null) {
                        val usuario = loginResponse.data

                        println(" USUARIO LOGUEADO:")
                        println("   - ID: ${usuario.id}")
                        println("   - Nombre: ${usuario.nombre}")
                        println("   - Apellidos: ${usuario.apellidos}")
                        println("   - Rol: ${usuario.rol}")
                        println("   - Aula ID: ${usuario.aulaId}")

                        //  Actualizar UI en Main Thread
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@LoginActivity,
                                " Bienvenido ${usuario.nombre} ${usuario.apellidos}",
                                Toast.LENGTH_LONG
                            ).show()

                            val intent = Intent(this@LoginActivity, MainActivity::class.java)
                            intent.putExtra("usuario_id", usuario.id)
                            intent.putExtra("usuario_rol", usuario.rol)
                            intent.putExtra("usuario_nombre", usuario.nombre)
                            intent.putExtra("usuario_apellidos", usuario.apellidos)
                            intent.putExtra("usuario_aula_id", usuario.aulaId)
                            intent.putExtra("usuario_codigo", usuario.codigo)
                            intent.putExtra("usuario_email", usuario.email)

                            startActivity(intent)
                            finish()
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@LoginActivity, " Usuario no encontrado", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    println(" Error en login: ${response.errorBody()?.string()}")
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@LoginActivity, " Email o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                println(" Excepción: ${e.message}")
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, " Error de conexión: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}