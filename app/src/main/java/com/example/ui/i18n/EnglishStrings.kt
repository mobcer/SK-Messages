package com.example.ui.i18n

import com.example.data.local.ConversationFolder

object EnglishStrings : AppStrings {
  override val isFarsi = false
  override val appName = "SK Messages"
  override val brandSubtitle = "Smart Pattern Shield"
  override val brandCrestDescription = "SK Messages Lion and Sun crest"
  override val languageShortToggleEn = "EN"
  override val languageShortToggleFa = "فا"
  override val themeShortSystem = "System"
  override val themeShortLight = "Light"
  override val themeShortDark = "Dark"
  override val blockedTodayLabel = "Moved today"
  override val blockedAllTimeLabel = "All time"
  override val spamStatsSubtitle = "Silently moved to Spam with no notifications"

  override val navMessages = "Messages"
  override val navArchived = "Archived"
  override val navSpamBlocked = "Spam & blocked"
  override val navBlockingRules = "Blocking rules"
  override val navSettings = "Messages settings"
  override val markAllAsRead = "Mark all as read"
  override val simulateSms = "Simulate incoming SMS"
  override val openNavMenu = "Open navigation menu"
  override val moreOptions = "More options"
  override val back = "Back"
  override val close = "Close"
  override val cancel = "Cancel"
  override val add = "Add"
  override val delete = "Delete"
  override val allow = "Allow"

  override val searchMessagesHint = "Search messages"
  override val searchArchivedHint = "Search archived"
  override val clearSearch = "Clear search"
  override val clearSelection = "Clear selection"
  override val selectedCount: (Int) -> String = { "$it selected" }
  override val pin = "Pin"
  override val mute = "Mute"
  override val archive = "Archive"
  override val unarchive = "Unarchive"
  override val blockAndReportSpam = "Move to Spam (no alerts)"
  override val filterAll = "All"
  override val filterUnread = "Unread"
  override val spamChipLabel: (Int) -> String = { "$it spam" }
  override val spamMenuCount: (Int) -> String = { "Spam & blocked ($it)" }
  override val loadSampleChatsAndRules = "Load sample chats & rules"
  override val startChat = "Start chat"
  override val defaultSmsBannerTitle = "Use as your default SMS app"
  override val defaultSmsBannerBody =
    "Enable full SMS/MMS delivery and silently move matching spam to Spam with no alerts."
  override val setAsDefault = "Set as default"
  override val notNow = "Not now"
  override val emptyArchivedTitle = "No archived conversations"
  override val emptyArchivedBody = "Archived threads appear here."
  override val emptySearchTitle = "No matching messages"
  override val emptyInboxTitle = "Your inbox is ready"
  override val emptyInboxBody =
    "Start a chat, simulate an incoming SMS, or load sample conversations and blocking rules."
  override val loadSampleChatsBtn = "Load sample chats"
  override val simulateSmsBtn = "Simulate SMS"
  override val noMessagesYet = "No messages yet"
  override val pinnedDesc = "Pinned"
  override val mutedDesc = "Muted"
  override val selectedDesc = "Selected"
  override val nowLabel = "Now"
  override val todayLabel = "Today"
  override val yesterdayLabel = "Yesterday"
  override val youPrefix = "You: "

  override val selectConversation = "Select a conversation"
  override val rcsLabel = "RCS"
  override val smsLabel = "SMS"
  override val callSender = "Call sender"
  override val conversationOptions = "Conversation options"
  override val details = "Details"
  override val unmuteNotifications = "Unmute notifications"
  override val muteNotifications = "Mute notifications"
  override val notSpamMoveToInbox = "Not spam (move to Inbox)"
  override val simulateReplyFromSender = "Simulate reply from sender"
  override val notSpam = "Not spam"
  override val rcsMessageHint = "RCS message"
  override val textMessageHint = "Text message"
  override val send = "Send"
  override val spamBannerTitle = "Filtered silently to Spam & blocked"
  override val reasonPrefix: (String) -> String = { "Reason: $it" }
  override val copyCode: (String) -> String = { "Copy \"$it\"" }
  override val copiedCodeSnackbar: (String) -> String = { "Copied code $it" }
  override val conversationDetailsTitle = "Conversation details"
  override val detailNumber: (String) -> String = { "Number: $it" }
  override val detailNormalized: (String) -> String = { "Normalized: $it" }
  override val detailFolder: (ConversationFolder) -> String = { "Folder: ${it.name}" }
  override val detailMatchedRule: (String) -> String = { "Matched rule: $it" }
  override val simulatedFollowUpBody: (String) -> String = { "Simulated follow-up message at $it" }

  override val spamRulesSubtitle: (Int, Int) -> String = { count, purge ->
    if (purge > 0) "$count rule(s) • Auto-purge ${purge}d"
    else "$count active blocking rule(s)"
  }
  override val analyzeSpamPatternsDesc = "Analyze spam patterns"
  override val moreSpamOptions = "More spam options"
  override val analyzeSpamMenu = "Analyze spam & suggest rules"
  override val manageBlockingRules = "Manage blocking rules"
  override val spamProtectionSettings = "Spam protection settings"
  override val purgeExpiredMenu: (Int) -> String = { "Purge expired (>${it}d)" }
  override val emptySpamFolder = "Empty spam folder"
  override val blockingRulesFab = "Blocking rules"
  override val spamSilentBanner =
    "Matching messages are moved here silently with no alerts or notifications."
  override val analyzeSpamButton = "Analyze spam & suggest new patterns"
  override val spamIllustrationDesc = "Spam shield illustration"
  override val noSpamTitle = "No spam or blocked messages"
  override val noSpamBody =
    "Add prefix, suffix, digit series, keyword, link, or country-code rules to silently quarantine unwanted texts here."
  override val addRuleBtn = "Add rule"
  override val testSimulatorBtn = "Test simulator"
  override val emptySpamDialogTitle = "Empty Spam & blocked?"
  override val emptySpamDialogBody: (Int) -> String = {
    "All $it quarantined conversation(s) will be permanently deleted."
  }
  override val deleteAll = "Delete all"
  override val spamFilterAll = "All"
  override val spamFilterNumberRules = "Number rules"
  override val spamFilterContentRules = "Keywords & links"
  override val spamFilterCountryCodes = "Country codes"
  override val spamFilterManualBlocks = "Blocked numbers"

  override val analysisTitle = "Spam Pattern Analysis"
  override val analysisSubtitle = "TF-IDF Log-Odds • URL Extraction • Prefix/Range Clustering"
  override val statSpamTexts = "Spam texts"
  override val statAvgRiskScore = "Avg risk score"
  override val statLinksFound = "Links found"
  override val analysisEmptyMsg = "No quarantined spam messages to analyze yet."
  override val analysisCoveredMsg =
    "Your active blocking rules already cover all recurring patterns detected in your spam folder!"
  override val suggestedRulesHeader: (Int) -> String = { "Suggested new blocking rules ($it)" }
  override val confidenceMatch: (Int, String) -> String = { conf, method -> "$conf% match • $method" }
  override val addAllSuggestions: (Int) -> String = { "Add all $it suggested rules" }

  override val blockedNumbersAndRulesTitle = "Blocked numbers & rules"
  override val blockedRulesSubtitle = "Prefixes, suffixes, series, keywords, links & exceptions"
  override val exportRulesJsonDesc = "Export rules JSON"
  override val ruleBackupOptionsDesc = "Rule backup options"
  override val exportRulesJsonFile = "Export rules to JSON file"
  override val importRulesJsonFile = "Import rules from JSON file"
  override val copyRulesJsonClipboard = "Copy rules JSON to clipboard"
  override val copiedRulesClipboardSnackbar: (Int) -> String = {
    "Copied $it rules JSON to clipboard"
  }
  override val addBlockingRule = "Add blocking rule"
  override val spamPausedBanner =
    "Spam protection is paused. Pattern, keyword & country rules are inactive."
  override val turnOn = "Turn on"
  override val tabRules: (Int) -> String = { "Rules ($it)" }
  override val tabTrusted: (Int) -> String = { "Trusted ($it)" }
  override val noRulesTitle = "No blocking rules yet"
  override val noRulesBody =
    "Create guided rules for country codes, prefixes, suffixes, digit series, keywords, links, or allow exceptions."
  override val createFirstRule = "Create first rule"
  override val noWhitelistBody =
    "Senders you mark as \"Not spam\" appear here so they bypass pattern blocking."
  override val alwaysAllowedInInbox = "Always allowed in Inbox"
  override val removeTrustedSenderDesc = "Remove trusted sender"
  override val deleteRuleDesc = "Delete rule"
  override val filteredCount: (Int) -> String = { "$it filtered" }
  override val allowTextPreview: (String) -> String = { "Allow text: \"$it\"" }
  override val allowNumberPreview: (String) -> String = { "Allow number: $it" }
  override val anyWebLinkLabel = "Any web link (http / domain)"

  override val createBlockingRule = "Create blocking rule"
  override val editBlockingRule = "Edit blocking rule"
  override val stepChooseMatch = "1. Choose what to match"
  override val trustedNumberPrefixChip = "Trusted number / prefix"
  override val trustedKeywordChip = "Trusted keyword"
  override val allowedPhraseLabel = "Allowed phrase (e.g. bank otp)"
  override val allowedNumberPrefixLabel = "Allowed number or prefix (e.g. +1800555*)"
  override val countryDialCodeLabel = "Country dial code (e.g. +44, +98, +91)"
  override val quickPickCountryLabel = "Quick pick country"
  override val countryBlockSuffix: (String) -> String = { "$it block" }
  override val startsWithLabel = "Starts with (e.g. +1800 or 0912)"
  override val endsWithLabel = "Ends with (e.g. 0000 or 99?9)"
  override val seriesContainsLabel = "Digit series included (e.g. 8888 or 555?12)"
  override val wildcardHelpers = "Wildcard helpers:"
  override val anyDigitsChip = "* any digits"
  override val oneDigitChip = "? 1 digit"
  override val rangePrefixLabel = "Optional leading prefix (e.g. +1555)"
  override val rangeStartLabel = "Start series (e.g. 0100)"
  override val rangeEndLabel = "End series (e.g. 0199)"
  override val exactNumberLabel = "Exact phone number"
  override val keywordsLabel = "Keywords or phrases (comma-separated)"
  override val matchWholeWordsOnly = "Match whole words only"
  override val domainLabel = "Domain (e.g. bit.ly, tinyurl.com) or * for all links"
  override val blockAllLinksChip = "* Block all links"
  override val ruleLabelOptional = "Rule label (optional, e.g. Telemarketers)"
  override val stepLiveTest = "2. Live test against a sample message"
  override val sampleSenderNumber = "Sample sender number"
  override val sampleMessageText = "Sample message text"
  override val enterRuleToTest = "Enter rule details above to test"
  override val liveAllowedMsg = "ALLOWED — Exception overrides spam rules"
  override val liveMatchedMsg = "MATCHED — Would filter silently to Spam & blocked"
  override val liveNoMatchMsg = "NO MATCH — Would deliver to Inbox"
  override val saveRule = "Save rule"
  override val updateRule = "Update rule"
  override val keywordPresets = listOf("gift card", "claim reward", "overdue", "lottery")

  override val simulatorTitle = "Incoming SMS Simulator"
  override val simulatorSubtitle =
    "Test number patterns, country codes, keywords, and links with a simulated incoming SMS."
  override val senderPhoneNumber = "Sender phone number"
  override val messageBodyLabel = "Message body"
  override val wouldFilterSpam = "Would filter silently to Spam & blocked"
  override val wouldDeliverInbox = "Would deliver to Inbox"
  override val simulateIncomingBtn = "Simulate incoming message"
  override val simulatorPresets =
    listOf(
      Triple("+18005550142", "Toll-free +1800", "FINAL NOTICE: Claim your gift card at bit.ly/claim"),
      Triple("+447700900123", "UK +44", "Parcel delivery fee overdue. Pay at tinyurl.com/pkg"),
      Triple("+15550148", "Series 0100–0199", "Pre-approved loan waiting! Reply YES."),
      Triple("09123450000", "Suffix 0000", "Limited bonus reward expires tonight."),
      Triple("+14155552671", "OTP code", "Your verification code is 739204. Do not share."),
    )
  override val newConversationTitle = "New conversation"
  override val typeNameOrNumber = "Type a name or phone number"
  override val sendMessageTo: (String) -> String = { "Send message to $it" }
  override val allowContactsPrompt = "Allow contacts access to pick from your phonebook"
  override val contactsHeader = "Contacts"
  override val recentContactsHeader = "Recent contacts"
  override val moveExistingDialogTitle: (Int) -> String = {
    "Move $it existing conversation(s) to Spam?"
  }
  override val moveExistingDialogBody: (String) -> String = {
    "Your rule ($it) matches existing messages:"
  }
  override val andMoreCount: (Int) -> String = { "and $it more..." }
  override val moveToSpamBtn = "Move to Spam & blocked"
  override val futureOnlyBtn = "Future only"

  override val settingsRootTitle = "Messages settings"
  override val settingsNotificationsTitle = "Notifications"
  override val settingsRcsTitle = "RCS chats"
  override val settingsSpamTitle = "Spam protection"
  override val settingsSwipeTitle = "Swipe actions"
  override val settingsAdvancedTitle = "Advanced"
  override val catMessagingIdentity = "Messaging & identity"
  override val defaultSmsAppTitle = "Default SMS app"
  override val defaultSmsAppActiveSub = "SK Messages is your default SMS app"
  override val defaultSmsAppInactiveSub = "Tap to set SK Messages as default SMS app"
  override val rcsChatsTitle = "RCS chats"
  override val rcsConnectedSub = "Connected • Read receipts & typing"
  override val offLabel = "Off"
  override val catGeneral = "General"
  override val languageTitle = "Language / زبان"
  override val languageDialogTitle = "Choose language"
  override val notificationsTitle = "Notifications"
  override val chooseThemeTitle = "Choose theme"
  override val dynamicColorTitle = "Dynamic color (Material You)"
  override val dynamicColorSub = "Adapt app colors to your Android wallpaper"
  override val bubblesTitle = "Bubbles"
  override val outgoingSoundsTitle = "Hear outgoing message sounds"
  override val outgoingSoundsSub = "Play subtle tone when sending messages"
  override val currentCountryTitle = "Your current country"
  override val currentCountrySub: (String) -> String = {
    "$it • Used to normalize local & international spam rules"
  }
  override val searchCountryLabel = "Search country or dial code"
  override val automaticPreviewsTitle = "Automatic previews"
  override val spamProtectionTitle = "Spam protection"
  override val spamProtectionActiveSub: (Int, Int) -> String = { count, purge ->
    "Active • $count rule(s) • Auto-purge ${if (purge > 0) "${purge}d" else "off"}"
  }
  override val pausedLabel = "Paused"
  override val swipeActionsTitle = "Swipe actions"
  override val swipeActionsSub: (String, String) -> String = { left, right ->
    "Left: $left • Right: $right"
  }
  override val pinchToZoomTitle = "Pinch to zoom conversation text"
  override val pinchToZoomSub = "Resize message bubbles using two-finger pinch"
  override val advancedTitle = "Advanced"
  override val advancedSub = "Group messaging, MMS auto-download, delivery reports"
  override val showNotificationsTitle = "Show notifications"
  override val showNotificationsSub = "Alert for incoming Inbox messages (Spam stays silent)"
  override val notificationPreviewTitle = "Notification preview"
  override val inAppSoundsTitle = "In-app notification sounds"
  override val inAppSoundsSub = "Play sound when receiving a message while in a thread"
  override val turnOnRcsTitle = "Turn on RCS chats"
  override val turnOnRcsSub = "Rich messaging status indicators and read receipts"
  override val sendReadReceiptsTitle = "Send read receipts"
  override val sendReadReceiptsSub = "Let others know when you have read their message"
  override val showTypingTitle = "Show typing indicators"
  override val showTypingSub = "Let others see when you are typing"
  override val autoDownloadWifiTitle = "Auto-download files over Wi-Fi"
  override val autoDownloadWifiSub = "Automatically retrieve shared media on Wi-Fi"
  override val enableSpamProtectionTitle = "Enable spam protection"
  override val enableSpamProtectionSub = "Automatically filter messages matching your custom rules"
  override val silentFilteringTitle = "Silent filtering to Spam & blocked"
  override val silentFilteringSub =
    "Suppress sound, vibration, and notifications for matched spam"
  override val blockUnknownSendersTitle = "Block unknown senders"
  override val blockUnknownSendersSub = "Filter numbers not saved in your device contacts"
  override val catSpamRetention = "Spam retention & rules"
  override val autoPurgeTitle = "Auto-purge Spam & blocked"
  override val autoPurgeOffSub = "Off • Keep spam messages until manually deleted"
  override val autoPurgeDaysSub: (Int) -> String = { "Automatically delete spam older than $it days" }
  override val autoPurgeOffOption = "Off (keep forever)"
  override val autoPurgeAfterDaysOption: (Int) -> String = { "After $it days" }
  override val purgeExpiredNowTitle = "Purge expired spam now"
  override val purgeExpiredNowSub: (Int) -> String = { "Remove spam threads older than $it days" }
  override val manageRulesSettingsTitle = "Manage blocking rules & blocked numbers"
  override val manageRulesSettingsSub: (Int) -> String = {
    "$it active rule(s) • Prefixes, suffixes, series, keywords & links"
  }
  override val catRuleBackup = "Rule backup & restore"
  override val exportRulesSettingsTitle = "Export blocking rules (JSON)"
  override val exportRulesSettingsSub =
    "Save all custom rules and trusted senders to a backup file"
  override val importRulesSettingsTitle = "Import blocking rules (JSON)"
  override val importRulesSettingsSub = "Restore rules from a previously exported backup file"
  override val swipeLeftTitle = "Swipe left"
  override val swipeRightTitle = "Swipe right"
  override val swipeLeftDialogTitle = "Swipe left action"
  override val swipeRightDialogTitle = "Swipe right action"
  override val groupMessagingTitle = "Group messaging"
  override val autoDownloadMmsTitle = "Auto-download MMS"
  override val autoDownloadMmsSub = "Automatically retrieve MMS messages when mobile data is on"
  override val autoDownloadMmsRoamingTitle = "Auto-download MMS when roaming"
  override val autoDownloadMmsRoamingSub = "Additional carrier charges may apply"
  override val useSimpleCharsTitle = "Use simple characters"
  override val useSimpleCharsSub = "Convert accented characters in outgoing SMS messages"
  override val deliveryReportsTitle = "Get SMS delivery reports"
  override val deliveryReportsSub = "Request delivery confirmation for outgoing SMS"
  override val syncDeviceSmsTitle = "Sync device SMS inbox"
  override val syncDeviceSmsSub = "Import existing SMS threads from Android Telephony storage"

  override val syncedDeviceSmsSnackbar: (Int) -> String = { "Synced $it SMS messages from device" }
  override val sampleLoadedSnackbar = "Sample conversations and starter blocking rules loaded"
  override val silentlyMovedSpamSnackbar: (String) -> String = {
    "Silently moved to Spam & blocked ($it)"
  }
  override val deliveredInboxSnackbar: (String) -> String = { "Delivered to Inbox from $it" }
  override val blockedGeneric = "Blocked"
  override val allMarkedReadSnackbar = "All messages marked as read"
  override val unmutedSnackbar = "Notifications unmuted"
  override val mutedSnackbar = "Notifications muted"
  override val conversationArchivedSnackbar = "Conversation archived"
  override val conversationDeletedSnackbar = "Conversation deleted"
  override val movedBackInboxSnackbar = "Moved back to Inbox"
  override val movedToSpamSnackbar = "Moved to Spam & blocked"
  override val markedNotSpamSnackbar = "Marked as not spam and restored to Inbox"
  override val spamClearedSnackbar = "Spam & blocked folder cleared"
  override val autoPurgedSnackbar: (Int) -> String = {
    "Auto-purged $it expired spam conversation(s)"
  }
  override val noExpiredToPurgeSnackbar = "No expired spam conversations to purge"
  override val appliedSuggestionsSnackbar: (Int) -> String = {
    "Applied $it suggested pattern rule(s)"
  }
  override val ruleSavedSnackbar = "Blocking rule saved"
  override val movedMatchingToSpamSnackbar: (Int) -> String = {
    "Moved $it matching conversation(s) to Spam & blocked"
  }
  override val ruleSavedFutureSnackbar = "Rule saved for future incoming messages"
  override val ruleDeletedSnackbar = "Blocking rule deleted"
  override val removedWhitelistSnackbar = "Removed from trusted senders"
  override val exportedJsonSnackbar = "Blocking rules exported to JSON"
  override val exportFailedSnackbar: (String) -> String = { "Export failed: $it" }
  override val importedSummarySnackbar: (Int, Int) -> String = { rules, wl ->
    "Imported $rules rule(s) & $wl trusted sender(s)"
  }
  override val importFailedSnackbar: (String) -> String = { "Import failed: $it" }
  override val unknownError = "Unknown error"
}
