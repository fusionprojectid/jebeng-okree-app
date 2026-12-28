package com.jebengokree.pos.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.jebengokree.pos.MainActivity
import com.jebengokree.pos.R
import com.jebengokree.pos.data.local.AppDatabase
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class CateringReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        ensureChannel(applicationContext)
        val db = AppDatabase.getInstance(applicationContext)
        val orders = db.cateringDao().observeAll().first()
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L
        val twoHoursMs = 2 * 60 * 60 * 1000L
        val prefs = applicationContext.getSharedPreferences("jop_catering_notif", Context.MODE_PRIVATE)
        val fmt = SimpleDateFormat("dd/MM HH:mm", Locale("id", "ID"))

        orders.filter { it.status in listOf("CONFIRMED", "PREPARING", "READY") }.forEach { order ->
            val diff = order.scheduledAt - now
            if (diff in 0..oneDayMs) {
                val tier = if (diff <= twoHoursMs) "2H" else "24H"
                val key = "notified_${order.id}_$tier"
                if (!prefs.getBoolean(key, false)) {
                    val label = if (tier == "2H") "Kurang dari 2 Jam Lagi" else "Jadwal Katering Besok / Hari Ini"
                    val mode = if (order.serviceType == "DELIVERY") "Diantar" else "Ambil Sendiri"
                    val timeStr = fmt.format(Date(order.scheduledAt))
                    showNotification(
                        context = applicationContext,
                        notifId = (order.id.toInt() * 10) + if (tier == "2H") 2 else 1,
                        title = "Pengingat Katering • $label",
                        body = "${order.customerName} ($mode) • Jadwal $timeStr"
                    )
                    prefs.edit().putBoolean(key, true).apply()
                }
            }
        }
        return Result.success()
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat Katering",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pengingat jadwal pesanan katering H-1 dan 2 jam sebelumnya"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(context: Context, notifId: Int, title: String, body: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notif)
        }
    }

    companion object {
        private const val CHANNEL_ID = "jop_catering_reminders"
        private const val WORK_NAME = "jop_catering_reminder_periodic"

        fun schedulePeriodicCheck(context: Context) {
            val req = PeriodicWorkRequestBuilder<CateringReminderWorker>(1, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                req
            )
        }

        fun triggerImmediateCheck(context: Context) {
            val req = OneTimeWorkRequestBuilder<CateringReminderWorker>().build()
            WorkManager.getInstance(context).enqueue(req)
        }
    }
}
