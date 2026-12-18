package com.alita.ai

import android.Manifest
import android.accessibilityservice.AccessibilityService
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.service.notification.NotificationListenerService
import android.view.accessibility.AccessibilityEvent
import java.util.Calendar

object Alarms {
    val NAMES = listOf("Fajr", "Zuhr", "Asr", "Isha")

    private fun pi(ctx: Context, i: Int): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, 100 + i,
            Intent(ctx, AlarmReceiver::class.java).putExtra("idx", i),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun rescheduleAll(ctx: Context, minLead: Long = 0L) {
        val s = Store(ctx)
        for (i in 0..3) {
            if (s.prayerOn(i) && s.prayerHour(i) >= 0) schedule(ctx, i, s.prayerHour(i), s.prayerMinute(i), minLead)
            else cancel(ctx, i)
        }
    }

    private fun schedule(ctx: Context, i: Int, h: Int, m: Int, minLead: Long) {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, h)
        c.set(Calendar.MINUTE, m)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        if (c.timeInMillis <= System.currentTimeMillis() + minLead) c.add(Calendar.DAY_OF_YEAR, 1)
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val show = PendingIntent.getActivity(ctx, 200, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        am.setAlarmClock(AlarmManager.AlarmClockInfo(c.timeInMillis, show), pi(ctx, i))
    }

    private fun cancel(ctx: Context, i: Int) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi(ctx, i))
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val i = intent.getIntExtra("idx", 0).coerceIn(0, 3)
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("namaz", "Namaz alarms", NotificationManager.IMPORTANCE_HIGH))
        val open = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val name = Alarms.NAMES[i]
        val n = Notification.Builder(ctx, "namaz")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("$name ka waqt")
            .setContentText("${Store(ctx).callName}, $name ka waqt ho gaya.")
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        val allowed = Build.VERSION.SDK_INT < 33 ||
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (allowed) nm.notify(500 + i, n)
        Alarms.rescheduleAll(ctx, 90_000L)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        Alarms.rescheduleAll(ctx)
    }
}

// Abhi sirf system mein register hoti hain taake permission di ja sake; kaam agle stage mein.
class AlitaNotificationListener : NotificationListenerService()

class AlitaAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
