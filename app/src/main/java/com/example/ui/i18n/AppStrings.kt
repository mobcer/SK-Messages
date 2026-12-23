package com.example.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.local.ConversationFolder
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AutomaticPreviewMode
import com.example.data.preferences.BubblesMode
import com.example.data.preferences.GroupMessagingMode
import com.example.data.preferences.NotificationPreviewMode
import com.example.data.preferences.SwipeAction
import com.example.data.preferences.ThemeMode
import com.example.domain.spam.CountryDialCode
import com.example.domain.spam.RuleType
import java.util.Locale

fun resolveIsFarsi(language: AppLanguage): Boolean =
  when (language) {
    AppLanguage.ENGLISH -> false
    AppLanguage.FARSI -> true
    AppLanguage.SYSTEM -> Locale.getDefault().language.equals("fa", ignoreCase = true)
  }

@Immutable
interface AppStrings {
  val isFarsi: Boolean
  val appName: String
  val brandSubtitle: String
  val brandCrestDescription: String
  val languageShortToggleEn: String
  val languageShortToggleFa: String
  val themeShortSystem: String
  val themeShortLight: String
  val themeShortDark: String
  val blockedTodayLabel: String
  val blockedAllTimeLabel: String
  val spamStatsSubtitle: String

  // Navigation & Drawer
  val navMessages: String
  val navArchived: String
  val navSpamBlocked: String
  val navBlockingRules: String
  val navSettings: String
  val markAllAsRead: String
  val simulateSms: String
  val openNavMenu: String
  val moreOptions: String
  val back: String
  val close: String
  val cancel: String
  val add: String
  val delete: String
  val allow: String

  // Inbox & Archived
  val searchMessagesHint: String
  val searchArchivedHint: String
  val clearSearch: String
  val clearSelection: String
  val selectedCount: (Int) -> String
  val pin: String
  val mute: String
  val archive: String
  val unarchive: String
  val blockAndReportSpam: String
  val filterAll: String
  val filterUnread: String
  val spamChipLabel: (Int) -> String
  val spamMenuCount: (Int) -> String
  val loadSampleChatsAndRules: String
  val startChat: String
  val defaultSmsBannerTitle: String
  val defaultSmsBannerBody: String
  val setAsDefault: String
  val notNow: String
  val emptyArchivedTitle: String
  val emptyArchivedBody: String
  val emptySearchTitle: String
  val emptyInboxTitle: String
  val emptyInboxBody: String
  val loadSampleChatsBtn: String
  val simulateSmsBtn: String
  val noMessagesYet: String
  val pinnedDesc: String
  val mutedDesc: String
  val selectedDesc: String
  val nowLabel: String
  val todayLabel: String
  val yesterdayLabel: String
  val youPrefix: String

  // Conversation Screen
  val selectConversation: String
  val rcsLabel: String
  val smsLabel: String
  val callSender: String
  val conversationOptions: String
  val details: String
  val unmuteNotifications: String
  val muteNotifications: String
  val notSpamMoveToInbox: String
  val simulateReplyFromSender: String
  val notSpam: String
  val rcsMessageHint: String
  val textMessageHint: String
  val send: String
  val spamBannerTitle: String
  val reasonPrefix: (String) -> String
  val copyCode: (String) -> String
  val copiedCodeSnackbar: (String) -> String
  val conversationDetailsTitle: String
  val detailNumber: (String) -> String
  val detailNormalized: (String) -> String
  val detailFolder: (ConversationFolder) -> String
  val detailMatchedRule: (String) -> String
  val simulatedFollowUpBody: (String) -> String

  // Spam & Blocked Screen
  val spamRulesSubtitle: (Int, Int) -> String
  val analyzeSpamPatternsDesc: String
  val moreSpamOptions: String
  val analyzeSpamMenu: String
  val manageBlockingRules: String
  val spamProtectionSettings: String
  val purgeExpiredMenu: (Int) -> String
  val emptySpamFolder: String
  val blockingRulesFab: String
  val spamSilentBanner: String
  val analyzeSpamButton: String
  val spamIllustrationDesc: String
  val noSpamTitle: String
  val noSpamBody: String
  val addRuleBtn: String
  val testSimulatorBtn: String
  val emptySpamDialogTitle: String
  val emptySpamDialogBody: (Int) -> String
  val deleteAll: String
  val spamFilterAll: String
  val spamFilterNumberRules: String
  val spamFilterContentRules: String
  val spamFilterCountryCodes: String
  val spamFilterManualBlocks: String

  // Spam Analysis Sheet
  val analysisTitle: String
  val analysisSubtitle: String
  val statSpamTexts: String
  val statAvgRiskScore: String
  val statLinksFound: String
  val analysisEmptyMsg: String
  val analysisCoveredMsg: String
  val suggestedRulesHeader: (Int) -> String
  val confidenceMatch: (Int, String) -> String
  val addAllSuggestions: (Int) -> String

  // Blocking Rules Screen
  val blockedNumbersAndRulesTitle: String
  val blockedRulesSubtitle: String
  val exportRulesJsonDesc: String
  val ruleBackupOptionsDesc: String
  val exportRulesJsonFile: String
  val importRulesJsonFile: String
  val copyRulesJsonClipboard: String
  val copiedRulesClipboardSnackbar: (Int) -> String
  val addBlockingRule: String
  val spamPausedBanner: String
  val turnOn: String
  val tabRules: (Int) -> String
  val tabTrusted: (Int) -> String
  val noRulesTitle: String
  val noRulesBody: String
  val createFirstRule: String
  val noWhitelistBody: String
  val alwaysAllowedInInbox: String
  val removeTrustedSenderDesc: String
  val deleteRuleDesc: String
  val filteredCount: (Int) -> String
  val allowTextPreview: (String) -> String
  val allowNumberPreview: (String) -> String
  val anyWebLinkLabel: String

  // Guided Rule Builder
  val createBlockingRule: String
  val editBlockingRule: String
  val stepChooseMatch: String
  val trustedNumberPrefixChip: String
  val trustedKeywordChip: String
  val allowedPhraseLabel: String
  val allowedNumberPrefixLabel: String
  val countryDialCodeLabel: String
  val quickPickCountryLabel: String
  val countryBlockSuffix: (String) -> String
  val startsWithLabel: String
  val endsWithLabel: String
  val seriesContainsLabel: String
  val wildcardHelpers: String
  val anyDigitsChip: String
  val oneDigitChip: String
  val rangePrefixLabel: String
  val rangeStartLabel: String
  val rangeEndLabel: String
  val exactNumberLabel: String
  val keywordsLabel: String
  val matchWholeWordsOnly: String
  val domainLabel: String
  val blockAllLinksChip: String
  val ruleLabelOptional: String
  val stepLiveTest: String
  val sampleSenderNumber: String
  val sampleMessageText: String
  val enterRuleToTest: String
  val liveAllowedMsg: String
  val liveMatchedMsg: String
  val liveNoMatchMsg: String
  val saveRule: String
  val updateRule: String
  val keywordPresets: List<String>

  // Simulate SMS Sheet & New Chat Sheet & Retroactive Dialog
  val simulatorTitle: String
  val simulatorSubtitle: String
  val senderPhoneNumber: String
  val messageBodyLabel: String
  val wouldFilterSpam: String
  val wouldDeliverInbox: String
  val simulateIncomingBtn: String
  val simulatorPresets: List<Triple<String, String, String>>
  val newConversationTitle: String
  val typeNameOrNumber: String
  val sendMessageTo: (String) -> String
  val allowContactsPrompt: String
  val contactsHeader: String
  val recentContactsHeader: String
  val moveExistingDialogTitle: (Int) -> String
  val moveExistingDialogBody: (String) -> String
  val andMoreCount: (Int) -> String
  val moveToSpamBtn: String
  val futureOnlyBtn: String

  // Settings Screen
  val settingsRootTitle: String
  val settingsNotificationsTitle: String
  val settingsRcsTitle: String
  val settingsSpamTitle: String
  val settingsSwipeTitle: String
  val settingsAdvancedTitle: String
  val catMessagingIdentity: String
  val defaultSmsAppTitle: String
  val defaultSmsAppActiveSub: String
  val defaultSmsAppInactiveSub: String
  val rcsChatsTitle: String
  val rcsConnectedSub: String
  val offLabel: String
  val catGeneral: String
  val languageTitle: String
  val languageDialogTitle: String
  val notificationsTitle: String
  val chooseThemeTitle: String
  val dynamicColorTitle: String
  val dynamicColorSub: String
  val bubblesTitle: String
  val outgoingSoundsTitle: String
  val outgoingSoundsSub: String
  val currentCountryTitle: String
  val currentCountrySub: (String) -> String
  val searchCountryLabel: String
  val automaticPreviewsTitle: String
  val spamProtectionTitle: String
  val spamProtectionActiveSub: (Int, Int) -> String
  val pausedLabel: String
  val swipeActionsTitle: String
  val swipeActionsSub: (String, String) -> String
  val pinchToZoomTitle: String
  val pinchToZoomSub: String
  val advancedTitle: String
  val advancedSub: String
  val showNotificationsTitle: String
  val showNotificationsSub: String
  val notificationPreviewTitle: String
  val inAppSoundsTitle: String
  val inAppSoundsSub: String
  val turnOnRcsTitle: String
  val turnOnRcsSub: String
  val sendReadReceiptsTitle: String
  val sendReadReceiptsSub: String
  val showTypingTitle: String
  val showTypingSub: String
  val autoDownloadWifiTitle: String
  val autoDownloadWifiSub: String
  val enableSpamProtectionTitle: String
  val enableSpamProtectionSub: String
  val silentFilteringTitle: String
  val silentFilteringSub: String
  val blockUnknownSendersTitle: String
  val blockUnknownSendersSub: String
  val catSpamRetention: String
  val autoPurgeTitle: String
  val autoPurgeOffSub: String
  val autoPurgeDaysSub: (Int) -> String
  val autoPurgeOffOption: String
  val autoPurgeAfterDaysOption: (Int) -> String
  val purgeExpiredNowTitle: String
  val purgeExpiredNowSub: (Int) -> String
  val manageRulesSettingsTitle: String
  val manageRulesSettingsSub: (Int) -> String
  val catRuleBackup: String
  val exportRulesSettingsTitle: String
  val exportRulesSettingsSub: String
  val importRulesSettingsTitle: String
  val importRulesSettingsSub: String
  val swipeLeftTitle: String
  val swipeRightTitle: String
  val swipeLeftDialogTitle: String
  val swipeRightDialogTitle: String
  val groupMessagingTitle: String
  val autoDownloadMmsTitle: String
  val autoDownloadMmsSub: String
  val autoDownloadMmsRoamingTitle: String
  val autoDownloadMmsRoamingSub: String
  val useSimpleCharsTitle: String
  val useSimpleCharsSub: String
  val deliveryReportsTitle: String
  val deliveryReportsSub: String
  val syncDeviceSmsTitle: String
  val syncDeviceSmsSub: String

  // ViewModel Snackbars
  val syncedDeviceSmsSnackbar: (Int) -> String
  val sampleLoadedSnackbar: String
  val silentlyMovedSpamSnackbar: (String) -> String
  val deliveredInboxSnackbar: (String) -> String
  val blockedGeneric: String
  val allMarkedReadSnackbar: String
  val unmutedSnackbar: String
  val mutedSnackbar: String
  val conversationArchivedSnackbar: String
  val conversationDeletedSnackbar: String
  val movedBackInboxSnackbar: String
  val movedToSpamSnackbar: String
  val markedNotSpamSnackbar: String
  val spamClearedSnackbar: String
  val autoPurgedSnackbar: (Int) -> String
  val noExpiredToPurgeSnackbar: String
  val appliedSuggestionsSnackbar: (Int) -> String
  val ruleSavedSnackbar: String
  val movedMatchingToSpamSnackbar: (Int) -> String
  val ruleSavedFutureSnackbar: String
  val ruleDeletedSnackbar: String
  val removedWhitelistSnackbar: String
  val exportedJsonSnackbar: String
  val exportFailedSnackbar: (String) -> String
  val importedSummarySnackbar: (Int, Int) -> String
  val importFailedSnackbar: (String) -> String
  val unknownError: String
}

fun appStringsFor(isFarsi: Boolean): AppStrings = if (isFarsi) FarsiStrings else EnglishStrings

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }

fun AppLanguage.localizedLabel(isFarsi: Boolean): String =
  when (this) {
    AppLanguage.SYSTEM -> if (isFarsi) "پیش‌فرض سیستم" else "System default"
    AppLanguage.ENGLISH -> "English"
    AppLanguage.FARSI -> "فارسی (Farsi)"
  }

fun ThemeMode.localizedLabel(isFarsi: Boolean): String =
  if (!isFarsi) label
  else
    when (this) {
      ThemeMode.SYSTEM -> "پیش‌فرض سیستم"
      ThemeMode.LIGHT -> "روشن"
      ThemeMode.DARK -> "تیره"
    }

fun NotificationPreviewMode.localizedLabel(isFarsi: Boolean): String =
  if (!isFarsi) label
  else
    when (this) {
      NotificationPreviewMode.SHOW_ALL -> "نمایش نام و متن پیام"
      NotificationPreviewMode.SENDER_ONLY -> "نمایش فقط نام فرستنده"
      NotificationPreviewMode.HIDE_ALL -> "مخفی کردن محتوای حساس"
    }

fun BubblesMode.localizedLabel(isFarsi: Boolean): String =
  if (!isFarsi) label
  else
    when (this) {
      BubblesMode.ALL -> "همه گفتگوها می‌توانند حباب شوند"
      BubblesMode.SELECTED -> "گفتگوهای انتخاب‌شده حباب شوند"
      BubblesMode.NONE -> "هیچ گفتگویی حباب نشود"
    }

fun AutomaticPreviewMode.localizedLabel(isFarsi: Boolean): String =
  if (!isFarsi) label
  else
    when (this) {
      AutomaticPreviewMode.ALL -> "نمایش همه پیش‌نمایش‌ها"
      AutomaticPreviewMode.WEB_LINKS_ONLY -> "فقط پیش‌نمایش لینک‌های وب"
      AutomaticPreviewMode.OFF -> "پیش‌نمایش نشان داده نشود"
    }

fun SwipeAction.localizedLabel(isFarsi: Boolean): String =
  if (!isFarsi) label
  else
    when (this) {
      SwipeAction.ARCHIVE -> "بایگانی"
      SwipeAction.DELETE -> "حذف"
      SwipeAction.MARK_READ_UNREAD -> "خوانده‌شده / خوانده‌نشده"
      SwipeAction.OFF -> "خاموش"
    }

fun GroupMessagingMode.localizedLabel(isFarsi: Boolean): String =
  if (!isFarsi) label
  else
    when (this) {
      GroupMessagingMode.MASS_SMS ->
        "ارسال پیامک به همه گیرندگان و دریافت پاسخ‌های جداگانه (پیامک انبوه)"
      GroupMessagingMode.MMS_GROUP -> "ارسال پاسخ MMS برای همه گیرندگان (گروه MMS)"
    }

fun RuleType.localizedShortTag(isFarsi: Boolean): String =
  if (!isFarsi) shortTag
  else
    when (this) {
      RuleType.ALLOW_EXCEPTION -> "مجاز"
      RuleType.COUNTRY_CODE -> "کشور"
      RuleType.PREFIX -> "پیشوند"
      RuleType.SUFFIX -> "پسوند"
      RuleType.SERIES_CONTAINS -> "سری ارقام"
      RuleType.NUMBER_RANGE -> "بازه"
      RuleType.EXACT -> "دقیق"
      RuleType.KEYWORD -> "کلیدواژه"
      RuleType.LINK_DOMAIN -> "لینک"
    }

fun RuleType.localizedDescription(isFarsi: Boolean): String =
  if (!isFarsi) description
  else
    when (this) {
      RuleType.ALLOW_EXCEPTION ->
        "شماره‌ها یا کلیدواژه‌های منطبق همیشه مجاز می‌شوند و بر قوانین مسدودسازی اولویت دارند."
      RuleType.COUNTRY_CODE ->
        "مسدودسازی همه شماره‌هایی که با کد یک کشور خاص تماس یا پیام می‌دهند."
      RuleType.PREFIX ->
        "مسدودسازی شماره‌هایی که با یک الگو شروع می‌شوند (با پشتیبانی از * و ?)."
      RuleType.SUFFIX ->
        "مسدودسازی شماره‌هایی که به ارقام خاص ختم می‌شوند (با پشتیبانی از * و ?)."
      RuleType.SERIES_CONTAINS ->
        "مسدودسازی شماره‌هایی که یک سری رقم را در هر جای شماره دارند (با * و ?)."
      RuleType.NUMBER_RANGE ->
        "مسدودسازی یک بازه متوالی از شماره‌ها (مثلاً 555-0100 تا 555-0199)."
      RuleType.EXACT -> "مسدودسازی یک شماره تلفن مشخص."
      RuleType.KEYWORD -> "مسدودسازی پیام‌هایی که شامل کلمات یا عبارات هرزنامه هستند."
      RuleType.LINK_DOMAIN ->
        "مسدودسازی پیام‌های دارای دامنه‌های مشکوک، کوتاه‌کننده‌های لینک یا هر لینک وب (*)."
    }

fun CountryDialCode.localizedName(isFarsi: Boolean): String =
  if (!isFarsi) name
  else
    when (isoCode) {
      "US" -> "ایالات متحده / کانادا"
      "GB" -> "بریتانیا"
      "DE" -> "آلمان"
      "FR" -> "فرانسه"
      "ES" -> "اسپانیا"
      "IT" -> "ایتالیا"
      "NL" -> "هلند"
      "SE" -> "سوئد"
      "CH" -> "سوئیس"
      "AU" -> "استرالیا"
      "NZ" -> "نیوزیلند"
      "IN" -> "هند"
      "PK" -> "پاکستان"
      "BD" -> "بنگلادش"
      "IR" -> "ایران"
      "TR" -> "ترکیه"
      "AE" -> "امارات متحده عربی"
      "SA" -> "عربستان سعودی"
      "EG" -> "مصر"
      "NG" -> "نیجریه"
      "ZA" -> "آفریقای جنوبی"
      "JP" -> "ژاپن"
      "KR" -> "کره جنوبی"
      "CN" -> "چین"
      "ID" -> "اندونزی"
      "PH" -> "فیلیپین"
      "VN" -> "ویتنام"
      "BR" -> "برزیل"
      "MX" -> "مکزیک"
      "RU" -> "روسیه"
      else -> name
    }
