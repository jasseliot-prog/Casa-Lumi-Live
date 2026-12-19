
package com.casalumi.live

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class CasaLumiWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        ids.forEach { id ->
            val views = RemoteViews(
                context.packageName,
                R.layout.widget_casa_lumi
            )

            views.setTextViewText(
                R.id.widget_habitacion,
                "CASA-LUMI"
            )
            views.setTextViewText(
                R.id.widget_actividad,
                "Lumi está en casa 💜"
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
}
