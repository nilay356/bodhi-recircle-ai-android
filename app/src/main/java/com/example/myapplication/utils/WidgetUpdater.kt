package com.example.myapplication.utils

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.example.myapplication.widget.EcoWidgetReceiver

object WidgetUpdater {
    fun updateWidget(context: Context, scanCount: Int, avgEcoScore: Int, co2Saved: Float) {
        // Save to SharedPreferences for widget
        val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putInt("scan_count", scanCount)
            .putInt("avg_eco_score", avgEcoScore)
            .putFloat("co2_saved", co2Saved)
            .apply()

        // Update widget
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val widgetComponent = ComponentName(context, EcoWidgetReceiver::class.java)
        val widgetIds = appWidgetManager.getAppWidgetIds(widgetComponent)

        for (widgetId in widgetIds) {
            EcoWidgetReceiver.updateWidget(context, appWidgetManager, widgetId)
        }
    }
}