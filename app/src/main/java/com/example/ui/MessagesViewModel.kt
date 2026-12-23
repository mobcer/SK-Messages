package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.IncomingDeliveryOutcome
import com.example.data.MessagesRepository
import com.example.data.SpamStats
import com.example.data.local.AppDatabase
import com.example.data.local.BlockingRuleEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.MessageEntity
import com.example.data.local.WhitelistedSenderEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppSettingsRepository
import com.example.data.preferences.AppSettingsState
import com.example.data.preferences.AutomaticPreviewMode
import com.example.data.preferences.BubblesMode
import com.example.data.preferences.GroupMessagingMode
import com.example.data.preferences.NotificationPreviewMode
import com.example.data.preferences.SwipeAction
import com.example.data.preferences.ThemeMode
import com.example.domain.spam.PatternSuggestion
import com.example.domain.spam.RuleType
import com.example.domain.spam.SpamAnalysisReport
import com.example.domain.spam.SpamRuleMatcher
import com.example.sms.DefaultSmsHelper
import com.example.sms.DeviceContact
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.appStringsFor
import com.example.ui.i18n.resolveIsFarsi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SpamFilterCategory(val label: String) {
  ALL("All"),
  PATTERN_RULES("Number rules"),
  CONTENT_RULES("Keywords & links"),
  COUNTRY_CODES("Country codes"),
  MANUAL_BLOCKS("Blocked numbers"),
  ;

  fun localizedLabel(s: AppStrings): String =
    when (this) {
      ALL -> s.spamFilterAll
      PATTERN_RULES -> s.spamFilterNumberRules
      CONTENT_RULES -> s.spamFilterContentRules
      COUNTRY_CODES -> s.spamFilterCountryCodes
      MANUAL_BLOCKS -> s.spamFilterManualBlocks
    }
}

data class PendingRetroactiveMatch(
  val rule: BlockingRuleEntity,
  val matches: List<ConversationEntity>,
)

class MessagesViewModel(application: Application) : AndroidViewModel(application) {

  private val appContext = application.applicationContext
  private val settingsRepo = AppSettingsRepository(appContext)
  private val repository =
    MessagesRepository(
      context = appContext,
      db = AppDatabase.getInstance(appContext),
      settingsRepository = settingsRepo,
    )

  val settings: StateFlow<AppSettingsState> =
    settingsRepo.settingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = AppSettingsState(),
    )

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _unreadOnly = MutableStateFlow(false)
  val unreadOnly: StateFlow<Boolean> = _unreadOnly.asStateFlow()

  private val _spamFilter = MutableStateFlow(SpamFilterCategory.ALL)
  val spamFilter: StateFlow<SpamFilterCategory> = _spamFilter.asStateFlow()

  private val _isDefaultSmsApp = MutableStateFlow(DefaultSmsHelper.isDefaultSmsApp(appContext))
  val isDefaultSmsApp: StateFlow<Boolean> = _isDefaultSmsApp.asStateFlow()

  private val _pendingRetroactiveMatch = MutableStateFlow<PendingRetroactiveMatch?>(null)
  val pendingRetroactiveMatch: StateFlow<PendingRetroactiveMatch?> =
    _pendingRetroactiveMatch.asStateFlow()

  private val _analysisReport = MutableStateFlow<SpamAnalysisReport?>(null)
  val analysisReport: StateFlow<SpamAnalysisReport?> = _analysisReport.asStateFlow()

  private val _deviceContacts = MutableStateFlow<List<DeviceContact>>(emptyList())
  val deviceContacts: StateFlow<List<DeviceContact>> = _deviceContacts.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>()
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  val inboxConversations: StateFlow<List<ConversationEntity>> =
    combine(repository.observeInbox(), _searchQuery, _unreadOnly) { items, query, unread ->
        items.filter { conv ->
          val matchesUnread = !unread || conv.unreadCount > 0
          val matchesQuery =
            query.isBlank() ||
              conv.address.contains(query, ignoreCase = true) ||
              (conv.contactName?.contains(query, ignoreCase = true) == true) ||
              conv.snippet.contains(query, ignoreCase = true)
          matchesUnread && matchesQuery
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val archivedConversations: StateFlow<List<ConversationEntity>> =
    combine(repository.observeArchived(), _searchQuery) { items, query ->
        items.filter { conv ->
          query.isBlank() ||
            conv.address.contains(query, ignoreCase = true) ||
            (conv.contactName?.contains(query, ignoreCase = true) == true) ||
            conv.snippet.contains(query, ignoreCase = true)
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val spamConversations: StateFlow<List<ConversationEntity>> =
    combine(repository.observeSpam(), _spamFilter, _searchQuery) { items, filter, query ->
        items.filter { conv ->
          val matchesFilter =
            when (filter) {
              SpamFilterCategory.ALL -> true
              SpamFilterCategory.PATTERN_RULES ->
                conv.matchedRuleType in
                  listOf(
                    RuleType.PREFIX,
                    RuleType.SUFFIX,
                    RuleType.SERIES_CONTAINS,
                    RuleType.NUMBER_RANGE,
                  )
              SpamFilterCategory.CONTENT_RULES ->
                conv.matchedRuleType in listOf(RuleType.KEYWORD, RuleType.LINK_DOMAIN)
              SpamFilterCategory.COUNTRY_CODES -> conv.matchedRuleType == RuleType.COUNTRY_CODE
              SpamFilterCategory.MANUAL_BLOCKS ->
                conv.matchedRuleType == RuleType.EXACT || conv.matchedRuleType == null
            }
          val matchesQuery =
            query.isBlank() ||
              conv.address.contains(query, ignoreCase = true) ||
              conv.snippet.contains(query, ignoreCase = true) ||
              (conv.matchedRuleSummary?.contains(query, ignoreCase = true) == true)
          matchesFilter && matchesQuery
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val rules: StateFlow<List<BlockingRuleEntity>> =
    repository.observeRules().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val whitelist: StateFlow<List<WhitelistedSenderEntity>> =
    repository
      .observeWhitelist()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val spamCount: StateFlow<Int> =
    repository.observeSpamCount().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val unreadInboxCount: StateFlow<Int> =
    repository
      .observeUnreadInboxCount()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val activeRuleCount: StateFlow<Int> =
    repository
      .observeActiveRuleCount()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val spamStats: StateFlow<SpamStats> =
    repository
      .observeSpamStats()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SpamStats())

  init {
    viewModelScope.launch {
      repository.deduplicateExistingMessages()
      repository.purgeExpiredSpam()
    }
  }

  fun observeConversation(id: Long): Flow<ConversationEntity?> =
    repository.observeConversation(id)

  fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> =
    repository.observeMessages(conversationId)

  fun refreshDefaultSmsStatus() {
    _isDefaultSmsApp.value = DefaultSmsHelper.isDefaultSmsApp(appContext)
  }

  fun refreshDeviceContacts() {
    viewModelScope.launch {
      _deviceContacts.value = withContext(Dispatchers.IO) { repository.listDeviceContacts() }
    }
  }

  private fun currentStrings(): AppStrings = appStringsFor(resolveIsFarsi(settings.value.appLanguage))

  fun syncDeviceSmsIfPermitted() {
    viewModelScope.launch {
      val imported = repository.syncDeviceSmsInbox()
      if (imported > 0) {
        _snackbarEvents.emit(currentStrings().syncedDeviceSmsSnackbar(imported))
      }
    }
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun toggleUnreadOnly() {
    _unreadOnly.value = !_unreadOnly.value
  }

  fun setSpamFilter(category: SpamFilterCategory) {
    _spamFilter.value = category
  }

  fun dismissDefaultSmsBanner() {
    viewModelScope.launch { settingsRepo.setDefaultSmsBannerDismissed(true) }
  }

  fun loadSampleData() {
    viewModelScope.launch {
      repository.loadSampleRulesAndMessages()
      _snackbarEvents.emit(currentStrings().sampleLoadedSnackbar)
    }
  }

  fun simulateIncomingMessage(address: String, body: String) {
    if (address.isBlank() || body.isBlank()) return
    viewModelScope.launch {
      val outcome: IncomingDeliveryOutcome =
        repository.processIncomingMessage(
          rawAddress = address.trim(),
          body = body.trim(),
          isSimulated = true,
        )
      val s = currentStrings()
      val msg =
        if (outcome.filteredAsSpam) {
          s.silentlyMovedSpamSnackbar(outcome.reasonSummary ?: s.blockedGeneric)
        } else {
          s.deliveredInboxSnackbar(outcome.senderDisplay)
        }
      _snackbarEvents.emit(msg)
    }
  }

  fun previewRuleEvaluation(testNumber: String, testBody: String = ""): String? {
    if (testNumber.isBlank() && testBody.isBlank()) return null
    val currentSettings = settings.value
    val activeRules =
      if (currentSettings.spamProtectionEnabled) {
        rules.value
      } else {
        rules.value.filter {
          it.ruleType == RuleType.EXACT || it.ruleType == RuleType.ALLOW_EXCEPTION
        }
      }
    val whitelistSet = whitelist.value.map { it.normalizedAddress }.toSet()
    val isFarsi = resolveIsFarsi(currentSettings.appLanguage)
    val result =
      SpamRuleMatcher.evaluate(
        rawAddress = testNumber,
        body = testBody,
        rules = activeRules,
        whitelistedNormalizedAddresses = whitelistSet,
        defaultCountryDialCode = currentSettings.currentCountryCode,
        spamProtectionEnabled = currentSettings.spamProtectionEnabled,
        blockUnknownSenders = currentSettings.blockUnknownSenders,
        isKnownContact = DefaultSmsHelper.lookupContactName(appContext, testNumber) != null,
        isFarsi = isFarsi,
      )
    return if (result.isMatched) result.reasonSummary ?: currentStrings().blockedGeneric else null
  }

  fun previewDraftRuleMatch(
    testNumber: String,
    testBody: String,
    draftRule: BlockingRuleEntity,
  ): Boolean {
    if (testNumber.isBlank() && testBody.isBlank()) return false
    return SpamRuleMatcher.matchesSingleRule(
      rawAddress = testNumber,
      body = testBody,
      rule = draftRule,
      defaultCountryDialCode = settings.value.currentCountryCode,
    )
  }

  suspend fun startOrOpenConversation(address: String, contactName: String? = null): Long =
    repository.startOrGetConversation(address, contactName)

  fun sendMessage(conversationId: Long, body: String) {
    if (body.isBlank()) return
    viewModelScope.launch { repository.sendMessage(conversationId, body.trim()) }
  }

  fun markConversationRead(conversationId: Long) {
    viewModelScope.launch { repository.markConversationRead(conversationId) }
  }

  fun markConversationUnread(conversationId: Long) {
    viewModelScope.launch { repository.markConversationUnread(conversationId) }
  }

  fun markAllInboxRead() {
    viewModelScope.launch {
      repository.markAllInboxRead()
      _snackbarEvents.emit(currentStrings().allMarkedReadSnackbar)
    }
  }

  fun togglePin(conversation: ConversationEntity) {
    viewModelScope.launch { repository.setPinned(conversation.id, !conversation.isPinned) }
  }

  fun toggleMute(conversation: ConversationEntity) {
    viewModelScope.launch {
      repository.setMuted(conversation.id, !conversation.isMuted)
      val s = currentStrings()
      _snackbarEvents.emit(if (conversation.isMuted) s.unmutedSnackbar else s.mutedSnackbar)
    }
  }

  fun handleSwipe(conversation: ConversationEntity, action: SwipeAction) {
    viewModelScope.launch {
      val s = currentStrings()
      when (action) {
        SwipeAction.ARCHIVE -> {
          repository.archiveConversation(conversation.id)
          _snackbarEvents.emit(s.conversationArchivedSnackbar)
        }
        SwipeAction.DELETE -> {
          repository.deleteConversation(conversation.id)
          _snackbarEvents.emit(s.conversationDeletedSnackbar)
        }
        SwipeAction.MARK_READ_UNREAD -> {
          if (conversation.unreadCount > 0) {
            repository.markConversationRead(conversation.id)
          } else {
            repository.markConversationUnread(conversation.id)
          }
        }
        SwipeAction.OFF -> Unit
      }
    }
  }

  fun archiveConversation(conversationId: Long) {
    viewModelScope.launch {
      repository.archiveConversation(conversationId)
      _snackbarEvents.emit(currentStrings().conversationArchivedSnackbar)
    }
  }

  fun unarchiveConversation(conversationId: Long) {
    viewModelScope.launch {
      repository.unarchiveConversation(conversationId)
      _snackbarEvents.emit(currentStrings().movedBackInboxSnackbar)
    }
  }

  fun blockAndReportSpam(conversationId: Long) {
    viewModelScope.launch {
      repository.blockAndReportSpam(conversationId)
      _snackbarEvents.emit(currentStrings().movedToSpamSnackbar)
    }
  }

  fun markNotSpam(conversationId: Long) {
    viewModelScope.launch {
      repository.markNotSpam(conversationId)
      _snackbarEvents.emit(currentStrings().markedNotSpamSnackbar)
    }
  }

  fun deleteConversation(conversationId: Long) {
    viewModelScope.launch {
      repository.deleteConversation(conversationId)
      _snackbarEvents.emit(currentStrings().conversationDeletedSnackbar)
    }
  }

  fun emptySpamFolder() {
    viewModelScope.launch {
      repository.emptySpamFolder()
      _snackbarEvents.emit(currentStrings().spamClearedSnackbar)
    }
  }

  fun purgeExpiredSpamNow() {
    viewModelScope.launch {
      val removed = repository.purgeExpiredSpam()
      val s = currentStrings()
      val msg =
        if (removed > 0) s.autoPurgedSnackbar(removed) else s.noExpiredToPurgeSnackbar
      _snackbarEvents.emit(msg)
    }
  }

  fun analyzeMatchedSpam() {
    viewModelScope.launch {
      val report = withContext(Dispatchers.Default) { repository.analyzeSpamPatterns() }
      _analysisReport.value = report
    }
  }

  fun dismissAnalysisReport() {
    _analysisReport.value = null
  }

  fun applyPatternSuggestion(suggestion: PatternSuggestion) {
    saveBlockingRule(suggestion.suggestedRule)
    _analysisReport.value =
      _analysisReport.value?.let { current ->
        current.copy(suggestions = current.suggestions.filterNot { it.id == suggestion.id })
      }
  }

  fun applyAllPatternSuggestions() {
    val current = _analysisReport.value ?: return
    if (current.suggestions.isEmpty()) return
    viewModelScope.launch {
      var applied = 0
      current.suggestions.forEach { suggestion ->
        repository.saveRuleAndFindExistingMatches(suggestion.suggestedRule)
        applied++
      }
      _analysisReport.value = current.copy(suggestions = emptyList())
      _snackbarEvents.emit(currentStrings().appliedSuggestionsSnackbar(applied))
    }
  }

  fun saveBlockingRule(rule: BlockingRuleEntity) {
    viewModelScope.launch {
      val (savedRule, matchingThreads) = repository.saveRuleAndFindExistingMatches(rule)
      if (matchingThreads.isNotEmpty()) {
        _pendingRetroactiveMatch.value =
          PendingRetroactiveMatch(rule = savedRule, matches = matchingThreads)
      } else {
        _snackbarEvents.emit(currentStrings().ruleSavedSnackbar)
      }
    }
  }

  fun confirmRetroactiveMove() {
    val pending = _pendingRetroactiveMatch.value ?: return
    _pendingRetroactiveMatch.value = null
    viewModelScope.launch {
      repository.moveConversationsToSpamByRule(pending.matches, pending.rule)
      _snackbarEvents.emit(
        currentStrings().movedMatchingToSpamSnackbar(pending.matches.size)
      )
    }
  }

  fun dismissRetroactiveMove() {
    _pendingRetroactiveMatch.value = null
    viewModelScope.launch { _snackbarEvents.emit(currentStrings().ruleSavedFutureSnackbar) }
  }

  fun toggleRuleEnabled(ruleId: Long, enabled: Boolean) {
    viewModelScope.launch { repository.toggleRuleEnabled(ruleId, enabled) }
  }

  fun deleteRule(rule: BlockingRuleEntity) {
    viewModelScope.launch {
      repository.deleteRule(rule)
      _snackbarEvents.emit(currentStrings().ruleDeletedSnackbar)
    }
  }

  fun removeWhitelistEntry(normalizedAddress: String) {
    viewModelScope.launch {
      repository.removeWhitelistEntry(normalizedAddress)
      _snackbarEvents.emit(currentStrings().removedWhitelistSnackbar)
    }
  }

  fun exportRulesToUri(uri: Uri) {
    viewModelScope.launch {
      val s = currentStrings()
      val result =
        runCatching {
          val json = repository.exportRulesToJson()
          withContext(Dispatchers.IO) {
            appContext.contentResolver.openOutputStream(uri)?.use { stream ->
              stream.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open destination file")
          }
        }
      _snackbarEvents.emit(
        if (result.isSuccess) s.exportedJsonSnackbar
        else s.exportFailedSnackbar(result.exceptionOrNull()?.localizedMessage ?: s.unknownError)
      )
    }
  }

  suspend fun getRulesJsonString(): String = repository.exportRulesToJson()

  fun importRulesFromUri(uri: Uri) {
    viewModelScope.launch {
      val s = currentStrings()
      val result =
        runCatching {
          val rawJson =
            withContext(Dispatchers.IO) {
              appContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                it.readText()
              } ?: error("Unable to read backup file")
            }
          repository.importRulesFromJson(rawJson)
        }
      result.onSuccess { importRes ->
        val summary =
          s.importedSummarySnackbar(importRes.importedRulesCount, importRes.importedWhitelistCount)
        if (importRes.matchingInboxConversations.isNotEmpty() && importRes.lastImportedRule != null) {
          _pendingRetroactiveMatch.value =
            PendingRetroactiveMatch(
              rule = importRes.lastImportedRule,
              matches = importRes.matchingInboxConversations,
            )
        }
        _snackbarEvents.emit(summary)
      }
      result.onFailure { err ->
        _snackbarEvents.emit(s.importFailedSnackbar(err.localizedMessage ?: s.unknownError))
      }
    }
  }

  fun showMessage(msg: String) {
    viewModelScope.launch { _snackbarEvents.emit(msg) }
  }

  // Android 15 Messages Settings mutations
  fun setAppLanguage(language: AppLanguage) =
    viewModelScope.launch { settingsRepo.setAppLanguage(language) }

  fun updateThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepo.updateThemeMode(mode) }

  fun setDynamicColor(enabled: Boolean) = viewModelScope.launch { settingsRepo.setDynamicColor(enabled) }

  fun setNotificationsEnabled(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setNotificationsEnabled(enabled) }

  fun setNotificationPreviewMode(mode: NotificationPreviewMode) =
    viewModelScope.launch { settingsRepo.setNotificationPreviewMode(mode) }

  fun setInAppSounds(enabled: Boolean) = viewModelScope.launch { settingsRepo.setInAppSounds(enabled) }

  fun setBubblesMode(mode: BubblesMode) = viewModelScope.launch { settingsRepo.setBubblesMode(mode) }

  fun setOutgoingSounds(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setOutgoingSounds(enabled) }

  fun setCurrentCountryCode(dialCode: String) =
    viewModelScope.launch { settingsRepo.setCurrentCountryCode(dialCode) }

  fun setAutomaticPreviews(mode: AutomaticPreviewMode) =
    viewModelScope.launch { settingsRepo.setAutomaticPreviews(mode) }

  fun setSwipeLeftAction(action: SwipeAction) =
    viewModelScope.launch { settingsRepo.setSwipeLeftAction(action) }

  fun setSwipeRightAction(action: SwipeAction) =
    viewModelScope.launch { settingsRepo.setSwipeRightAction(action) }

  fun setPinchToZoomText(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setPinchToZoomText(enabled) }

  fun setMessageTextScale(scale: Float) =
    viewModelScope.launch { settingsRepo.setMessageTextScale(scale) }

  fun setRcsEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepo.setRcsEnabled(enabled) }

  fun setSendReadReceipts(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setSendReadReceipts(enabled) }

  fun setShowTypingIndicators(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setShowTypingIndicators(enabled) }

  fun setAutoDownloadOverWifi(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setAutoDownloadOverWifi(enabled) }

  fun setSpamProtectionEnabled(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setSpamProtectionEnabled(enabled) }

  fun setBlockUnknownSenders(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setBlockUnknownSenders(enabled) }

  fun setSilentSpamFiltering(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setSilentSpamFiltering(enabled) }

  fun setAutoPurgeSpamDays(days: Int) =
    viewModelScope.launch {
      settingsRepo.setAutoPurgeSpamDays(days)
      repository.purgeExpiredSpam(days)
    }

  fun setGroupMessagingMode(mode: GroupMessagingMode) =
    viewModelScope.launch { settingsRepo.setGroupMessagingMode(mode) }

  fun setAutoDownloadMms(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setAutoDownloadMms(enabled) }

  fun setAutoDownloadMmsRoaming(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setAutoDownloadMmsRoaming(enabled) }

  fun setUseSimpleCharacters(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setUseSimpleCharacters(enabled) }

  fun setDeliveryReports(enabled: Boolean) =
    viewModelScope.launch { settingsRepo.setDeliveryReports(enabled) }
}
