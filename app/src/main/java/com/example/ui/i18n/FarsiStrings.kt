package com.example.ui.i18n

import com.example.data.local.ConversationFolder

object FarsiStrings : AppStrings {
  override val isFarsi = true
  override val appName = "پیامک SK"
  override val brandSubtitle = "سپر هوشمند الگوی هرزنامه"
  override val brandCrestDescription = "نشان شیر و خورشید پیامک SK"
  override val languageShortToggleEn = "EN"
  override val languageShortToggleFa = "فا"
  override val themeShortSystem = "سیستم"
  override val themeShortLight = "روشن"
  override val themeShortDark = "تیره"
  override val blockedTodayLabel = "امروز"
  override val blockedAllTimeLabel = "کل زمان‌ها"
  override val spamStatsSubtitle = "انتقال بی‌صدا به هرزنامه بدون هیچ اعلانی"

  override val navMessages = "پیام‌ها"
  override val navArchived = "بایگانی‌شده"
  override val navSpamBlocked = "هرزنامه و مسدودشده"
  override val navBlockingRules = "قوانین مسدودسازی"
  override val navSettings = "تنظیمات پیام‌ها"
  override val markAllAsRead = "علامت‌گذاری همه به‌عنوان خوانده‌شده"
  override val simulateSms = "شبیه‌سازی پیامک ورودی"
  override val openNavMenu = "باز کردن منوی ناوبری"
  override val moreOptions = "گزینه‌های بیشتر"
  override val back = "بازگشت"
  override val close = "بستن"
  override val cancel = "لغو"
  override val add = "افزودن"
  override val delete = "حذف"
  override val allow = "اجازه دادن"

  override val searchMessagesHint = "جستجوی پیام‌ها"
  override val searchArchivedHint = "جستجو در بایگانی"
  override val clearSearch = "پاک کردن جستجو"
  override val clearSelection = "لغو انتخاب"
  override val selectedCount: (Int) -> String = { "$it مورد انتخاب شده" }
  override val pin = "سنجاق کردن"
  override val mute = "بی‌صدا کردن"
  override val archive = "بایگانی"
  override val unarchive = "خروج از بایگانی"
  override val blockAndReportSpam = "انتقال به هرزنامه (بدون اعلان)"
  override val filterAll = "همه"
  override val filterUnread = "خوانده‌نشده"
  override val spamChipLabel: (Int) -> String = { "$it هرزنامه" }
  override val spamMenuCount: (Int) -> String = { "هرزنامه و مسدودشده ($it)" }
  override val loadSampleChatsAndRules = "بارگذاری گفتگوها و قوانین نمونه"
  override val startChat = "شروع گفتگو"
  override val defaultSmsBannerTitle = "تنظیم به‌عنوان برنامه پیش‌فرض پیامک"
  override val defaultSmsBannerBody =
    "ارسال و دریافت کامل پیامک/MMS را فعال کنید تا پیام‌های هرزنامه بی‌صدا و بدون اعلان به پوشه هرزنامه منتقل شوند."
  override val setAsDefault = "تنظیم به‌عنوان پیش‌فرض"
  override val notNow = "الان نه"
  override val emptyArchivedTitle = "هیچ گفتگوی بایگانی‌شده‌ای نیست"
  override val emptyArchivedBody = "گفتگوهای بایگانی‌شده در اینجا نمایش داده می‌شوند."
  override val emptySearchTitle = "پیام منطبقی پیدا نشد"
  override val emptyInboxTitle = "صندوق ورودی شما آماده است"
  override val emptyInboxBody =
    "یک گفتگو شروع کنید، پیامک ورودی شبیه‌سازی کنید، یا گفتگوها و قوانین نمونه را بارگذاری کنید."
  override val loadSampleChatsBtn = "بارگذاری گفتگوهای نمونه"
  override val simulateSmsBtn = "شبیه‌سازی پیامک"
  override val noMessagesYet = "هنوز پیامی نیست"
  override val pinnedDesc = "سنجاق‌شده"
  override val mutedDesc = "بی‌صدا"
  override val selectedDesc = "انتخاب‌شده"
  override val nowLabel = "الان"
  override val todayLabel = "امروز"
  override val yesterdayLabel = "دیروز"
  override val youPrefix = "شما: "

  override val selectConversation = "یک گفتگو انتخاب کنید"
  override val rcsLabel = "RCS"
  override val smsLabel = "پیامک"
  override val callSender = "تماس با فرستنده"
  override val conversationOptions = "گزینه‌های گفتگو"
  override val details = "جزئیات"
  override val unmuteNotifications = "فعال کردن اعلان‌ها"
  override val muteNotifications = "بی‌صدا کردن اعلان‌ها"
  override val notSpamMoveToInbox = "هرزنامه نیست (انتقال به صندوق ورودی)"
  override val simulateReplyFromSender = "شبیه‌سازی پاسخ از فرستنده"
  override val notSpam = "هرزنامه نیست"
  override val rcsMessageHint = "پیام RCS"
  override val textMessageHint = "پیام متنی"
  override val send = "ارسال"
  override val spamBannerTitle = "به‌صورت بی‌صدا به هرزنامه و مسدودشده منتقل شد"
  override val reasonPrefix: (String) -> String = { "دلیل: $it" }
  override val copyCode: (String) -> String = { "کپی \"$it\"" }
  override val copiedCodeSnackbar: (String) -> String = { "کد $it کپی شد" }
  override val conversationDetailsTitle = "جزئیات گفتگو"
  override val detailNumber: (String) -> String = { "شماره: $it" }
  override val detailNormalized: (String) -> String = { "شماره استاندارد: $it" }
  override val detailFolder: (ConversationFolder) -> String = {
    val folderLabel =
      when (it) {
        ConversationFolder.INBOX -> "صندوق ورودی"
        ConversationFolder.ARCHIVED -> "بایگانی‌شده"
        ConversationFolder.SPAM -> "هرزنامه و مسدودشده"
      }
    "پوشه: $folderLabel"
  }
  override val detailMatchedRule: (String) -> String = { "قانون منطبق: $it" }
  override val simulatedFollowUpBody: (String) -> String = { "پیام پیگیری شبیه‌سازی‌شده در ساعت $it" }

  override val spamRulesSubtitle: (Int, Int) -> String = { count, purge ->
    if (purge > 0) "$count قانون • پاک‌سازی خودکار $purge روزه"
    else "$count قانون مسدودسازی فعال"
  }
  override val analyzeSpamPatternsDesc = "تحلیل الگوهای هرزنامه"
  override val moreSpamOptions = "گزینه‌های بیشتر هرزنامه"
  override val analyzeSpamMenu = "تحلیل هرزنامه و پیشنهاد قانون"
  override val manageBlockingRules = "مدیریت قوانین مسدودسازی"
  override val spamProtectionSettings = "تنظیمات محافظت در برابر هرزنامه"
  override val purgeExpiredMenu: (Int) -> String = { "پاک‌سازی موارد قدیمی‌تر از $it روز" }
  override val emptySpamFolder = "خالی کردن پوشه هرزنامه"
  override val blockingRulesFab = "قوانین مسدودسازی"
  override val spamSilentBanner =
    "پیام‌های منطبق با قوانین، بی‌صدا و بدون هیچ هشدار یا اعلانی به این پوشه منتقل می‌شوند."
  override val analyzeSpamButton = "تحلیل هرزنامه‌ها و پیشنهاد الگوهای جدید"
  override val spamIllustrationDesc = "تصویر سپر هرزنامه"
  override val noSpamTitle = "پیام هرزنامه یا مسدودشده‌ای وجود ندارد"
  override val noSpamBody =
    "قوانین پیشوند، پسوند، سری ارقام، کلیدواژه، لینک یا کد کشور اضافه کنید تا پیامک‌های مزاحم بی‌صدا قرنطینه شوند."
  override val addRuleBtn = "افزودن قانون"
  override val testSimulatorBtn = "آزمایش با شبیه‌ساز"
  override val emptySpamDialogTitle = "خالی کردن هرزنامه و مسدودشده؟"
  override val emptySpamDialogBody: (Int) -> String = {
    "تمام $it گفتگوی قرنطینه‌شده برای همیشه حذف خواهند شد."
  }
  override val deleteAll = "حذف همه"
  override val spamFilterAll = "همه"
  override val spamFilterNumberRules = "قوانین شماره"
  override val spamFilterContentRules = "کلیدواژه و لینک"
  override val spamFilterCountryCodes = "کد کشورها"
  override val spamFilterManualBlocks = "شماره‌های مسدودشده"

  override val analysisTitle = "تحلیل آماری الگوهای هرزنامه"
  override val analysisSubtitle = "TF-IDF Log-Odds • استخراج لینک • خوشه‌بندی پیشوند/بازه"
  override val statSpamTexts = "پیام هرزنامه"
  override val statAvgRiskScore = "میانگین ریسک"
  override val statLinksFound = "لینک یافت‌شده"
  override val analysisEmptyMsg = "هنوز پیام هرزنامه‌ای برای تحلیل وجود ندارد."
  override val analysisCoveredMsg =
    "قوانین فعال شما هم‌اکنون تمام الگوهای تکرارشونده موجود در پوشه هرزنامه را پوشش می‌دهند!"
  override val suggestedRulesHeader: (Int) -> String = { "قوانین پیشنهادی جدید ($it)" }
  override val confidenceMatch: (Int, String) -> String = { conf, method -> "$conf٪ تطابق • $method" }
  override val addAllSuggestions: (Int) -> String = { "افزودن هر $it قانون پیشنهادی" }

  override val blockedNumbersAndRulesTitle = "شماره‌ها و قوانین مسدودسازی"
  override val blockedRulesSubtitle = "پیشوند، پسوند، سری ارقام، کلیدواژه، لینک و استثناها"
  override val exportRulesJsonDesc = "خروجی JSON قوانین"
  override val ruleBackupOptionsDesc = "گزینه‌های پشتیبان‌گیری قوانین"
  override val exportRulesJsonFile = "خروجی گرفتن قوانین در فایل JSON"
  override val importRulesJsonFile = "وارد کردن قوانین از فایل JSON"
  override val copyRulesJsonClipboard = "کپی کردن JSON قوانین در کلیپ‌بورد"
  override val copiedRulesClipboardSnackbar: (Int) -> String = {
    "JSON مربوط به $it قانون کپی شد"
  }
  override val addBlockingRule = "افزودن قانون مسدودسازی"
  override val spamPausedBanner =
    "محافظت هرزنامه متوقف است. قوانین الگو، کلیدواژه و کشور غیرفعال‌اند."
  override val turnOn = "روشن کردن"
  override val tabRules: (Int) -> String = { "قوانین ($it)" }
  override val tabTrusted: (Int) -> String = { "مورد اعتماد ($it)" }
  override val noRulesTitle = "هنوز قانونی ثبت نشده است"
  override val noRulesBody =
    "برای کد کشورها، پیشوندها، پسوندها، سری ارقام، کلیدواژه‌ها، لینک‌ها یا استثناها قانون راهنما بسازید."
  override val createFirstRule = "ساخت اولین قانون"
  override val noWhitelistBody =
    "فرستنده‌هایی که به‌عنوان «هرزنامه نیست» علامت بزنید اینجا نمایش داده می‌شوند و از مسدودسازی مستثنی می‌شوند."
  override val alwaysAllowedInInbox = "همیشه مجاز در صندوق ورودی"
  override val removeTrustedSenderDesc = "حذف فرستنده مورد اعتماد"
  override val deleteRuleDesc = "حذف قانون"
  override val filteredCount: (Int) -> String = { "$it مورد فیلتر شده" }
  override val allowTextPreview: (String) -> String = { "مجاز کردن متن: «$it»" }
  override val allowNumberPreview: (String) -> String = { "مجاز کردن شماره: $it" }
  override val anyWebLinkLabel = "هرگونه لینک وب (http / دامنه)"

  override val createBlockingRule = "ساخت قانون مسدودسازی"
  override val editBlockingRule = "ویرایش قانون مسدودسازی"
  override val stepChooseMatch = "۱. انتخاب نوع تطابق"
  override val trustedNumberPrefixChip = "شماره / پیشوند مورد اعتماد"
  override val trustedKeywordChip = "کلیدواژه مورد اعتماد"
  override val allowedPhraseLabel = "عبارت مجاز (مثلاً رمز دوم یا bank otp)"
  override val allowedNumberPrefixLabel = "شماره یا پیشوند مجاز (مثلاً +9821*)"
  override val countryDialCodeLabel = "پیش‌شماره کشور (مثلاً +44، +98، +91)"
  override val quickPickCountryLabel = "انتخاب سریع کشور"
  override val countryBlockSuffix: (String) -> String = { "مسدودسازی $it" }
  override val startsWithLabel = "شروع با (مثلاً +1800 یا 0912)"
  override val endsWithLabel = "پایان با (مثلاً 0000 یا 99?9)"
  override val seriesContainsLabel = "شامل سری ارقام (مثلاً 8888 یا 555?12)"
  override val wildcardHelpers = "نویسه‌های کمکی:"
  override val anyDigitsChip = "* هر تعداد رقم"
  override val oneDigitChip = "? یک رقم"
  override val rangePrefixLabel = "پیشوند اختیاری ابتدا (مثلاً +1555)"
  override val rangeStartLabel = "شروع بازه (مثلاً 0100)"
  override val rangeEndLabel = "پایان بازه (مثلاً 0199)"
  override val exactNumberLabel = "شماره تلفن دقیق"
  override val keywordsLabel = "کلیدواژه‌ها یا عبارات (جداشده با ویرگول انگلیسی ,)"
  override val matchWholeWordsOnly = "تطابق فقط با کلمات کامل"
  override val domainLabel = "دامنه (مثلاً bit.ly یا tinyurl.com) یا * برای همه لینک‌ها"
  override val blockAllLinksChip = "* مسدودسازی همه لینک‌ها"
  override val ruleLabelOptional = "برچسب قانون (اختیاری، مثلاً تبلیغات)"
  override val stepLiveTest = "۲. آزمایش زنده روی یک پیام نمونه"
  override val sampleSenderNumber = "شماره فرستنده نمونه"
  override val sampleMessageText = "متن پیام نمونه"
  override val enterRuleToTest = "برای آزمایش، جزئیات قانون را در بالا وارد کنید"
  override val liveAllowedMsg = "مجاز — استثنا بر قوانین هرزنامه اولویت دارد"
  override val liveMatchedMsg = "تطابق یافت — بی‌صدا به هرزنامه و مسدودشده می‌رود"
  override val liveNoMatchMsg = "بدون تطابق — به صندوق ورودی تحویل داده می‌شود"
  override val saveRule = "ذخیره قانون"
  override val updateRule = "به‌روزرسانی قانون"
  override val keywordPresets = listOf("جایزه", "قرعه‌کشی", "gift card", "claim reward")

  override val simulatorTitle = "شبیه‌ساز پیامک ورودی"
  override val simulatorSubtitle =
    "الگوهای شماره، کد کشورها، کلیدواژه‌ها و لینک‌ها را با یک پیامک ورودی شبیه‌سازی‌شده آزمایش کنید."
  override val senderPhoneNumber = "شماره تلفن فرستنده"
  override val messageBodyLabel = "متن پیام"
  override val wouldFilterSpam = "بی‌صدا به هرزنامه و مسدودشده منتقل می‌شود"
  override val wouldDeliverInbox = "به صندوق ورودی تحویل داده می‌شود"
  override val simulateIncomingBtn = "شبیه‌سازی پیام ورودی"
  override val simulatorPresets =
    listOf(
      Triple("+18005550142", "پیشوند +1800", "FINAL NOTICE: Claim your gift card at bit.ly/claim"),
      Triple("+447700900123", "بریتانیا +44", "Parcel delivery fee overdue. Pay at tinyurl.com/pkg"),
      Triple("+15550148", "بازه 0100–0199", "برنده جایزه نقدی! برای دریافت روی لینک کلیک کنید."),
      Triple("09123450000", "پسوند 0000", "پیشنهاد ویژه قرعه‌کشی فقط تا امشب فعال است."),
      Triple("+989125552671", "کد تایید", "کد تایید ورود شما 739204 است. محرمانه نگه دارید."),
    )
  override val newConversationTitle = "گفتگوی جدید"
  override val typeNameOrNumber = "نام یا شماره تلفن را تایپ کنید"
  override val sendMessageTo: (String) -> String = { "ارسال پیام به $it" }
  override val allowContactsPrompt = "برای انتخاب از دفترچه تلفن، دسترسی به مخاطبین را مجاز کنید"
  override val contactsHeader = "مخاطبین"
  override val recentContactsHeader = "مخاطبین اخیر"
  override val moveExistingDialogTitle: (Int) -> String = { "انتقال $it گفتگوی موجود به هرزنامه؟" }
  override val moveExistingDialogBody: (String) -> String = {
    "قانون شما ($it) با پیام‌های موجود منطبق است:"
  }
  override val andMoreCount: (Int) -> String = { "و $it مورد دیگر..." }
  override val moveToSpamBtn = "انتقال به هرزنامه و مسدودشده"
  override val futureOnlyBtn = "فقط پیام‌های آینده"

  override val settingsRootTitle = "تنظیمات پیام‌ها"
  override val settingsNotificationsTitle = "اعلان‌ها"
  override val settingsRcsTitle = "گفتگوهای RCS"
  override val settingsSpamTitle = "محافظت در برابر هرزنامه"
  override val settingsSwipeTitle = "اقدامات کشیدن انگشت"
  override val settingsAdvancedTitle = "پیشرفته"
  override val catMessagingIdentity = "پیام‌رسانی و هویت"
  override val defaultSmsAppTitle = "برنامه پیش‌فرض پیامک"
  override val defaultSmsAppActiveSub = "پیامک SK برنامه پیش‌فرض پیامک شماست"
  override val defaultSmsAppInactiveSub = "برای تنظیم پیامک SK به‌عنوان برنامه پیش‌فرض ضربه بزنید"
  override val rcsChatsTitle = "گفتگوهای RCS"
  override val rcsConnectedSub = "متصل • رسید خواندن و وضعیت تایپ"
  override val offLabel = "خاموش"
  override val catGeneral = "عمومی"
  override val languageTitle = "زبان برنامه / Language"
  override val languageDialogTitle = "انتخاب زبان"
  override val notificationsTitle = "اعلان‌ها"
  override val chooseThemeTitle = "انتخاب پوسته"
  override val dynamicColorTitle = "رنگ پویا (Material You)"
  override val dynamicColorSub = "تطبیق رنگ‌های برنامه با تصویر زمینه اندروید"
  override val bubblesTitle = "حباب‌های گفتگو"
  override val outgoingSoundsTitle = "پخش صدای ارسال پیام"
  override val outgoingSoundsSub = "پخش صدای ملایم هنگام ارسال پیام‌ها"
  override val currentCountryTitle = "کشور فعلی شما"
  override val currentCountrySub: (String) -> String = {
    "$it • برای استانداردسازی قوانین محلی و بین‌المللی"
  }
  override val searchCountryLabel = "جستجوی نام کشور یا پیش‌شماره"
  override val automaticPreviewsTitle = "پیش‌نمایش خودکار لینک‌ها"
  override val spamProtectionTitle = "محافظت در برابر هرزنامه"
  override val spamProtectionActiveSub: (Int, Int) -> String = { count, purge ->
    "فعال • $count قانون • پاک‌سازی خودکار ${if (purge > 0) "${purge} روزه" else "خاموش"}"
  }
  override val pausedLabel = "متوقف"
  override val swipeActionsTitle = "اقدامات کشیدن انگشت"
  override val swipeActionsSub: (String, String) -> String = { left, right ->
    "چپ: $left • راست: $right"
  }
  override val pinchToZoomTitle = "بزرگ‌نمایی متن گفتگو با دو انگشت"
  override val pinchToZoomSub = "تغییر اندازه حباب پیام‌ها با کشیدن دو انگشت"
  override val advancedTitle = "پیشرفته"
  override val advancedSub = "پیام گروهی، دریافت خودکار MMS، گزارش تحویل"
  override val showNotificationsTitle = "نمایش اعلان‌ها"
  override val showNotificationsSub =
    "هشدار برای پیام‌های صندوق ورودی (هرزنامه‌ها بی‌صدا می‌مانند)"
  override val notificationPreviewTitle = "پیش‌نمایش اعلان"
  override val inAppSoundsTitle = "صداهای اعلان درون‌برنامه‌ای"
  override val inAppSoundsSub = "پخش صدا هنگام دریافت پیام در صفحه گفتگو"
  override val turnOnRcsTitle = "روشن کردن گفتگوهای RCS"
  override val turnOnRcsSub = "نشانگرهای پیشرفته پیام و رسید خوانده‌شدن"
  override val sendReadReceiptsTitle = "ارسال رسید خوانده‌شدن"
  override val sendReadReceiptsSub = "اطلاع به دیگران هنگام خواندن پیامشان"
  override val showTypingTitle = "نمایش وضعیت در حال تایپ"
  override val showTypingSub = "نمایش هنگام تایپ کردن شما به طرف مقابل"
  override val autoDownloadWifiTitle = "دانلود خودکار فایل‌ها روی Wi-Fi"
  override val autoDownloadWifiSub = "دریافت خودکار رسانه‌ها هنگام اتصال به وای‌فای"
  override val enableSpamProtectionTitle = "فعال‌سازی محافظت در برابر هرزنامه"
  override val enableSpamProtectionSub = "فیلتر خودکار پیام‌های منطبق با قوانین سفارشی شما"
  override val silentFilteringTitle = "فیلتر بی‌صدا به هرزنامه و مسدودشده"
  override val silentFilteringSub = "حذف صدا، لرزش و اعلان برای هرزنامه‌های شناسایی‌شده"
  override val blockUnknownSendersTitle = "مسدودسازی فرستنده‌های ناشناس"
  override val blockUnknownSendersSub = "فیلتر شماره‌هایی که در مخاطبین شما ذخیره نشده‌اند"
  override val catSpamRetention = "نگهداری هرزنامه و قوانین"
  override val autoPurgeTitle = "پاک‌سازی خودکار هرزنامه و مسدودشده"
  override val autoPurgeOffSub = "خاموش • نگهداری هرزنامه‌ها تا حذف دستی"
  override val autoPurgeDaysSub: (Int) -> String = { "حذف خودکار هرزنامه‌های قدیمی‌تر از $it روز" }
  override val autoPurgeOffOption = "خاموش (نگهداری همیشگی)"
  override val autoPurgeAfterDaysOption: (Int) -> String = { "پس از $it روز" }
  override val purgeExpiredNowTitle = "پاک‌سازی هرزنامه‌های منقضی‌شده"
  override val purgeExpiredNowSub: (Int) -> String = {
    "حذف گفتگوهای هرزنامه قدیمی‌تر از $it روز"
  }
  override val manageRulesSettingsTitle = "مدیریت قوانین مسدودسازی و شماره‌های مسدود"
  override val manageRulesSettingsSub: (Int) -> String = {
    "$it قانون فعال • پیشوند، پسوند، سری، کلیدواژه و لینک"
  }
  override val catRuleBackup = "پشتیبان‌گیری و بازیابی قوانین"
  override val exportRulesSettingsTitle = "خروجی قوانین مسدودسازی (JSON)"
  override val exportRulesSettingsSub = "ذخیره همه قوانین و فرستنده‌های مورد اعتماد در فایل پشتیبان"
  override val importRulesSettingsTitle = "وارد کردن قوانین مسدودسازی (JSON)"
  override val importRulesSettingsSub = "بازیابی قوانین از فایل پشتیبان ذخیره‌شده"
  override val swipeLeftTitle = "کشیدن به چپ"
  override val swipeRightTitle = "کشیدن به راست"
  override val swipeLeftDialogTitle = "عملکرد کشیدن به چپ"
  override val swipeRightDialogTitle = "عملکرد کشیدن به راست"
  override val groupMessagingTitle = "پیام‌رسانی گروهی"
  override val autoDownloadMmsTitle = "دانلود خودکار MMS"
  override val autoDownloadMmsSub =
    "دریافت خودکار پیام‌های MMS هنگام روشن بودن داده موبایل"
  override val autoDownloadMmsRoamingTitle = "دانلود خودکار MMS در رومینگ"
  override val autoDownloadMmsRoamingSub = "ممکن است هزینه اضافی اپراتور اعمال شود"
  override val useSimpleCharsTitle = "استفاده از نویسه‌های ساده"
  override val useSimpleCharsSub = "تبدیل نویسه‌های اعراب‌دار در پیامک‌های خروجی"
  override val deliveryReportsTitle = "دریافت گزارش تحویل پیامک"
  override val deliveryReportsSub = "درخواست تاییدیه تحویل برای پیامک‌های ارسالی"
  override val syncDeviceSmsTitle = "همگام‌سازی پیامک‌های دستگاه"
  override val syncDeviceSmsSub = "وارد کردن پیامک‌های موجود از حافظه تلفن اندروید"

  override val syncedDeviceSmsSnackbar: (Int) -> String = { "$it پیامک از دستگاه همگام‌سازی شد" }
  override val sampleLoadedSnackbar = "گفتگوهای نمونه و قوانین اولیه مسدودسازی بارگذاری شدند"
  override val silentlyMovedSpamSnackbar: (String) -> String = {
    "بی‌صدا به هرزنامه و مسدودشده منتقل شد ($it)"
  }
  override val deliveredInboxSnackbar: (String) -> String = { "از $it به صندوق ورودی تحویل داده شد" }
  override val blockedGeneric = "مسدودشده"
  override val allMarkedReadSnackbar = "همه پیام‌ها به‌عنوان خوانده‌شده علامت خوردند"
  override val unmutedSnackbar = "اعلان‌ها فعال شدند"
  override val mutedSnackbar = "اعلان‌ها بی‌صدا شدند"
  override val conversationArchivedSnackbar = "گفتگو بایگانی شد"
  override val conversationDeletedSnackbar = "گفتگو حذف شد"
  override val movedBackInboxSnackbar = "به صندوق ورودی بازگردانده شد"
  override val movedToSpamSnackbar = "به هرزنامه و مسدودشده منتقل شد"
  override val markedNotSpamSnackbar = "به‌عنوان غیرهرزنامه علامت خورد و به صندوق ورودی بازگشت"
  override val spamClearedSnackbar = "پوشه هرزنامه و مسدودشده خالی شد"
  override val autoPurgedSnackbar: (Int) -> String = { "$it گفتگوی هرزنامه قدیمی پاک‌سازی شد" }
  override val noExpiredToPurgeSnackbar = "هیچ گفتگوی هرزنامه منقضی‌شده‌ای برای پاک‌سازی نیست"
  override val appliedSuggestionsSnackbar: (Int) -> String = { "$it قانون پیشنهادی اعمال شد" }
  override val ruleSavedSnackbar = "قانون مسدودسازی ذخیره شد"
  override val movedMatchingToSpamSnackbar: (Int) -> String = {
    "$it گفتگوی منطبق به هرزنامه منتقل شد"
  }
  override val ruleSavedFutureSnackbar = "قانون برای پیام‌های ورودی آینده ذخیره شد"
  override val ruleDeletedSnackbar = "قانون مسدودسازی حذف شد"
  override val removedWhitelistSnackbar = "از فهرست فرستنده‌های مورد اعتماد حذف شد"
  override val exportedJsonSnackbar = "خروجی JSON قوانین با موفقیت ذخیره شد"
  override val exportFailedSnackbar: (String) -> String = { "خطا در خروجی گرفتن: $it" }
  override val importedSummarySnackbar: (Int, Int) -> String = { rules, wl ->
    "$rules قانون و $wl فرستنده مورد اعتماد وارد شد"
  }
  override val importFailedSnackbar: (String) -> String = { "خطا در وارد کردن: $it" }
  override val unknownError = "خطای نامشخص"
}
