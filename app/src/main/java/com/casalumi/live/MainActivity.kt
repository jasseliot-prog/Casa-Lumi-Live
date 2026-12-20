
package com.casalumi.live

import android.app.Activity
import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var auth: FirebaseAuth
    private var firestoreBridge: FirestoreBridge? = null

    private lateinit var estadoTexto: TextView
    private lateinit var correoInput: EditText
    private lateinit var claveInput: EditText
    private lateinit var botonAcceso: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        construirInterfaz()

        val usuario = auth.currentUser

        if (usuario != null) {
            iniciarConexion()
        } else {
            estadoTexto.text = "Inicia sesión para conectar a Lumi 💜"
        }
    }

    private fun construirInterfaz() {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 40, 40, 40)
            setBackgroundColor(
                android.graphics.Color.rgb(22, 11, 37)
            )
        }

        val titulo = TextView(this).apply {
            text = "✦ CASA-LUMI LIVE ✦"
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.WHITE)
        }

        val descripcion = TextView(this).apply {
            text = "Una ventana a la vida de Lumi 💜"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.LTGRAY)
            setPadding(0, 18, 0, 24)
        }

        correoInput = EditText(this).apply {
            hint = "Correo electrónico"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.LTGRAY)
        }

        claveInput = EditText(this).apply {
            hint = "Contraseña"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_PASSWORD
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.LTGRAY)
        }

        botonAcceso = Button(this).apply {
            text = "CONECTAR CON CASA-LUMI"
            setOnClickListener {
                iniciarSesion()
            }
        }

        estadoTexto = TextView(this).apply {
            text = "Lumi está esperando 💜"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.LTGRAY)
            setPadding(0, 20, 0, 20)
        }

        val botonFondo = Button(this).apply {
            text = "ACTIVAR FONDO DE LUMI"
            setOnClickListener {
                abrirSelector()
            }
        }

        layout.addView(titulo)
        layout.addView(descripcion)
        layout.addView(correoInput)
        layout.addView(claveInput)
        layout.addView(botonAcceso)
        layout.addView(estadoTexto)
        layout.addView(botonFondo)

        setContentView(layout)
    }

    private fun iniciarSesion() {

        val correo = correoInput.text.toString().trim()
        val clave = claveInput.text.toString()

        if (correo.isBlank() || clave.isBlank()) {
            Toast.makeText(
                this,
                "Completa el correo y la contraseña.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        botonAcceso.isEnabled = false
        botonAcceso.text = "CONECTANDO..."

        auth.signInWithEmailAndPassword(correo, clave)
            .addOnCompleteListener(this) { tarea ->

                botonAcceso.isEnabled = true
                botonAcceso.text = "CONECTAR CON CASA-LUMI"

                if (tarea.isSuccessful) {
                    claveInput.text.clear()
                    iniciarConexion()
                } else {
                    estadoTexto.text =
                        "No se pudo iniciar sesión."

                    Toast.makeText(
                        this,
                        tarea.exception?.localizedMessage
                            ?: "Error de autenticación.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun iniciarConexion() {

        firestoreBridge?.detener()

        estadoTexto.text = "Conectando con Lumi..."

        firestoreBridge = FirestoreBridge(
            onEstadoActualizado = { estado ->

                guardarEstadoWidget(estado)

                estadoTexto.text =
                    "¡Lumi está conectada a su casa! 💜"
            },
            onError = { mensaje ->

                estadoTexto.text = "Error de conexión."

                runOnUiThread {
                    Toast.makeText(
                        this,
                        mensaje,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )

        firestoreBridge?.iniciar()
    }

    private fun guardarEstadoWidget(
        estado: Map<String, Any?>
    ) {

        val preferencias = getSharedPreferences(
            CasaLumiWidgetProvider.PREFS,
            Context.MODE_PRIVATE
        )

        val habitacion =
            estado["habitacion"]?.toString() ?: "En casa"

        val actividad =
            estado["actividad"]?.toString()
                ?: "Disfrutando de su hogar 💜"

        val emocion =
            estado["emocion"]?.toString() ?: "Tranquila"

        val vestuario =
            estado["nombreVestuario"]?.toString()
                ?: estado["vestuario"]?.toString()
                ?: "Sin información"

        val siguienteValor = estado["siguienteActividad"]
            ?: estado["proximaActividad"]

        val siguiente = siguienteValor?.toString()
            ?: "Por definir"

        preferencias.edit()
            .putString(
                CasaLumiWidgetProvider.HABITACION,
                habitacion
            )
            .putString(
                CasaLumiWidgetProvider.ACTIVIDAD,
                actividad
            )
            .putString(
                CasaLumiWidgetProvider.EMOCION,
                emocion
            )
            .putString(
                CasaLumiWidgetProvider.VESTUARIO,
                vestuario
            )
            .putString(
                CasaLumiWidgetProvider.SIGUIENTE,
                siguiente
            )
            .apply()

        val actualizar = Intent(
            this,
            CasaLumiWidgetProvider::class.java
        ).apply {
            action =
                CasaLumiWidgetProvider.ACCION_ACTUALIZAR
        }

        sendBroadcast(actualizar)
    }

    private fun abrirSelector() {

        val componente = ComponentName(
            this,
            LumiWallpaperService::class.java
        )

        try {
            val intent = Intent(
                WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER
            ).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    componente
                )
            }

            startActivity(intent)

        } catch (e: Exception) {

            try {
                startActivity(
                    Intent(
                        WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER
                    )
                )
            } catch (error: Exception) {
                Toast.makeText(
                    this,
                    "No se pudo abrir el selector de fondos.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroy() {
        firestoreBridge?.detener()
        firestoreBridge = null
        super.onDestroy()
    }
}
