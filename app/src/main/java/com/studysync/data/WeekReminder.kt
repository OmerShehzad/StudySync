package com.studysync.data

import android.app.*
import android.content.*
import android.os.Build
import android.content.pm.PackageManager

class WeekReminder : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val active = context.getSharedPreferences("account_registry", 0).getString("active", null)
        if (active != (intent.getStringExtra("account") ?: "legacy")) return
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("week_plan", "University week", NotificationManager.IMPORTANCE_DEFAULT))
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
        val open = PendingIntent.getActivity(context, 0, launch, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = Notification.Builder(context, "week_plan")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Upcoming university activity")
            .setContentText(intent.getStringExtra("title"))
            .setContentIntent(open).setAutoCancel(true).build()
        manager.notify(intent.getIntExtra("id", 0), notification)
    }
    companion object {
        private fun pending(context: Context, record: StudyRecord): PendingIntent {
            val account = (context as? AccountContext)?.accountId ?: "legacy"
            val id = if (account == "legacy") record.hashCode() else 31 * account.hashCode() + record.hashCode()
            val intent = Intent(context, WeekReminder::class.java).putExtra("account", account).putExtra("title", record.title).putExtra("id", id)
            return PendingIntent.getBroadcast(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        fun schedule(context: Context, record: StudyRecord): String {
            val trigger = record.value.toLong() - 30 * 60 * 1000L
            if (trigger <= System.currentTimeMillis()) return "Saved. Reminder time has already passed."
            if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return "Saved without reminder. Enable notifications before adding activities."
            context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending(context, record))
            return "Saved with an approximate 30-minute reminder."
        }
        fun cancel(context: Context, record: StudyRecord) {
            context.getSystemService(AlarmManager::class.java).cancel(pending(context, record))
        }
    }
}
