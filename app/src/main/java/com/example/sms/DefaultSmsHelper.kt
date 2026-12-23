package com.example.sms

import android.Manifest
import android.app.role.RoleManager
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.provider.Telephony
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

data class DeviceContact(
  val name: String,
  val phoneNumber: String,
)

data class DeviceSmsRecord(
  val systemId: Long,
  val address: String,
  val body: String,
  val timestamp: Long,
  val isIncoming: Boolean,
  val isRead: Boolean,
)

data class SendSmsOutcome(
  val sent: Boolean,
  val systemSmsId: Long? = null,
)

object DefaultSmsHelper {

  fun listDeviceContacts(context: Context, limit: Int = 100): List<DeviceContact> {
    if (!hasContactsPermission(context)) return emptyList()
    val contacts = mutableListOf<DeviceContact>()
    val seen = mutableSetOf<String>()
    runCatching {
      val projection =
        arrayOf(
          ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
          ContactsContract.CommonDataKinds.Phone.NUMBER,
        )
      context.contentResolver
        .query(
          ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
          projection,
          null,
          null,
          "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC",
        )
        ?.use { cursor ->
          val nameIdx =
            cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
          val numIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
          while (cursor.moveToNext() && contacts.size < limit) {
            val name = cursor.getString(nameIdx).orEmpty().trim()
            val number = cursor.getString(numIdx).orEmpty().trim()
            val dedupKey = "${name.lowercase()}|${number.filter { it.isDigit() || it == '+' }}"
            if (name.isNotEmpty() && number.isNotEmpty() && seen.add(dedupKey)) {
              contacts.add(DeviceContact(name = name, phoneNumber = number))
            }
          }
        }
    }
    return contacts
  }

  fun isDefaultSmsApp(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(RoleManager::class.java)
      roleManager?.isRoleHeld(RoleManager.ROLE_SMS) == true
    } else {
      Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    }
  }

  fun createRequestDefaultSmsIntent(context: Context): Intent? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(RoleManager::class.java)
      if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_SMS)) {
        roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS)
      } else {
        null
      }
    } else {
      Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).apply {
        putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context.packageName)
      }
    }
  }

  fun hasSmsPermissions(context: Context): Boolean {
    val readSms =
      ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) ==
        PackageManager.PERMISSION_GRANTED
    val receiveSms =
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) ==
        PackageManager.PERMISSION_GRANTED
    val sendSms =
      ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) ==
        PackageManager.PERMISSION_GRANTED
    return readSms && receiveSms && sendSms
  }

  fun hasContactsPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
      PackageManager.PERMISSION_GRANTED
  }

  fun lookupContactName(context: Context, rawAddress: String): String? {
    if (!hasContactsPermission(context) || rawAddress.isBlank()) return null
    return runCatching {
        val uri =
          Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(rawAddress),
          )
        context.contentResolver
          .query(uri, arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME), null, null, null)
          ?.use { cursor ->
            if (cursor.moveToFirst()) {
              cursor.getString(0)?.takeIf { it.isNotBlank() }
            } else {
              null
            }
          }
      }
      .getOrNull()
  }

  fun readDeviceSmsMessages(context: Context, limit: Int = 120): List<DeviceSmsRecord> {
    if (
      ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
      return emptyList()
    }
    val results = mutableListOf<DeviceSmsRecord>()
    runCatching {
      val projection =
        arrayOf(
          Telephony.Sms._ID,
          Telephony.Sms.ADDRESS,
          Telephony.Sms.BODY,
          Telephony.Sms.DATE,
          Telephony.Sms.TYPE,
          Telephony.Sms.READ,
        )
      context.contentResolver
        .query(
          Telephony.Sms.CONTENT_URI,
          projection,
          null,
          null,
          "${Telephony.Sms.DATE} DESC",
        )
        ?.use { cursor ->
          val idIdx = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
          val addrIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
          val bodyIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
          val dateIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
          val typeIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.TYPE)
          val readIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.READ)
          while (cursor.moveToNext() && results.size < limit) {
            val address = cursor.getString(addrIdx).orEmpty()
            val body = cursor.getString(bodyIdx).orEmpty()
            if (address.isNotBlank()) {
              val type = cursor.getInt(typeIdx)
              results.add(
                DeviceSmsRecord(
                  systemId = cursor.getLong(idIdx),
                  address = address,
                  body = body,
                  timestamp = cursor.getLong(dateIdx),
                  isIncoming = type == Telephony.Sms.MESSAGE_TYPE_INBOX,
                  isRead = cursor.getInt(readIdx) == 1,
                )
              )
            }
          }
        }
    }
    return results
  }

  fun sendRealSms(
    context: Context,
    destination: String,
    body: String,
    timestamp: Long = System.currentTimeMillis(),
  ): SendSmsOutcome {
    if (
      ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
      return SendSmsOutcome(sent = false)
    }
    return runCatching {
        val smsManager =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
          } else {
            @Suppress("DEPRECATION") SmsManager.getDefault()
          }
        val parts = smsManager.divideMessage(body)
        if (parts.size > 1) {
          smsManager.sendMultipartTextMessage(destination, null, parts, null, null)
        } else {
          smsManager.sendTextMessage(destination, null, body, null, null)
        }
        var insertedId: Long? = null
        if (isDefaultSmsApp(context)) {
          val values =
            ContentValues().apply {
              put(Telephony.Sms.ADDRESS, destination)
              put(Telephony.Sms.BODY, body)
              put(Telephony.Sms.DATE, timestamp)
              put(Telephony.Sms.READ, 1)
            }
          val uri = context.contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI, values)
          insertedId = uri?.let { runCatching { ContentUris.parseId(it) }.getOrNull() }
        }
        SendSmsOutcome(sent = true, systemSmsId = insertedId)
      }
      .getOrDefault(SendSmsOutcome(sent = false))
  }

  fun persistIncomingToSystemProvider(
    context: Context,
    address: String,
    body: String,
    timestamp: Long,
    isSpam: Boolean,
  ): Long? {
    if (!isDefaultSmsApp(context)) return null
    return runCatching {
        val values =
          ContentValues().apply {
            put(Telephony.Sms.ADDRESS, address)
            put(Telephony.Sms.BODY, body)
            put(Telephony.Sms.DATE, timestamp)
            put(Telephony.Sms.READ, if (isSpam) 1 else 0)
          }
        val uri = context.contentResolver.insert(Telephony.Sms.Inbox.CONTENT_URI, values)
        uri?.let { runCatching { ContentUris.parseId(it) }.getOrNull() }
      }
      .getOrNull()
  }
}
