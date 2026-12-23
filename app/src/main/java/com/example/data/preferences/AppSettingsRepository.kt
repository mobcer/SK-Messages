package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "messages_settings")

class AppSettingsRepository(private val context: Context) {

  private object Keys {
    val APP_LANGUAGE = stringPreferencesKey("app_language")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val NOTIFICATION_PREVIEW = stringPreferencesKey("notification_preview")
    val IN_APP_SOUNDS = booleanPreferencesKey("in_app_sounds")
    val BUBBLES_MODE = stringPreferencesKey("bubbles_mode")
    val OUTGOING_SOUNDS = booleanPreferencesKey("outgoing_sounds")
    val CURRENT_COUNTRY = stringPreferencesKey("current_country")
    val AUTOMATIC_PREVIEWS = stringPreferencesKey("automatic_previews")
    val SWIPE_LEFT = stringPreferencesKey("swipe_left")
    val SWIPE_RIGHT = stringPreferencesKey("swipe_right")
    val PINCH_TO_ZOOM = booleanPreferencesKey("pinch_to_zoom")
    val TEXT_SCALE = floatPreferencesKey("text_scale")

    val RCS_ENABLED = booleanPreferencesKey("rcs_enabled")
    val READ_RECEIPTS = booleanPreferencesKey("read_receipts")
    val TYPING_INDICATORS = booleanPreferencesKey("typing_indicators")
    val RCS_WIFI_AUTO_DL = booleanPreferencesKey("rcs_wifi_auto_dl")

    val SPAM_PROTECTION = booleanPreferencesKey("spam_protection")
    val BLOCK_UNKNOWN = booleanPreferencesKey("block_unknown")
    val SILENT_SPAM = booleanPreferencesKey("silent_spam")
    val AUTO_PURGE_SPAM_DAYS = intPreferencesKey("auto_purge_spam_days")

    val GROUP_MESSAGING = stringPreferencesKey("group_messaging")
    val AUTO_DL_MMS = booleanPreferencesKey("auto_dl_mms")
    val AUTO_DL_MMS_ROAMING = booleanPreferencesKey("auto_dl_mms_roaming")
    val SIMPLE_CHARS = booleanPreferencesKey("simple_chars")
    val DELIVERY_REPORTS = booleanPreferencesKey("delivery_reports")

    val DEFAULT_BANNER_DISMISSED = booleanPreferencesKey("default_banner_dismissed")
    val BLOCKED_TODAY_COUNT = intPreferencesKey("blocked_today_count")
    val BLOCKED_TODAY_EPOCH_DAY = longPreferencesKey("blocked_today_epoch_day")
    val BLOCKED_ALL_TIME_COUNT = intPreferencesKey("blocked_all_time_count")
  }

  val settingsFlow: Flow<AppSettingsState> =
    context.settingsDataStore.data.map { prefs ->
      AppSettingsState(
        appLanguage = enumOrDefault(prefs[Keys.APP_LANGUAGE], AppLanguage.SYSTEM),
        themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.SYSTEM),
        dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
        notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
        notificationPreviewMode =
          enumOrDefault(prefs[Keys.NOTIFICATION_PREVIEW], NotificationPreviewMode.SHOW_ALL),
        inAppSounds = prefs[Keys.IN_APP_SOUNDS] ?: true,
        bubblesMode = enumOrDefault(prefs[Keys.BUBBLES_MODE], BubblesMode.SELECTED),
        outgoingMessageSounds = prefs[Keys.OUTGOING_SOUNDS] ?: true,
        currentCountryCode = prefs[Keys.CURRENT_COUNTRY] ?: "+1",
        automaticPreviews =
          enumOrDefault(prefs[Keys.AUTOMATIC_PREVIEWS], AutomaticPreviewMode.ALL),
        swipeLeftAction = enumOrDefault(prefs[Keys.SWIPE_LEFT], SwipeAction.ARCHIVE),
        swipeRightAction = enumOrDefault(prefs[Keys.SWIPE_RIGHT], SwipeAction.ARCHIVE),
        pinchToZoomText = prefs[Keys.PINCH_TO_ZOOM] ?: true,
        messageTextScale = prefs[Keys.TEXT_SCALE] ?: 1.0f,
        rcsEnabled = prefs[Keys.RCS_ENABLED] ?: true,
        sendReadReceipts = prefs[Keys.READ_RECEIPTS] ?: true,
        showTypingIndicators = prefs[Keys.TYPING_INDICATORS] ?: true,
        autoDownloadOverWifi = prefs[Keys.RCS_WIFI_AUTO_DL] ?: true,
        spamProtectionEnabled = prefs[Keys.SPAM_PROTECTION] ?: true,
        blockUnknownSenders = prefs[Keys.BLOCK_UNKNOWN] ?: false,
        silentSpamFiltering = prefs[Keys.SILENT_SPAM] ?: true,
        autoPurgeSpamDays = prefs[Keys.AUTO_PURGE_SPAM_DAYS] ?: 30,
        groupMessagingMode =
          enumOrDefault(prefs[Keys.GROUP_MESSAGING], GroupMessagingMode.MMS_GROUP),
        autoDownloadMms = prefs[Keys.AUTO_DL_MMS] ?: true,
        autoDownloadMmsRoaming = prefs[Keys.AUTO_DL_MMS_ROAMING] ?: false,
        useSimpleCharacters = prefs[Keys.SIMPLE_CHARS] ?: false,
        deliveryReports = prefs[Keys.DELIVERY_REPORTS] ?: false,
        defaultSmsBannerDismissed = prefs[Keys.DEFAULT_BANNER_DISMISSED] ?: false,
        blockedTodayCount = prefs[Keys.BLOCKED_TODAY_COUNT] ?: 0,
        blockedTodayEpochDay = prefs[Keys.BLOCKED_TODAY_EPOCH_DAY] ?: 0L,
        blockedAllTimeCount = prefs[Keys.BLOCKED_ALL_TIME_COUNT] ?: 0,
      )
    }

  suspend fun setAppLanguage(language: AppLanguage) = edit {
    it[Keys.APP_LANGUAGE] = language.name
  }

  suspend fun updateThemeMode(mode: ThemeMode) = edit { it[Keys.THEME_MODE] = mode.name }

  suspend fun setDynamicColor(enabled: Boolean) = edit { it[Keys.DYNAMIC_COLOR] = enabled }

  suspend fun setNotificationsEnabled(enabled: Boolean) = edit {
    it[Keys.NOTIFICATIONS_ENABLED] = enabled
  }

  suspend fun setNotificationPreviewMode(mode: NotificationPreviewMode) = edit {
    it[Keys.NOTIFICATION_PREVIEW] = mode.name
  }

  suspend fun setInAppSounds(enabled: Boolean) = edit { it[Keys.IN_APP_SOUNDS] = enabled }

  suspend fun setBubblesMode(mode: BubblesMode) = edit { it[Keys.BUBBLES_MODE] = mode.name }

  suspend fun setOutgoingSounds(enabled: Boolean) = edit { it[Keys.OUTGOING_SOUNDS] = enabled }

  suspend fun setCurrentCountryCode(dialCode: String) = edit {
    it[Keys.CURRENT_COUNTRY] = dialCode
  }

  suspend fun setAutomaticPreviews(mode: AutomaticPreviewMode) = edit {
    it[Keys.AUTOMATIC_PREVIEWS] = mode.name
  }

  suspend fun setSwipeLeftAction(action: SwipeAction) = edit {
    it[Keys.SWIPE_LEFT] = action.name
  }

  suspend fun setSwipeRightAction(action: SwipeAction) = edit {
    it[Keys.SWIPE_RIGHT] = action.name
  }

  suspend fun setPinchToZoomText(enabled: Boolean) = edit { it[Keys.PINCH_TO_ZOOM] = enabled }

  suspend fun setMessageTextScale(scale: Float) = edit {
    it[Keys.TEXT_SCALE] = scale.coerceIn(0.8f, 1.8f)
  }

  suspend fun setRcsEnabled(enabled: Boolean) = edit { it[Keys.RCS_ENABLED] = enabled }

  suspend fun setSendReadReceipts(enabled: Boolean) = edit { it[Keys.READ_RECEIPTS] = enabled }

  suspend fun setShowTypingIndicators(enabled: Boolean) = edit {
    it[Keys.TYPING_INDICATORS] = enabled
  }

  suspend fun setAutoDownloadOverWifi(enabled: Boolean) = edit {
    it[Keys.RCS_WIFI_AUTO_DL] = enabled
  }

  suspend fun setSpamProtectionEnabled(enabled: Boolean) = edit {
    it[Keys.SPAM_PROTECTION] = enabled
  }

  suspend fun setBlockUnknownSenders(enabled: Boolean) = edit {
    it[Keys.BLOCK_UNKNOWN] = enabled
  }

  suspend fun setSilentSpamFiltering(enabled: Boolean) = edit { it[Keys.SILENT_SPAM] = enabled }

  suspend fun setAutoPurgeSpamDays(days: Int) = edit { it[Keys.AUTO_PURGE_SPAM_DAYS] = days }

  suspend fun setGroupMessagingMode(mode: GroupMessagingMode) = edit {
    it[Keys.GROUP_MESSAGING] = mode.name
  }

  suspend fun setAutoDownloadMms(enabled: Boolean) = edit { it[Keys.AUTO_DL_MMS] = enabled }

  suspend fun setAutoDownloadMmsRoaming(enabled: Boolean) = edit {
    it[Keys.AUTO_DL_MMS_ROAMING] = enabled
  }

  suspend fun setUseSimpleCharacters(enabled: Boolean) = edit {
    it[Keys.SIMPLE_CHARS] = enabled
  }

  suspend fun setDeliveryReports(enabled: Boolean) = edit { it[Keys.DELIVERY_REPORTS] = enabled }

  suspend fun setDefaultSmsBannerDismissed(dismissed: Boolean) = edit {
    it[Keys.DEFAULT_BANNER_DISMISSED] = dismissed
  }

  suspend fun recordSpamFiltered(count: Int = 1) {
    if (count <= 0) return
    val todayKey = currentLocalDayKey()
    edit { prefs ->
      val savedDay = prefs[Keys.BLOCKED_TODAY_EPOCH_DAY] ?: 0L
      val currentToday = if (savedDay == todayKey) (prefs[Keys.BLOCKED_TODAY_COUNT] ?: 0) else 0
      prefs[Keys.BLOCKED_TODAY_EPOCH_DAY] = todayKey
      prefs[Keys.BLOCKED_TODAY_COUNT] = currentToday + count
      prefs[Keys.BLOCKED_ALL_TIME_COUNT] = (prefs[Keys.BLOCKED_ALL_TIME_COUNT] ?: 0) + count
    }
  }

  private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
    context.settingsDataStore.edit(block)
  }

  private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
    if (raw == null) return default
    return enumValues<T>().firstOrNull { it.name == raw } ?: default
  }

  companion object {
    fun currentLocalDayKey(): Long {
      val cal = Calendar.getInstance()
      return cal.get(Calendar.YEAR) * 1000L + cal.get(Calendar.DAY_OF_YEAR)
    }

    fun startOfTodayMillis(): Long {
      return Calendar.getInstance()
        .apply {
          set(Calendar.HOUR_OF_DAY, 0)
          set(Calendar.MINUTE, 0)
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
        }
        .timeInMillis
    }
  }
}
