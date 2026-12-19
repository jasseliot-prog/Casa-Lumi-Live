package com.casalumi.live

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.File
import java.util.concurrent.Executors

class CatalogoCasaLumi(
    private val carpetaCache: File
) {
    private val executor = Executors.newSingleThreadExecutor()
    private val principal = Handler(Looper.getMainLooper())

    companion object {
        private const val API =
            "https://api.github.com/repos/jasseliot-prog/Casa-Lumi-Prueba-4/git/trees/main?recursive=1"
    }

    fun cargarCatalogo(
        resultado: (Result<List<String>>) -> Unit
    ) {
        executor.execute {
            try {
                val conexion = URL(API).openConnection()
                    as HttpURLConnection

                conexion.requestMethod = "GET"
                conexion.connectTimeout = 15000
                conexion.readTimeout = 20000
                conexion.setRequestProperty(
                    "Accept",
                    "application/vnd.github+json"
                )
                conexion.setRequestProperty(
                    "User-Agent",
                    "Casa-Lumi-Live"
                )

                val codigo = conexion.responseCode

                if (codigo != 200) {
                    throw Exception(
                        "GitHub respondió con código $codigo"
                    )
                }

                val respuesta = conexion.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                conexion.disconnect()

                val json = JSONObject(respuesta)
                val arbol = json.getJSONArray("tree")
                val imagenes = mutableListOf<String>()

                val extensiones = listOf(
                    ".png",
                    ".jpg",
                    ".jpeg",
                    ".webp"
                )

                for (i in 0 until arbol.length()) {
                    val elemento = arbol.getJSONObject(i)

                    val ruta = elemento.optString("path")
                    val tipo = elemento.optString("type")

                    if (
                        tipo == "blob" &&
                        ruta.startsWith("assets/") &&
                        extensiones.any {
                            ruta.lowercase().endsWith(it)
                        }
                    ) {
                        imagenes.add(ruta)
                    }
                }

                carpetaCache.mkdirs()

                File(
                    carpetaCache,
                    "catalogo_imagenes.txt"
                ).writeText(imagenes.joinToString("\n"))

                principal.post {
                    resultado(Result.success(imagenes))
                }

            } catch (error: Exception) {
                principal.post {
                    resultado(Result.failure(error))
                }
            }
        }
    }
}
