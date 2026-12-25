package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

class TeflPathWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context))
        }
    }

    companion object {
        private const val PREFS_NAME = "teflpath_widget_state"
        private const val KEY_MATCHED = "matched_count"
        private const val KEY_UNSEEN = "unseen_count"
        private const val KEY_APPS = "apps_count"
        private const val KEY_AI_ON = "ai_on"

        fun updateSnapshot(
            context: Context,
            matchedCount: Int,
            unseenCount: Int,
            appsCount: Int,
            aiManagerOn: Boolean
        ) {
            val appContext = context.applicationContext
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_MATCHED, matchedCount)
                .putInt(KEY_UNSEEN, unseenCount)
                .putInt(KEY_APPS, appsCount)
                .putBoolean(KEY_AI_ON, aiManagerOn)
                .apply()

            refreshAll(appContext)
        }

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, TeflPathWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                val views = buildRemoteViews(context)
                for (id in ids) {
                    manager.updateAppWidget(id, views)
                }
            }
        }

        fun requestPinWidget(context: Context): Result<String> = runCatching {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                error("Add the TEFLPath widget from your home screen's Widgets menu.")
            }
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) {
                error("Your launcher does not support pinning widgets directly. Long-press your home screen → Widgets → TEFLPath.")
            }
            val component = ComponentName(context, TeflPathWidgetProvider::class.java)
            val accepted = manager.requestPinAppWidget(component, null, null)
            if (!accepted) {
                error("Could not pin widget. Long-press your home screen → Widgets → TEFLPath.")
            }
            "Follow the launcher prompt to place the TEFLPath widget on your home screen."
        }

        private fun buildRemoteViews(context: Context): RemoteViews {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val matched = prefs.getInt(KEY_MATCHED, 0)
            val unseen = prefs.getInt(KEY_UNSEEN, 0)
            val apps = prefs.getInt(KEY_APPS, 0)
            val aiOn = prefs.getBoolean(KEY_AI_ON, true)

            return RemoteViews(context.packageName, R.layout.widget_teflpath).apply {
                setTextViewText(R.id.widget_jobs_count, matched.toString())
                setTextViewText(R.id.widget_new_count, unseen.toString())
                setTextViewText(R.id.widget_apps_count, apps.toString())
                setTextViewText(R.id.widget_ai_badge, if (aiOn) "AI ON" else "AI OFF")

                setOnClickPendingIntent(R.id.widget_root, createTabIntent(context, "jobs", 100))
                setOnClickPendingIntent(R.id.widget_btn_jobs, createTabIntent(context, "jobs", 101))
                setOnClickPendingIntent(R.id.widget_btn_tracker, createTabIntent(context, "tracker", 102))
                setOnClickPendingIntent(R.id.widget_btn_ai, createTabIntent(context, "assistant", 103))
            }
        }

        private fun createTabIntent(context: Context, tab: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_tab", tab)
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
