package com.learn.imajireborn.notif

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.learn.imajireborn.connect.RetrofitClient
import com.learn.imajireborn.models.Notification
import com.learn.imajireborn.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        Log.d("ReminderReceiver", "Alarm received")

        // Tampilkan notifikasi lokal
        NotificationHelper.showNotification(
            context = context,
            title = "Latihan hari ini",
            message = "Ayo mulai latihan menggambarmu sekarang!"
        )

        // Kirim notifikasi ke Supabase
        sendNotificationToDatabase(context)
    }

    private fun sendNotificationToDatabase(context: Context) {
        val prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val userId = prefs.getString("user_id", null)

        if (userId != null) {
            val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())

            val notification = Notification(
                id = UUID.randomUUID().toString(),
                title = "Latihan hari ini",
                message = "Ayo mulai latihan menggambarmu sekarang!",
                created_at = now,
                is_read = false,
                user_id = userId
            )

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val response = RetrofitClient.api.postNotification(notification)
                    if (response.isSuccessful) {
                        Log.d("NotifAPI", "Notifikasi berhasil dikirim ke Supabase")
                    } else {
                        Log.e("NotifAPI", "Gagal kirim: ${response.code()} - ${response.errorBody()?.string()}")
                    }
                } catch (e: Exception) {
                    Log.e("NotifAPI", "Error mengirim notifikasi", e)
                }
            }
        } else {
            Log.w("NotifAPI", "User ID tidak ditemukan di SharedPreferences.")
        }
    }
}
