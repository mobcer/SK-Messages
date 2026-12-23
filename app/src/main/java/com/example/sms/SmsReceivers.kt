package com.example.sms

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.provider.Telephony
import com.example.data.MessagesRepository
import com.example.data.local.AppDatabase
import com.example.data.preferences.AppSettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmsDeliverReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) return
    val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
    if (messages.isEmpty()) return

    val pendingResult = goAsync()
    val grouped = messages.groupBy { it.originatingAddress.orEmpty() }
    val appContext = context.applicationContext
    val repo =
      MessagesRepository(
        context = appContext,
        db = AppDatabase.getInstance(appContext),
        settingsRepository = AppSettingsRepository(appContext),
      )

    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        for ((address, parts) in grouped) {
          if (address.isBlank()) continue
          val body = parts.joinToString(separator = "") { it.messageBody.orEmpty() }
          val timestamp = parts.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()
          val outcome =
            repo.processIncomingMessage(
              rawAddress = address,
              body = body,
              timestamp = timestamp,
              isSimulated = false,
            )
          val systemSmsId =
            DefaultSmsHelper.persistIncomingToSystemProvider(
              context = appContext,
              address = address,
              body = body,
              timestamp = timestamp,
              isSpam = outcome.filteredAsSpam,
            )
          if (systemSmsId != null && outcome.messageId > 0L) {
            repo.attachSystemSmsId(outcome.messageId, systemSmsId)
          }
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}

class MmsWapPushReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    // Required receiver declaration for Android ROLE_SMS default SMS handler eligibility.
  }
}

class HeadlessSmsSendService : Service() {
  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == "android.intent.action.RESPOND_VIA_MESSAGE") {
      val recipient = intent.data?.schemeSpecificPart
      val message = intent.getStringExtra(Intent.EXTRA_TEXT)
      if (!recipient.isNullOrBlank() && !message.isNullOrBlank()) {
        val appContext = applicationContext
        val repo =
          MessagesRepository(
            context = appContext,
            db = AppDatabase.getInstance(appContext),
            settingsRepository = AppSettingsRepository(appContext),
          )
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
          val convId = repo.startOrGetConversation(recipient)
          repo.sendMessage(convId, message)
          stopSelf(startId)
        }
        return START_NOT_STICKY
      }
    }
    stopSelf(startId)
    return START_NOT_STICKY
  }
}
