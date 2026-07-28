package com.parroquia.sanpedro

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.util.Patterns
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.FirebaseTooManyRequestsException

class LoginActivity : AppCompatActivity() {
    // Firebase Authentication
    private lateinit var auth: FirebaseAuth

    // Controles del XML
    private lateinit var etCorreo: EditText
    private lateinit var etContrasena: EditText
    private lateinit var btnIngresar: AppCompatButton
    private lateinit var tvOlvideContrasena: TextView
    private lateinit var tvSolicitarRegistro: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        inicializarVistas()
        configurarEventos()
    }

    private fun inicializarVistas() {
        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        btnIngresar = findViewById(R.id.btnIngresar)
        tvOlvideContrasena = findViewById(R.id.tvOlvideContrasena)
        tvSolicitarRegistro = findViewById(R.id.tvSolicitarRegistro)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun configurarEventos() {

        btnIngresar.setOnClickListener {
            iniciarSesion()
        }

        tvOlvideContrasena.setOnClickListener {
            recuperarContrasena()
        }

        // Abrir la pantalla de registro
        tvSolicitarRegistro.setOnClickListener {
            abrirPantallaRegistro()
        }

        // Iniciar sesión desde el botón "Listo" del teclado
        etContrasena.setOnEditorActionListener { _, actionId, _ ->

            if (actionId == EditorInfo.IME_ACTION_DONE) {
                iniciarSesion()
                true
            } else {
                false
            }
        }
    }

    private fun iniciarSesion() {

        limpiarErrores()

        val correo = etCorreo.text
            .toString()
            .trim()

        val contrasena = etContrasena.text
            .toString()

        if (!validarFormulario(correo, contrasena)) {
            return
        }

        mostrarCarga(true)

        auth.signInWithEmailAndPassword(
            correo,
            contrasena
        ).addOnCompleteListener { tarea ->

            mostrarCarga(false)

            if (tarea.isSuccessful) {

                Toast.makeText(
                    this,
                    "Bienvenido al Sistema Parroquial",
                    Toast.LENGTH_SHORT
                ).show()

                abrirPantallaPrincipal()

            } else {

                val mensaje = obtenerMensajeError(
                    tarea.exception
                )

                Toast.makeText(
                    this,
                    mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun validarFormulario(
        correo: String,
        contrasena: String
    ): Boolean {

        if (correo.isEmpty()) {
            etCorreo.error = "Ingrese su correo electrónico"
            etCorreo.requestFocus()
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.error = "Ingrese un correo electrónico válido"
            etCorreo.requestFocus()
            return false
        }

        if (contrasena.isEmpty()) {
            etContrasena.error = "Ingrese su contraseña"
            etContrasena.requestFocus()
            return false
        }

        if (contrasena.length < 6) {
            etContrasena.error =
                "La contraseña debe tener al menos 6 caracteres"

            etContrasena.requestFocus()
            return false
        }

        return true
    }

    private fun recuperarContrasena() {

        limpiarErrores()

        val correo = etCorreo.text
            .toString()
            .trim()

        if (correo.isEmpty()) {
            etCorreo.error =
                "Ingrese primero su correo electrónico"

            etCorreo.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.error =
                "Ingrese un correo electrónico válido"

            etCorreo.requestFocus()
            return
        }

        mostrarCarga(true)

        auth.sendPasswordResetEmail(correo)
            .addOnCompleteListener { tarea ->

                mostrarCarga(false)

                if (tarea.isSuccessful) {

                    Toast.makeText(
                        this,
                        "Se envió un enlace para recuperar su contraseña",
                        Toast.LENGTH_LONG
                    ).show()

                } else {

                    val mensaje = obtenerMensajeError(
                        tarea.exception
                    )

                    Toast.makeText(
                        this,
                        mensaje,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun obtenerMensajeError(
        excepcion: Exception?
    ): String {

        return when (excepcion) {

            is FirebaseAuthInvalidUserException ->
                "No existe una cuenta registrada con este correo"

            is FirebaseAuthInvalidCredentialsException ->
                "Correo o contraseña incorrectos"

            is FirebaseNetworkException ->
                "No se pudo conectar. Verifique su conexión a internet"

            is FirebaseTooManyRequestsException ->
                "Demasiados intentos. Inténtelo nuevamente más tarde"

            else ->
                excepcion?.localizedMessage
                    ?: "No se pudo iniciar sesión"
        }
    }

    private fun mostrarCarga(cargando: Boolean) {

        progressBar.visibility =
            if (cargando) View.VISIBLE else View.GONE

        btnIngresar.isEnabled = !cargando
        etCorreo.isEnabled = !cargando
        etContrasena.isEnabled = !cargando
        tvOlvideContrasena.isEnabled = !cargando
        tvSolicitarRegistro.isEnabled = !cargando

        btnIngresar.text =
            if (cargando) {
                "INGRESANDO..."
            } else {
                "INGRESAR"
            }
    }

    private fun limpiarErrores() {
        etCorreo.error = null
        etContrasena.error = null
    }

    private fun abrirPantallaRegistro() {

        val intent = Intent(
            this,
            RegisterActivity::class.java
        )

        startActivity(intent)
    }

    private fun abrirPantallaPrincipal() {

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
    }

    override fun onStart() {
        super.onStart()

        // Si ya existe una sesión, abre directamente MainActivity
        if (auth.currentUser != null) {
            abrirPantallaPrincipal()
        }
    }
}