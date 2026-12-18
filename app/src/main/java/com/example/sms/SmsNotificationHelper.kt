package com.example.sms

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
import com.example.MainActivity
import com.example.R
import com.example.data.preferences.AppSettingsState
import com.example.data.preferences.NotificationPreviewMode
import com.example.ui.i18n.resolveIsFarsi

object SmsNotificationHelper {
  private const val CHANNEL_INCOMING = "messages_incoming"

  fun ensureChannels(context: Context, isFarsi: Boolean = false) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(NotificationManager::class.java) ?: return
      val channel =
        NotificationChannel(
            CHANNEL_INCOMING,
            if (isFarsi) "پیام‌های ورودی" else "Incoming messages",
            NotificationManager.IMPORTANCE_HIGH,
          )
          .apply {
            description =
              if (isFarsi) "اعلان‌های پیامک‌های مورد اعتماد در صندوق ورودی"
              else "Notifications for trusted SMS messages in your Inbox"
            enableVibration(true)
          }
      manager.createNotificationChannel(channel)
    }
  }

  /**
   * Only posts notifications for non-spam messages. Spam-filtered messages are strictly silent.
   */
  fun notifyIncomingMessage(
    context: Context,
    conversationId: Long,
    senderDisplay: String,
    body: String,
    settings: AppSettingsState,
    isMuted: Boolean,
  ) {
    if (!settings.notificationsEnabled || isMuted) return
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
    ) {
      return
    }
    val isFarsi = resolveIsFarsi(settings.appLanguage)
    ensureChannels(context, isFarsi)

    val (title, text) =
      when (settings.notificationPreviewMode) {
        NotificationPreviewMode.SHOW_ALL -> senderDisplay to body
        NotificationPreviewMode.SENDER_ONLY ->
          senderDisplay to (if (isFarsi) "پیام جدید" else "New message")
        NotificationPreviewMode.HIDE_ALL ->
          if (isFarsi) "پیام‌ها" to "یک پیام جدید دریافت شد"
          else "Messages" to "New message received"
      }

    val tapIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("conversation_id", conversationId)
      }
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        conversationId.toInt(),
        tapIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val notification =
      NotificationCompat.Builder(context, CHANNEL_INCOMING)
        .setSmallIcon(R.drawable.ic_messages_shield)
        .setContentTitle(title)
        .setContentText(text)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()

    runCatching {
      NotificationManagerCompat.from(context).notify(conversationId.toInt(), notification)
    }
  }
}
