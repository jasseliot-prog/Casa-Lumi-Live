
package com.casalumi.live

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 40, 40, 40)
            setBackgroundColor(android.graphics.Color.rgb(22, 11, 37))
        }

        val titulo = TextView(this).apply {
            text = "Casa-Lumi Live"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.WHITE)
        }

        val descripcion = TextView(this).apply {
            text = "Lumi está lista para acompañarte."
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.LTGRAY)
            setPadding(0, 24, 0, 32)
        }

        val boton = Button(this).apply {
            text = "ACTIVAR FONDO DE LUMI"
            setOnClickListener {
                abrirSelector()
            }
        }

        layout.addView(titulo)
        layout.addView(descripcion)
        layout.addView(boton)

        setContentView(layout)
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
                    Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)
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
}
