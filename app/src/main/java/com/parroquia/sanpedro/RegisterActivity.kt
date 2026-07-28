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
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore



class RegisterActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var btnVolverRegistro: ImageButton
    private lateinit var etNombres: EditText
    private lateinit var etApellidos: EditText
    private lateinit var etDni: EditText
    private lateinit var etCelular: EditText
    private lateinit var etCorreoRegistro: EditText
    private lateinit var etContrasenaRegistro: EditText
    private lateinit var etConfirmarContrasena: EditText
    private lateinit var checkTerminos: CheckBox
    private lateinit var btnCrearCuenta: AppCompatButton
    private lateinit var progressRegistro: ProgressBar
    private lateinit var tvIrLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        inicializarVistas()
        configurarEventos()
    }

    private fun inicializarVistas() {
        btnVolverRegistro = findViewById(R.id.btnVolverRegistro)
        etNombres = findViewById(R.id.etNombres)
        etApellidos = findViewById(R.id.etApellidos)
        etDni = findViewById(R.id.etDni)
        etCelular = findViewById(R.id.etCelular)
        etCorreoRegistro = findViewById(R.id.etCorreoRegistro)
        etContrasenaRegistro = findViewById(R.id.etContrasenaRegistro)
        etConfirmarContrasena = findViewById(R.id.etConfirmarContrasena)
        checkTerminos = findViewById(R.id.checkTerminos)
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta)
        progressRegistro = findViewById(R.id.progressRegistro)
        tvIrLogin = findViewById(R.id.tvIrLogin)
    }

    private fun configurarEventos() {

        btnVolverRegistro.setOnClickListener {
            finish()
        }

        tvIrLogin.setOnClickListener {
            finish()
        }

        btnCrearCuenta.setOnClickListener {
            registrarUsuario()
        }

        etConfirmarContrasena.setOnEditorActionListener { _, actionId, _ ->

            if (actionId == EditorInfo.IME_ACTION_DONE) {
                registrarUsuario()
                true
            } else {
                false
            }
        }
    }

    private fun registrarUsuario() {

        limpiarErrores()

        val nombres = etNombres.text.toString().trim()
        val apellidos = etApellidos.text.toString().trim()
        val dni = etDni.text.toString().trim()
        val celular = etCelular.text.toString().trim()
        val correo = etCorreoRegistro.text.toString().trim()
        val contrasena = etContrasenaRegistro.text.toString()
        val confirmarContrasena =
            etConfirmarContrasena.text.toString()

        if (!validarFormulario(
                nombres = nombres,
                apellidos = apellidos,
                dni = dni,
                celular = celular,
                correo = correo,
                contrasena = contrasena,
                confirmarContrasena = confirmarContrasena
            )
        ) {
            return
        }

        mostrarCarga(true)

        auth.createUserWithEmailAndPassword(
            correo,
            contrasena
        ).addOnCompleteListener { tarea ->

            if (tarea.isSuccessful) {

                val usuario = auth.currentUser

                if (usuario == null) {
                    mostrarCarga(false)
                    mostrarMensaje(
                        "No se pudo obtener el usuario creado"
                    )
                    return@addOnCompleteListener
                }

                guardarUsuarioFirestore(
                    uid = usuario.uid,
                    nombres = nombres,
                    apellidos = apellidos,
                    dni = dni,
                    celular = celular,
                    correo = correo
                )

            } else {

                mostrarCarga(false)

                mostrarMensaje(
                    obtenerMensajeError(tarea.exception)
                )
            }
        }
    }

    private fun guardarUsuarioFirestore(
        uid: String,
        nombres: String,
        apellidos: String,
        dni: String,
        celular: String,
        correo: String
    ) {

        val datosUsuario = hashMapOf<String, Any>(
            "uid" to uid,
            "nombres" to nombres,
            "apellidos" to apellidos,
            "dni" to dni,
            "celular" to celular,
            "correo" to correo,
            "rol" to "feligres",
            "estado" to "activo",
            "fotoUrl" to "",
            "fechaRegistro" to FieldValue.serverTimestamp()
        )

        db.collection("usuariosparroquia")
            .document(uid)
            .set(datosUsuario)
            .addOnSuccessListener {

                actualizarNombreUsuario(
                    nombres = nombres,
                    apellidos = apellidos
                )
            }
            .addOnFailureListener { excepcion ->

                mostrarCarga(false)

                // Evita dejar una cuenta sin datos en Firestore.
                auth.currentUser
                    ?.delete()
                    ?.addOnCompleteListener {
                        mostrarMensaje(
                            "No se pudo guardar el registro: " +
                                    (excepcion.localizedMessage
                                        ?: "error desconocido")
                        )
                    }
            }
    }

    private fun actualizarNombreUsuario(
        nombres: String,
        apellidos: String
    ) {

        val nombreCompleto = "$nombres $apellidos"

        val perfil = UserProfileChangeRequest.Builder()
            .setDisplayName(nombreCompleto)
            .build()

        auth.currentUser
            ?.updateProfile(perfil)
            ?.addOnCompleteListener {

                mostrarCarga(false)

                Toast.makeText(
                    this,
                    "Cuenta creada correctamente",
                    Toast.LENGTH_LONG
                ).show()

                abrirPantallaPrincipal()
            }
            ?: run {
                mostrarCarga(false)
                abrirPantallaPrincipal()
            }
    }

    private fun validarFormulario(
        nombres: String,
        apellidos: String,
        dni: String,
        celular: String,
        correo: String,
        contrasena: String,
        confirmarContrasena: String
    ): Boolean {

        if (nombres.length < 2) {
            etNombres.error = "Ingrese sus nombres"
            etNombres.requestFocus()
            return false
        }

        if (apellidos.length < 2) {
            etApellidos.error = "Ingrese sus apellidos"
            etApellidos.requestFocus()
            return false
        }

        if (dni.length != 8 || !dni.all { it.isDigit() }) {
            etDni.error = "El DNI debe tener 8 números"
            etDni.requestFocus()
            return false
        }

        if (celular.length != 9 || !celular.all { it.isDigit() }) {
            etCelular.error =
                "El celular debe tener 9 números"

            etCelular.requestFocus()
            return false
        }

        if (correo.isEmpty()) {
            etCorreoRegistro.error =
                "Ingrese su correo electrónico"

            etCorreoRegistro.requestFocus()
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreoRegistro.error =
                "Ingrese un correo electrónico válido"

            etCorreoRegistro.requestFocus()
            return false
        }

        if (contrasena.length < 6) {
            etContrasenaRegistro.error =
                "La contraseña debe tener al menos 6 caracteres"

            etContrasenaRegistro.requestFocus()
            return false
        }

        if (confirmarContrasena.isEmpty()) {
            etConfirmarContrasena.error =
                "Confirme su contraseña"

            etConfirmarContrasena.requestFocus()
            return false
        }

        if (contrasena != confirmarContrasena) {
            etConfirmarContrasena.error =
                "Las contraseñas no coinciden"

            etConfirmarContrasena.requestFocus()
            return false
        }

        if (!checkTerminos.isChecked) {
            mostrarMensaje(
                "Confirme que los datos ingresados son correctos"
            )
            return false
        }

        return true
    }

    private fun mostrarCarga(cargando: Boolean) {

        progressRegistro.visibility =
            if (cargando) View.VISIBLE else View.GONE

        btnCrearCuenta.isEnabled = !cargando
        btnVolverRegistro.isEnabled = !cargando
        tvIrLogin.isEnabled = !cargando

        etNombres.isEnabled = !cargando
        etApellidos.isEnabled = !cargando
        etDni.isEnabled = !cargando
        etCelular.isEnabled = !cargando
        etCorreoRegistro.isEnabled = !cargando
        etContrasenaRegistro.isEnabled = !cargando
        etConfirmarContrasena.isEnabled = !cargando
        checkTerminos.isEnabled = !cargando

        btnCrearCuenta.text =
            if (cargando) {
                "CREANDO CUENTA..."
            } else {
                "CREAR CUENTA"
            }
    }

    private fun limpiarErrores() {
        etNombres.error = null
        etApellidos.error = null
        etDni.error = null
        etCelular.error = null
        etCorreoRegistro.error = null
        etContrasenaRegistro.error = null
        etConfirmarContrasena.error = null
    }

    private fun obtenerMensajeError(
        excepcion: Exception?
    ): String {

        return when (excepcion) {

            is FirebaseAuthUserCollisionException ->
                "Este correo ya está registrado"

            is FirebaseAuthWeakPasswordException ->
                "La contraseña es demasiado débil"

            is FirebaseAuthInvalidCredentialsException ->
                "El correo electrónico no es válido"

            is FirebaseNetworkException ->
                "No se pudo conectar. Verifique su internet"

            is FirebaseTooManyRequestsException ->
                "Demasiados intentos. Inténtelo más tarde"

            else ->
                excepcion?.localizedMessage
                    ?: "No se pudo crear la cuenta"
        }
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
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
}