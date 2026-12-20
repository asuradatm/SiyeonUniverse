package com.siyeon.universe.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.siyeon.universe.MainActivity
import com.siyeon.universe.R
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

data class Alarm(val id: Int, val hour: Int, val minute: Int, val enabled: Boolean, val sound: String? = null)

/** Alarms are saved on the phone only, in the app's own storage. */
object AlarmStore {
    private const val PREFS = "alarms"
    private const val KEY = "list"

    fun load(context: Context): List<Alarm> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Alarm(
                o.getInt("id"), o.getInt("hour"), o.getInt("minute"), o.getBoolean("enabled"),
                o.optString("sound", "").ifEmpty { null },
            )
        }.sortedWith(compareBy({ it.hour }, { it.minute }))
    }

    fun save(context: Context, alarms: List<Alarm>) {
        val arr = JSONArray()
        alarms.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id).put("hour", it.hour).put("minute", it.minute).put("enabled", it.enabled)
                    .put("sound", it.sound ?: ""),
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
    }
}

object AlarmScheduler {
    const val CHANNEL_ID = "toto_alarm"
    const val EXTRA_ID = "alarm_id"

    fun nextTrigger(alarm: Alarm): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1)
        return cal.timeInMillis
    }

    private fun firePending(context: Context, id: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            id,
            Intent(context, AlarmReceiver::class.java).putExtra(EXTRA_ID, id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    fun schedule(context: Context, alarm: Alarm) {
        val am = context.getSystemService(AlarmManager::class.java)
        if (!alarm.enabled) {
            am.cancel(firePending(context, alarm.id))
            return
        }
        val trigger = nextTrigger(alarm)
        val pending = firePending(context, alarm.id)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
        if (canExact) {
            val show = PendingIntent.getActivity(
                context, alarm.id, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
            )
            am.setAlarmClock(AlarmManager.AlarmClockInfo(trigger, show), pending)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
        }
    }

    fun cancel(context: Context, id: Int) {
        context.getSystemService(AlarmManager::class.java).cancel(firePending(context, id))
    }

    fun scheduleAll(context: Context) {
        AlarmStore.load(context).forEach { schedule(context, it) }
    }

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val ch = NotificationChannel(CHANNEL_ID, "토토 알람", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "알람 시간이 되면 토토가 깨워줘요"
                setSound(null, null)
            }
            nm.createNotificationChannel(ch)
        }
    }
}

/** Runs at alarm time: shows the wake-up screen and sets the same alarm for tomorrow. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(AlarmScheduler.EXTRA_ID, 0)
        AlarmScheduler.ensureChannel(context)

        val ring = Intent(context, AlarmRingActivity::class.java)
            .putExtra(AlarmScheduler.EXTRA_ID, id)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val ringPending = PendingIntent.getActivity(
            context, id, ring, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, AlarmScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app_alarm)
            .setContentTitle("일어날 시간이야!")
            .setContentText("토토가 깨우러 왔어요")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(ringPending, true)
            .setContentIntent(ringPending)
            .setAutoCancel(true)
            .build()
        try {
            context.getSystemService(NotificationManager::class.java).notify(id, notification)
        } catch (e: SecurityException) {
            // Notifications not allowed: nothing else to show from the background.
        }

        AlarmStore.load(context).firstOrNull { it.id == id }?.let { AlarmScheduler.schedule(context, it) }
    }
}

/** After the phone restarts, alarms have to be set again. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) AlarmScheduler.scheduleAll(context)
    }
}
