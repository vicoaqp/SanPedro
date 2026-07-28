package com.parroquia.sanpedro

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {
    private lateinit var btnVerHorarios: AppCompatButton
    private lateinit var cardHorarios: MaterialCardView

    private lateinit var cardIntenciones: MaterialCardView
    private lateinit var cardSacramentos: MaterialCardView
    private lateinit var cardNoticias: MaterialCardView
    private lateinit var cardEvento: MaterialCardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inicializarVistas()
        configurarEventos()
    }

    private fun inicializarVistas() {

        btnVerHorarios = findViewById(R.id.btnVerHorarios)
        cardHorarios = findViewById(R.id.cardHorarios)

        cardIntenciones = findViewById(R.id.cardIntenciones)
        cardSacramentos = findViewById(R.id.cardSacramentos)
        cardNoticias = findViewById(R.id.cardNoticias)
        cardEvento = findViewById(R.id.cardEvento)
    }

    private fun configurarEventos() {

        // Abrir horarios desde el botón
        btnVerHorarios.setOnClickListener {
            abrirPantallaHorarios()
        }

        // Abrir horarios desde la tarjeta
        cardHorarios.setOnClickListener {
            abrirPantallaHorarios()
        }

        cardIntenciones.setOnClickListener {
            mostrarMensaje("Próximamente: Intenciones")
        }

        cardSacramentos.setOnClickListener {
            mostrarMensaje("Próximamente: Sacramentos")
        }

        cardNoticias.setOnClickListener {
            mostrarMensaje("Próximamente: Noticias")
        }

        cardEvento.setOnClickListener {
            mostrarMensaje("Próximamente: Eventos")
        }
    }

    private fun abrirPantallaHorarios() {

        val intent = Intent(
            this,
            activity_horarios::class.java
        )

        startActivity(intent)
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }
}