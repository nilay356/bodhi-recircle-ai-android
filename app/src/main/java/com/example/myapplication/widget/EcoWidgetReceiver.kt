package com.example.myapplication.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.myapplication.MainActivity
import com.example.myapplication.R

class EcoWidgetReceiver : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            try {
                val views = RemoteViews(context.packageName, R.layout.widget_eco)

                // Get data from SharedPreferences
                val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
                val scanCount = prefs.getInt("scan_count", 0)
                val ecoScore = prefs.getInt("avg_eco_score", 0)
                val co2Saved = prefs.getFloat("co2_saved", 0f)

                // Set text values
                views.setTextViewText(R.id.widget_scan_count, "$scanCount")
                views.setTextViewText(R.id.widget_eco_score, "$ecoScore/10")
                views.setTextViewText(R.id.widget_co2, "${String.format("%.1f", co2Saved)} kg")

                // Open app on widget click
                val openAppIntent = Intent(context, MainActivity::class.java)
                val openAppPendingIntent = PendingIntent.getActivity(
                    context,
                    0,
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent)

                // Scan button click
                val scanIntent = Intent(context, MainActivity::class.java).apply {
                    putExtra("navigate_to", "scanner")
                }
                val scanPendingIntent = PendingIntent.getActivity(
                    context,
                    1,
                    scanIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_scan_button, scanPendingIntent)

                // Update the widget
                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}