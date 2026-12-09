package com.example.budilnikapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        // 1. Intent null emasligini tekshiramiz
        if (intent == null) return

        // 2. Alarm yoqilganligini tekshirish (default true)
        val isEnabled = intent.getBooleanExtra("isEnabled", true)
        val alarmId = intent.getIntExtra("alarmId", -1)

        Log.d("AlarmReceiver", "Budilnik keldi: ID=$alarmId, Enabled=$isEnabled")

        if (!isEnabled) {
            Log.d("AlarmReceiver", "Budilnik o'chirilgan, servis boshlanmaydi.")
            return
        }

        // 3. Servisni boshlash uchun Intent yaratish
        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            // ID ni servisga ham uzatamiz (agar kerak bo'lsa)
            putExtra("alarmId", alarmId)
        }

        // 4. Android versiyasiga qarab servisni ishga tushirish
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } catch (e: Exception) {
            // Ba'zan tizim servisni boshlashga ruxsat bermasligi mumkin (Background restriction)
            Log.e("AlarmReceiver", "Servisni boshlashda xatolik: ${e.message}")
        }
    }
}