package com.levelup.personal

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

class RoutineReminder(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val ctx = applicationContext
        val type = inputData.getString("type") ?: return Result.success()
        val today = LocalDate.now()
        if (type == "cardio" && !Plan.cardio(today)) return Result.success()
        if (type == "gym" && Plan.gym(today).isEmpty()) return Result.success()
        if (type == "career" && (today < Plan.start || today >= Plan.start.plusDays(90))) return Result.success()
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return Result.success()
        val manager = ctx.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("routine", "Routine reminders", NotificationManager.IMPORTANCE_DEFAULT))
        val intent = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val message = when(type) {
            "cardio" -> "Time for an easy walk or jog if you feel well."
            "gym" -> "Today's gym session is ready. Train at a comfortable load."
            "career" -> "Open your placement topic and log your study session."
            else -> "Wind down and prepare for a restful night."
        }
        manager.notify(type.hashCode(), NotificationCompat.Builder(ctx, "routine").setSmallIcon(R.drawable.ic_levelup)
            .setContentTitle("LEVEL UP • ${type.replaceFirstChar { it.uppercase() }}").setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message)).setContentIntent(intent).setAutoCancel(true).build())
        return Result.success()
    }
}
object Reminders {
    private val slots = listOf(Triple("cardio", 6, 10), Triple("gym", 17, 0), Triple("career", 20, 0), Triple("sleep", 22, 0))
    fun setEnabled(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        slots.forEach { (type, hour, minute) ->
            val name = "levelup-$type"
            if (!enabled) { wm.cancelUniqueWork(name) } else {
                val now = ZonedDateTime.now()
                var next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
                if (!next.isAfter(now)) next = next.plusDays(1)
                val request = PeriodicWorkRequestBuilder<RoutineReminder>(24, TimeUnit.HOURS)
                    .setInitialDelay(Duration.between(now, next).toMillis(), TimeUnit.MILLISECONDS)
                    .setInputData(workDataOf("type" to type)).build()
                wm.enqueueUniquePeriodicWork(name, ExistingPeriodicWorkPolicy.UPDATE, request)
            }
        }
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putBoolean("reminders", enabled).apply()
    }
}
