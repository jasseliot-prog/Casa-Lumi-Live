package com.casalumi.live

import java.util.Calendar

class SelectorFondosCasaLumi {

    private data class Celebracion(
        val nombre: String,
        val archivo: String,
        val inicioMes: Int,
        val inicioDia: Int,
        val finMes: Int,
        val finDia: Int
    )

    private val calendario = listOf(
        Celebracion("Año Nuevo", "ano-nuevo", 12, 26, 1, 1),
        Celebracion("San Valentín", "san-valentin", 2, 14, 2, 14),
        Celebracion("Glorias Navales", "glorias-navales", 5, 21, 5, 21),
        Celebracion("San Pedro", "san-pedro", 6, 29, 6, 29),
        Celebracion("La Tirana", "la-tirana", 7, 16, 7, 16),
        Celebracion("Natalicio de O'Higgins", "ohiggins", 8, 20, 8, 20),
        Celebracion("Ayquina", "ayquina", 9, 8, 9, 8),
        Celebracion("Fiestas Patrias", "fiestas-patrias", 9, 18, 9, 19),
        Celebracion("Halloween", "halloween", 10, 31, 10, 31),
        Celebracion("Todos los Santos", "todos-los-santos", 11, 1, 11, 1),
        Celebracion("Inmaculada Concepción", "inmaculada", 12, 8, 12, 8),
        Celebracion("Navidad", "navidad", 12, 1, 12, 25)
    )

    data class FondoSeleccionado(
        val ruta: String,
        val celebracion: String,
        val momento: String
    )

    private fun fechaEnRango(
        mes: Int,
        dia: Int,
        evento: Celebracion
    ): Boolean {

        val actual = mes * 100 + dia
        val desde = evento.inicioMes * 100 + evento.inicioDia
        val hasta = evento.finMes * 100 + evento.finDia

        return if (desde <= hasta) {
            actual in desde..hasta
        } else {
            actual >= desde || actual <= hasta
        }
    }

    private fun obtenerCelebracion(
        calendar: Calendar
    ): Celebracion? {

        val mes = calendar.get(Calendar.MONTH) + 1
        val dia = calendar.get(Calendar.DAY_OF_MONTH)

        return calendario.firstOrNull {
            fechaEnRango(mes, dia, it)
        }
    }

    fun obtenerMomento(
        calendar: Calendar = Calendar.getInstance()
    ): String {

        val mes = calendar.get(Calendar.MONTH) + 1

        val minutos =
            calendar.get(Calendar.HOUR_OF_DAY) * 60 +
            calendar.get(Calendar.MINUTE)

        val verano = mes >= 9 || mes <= 3

        val inicioDia = if (verano) 405 else 420
        val inicioNoche = if (verano) 1230 else 1095

        return when {
            minutos < inicioDia || minutos >= inicioNoche -> "noche"
            minutos >= 720 -> "tarde"
            else -> "dia"
        }
    }

    fun obtenerCandidatos(
        habitacion: String,
        calendar: Calendar = Calendar.getInstance()
    ): List<FondoSeleccionado> {

        val carpeta = habitacion.lowercase()
        val momento = obtenerMomento(calendar)
        val celebracion = obtenerCelebracion(calendar)

        val candidatos = mutableListOf<FondoSeleccionado>()

        fun agregar(
            archivo: String,
            nombre: String,
            periodo: String
        ) {
            candidatos.add(
                FondoSeleccionado(
                    ruta = "assets/$carpeta/$carpeta-$archivo-$periodo.png",
                    celebracion = nombre,
                    momento = periodo
                )
            )
        }

        if (celebracion != null) {
            agregar(
                celebracion.archivo,
                celebracion.nombre,
                momento
            )
        }

        agregar("vacia", "Normal", momento)

        if (momento != "dia") {
            agregar("vacia", "Normal", "dia")
        }

        return candidatos.distinctBy { it.ruta }
    }
}
