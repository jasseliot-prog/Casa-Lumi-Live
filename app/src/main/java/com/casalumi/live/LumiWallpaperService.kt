package com.casalumi.live

import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LumiWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return LumiEngine()
    }

    inner class LumiEngine : Engine() {

        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var visible = false

        private val actualizar = object : Runnable {
            override fun run() {
                dibujar()
                if (visible) {
                    handler.postDelayed(this, 60000)
                }
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            handler.removeCallbacks(actualizar)
            if (visible) handler.post(actualizar)
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder,
            format: Int,
            width: Int,
            height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            dibujar()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(actualizar)
            super.onSurfaceDestroyed(holder)
        }

        private fun dibujar() {
            val holder = surfaceHolder
            var canvas: Canvas? = null

            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val ancho = canvas.width.toFloat()
                    val alto = canvas.height.toFloat()

                    canvas.drawColor(Color.rgb(22, 11, 37))

                    paint.color = Color.rgb(226, 207, 255)
                    paint.textAlign = Paint.Align.CENTER
                    paint.typeface = Typeface.create(
                        "sans-serif",
                        Typeface.NORMAL
                    )
                    paint.textSize = ancho * 0.055f

                    val fecha = SimpleDateFormat(
                        "EEEE d 'de' MMMM",
                        Locale("es", "CL")
                    ).format(Date())

                    paint.textSize = ancho * 0.045f
                    canvas.drawText(
                        fecha.replaceFirstChar { it.uppercase() },
                        ancho / 2,
                        alto * 0.12f,
                        paint
                    )

                    val hora = SimpleDateFormat(
                        "HH:mm",
                        Locale("es", "CL")
                    ).format(Date())

                    paint.textSize = ancho * 0.16f
                    paint.typeface = Typeface.create(
                        "sans-serif-light",
                        Typeface.NORMAL
                    )

                    canvas.drawText(
                        hora,
                        ancho / 2,
                        alto * 0.22f,
                        paint
                    )

                    paint.textSize = ancho * 0.045f
                    canvas.drawText(
                        "Casa-Lumi",
                        ancho / 2,
                        alto * 0.28f,
                        paint
                    )
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas)
                }
            }
        }
    }
}
