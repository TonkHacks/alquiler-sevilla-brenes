package com.tonkhacks.alquilersevilla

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

object NotificationHelper {
    private const val CHANNEL_ID = "new_matches_channel"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun canNotify(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showMarketChangesNotification(
        context: Context,
        newCandidates: List<Candidate>,
        newlyRetired: List<RetiredListing>
    ) {
        if ((newCandidates.isEmpty() && newlyRetired.isEmpty()) || !canNotify(context)) return
        ensureChannel(context)

        val titleParts = mutableListOf<String>()
        if (newCandidates.isNotEmpty()) titleParts.add("${newCandidates.size} nuevo(s)")
        if (newlyRetired.isNotEmpty()) titleParts.add("${newlyRetired.size} salido(s)")
        val title = "Alquiler SVQ/Brenes: ${titleParts.joinToString(" · ")}"

        val lines = mutableListOf<String>()
        newCandidates.take(3).forEach {
            lines.add("🆕 ${it.municipio} · ${it.precioMensualEur} € (Nivel ${it.nivelSeguridad})")
        }
        newlyRetired.take(3).forEach {
            lines.add("❌ Retirado: ${it.municipio} · ${it.precioMensualEur} €")
        }

        postNotification(context, 1001, title, lines.joinToString("\n"))
    }

    fun showTestNotification(context: Context): Boolean {
        if (!canNotify(context)) return false
        ensureChannel(context)
        postNotification(
            context,
            1002,
            "Aviso de prueba activado",
            "Recibirás notificaciones cuando entren pisos nuevos o salgan del mercado en Sevilla o Brenes."
        )
        return true
    }

    private fun postNotification(context: Context, id: Int, title: String, body: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_home)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(id, notification)
    }
}
