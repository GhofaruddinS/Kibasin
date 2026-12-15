package com.example.kibasin.notification

import android.Manifest
import android.annotation.SuppressLint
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
import com.example.kibasin.MainActivity
import com.example.kibasin.R
import com.example.kibasin.domain.PesanPengingat

object NotificationHelper {
    const val CHANNEL_ID = "kibasin_pengingat"
    private const val NOTIF_ID = 1001

    fun buatChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_pengingat_nama),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = context.getString(R.string.channel_pengingat_deskripsi) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun punyaIzin(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun tampilkan(context: Context, pesan: PesanPengingat) {
        if (!punyaIzin(context)) return
        val buka = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(pesan.judul)
            .setContentText(pesan.isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(pesan.isi))
            .setContentIntent(buka)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIF_ID, notif)
    }
}
