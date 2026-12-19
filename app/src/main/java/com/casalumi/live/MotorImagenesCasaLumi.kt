package com.casalumi.live

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

class MotorImagenesCasaLumi(context: Context) {

    private val cache = File(
        context.cacheDir,
        "casa-lumi-recursos"
    )

    private val gestor = GestorRecursosCasaLumi(cache)

    fun cargarCatalogo(
        resultado: (Result<Map<String, List<String>>>) -> Unit
    ) {
        gestor.cargarHabitaciones(resultado)
    }

    fun cargarImagen(
        ruta: String,
        resultado: (Result<Bitmap>) -> Unit
    ) {
        gestor.descargarImagen(ruta) { descarga ->

            descarga.fold(
                onSuccess = { archivo ->

                    val bitmap = BitmapFactory.decodeFile(
                        archivo.absolutePath
                    )

                    if (bitmap != null) {
                        resultado(Result.success(bitmap))
                    } else {
                        resultado(
                            Result.failure(
                                Exception("No se pudo interpretar la imagen: $ruta")
                            )
                        )
                    }
                },

                onFailure = { error ->
                    resultado(Result.failure(error))
                }
            )
        }
    }

    fun obtenerCache(): File {
        return cache
    }
}
