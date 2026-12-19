package com.casalumi.live

import java.io.File

class GestorRecursosCasaLumi(
    carpetaCache: File
) {
    private val catalogo = CatalogoCasaLumi(carpetaCache)
    private val descargador = DescargadorImagenes(carpetaCache)

    /**
     * Carga todas las imágenes y las organiza
     * según su carpeta original dentro de assets.
     */
    fun cargarHabitaciones(
        resultado: (Result<Map<String, List<String>>>) -> Unit
    ) {
        catalogo.cargarCatalogo { respuesta ->

            respuesta.fold(
                onSuccess = { rutas ->

                    val habitaciones =
                        rutas
                            .filter { it.startsWith("assets/") }
                            .groupBy { ruta ->
                                val partes = ruta.split("/")
                                partes.getOrNull(1) ?: "otros"
                            }
                            .mapValues { (_, archivos) ->
                                archivos.sorted()
                            }

                    resultado(Result.success(habitaciones))
                },

                onFailure = { error ->
                    resultado(Result.failure(error))
                }
            )
        }
    }

    /**
     * Descarga una imagen original y la guarda
     * en la caché local del teléfono.
     */
    fun descargarImagen(
        ruta: String,
        resultado: (Result<File>) -> Unit
    ) {
        if (!ruta.startsWith("assets/")) {
            resultado(
                Result.failure(
                    IllegalArgumentException("Ruta de imagen no válida")
                )
            )
            return
        }

        descargador.descargar(ruta, resultado)
    }

    /**
     * Busca los recursos de una carpeta.
     */
    fun obtenerRecursos(
        habitaciones: Map<String, List<String>>,
        carpeta: String
    ): List<String> {
        return habitaciones[carpeta] ?: emptyList()
    }

    /**
     * Devuelve los nombres de todas las carpetas
     * encontradas en el catálogo.
     */
    fun obtenerCarpetas(
        habitaciones: Map<String, List<String>>
    ): List<String> {
        return habitaciones.keys.sorted()
    }
}
