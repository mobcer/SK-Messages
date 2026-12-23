package com.example.data.preferences

enum class AppLanguage(val label: String) {
  SYSTEM("System default"),
  ENGLISH("English"),
  FARSI("فارسی (Farsi)"),
}

enum class ThemeMode(val label: String) {
  SYSTEM("System default"),
  LIGHT("Light"),
  DARK("Dark"),
}

enum class NotificationPreviewMode(val label: String) {
  SHOW_ALL("Show name and message"),
  SENDER_ONLY("Show name only"),
  HIDE_ALL("Hide sensitive content"),
}

enum class BubblesMode(val label: String) {
  ALL("All conversations can bubble"),
  SELECTED("Selected conversations can bubble"),
  NONE("Nothing can bubble"),
}

enum class AutomaticPreviewMode(val label: String) {
  ALL("Show all previews"),
  WEB_LINKS_ONLY("Show only web link previews"),
  OFF("Don't show previews"),
}

enum class SwipeAction(val label: String) {
  ARCHIVE("Archive"),
  DELETE("Delete"),
  MARK_READ_UNREAD("Mark as read or unread"),
  OFF("Off"),
}

enum class GroupMessagingMode(val label: String) {
  MASS_SMS("Send an SMS reply to all recipients and get individual replies (mass text)"),
  MMS_GROUP("Send an MMS reply to all recipients (group MMS)"),
}

data class AppSettingsState(
  // General (Android 15 Messages Settings)
  val appLanguage: AppLanguage = AppLanguage.SYSTEM,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val dynamicColor: Boolean = true,
  val notificationsEnabled: Boolean = true,
  val notificationPreviewMode: NotificationPreviewMode = NotificationPreviewMode.SHOW_ALL,
  val inAppSounds: Boolean = true,
  val bubblesMode: BubblesMode = BubblesMode.SELECTED,
  val outgoingMessageSounds: Boolean = true,
  val currentCountryCode: String = "+1",
  val automaticPreviews: AutomaticPreviewMode = AutomaticPreviewMode.ALL,
  val swipeLeftAction: SwipeAction = SwipeAction.ARCHIVE,
  val swipeRightAction: SwipeAction = SwipeAction.ARCHIVE,
  val pinchToZoomText: Boolean = true,
  val messageTextScale: Float = 1.0f,
  // RCS Chats
  val rcsEnabled: Boolean = true,
  val sendReadReceipts: Boolean = true,
  val showTypingIndicators: Boolean = true,
  val autoDownloadOverWifi: Boolean = true,
  // Spam Protection
  val spamProtectionEnabled: Boolean = true,
  val blockUnknownSenders: Boolean = false,
  val silentSpamFiltering: Boolean = true,
  val autoPurgeSpamDays: Int = 30,
  // Advanced
  val groupMessagingMode: GroupMessagingMode = GroupMessagingMode.MMS_GROUP,
  val autoDownloadMms: Boolean = true,
  val autoDownloadMmsRoaming: Boolean = false,
  val useSimpleCharacters: Boolean = false,
  val deliveryReports: Boolean = false,
  // Banner dismissal
  val defaultSmsBannerDismissed: Boolean = false,
  // Persistent spam counters (survive emptying spam folder)
  val blockedTodayCount: Int = 0,
  val blockedTodayEpochDay: Long = 0L,
  val blockedAllTimeCount: Int = 0,
)
