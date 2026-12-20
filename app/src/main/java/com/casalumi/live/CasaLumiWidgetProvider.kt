package com.casalumi.live

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CasaLumiWidgetProvider : AppWidgetProvider() {

    companion object {
        const val PREFS = "casa_lumi_widget"

        const val HABITACION = "habitacion"
        const val ACTIVIDAD = "actividad"
        const val EMOCION = "emocion"
        const val VESTUARIO = "vestuario"
        const val SIGUIENTE = "siguiente"

        const val ACCION_ACTUALIZAR =
            "com.casalumi.live.ACTUALIZAR"
    }

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        ids.forEach { actualizar(context, manager, it) }
    }

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        super.onReceive(context, intent)

        if (intent.action == ACCION_ACTUALIZAR) {
            val manager = AppWidgetManager.getInstance(context)

            val ids = manager.getAppWidgetIds(
                ComponentName(
                    context,
                    CasaLumiWidgetProvider::class.java
                )
            )

            ids.forEach { actualizar(context, manager, it) }
        }
    }

    private fun actualizar(
        context: Context,
        manager: AppWidgetManager,
        id: Int
    ) {
        val preferencias = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val habitacion = preferencias.getString(
            HABITACION,
            "En casa"
        ) ?: "En casa"

        val actividad = preferencias.getString(
            ACTIVIDAD,
            "Disfrutando de su hogar 💜"
        ) ?: "Disfrutando de su hogar 💜"

        val emocion = preferencias.getString(
            EMOCION,
            "Tranquila"
        ) ?: "Tranquila"

        val vestuario = preferencias.getString(
            VESTUARIO,
            "Sin información"
        ) ?: "Sin información"

        val siguiente = preferencias.getString(
            SIGUIENTE,
            "Por definir"
        ) ?: "Por definir"

        val hora = SimpleDateFormat(
            "HH:mm",
            Locale.getDefault()
        ).format(Date())

        val views = RemoteViews(
            context.packageName,
            R.layout.widget_casa_lumi
        )

        views.setTextViewText(
            R.id.widget_hora,
            hora
        )

        views.setTextViewText(
            R.id.widget_habitacion,
            habitacion
        )

        views.setTextViewText(
            R.id.widget_actividad,
            actividad
        )

        views.setTextViewText(
            R.id.widget_emocion,
            "Emoción: $emocion"
        )

        views.setTextViewText(
            R.id.widget_vestuario,
            "Vestuario: $vestuario"
        )

        views.setTextViewText(
            R.id.widget_siguiente,
            "Próxima actividad: $siguiente"
        )

        val abrirCasa = Intent(
            context,
            MainActivity::class.java
        )

        val pending = PendingIntent.getActivity(
            context,
            id,
            abrirCasa,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        views.setOnClickPendingIntent(
            R.id.widget_contenedor,
            pending
        )

        manager.updateAppWidget(id, views)
    }
}
