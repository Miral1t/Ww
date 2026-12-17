package com.example

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import com.example.widget.CountdownCalculator
import com.example.widget.WidgetSettingsRepository
import java.util.Calendar
import kotlin.math.max
import kotlin.math.roundToInt

class NewYearJagerWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
        scheduleNextMinuteAlarm(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleNextMinuteAlarm(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelAlarm(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH_WIDGET,
            ACTION_TICK_WIDGET,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED -> {
                updateAllWidgets(context)
                if (activeWidgetIds(context).isNotEmpty()) {
                    scheduleNextMinuteAlarm(context)
                }
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.example.ACTION_REFRESH_JAGER_WIDGET"
        const val ACTION_TICK_WIDGET = "com.example.ACTION_TICK_JAGER_WIDGET"
        private const val ALARM_REQUEST_CODE = 202701

        fun activeWidgetIds(context: Context): IntArray {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, NewYearJagerWidget::class.java)
            return manager.getAppWidgetIds(component)
        }

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = activeWidgetIds(context)
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        fun scheduleNextMinuteAlarm(context: Context) {
            val appContext = context.applicationContext
            val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

            val triggerAtMillis = Calendar.getInstance().apply {
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, 1)
            }.timeInMillis

            val pendingIntent = tickPendingIntent(appContext)

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC,
                        triggerAtMillis,
                        pendingIntent,
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC,
                        triggerAtMillis,
                        pendingIntent,
                    )
                }
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC,
                    triggerAtMillis,
                    pendingIntent,
                )
            }
        }

        fun cancelAlarm(context: Context) {
            val appContext = context.applicationContext
            val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            alarmManager.cancel(tickPendingIntent(appContext))
        }

        private fun tickPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, NewYearJagerWidget::class.java).apply {
                action = ACTION_TICK_WIDGET
            }
            return PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
        ) {
            val settings = WidgetSettingsRepository(context).load()
            val snapshot = CountdownCalculator.compute(
                targetPreset = settings.targetPreset,
                trackTheme = settings.trackTheme,
            )

            val views = RemoteViews(context.packageName, R.layout.widget_new_year_jager)
            views.setTextViewText(
                R.id.tvProgress,
                context.getString(R.string.widget_progress_format, snapshot.percentInt),
            )
            views.setTextViewText(R.id.tvTargetDate, snapshot.targetPreset.shortLabel)
            views.setTextViewText(R.id.tvRunner, snapshot.trackTheme.runnerEmoji)
            views.setTextViewText(R.id.tvGoal, snapshot.trackTheme.goalEmoji)

            val timerText = if (snapshot.isFinished) {
                context.getString(R.string.widget_done_timer)
            } else {
                context.getString(
                    R.string.widget_timer_format,
                    snapshot.days,
                    snapshot.hours,
                    snapshot.minutes,
                )
            }
            views.setTextViewText(R.id.tvTimer, timerText)
            views.setProgressBar(R.id.progressTrack, 100, snapshot.percentInt, false)

            // Adapt runner travel distance to the widget's current width in dp.
            val options: Bundle? = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val widgetMinWidthDp =
                (options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 260) ?: 260)
                    .coerceIn(180, 480)
            // Card padding (28dp) + track padding (16dp) + runner & goal emoji slots (~84dp).
            val travelDistanceDp = max(80, widgetMinWidthDp - 128)
            val density = context.resources.displayMetrics.density
            val shiftPx = (travelDistanceDp * density * snapshot.progress).roundToInt()
            views.setViewPadding(R.id.runnerContainer, shiftPx, 0, 0, 0)

            // Tapping the widget body opens the live companion app.
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widgetRoot, openAppPendingIntent)

            // Tapping the refresh icon immediately recalculates and updates all widgets.
            val refreshIntent = Intent(context, NewYearJagerWidget::class.java).apply {
                action = ACTION_REFRESH_WIDGET
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.btnRefreshWidget, refreshPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
