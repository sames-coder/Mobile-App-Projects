package com.example.budilnikapp.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.budilnikapp.AlarmDismissActivity
import com.example.budilnikapp.R

class AlarmService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null

    companion object {
        const val CHANNEL_ID = "alarm_channel"
        const val NOTIFICATION_ID = 1
        const val ACTION_DISMISS = "com.example.budilnikapp.ACTION_DISMISS"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 1. Agar bildirishnomadagi tugma bosilsa (ACTION_DISMISS)
        if (intent?.action == ACTION_DISMISS) {
            stopAlarm()
            return START_NOT_STICKY
        }

        // 2. Kanal va Notificationni birinchi bo'lib tayyorlash (Crash bo'lmasligi uchun)
        createNotificationChannel()

        // --- ACTIVITY OCHISH UCHUN (Matematik masala uchun) ---
        val activityIntent = Intent(this, AlarmDismissActivity::class.java)
        val activityPendingIntent = PendingIntent.getActivity(
            this, 0, activityIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // --- TO'G'RIDAN-TO'G'RI TO'XTATISH TUGMASI UCHUN ---
        val stopIntent = Intent(this, AlarmService::class.java).apply {
            action = ACTION_DISMISS // Servisni o'zini qayta chaqiradi
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 1, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("⏰ Budilnik")
            .setContentText("Vaqt keldi!")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setContentIntent(activityPendingIntent) // Xabarni o'zini bossa Activity ochiladi
            .addAction(R.drawable.ic_launcher_foreground, "O'chirish", stopPendingIntent) // Tugmani bossa to'xtaydi
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setFullScreenIntent(activityPendingIntent, true) // Ekran yopiq bo'lsa Activity chiqadi
            .build()

        // 3. Foregroundni boshlash (Android 14+ talabi bo'yicha turini ko'rsatib)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        // 4. Musiqani boshlash
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(this, R.raw.budilnik_iti).apply {
                isLooping = true
                start()
            }
        }

        turnScreenOn()

        return START_STICKY
    }

    private fun stopAlarm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        wakeLock?.release() // 🔓 WakeLock bo‘shatildi
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarm Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun turnScreenOn() {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.FULL_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE,
            "BudilnikApp::AlarmWakeLock"
        )
        wakeLock?.acquire(10 * 60 * 1000L) // 10 minut
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
