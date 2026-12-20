
package com.casalumi.live

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class CasaLumiWidgetProvider : AppWidgetProvider() {

    companion object {
        const val PREFS = "casa_lumi_widget"
        const val HABITACION = "habitacion"
        const val ACTIVIDAD = "actividad"
        const val EMOCION = "emocion"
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

        if (intent.action == "com.casalumi.live.ACTUALIZAR") {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                android.content.ComponentName(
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
            "Lumi está disfrutando de su hogar 💜"
        ) ?: "Lumi está en casa 💜"

        val emocion = preferencias.getString(
            EMOCION,
            "Tranquila"
        ) ?: "Tranquila"

        val views = RemoteViews(
            context.packageName,
            R.layout.widget_casa_lumi
        )

        views.setTextViewText(
            R.id.widget_habitacion,
            habitacion
        )

        views.setTextViewText(
            R.id.widget_actividad,
            "$actividad\n$emocion"
        )

        val intent = Intent(context, MainActivity::class.java)

        val pending = PendingIntent.getActivity(
            context,
            id,
            intent,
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
