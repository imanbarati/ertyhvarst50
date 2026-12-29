package com.example.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

object GardenReminderScheduler {
    private const val CHANNEL_ID = "harvest50_daily_care"
    private const val REQUEST_CODE = 5001

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Garden Care",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Offline dawn watering, hilling, and heatwave shade alerts"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleDailyReminder(
        context: Context,
        hour: Int,
        minute: Int,
        isPersian: Boolean,
        droughtMode: Boolean
    ) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, GardenReminderReceiver::class.java).apply {
            putExtra("is_persian", isPersian)
            putExtra("drought_mode", droughtMode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(4, 21))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, GardenReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun sendTestNotification(context: Context, isPersian: Boolean, droughtMode: Boolean) {
        ensureNotificationChannel(context)
        showNotification(context, isPersian, droughtMode)
    }

    internal fun showNotification(context: Context, isPersian: Boolean, droughtMode: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val openIntent = Intent(context, MainActivity::class.java)
        val contentPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when {
            isPersian && droughtMode -> "یادآور کم‌آبی برداشت ۵۰"
            isPersian -> "یادآور آبیاری سحرگاهی"
            droughtMode -> "Harvest50 Drought Watering Alert"
            else -> "Harvest50 Dawn Garden Check"
        }
        val body = when {
            isPersian && droughtMode -> "اول فقط سیب‌زمینی و لوبیا خشک را با آب کم پای ریشه آبیاری کنید."
            isPersian -> "پیش از گرم‌شدن هوا آبیاری قطره‌ای انجام دهید و ارتفاع بوته سیب‌زمینی را بررسی کنید."
            droughtMode -> "Water Tier-1 potatoes & dried beans directly at the root before sun peak."
            else -> "Deep drip water before 07:30 AM and check potato towers for hilling & shade cloth."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentPending)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.notify(5001, notification)
    }
}

class GardenReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val isPersian = intent.getBooleanExtra("is_persian", false)
        val droughtMode = intent.getBooleanExtra("drought_mode", false)
        GardenReminderScheduler.showNotification(context, isPersian, droughtMode)
    }
}
