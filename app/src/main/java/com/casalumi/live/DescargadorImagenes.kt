package com.casalumi.live

import android.net.Uri
import android.os.Handler
import android.os.Looper
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class DescargadorImagenes(
    private val carpetaCache: File
) {
    private val executor = Executors.newSingleThreadExecutor()
    private val principal = Handler(Looper.getMainLooper())

    companion object {
        private const val BASE =
            "https://raw.githubusercontent.com/jasseliot-prog/Casa-Lumi-Prueba-4/main/"
    }

    fun descargar(
        rutaOriginal: String,
        resultado: (Result<File>) -> Unit
    ) {
        executor.execute {
            try {
                val partes = rutaOriginal
                    .split("/")
                    .joinToString("/") { Uri.encode(it) }

                val destino = File(carpetaCache, rutaOriginal)

                if (destino.exists() && destino.length() > 0) {
                    principal.post {
                        resultado(Result.success(destino))
                    }
                    return@execute
                }

                destino.parentFile?.mkdirs()

                val temporal = File(
                    destino.parentFile,
                    destino.name + ".tmp"
                )

                val conexion = URL(BASE + partes)
                    .openConnection() as HttpURLConnection

                conexion.connectTimeout = 15000
                conexion.readTimeout = 30000
                conexion.requestMethod = "GET"
                conexion.setRequestProperty(
                    "User-Agent",
                    "Casa-Lumi-Live"
                )

                try {
                    if (conexion.responseCode != 200) {
                        throw Exception(
                            "No se pudo descargar: $rutaOriginal"
                        )
                    }

                    conexion.inputStream.use { entrada ->
                        temporal.outputStream().use { salida ->
                            entrada.copyTo(salida)
                        }
                    }
                } finally {
                    conexion.disconnect()
                }

                if (temporal.length() <= 0) {
                    temporal.delete()
                    throw Exception("La imagen está vacía")
                }

                if (!temporal.renameTo(destino)) {
                    temporal.copyTo(destino, overwrite = true)
                    temporal.delete()
                }

                principal.post {
                    resultado(Result.success(destino))
                }

            } catch (error: Exception) {
                principal.post {
                    resultado(Result.failure(error))
                }
            }
        }
    }
}
