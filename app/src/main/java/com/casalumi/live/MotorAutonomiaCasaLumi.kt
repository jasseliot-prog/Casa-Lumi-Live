package com.casalumi.live

import java.util.Calendar
import kotlin.random.Random

data class EstadoLumi(
    val habitacion: String,
    val actividad: String,
    val emocion: String,
    val rutina: String,
    val ambiente: String,
    val vestuario: String,
    val nombreVestuario: String,
    val diario: String,
    val actualizado: Long,
    val siguienteCambio: Long
)

class MotorAutonomiaCasaLumi {

    private val actividades = mapOf(
        "dormitorio" to listOf(
            "Dormir",
            "Descansar",
            "Cambiarse de ropa"
        ),
        "sala" to listOf(
            "Leer un libro",
            "Usar notebook",
            "Descansar en sillón",
            "Ver película",
            "Escuchar música",
            "Tejer",
            "Organizar sus cosas"
        ),
        "cocina" to listOf(
            "Preparar desayuno",
            "Preparar almuerzo",
            "Preparar comida",
            "Preparar once",
            "Tomar once",
            "Ordenar la cocina"
        ),
        "bano" to listOf(
            "Lavarse la cara",
            "Cepillarse los dientes",
            "Peinarse"
        ),
        "lavanderia" to listOf(
            "Lavar ropa",
            "Doblar ropa",
            "Ordenar ropa"
        ),
        "patio" to listOf(
            "Regar las plantas",
            "Cuidar a Lulú",
            "Disfrutar del jardín"
        ),
        "escritorio" to listOf(
            "Escribir",
            "Dibujar",
            "Organizar tareas",
            "Usar notebook"
        )
    )

    private fun elegir(lista: List<String>): String {
        return lista.random()
    }

    fun obtenerAmbiente(): String {
        val hora = Calendar.getInstance()
            .get(Calendar.HOUR_OF_DAY)

        return when {
            hora >= 6 && hora < 12 -> "dia"
            hora >= 12 && hora < 20 -> "tarde"
            else -> "noche"
        }
    }

    private fun obtenerRutina(minutos: Int): String {
        return when {
            minutos >= 1380 || minutos < 420 -> "dormir"
            minutos < 480 -> "aseo"
            minutos < 540 -> "desayuno"
            minutos in 720 until 840 -> "almuerzo"
            minutos in 1140 until 1170 -> "preparar-once"
            minutos in 1170 until 1200 -> "tomar-once"
            minutos in 1200 until 1215 -> "ordenar-cocina"
            minutos in 1350 until 1365 -> "aseo-nocturno"
            minutos in 1365 until 1380 -> "descanso-nocturno"
            minutos >= 1215 -> "noche-libre"
            else -> "dia-libre"
        }
    }

    fun crearActividad(
        vestuario: String = "primavera",
        nombreVestuario: String = "Primavera"
    ): EstadoLumi {

        val ahora = Calendar.getInstance()
        val minutos =
            ahora.get(Calendar.HOUR_OF_DAY) * 60 +
            ahora.get(Calendar.MINUTE)

        val rutina = obtenerRutina(minutos)

        var habitacion: String
        var actividad: String
        var emocion: String

        when (rutina) {
            "dormir" -> {
                habitacion = "dormitorio"
                actividad = "Dormir"
                emocion = "Soñolienta"
            }

            "aseo" -> {
                habitacion = "bano"
                actividad = elegir(actividades.getValue("bano"))
                emocion = "Tranquila"
            }

            "desayuno" -> {
                habitacion = "cocina"
                actividad = "Preparar desayuno"
                emocion = "Feliz"
            }

            "almuerzo" -> {
                habitacion = "cocina"
                actividad = "Preparar almuerzo"
                emocion = "Feliz"
            }

            "preparar-once" -> {
                habitacion = "cocina"
                actividad = "Preparar once"
                emocion = "Feliz"
            }

            "tomar-once" -> {
                habitacion = "cocina"
                actividad = "Tomar once"
                emocion = "Tranquila"
            }

            "ordenar-cocina" -> {
                habitacion = "cocina"
                actividad = "Ordenar la cocina"
                emocion = "Tranquila"
            }

            "aseo-nocturno" -> {
                habitacion = "bano"
                actividad = "Cepillarse los dientes"
                emocion = "Relajada"
            }

            "descanso-nocturno" -> {
                habitacion = "dormitorio"
                actividad = "Descansar"
                emocion = "Soñolienta"
            }

            "noche-libre" -> {
                val opciones = mapOf(
                    "dormitorio" to listOf(
                        "Descansar",
                        "Cambiarse de ropa"
                    ),
                    "sala" to actividades.getValue("sala"),
                    "cocina" to listOf("Ordenar la cocina"),
                    "bano" to actividades.getValue("bano"),
                    "escritorio" to actividades.getValue("escritorio"),
                    "patio" to listOf(
                        "Disfrutar del jardín",
                        "Cuidar a Lulú"
                    ),
                    "lavanderia" to listOf(
                        "Doblar ropa",
                        "Ordenar ropa"
                    )
                )

                habitacion = elegir(opciones.keys.toList())
                actividad = elegir(opciones.getValue(habitacion))
                emocion = elegir(
                    listOf("Relajada", "Tranquila", "Pensativa")
                )
            }

            else -> {
                val opciones = mapOf(
                    "dormitorio" to listOf(
                        "Descansar",
                        "Cambiarse de ropa"
                    ),
                    "sala" to actividades.getValue("sala"),
                    "cocina" to listOf(
                        "Preparar comida",
                        "Ordenar la cocina"
                    ),
                    "lavanderia" to actividades.getValue("lavanderia"),
                    "patio" to actividades.getValue("patio"),
                    "escritorio" to actividades.getValue("escritorio")
                )

                habitacion = elegir(opciones.keys.toList())
                actividad = elegir(opciones.getValue(habitacion))
                emocion = elegir(
                    listOf(
                        "Feliz",
                        "Tranquila",
                        "Pensativa",
                        "Emocionada"
                    )
                )
            }
        }

        val siguiente = Calendar.getInstance()
        siguiente.set(
            Calendar.MINUTE,
            (siguiente.get(Calendar.MINUTE) / 15) * 15 + 15
        )
        siguiente.set(Calendar.SECOND, 0)
        siguiente.set(Calendar.MILLISECOND, 0)

        return EstadoLumi(
            habitacion = habitacion,
            actividad = actividad,
            emocion = emocion,
            rutina = rutina,
            ambiente = obtenerAmbiente(),
            vestuario = vestuario,
            nombreVestuario = nombreVestuario,
            diario = "Ahora estoy disfrutando de mi actividad: ${actividad.lowercase()}. 💜",
            actualizado = System.currentTimeMillis(),
            siguienteCambio = siguiente.timeInMillis
        )
    }
}
