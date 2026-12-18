package com.example.data

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.BlockingRuleEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.ConversationFolder
import com.example.data.local.MessageDirection
import com.example.data.local.MessageEntity
import com.example.data.local.MessageStatus
import com.example.data.local.WhitelistedSenderEntity
import com.example.data.preferences.AppSettingsRepository
import com.example.domain.spam.PhoneNumberNormalizer
import com.example.domain.spam.RuleBackupCodec
import com.example.domain.spam.RuleType
import com.example.domain.spam.SpamAnalysisReport
import com.example.domain.spam.SpamPatternAnalyzer
import com.example.domain.spam.SpamRuleMatcher
import com.example.sms.DefaultSmsHelper
import com.example.sms.DeviceContact
import com.example.sms.SmsNotificationHelper
import com.example.ui.i18n.resolveIsFarsi
import java.text.Normalizer
import kotlin.math.abs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

data class IncomingDeliveryOutcome(
  val conversationId: Long,
  val filteredAsSpam: Boolean,
  val reasonSummary: String?,
  val senderDisplay: String,
)

data class RuleImportResult(
  val importedRulesCount: Int,
  val importedWhitelistCount: Int,
  val matchingInboxConversations: List<ConversationEntity>,
  val lastImportedRule: BlockingRuleEntity?,
)

class MessagesRepository(
  private val context: Context,
  private val db: AppDatabase,
  val settingsRepository: AppSettingsRepository,
) {
  private val conversationDao = db.conversationDao()
  private val messageDao = db.messageDao()
  private val ruleDao = db.blockingRuleDao()
  private val whitelistDao = db.whitelistDao()

  fun observeInbox(): Flow<List<ConversationEntity>> =
    conversationDao.observeByFolder(ConversationFolder.INBOX)

  fun observeArchived(): Flow<List<ConversationEntity>> =
    conversationDao.observeByFolder(ConversationFolder.ARCHIVED)

  fun observeSpam(): Flow<List<ConversationEntity>> =
    conversationDao.observeByFolder(ConversationFolder.SPAM)

  fun observeSpamCount(): Flow<Int> = conversationDao.observeSpamCount()

  fun observeUnreadInboxCount(): Flow<Int> = conversationDao.observeUnreadInboxCount()

  fun observeConversation(id: Long): Flow<ConversationEntity?> = conversationDao.observeById(id)

  fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> =
    messageDao.observeForConversation(conversationId)

  fun observeRules(): Flow<List<BlockingRuleEntity>> = ruleDao.observeAllRules()

  fun observeActiveRuleCount(): Flow<Int> = ruleDao.observeActiveRuleCount()

  fun observeWhitelist(): Flow<List<WhitelistedSenderEntity>> = whitelistDao.observeAll()

  suspend fun processIncomingMessage(
    rawAddress: String,
    body: String,
    timestamp: Long = System.currentTimeMillis(),
    isSimulated: Boolean = false,
    systemSmsId: Long? = null,
    overrideContactName: String? = null,
  ): IncomingDeliveryOutcome {
    if (systemSmsId != null && messageDao.getBySystemSmsId(systemSmsId) != null) {
      val existing =
        conversationDao.getByNormalizedAddress(PhoneNumberNormalizer.normalize(rawAddress).e164)
      return IncomingDeliveryOutcome(
        conversationId = existing?.id ?: 0L,
        filteredAsSpam = existing?.folder == ConversationFolder.SPAM,
        reasonSummary = existing?.matchedRuleSummary,
        senderDisplay = existing?.contactName ?: rawAddress,
      )
    }

    val settings = settingsRepository.settingsFlow.first()
    val normalized = PhoneNumberNormalizer.normalize(rawAddress, settings.currentCountryCode)
    val rules = ruleDao.getAllRulesOnce()
    val whitelist = whitelistDao.getAllNormalizedOnce().toSet()
    val contactName =
      overrideContactName ?: DefaultSmsHelper.lookupContactName(context, rawAddress)

    val activeRulesForEvaluation =
      if (settings.spamProtectionEnabled) {
        rules
      } else {
        rules.filter {
          it.ruleType == RuleType.EXACT || it.ruleType == RuleType.ALLOW_EXCEPTION
        }
      }

    val isFarsi = resolveIsFarsi(settings.appLanguage)
    val matchResult =
      SpamRuleMatcher.evaluate(
        rawAddress = rawAddress,
        body = body,
        rules = activeRulesForEvaluation,
        whitelistedNormalizedAddresses = whitelist,
        defaultCountryDialCode = settings.currentCountryCode,
        spamProtectionEnabled = settings.spamProtectionEnabled,
        blockUnknownSenders = settings.blockUnknownSenders,
        isKnownContact = contactName != null,
        isFarsi = isFarsi,
      )

    val existing = conversationDao.getByNormalizedAddress(normalized.e164)
    val isSpam = matchResult.isMatched || existing?.isBlocked == true
    val finalReason = matchResult.reasonSummary ?: existing?.matchedRuleSummary

    val targetFolder =
      if (isSpam) {
        ConversationFolder.SPAM
      } else {
        ConversationFolder.INBOX
      }

    val conversationId =
      if (existing == null) {
        conversationDao.insert(
          ConversationEntity(
            address = rawAddress.trim(),
            normalizedAddress = normalized.e164,
            contactName = contactName,
            snippet = body,
            lastMessageTimestamp = timestamp,
            unreadCount = if (isSpam && settings.silentSpamFiltering) 0 else 1,
            folder = targetFolder,
            isPinned = false,
            isMuted = false,
            isBlocked = isSpam,
            matchedRuleId = matchResult.matchedRule?.id,
            matchedRuleType = matchResult.matchedRule?.ruleType,
            matchedRuleSummary = finalReason,
            avatarColorSeed = abs(normalized.e164.hashCode()),
          )
        )
      } else {
        val updated =
          existing.copy(
            address = rawAddress.trim().ifBlank { existing.address },
            contactName = contactName ?: existing.contactName,
            snippet = body,
            lastMessageTimestamp = maxOf(existing.lastMessageTimestamp, timestamp),
            unreadCount =
              if (isSpam && settings.silentSpamFiltering) existing.unreadCount
              else existing.unreadCount + 1,
            folder = targetFolder,
            isBlocked = isSpam,
            matchedRuleId = matchResult.matchedRule?.id ?: existing.matchedRuleId,
            matchedRuleType = matchResult.matchedRule?.ruleType ?: existing.matchedRuleType,
            matchedRuleSummary = finalReason,
          )
        conversationDao.update(updated)
        existing.id
      }

    messageDao.insert(
      MessageEntity(
        conversationId = conversationId,
        address = rawAddress.trim(),
        body = body,
        timestamp = timestamp,
        direction = MessageDirection.INCOMING,
        status = MessageStatus.RECEIVED,
        isRead = isSpam && settings.silentSpamFiltering,
        isSpamFiltered = isSpam,
        matchedRuleSummary = finalReason,
        systemSmsId = systemSmsId,
      )
    )

    if (matchResult.matchedRule != null) {
      ruleDao.incrementMatchCount(matchResult.matchedRule.id)
    }

    if (!isSpam) {
      val senderDisplay = contactName ?: PhoneNumberNormalizer.formatForDisplay(rawAddress)
      if (!isSimulated || (settings.notificationsEnabled && existing?.isMuted != true)) {
        SmsNotificationHelper.notifyIncomingMessage(
          context = context,
          conversationId = conversationId,
          senderDisplay = senderDisplay,
          body = body,
          settings = settings,
          isMuted = existing?.isMuted == true,
        )
      }
    }

    return IncomingDeliveryOutcome(
      conversationId = conversationId,
      filteredAsSpam = isSpam,
      reasonSummary = finalReason,
      senderDisplay = contactName ?: PhoneNumberNormalizer.formatForDisplay(rawAddress),
    )
  }

  suspend fun startOrGetConversation(rawAddress: String, contactName: String? = null): Long {
    val settings = settingsRepository.settingsFlow.first()
    val normalized = PhoneNumberNormalizer.normalize(rawAddress, settings.currentCountryCode)
    val existing = conversationDao.getByNormalizedAddress(normalized.e164)
    if (existing != null) return existing.id

    val resolvedName = contactName ?: DefaultSmsHelper.lookupContactName(context, rawAddress)
    return conversationDao.insert(
      ConversationEntity(
        address = rawAddress.trim(),
        normalizedAddress = normalized.e164,
        contactName = resolvedName,
        snippet = "",
        lastMessageTimestamp = System.currentTimeMillis(),
        unreadCount = 0,
        folder = ConversationFolder.INBOX,
        avatarColorSeed = abs(normalized.e164.hashCode()),
      )
    )
  }

  suspend fun sendMessage(conversationId: Long, rawBody: String) {
    val conversation = conversationDao.getByIdOnce(conversationId) ?: return
    val settings = settingsRepository.settingsFlow.first()
    val processedBody =
      if (settings.useSimpleCharacters) stripDiacritics(rawBody) else rawBody
    val now = System.currentTimeMillis()
    val sentViaSystem = DefaultSmsHelper.sendRealSms(context, conversation.address, processedBody)

    messageDao.insert(
      MessageEntity(
        conversationId = conversationId,
        address = conversation.address,
        body = processedBody,
        timestamp = now,
        direction = MessageDirection.OUTGOING,
        status =
          if (sentViaSystem && settings.deliveryReports) MessageStatus.DELIVERED
          else MessageStatus.SENT,
        isRead = true,
        isSpamFiltered = false,
      )
    )

    val youPrefix = if (resolveIsFarsi(settings.appLanguage)) "شما: " else "You: "
    conversationDao.update(
      conversation.copy(
        snippet = "$youPrefix$processedBody",
        lastMessageTimestamp = now,
        unreadCount = 0,
      )
    )
  }

  suspend fun markConversationRead(conversationId: Long) {
    conversationDao.markRead(conversationId)
    messageDao.markConversationMessagesRead(conversationId)
  }

  suspend fun markConversationUnread(conversationId: Long) {
    conversationDao.markUnread(conversationId)
  }

  suspend fun markAllInboxRead() {
    conversationDao.markAllInboxRead()
    messageDao.markAllInboxMessagesRead()
  }

  suspend fun setPinned(conversationId: Long, pinned: Boolean) {
    val c = conversationDao.getByIdOnce(conversationId) ?: return
    conversationDao.update(c.copy(isPinned = pinned))
  }

  suspend fun setMuted(conversationId: Long, muted: Boolean) {
    val c = conversationDao.getByIdOnce(conversationId) ?: return
    conversationDao.update(c.copy(isMuted = muted))
  }

  suspend fun archiveConversation(conversationId: Long) {
    conversationDao.moveFolder(
      id = conversationId,
      folder = ConversationFolder.ARCHIVED,
      isBlocked = false,
      ruleId = null,
      ruleType = null,
      reason = null,
    )
  }

  suspend fun unarchiveConversation(conversationId: Long) {
    conversationDao.moveFolder(
      id = conversationId,
      folder = ConversationFolder.INBOX,
      isBlocked = false,
      ruleId = null,
      ruleType = null,
      reason = null,
    )
  }

  suspend fun blockAndReportSpam(conversationId: Long) {
    val conv = conversationDao.getByIdOnce(conversationId) ?: return
    whitelistDao.deleteByAddress(conv.normalizedAddress)
    val existingRules = ruleDao.getAllRulesOnce()
    val settings = settingsRepository.settingsFlow.first()
    val isFarsi = resolveIsFarsi(settings.appLanguage)
    val exactAlreadyExists =
      existingRules.any {
        it.ruleType == RuleType.EXACT &&
          PhoneNumberNormalizer.normalize(it.pattern, settings.currentCountryCode).e164 ==
            conv.normalizedAddress
      }
    val ruleId: Long? =
      if (!exactAlreadyExists) {
        ruleDao.insert(
          BlockingRuleEntity(
            label = conv.contactName ?: (if (isFarsi) "شماره مسدودشده" else "Blocked number"),
            ruleType = RuleType.EXACT,
            pattern = conv.address,
            isEnabled = true,
            matchCount = 1,
          )
        )
      } else {
        existingRules
          .firstOrNull {
            it.ruleType == RuleType.EXACT &&
              PhoneNumberNormalizer.normalize(it.pattern, settings.currentCountryCode).e164 ==
                conv.normalizedAddress
          }
          ?.id
      }

    conversationDao.moveFolder(
      id = conversationId,
      folder = ConversationFolder.SPAM,
      isBlocked = true,
      ruleId = ruleId,
      ruleType = RuleType.EXACT,
      reason =
        if (isFarsi) "مسدودشده به‌صورت دستی (${conv.address})"
        else "Manually blocked (${conv.address})",
    )
  }

  suspend fun markNotSpam(conversationId: Long) {
    val conv = conversationDao.getByIdOnce(conversationId) ?: return
    whitelistDao.insert(
      WhitelistedSenderEntity(
        normalizedAddress = conv.normalizedAddress,
        displayAddress = conv.address,
      )
    )
    val settings = settingsRepository.settingsFlow.first()
    ruleDao
      .getAllRulesOnce()
      .filter {
        it.ruleType == RuleType.EXACT &&
          PhoneNumberNormalizer.normalize(it.pattern, settings.currentCountryCode).e164 ==
            conv.normalizedAddress
      }
      .forEach { ruleDao.delete(it) }

    conversationDao.moveFolder(
      id = conversationId,
      folder = ConversationFolder.INBOX,
      isBlocked = false,
      ruleId = null,
      ruleType = null,
      reason = null,
    )
  }

  suspend fun deleteConversation(conversationId: Long) {
    messageDao.deleteForConversation(conversationId)
    conversationDao.deleteById(conversationId)
  }

  suspend fun emptySpamFolder() {
    messageDao.deleteAllSpamMessages()
    conversationDao.deleteAllSpam()
  }

  suspend fun purgeExpiredSpam(overrideDays: Int? = null): Int {
    val days = overrideDays ?: settingsRepository.settingsFlow.first().autoPurgeSpamDays
    if (days <= 0) return 0
    val cutoff = System.currentTimeMillis() - days * 86_400_000L
    messageDao.deleteExpiredSpamMessages(cutoff)
    return conversationDao.deleteExpiredSpam(cutoff)
  }

  suspend fun saveRuleAndFindExistingMatches(
    rule: BlockingRuleEntity
  ): Pair<BlockingRuleEntity, List<ConversationEntity>> {
    val insertedId = ruleDao.insert(rule)
    val savedRule = rule.copy(id = if (rule.id == 0L) insertedId else rule.id)
    if (!savedRule.isEnabled || savedRule.ruleType == RuleType.ALLOW_EXCEPTION) {
      return savedRule to emptyList()
    }

    val settings = settingsRepository.settingsFlow.first()
    if (!settings.spamProtectionEnabled && savedRule.ruleType != RuleType.EXACT) {
      return savedRule to emptyList()
    }

    val whitelist = whitelistDao.getAllNormalizedOnce().toSet()
    val allRules = ruleDao.getAllRulesOnce()
    val allowRules = allRules.filter { it.isEnabled && it.ruleType == RuleType.ALLOW_EXCEPTION }
    val candidates =
      conversationDao.getByFolderOnce(ConversationFolder.INBOX) +
        conversationDao.getByFolderOnce(ConversationFolder.ARCHIVED)

    val matching =
      candidates.filter { conv ->
        if (conv.normalizedAddress in whitelist) return@filter false
        val bodyToCheck = conv.snippet
        val allowedByException =
          allowRules.any { allow ->
            SpamRuleMatcher.matchesSingleRule(
              rawAddress = conv.address,
              body = bodyToCheck,
              rule = allow,
              defaultCountryDialCode = settings.currentCountryCode,
            )
          }
        !allowedByException &&
          SpamRuleMatcher.matchesSingleRule(
            rawAddress = conv.address,
            body = bodyToCheck,
            rule = savedRule,
            defaultCountryDialCode = settings.currentCountryCode,
          )
      }
    return savedRule to matching
  }

  suspend fun moveConversationsToSpamByRule(
    conversations: List<ConversationEntity>,
    rule: BlockingRuleEntity,
  ) {
    val isFarsi = resolveIsFarsi(settingsRepository.settingsFlow.first().appLanguage)
    val reason = SpamRuleMatcher.formatReason(rule, isFarsi)
    conversations.forEach { conv ->
      conversationDao.moveFolder(
        id = conv.id,
        folder = ConversationFolder.SPAM,
        isBlocked = true,
        ruleId = rule.id,
        ruleType = rule.ruleType,
        reason = reason,
      )
      ruleDao.incrementMatchCount(rule.id)
    }
  }

  suspend fun toggleRuleEnabled(ruleId: Long, enabled: Boolean) {
    ruleDao.setEnabled(ruleId, enabled)
  }

  suspend fun deleteRule(rule: BlockingRuleEntity) {
    ruleDao.delete(rule)
  }

  suspend fun removeWhitelistEntry(normalizedAddress: String) {
    whitelistDao.deleteByAddress(normalizedAddress)
  }

  suspend fun analyzeSpamPatterns(): SpamAnalysisReport {
    val settings = settingsRepository.settingsFlow.first()
    val isFarsi = resolveIsFarsi(settings.appLanguage)
    val spamConvs = conversationDao.getByFolderOnce(ConversationFolder.SPAM)
    val spamMsgs = messageDao.getSpamMessagesOnce()
    val inboxMsgs = messageDao.getInboxMessagesOnce()
    val existingRules = ruleDao.getAllRulesOnce()
    return SpamPatternAnalyzer.analyze(
      spamConversations = spamConvs,
      spamMessages = spamMsgs,
      inboxMessages = inboxMsgs,
      existingRules = existingRules,
      defaultCountryDialCode = settings.currentCountryCode,
      isFarsi = isFarsi,
    )
  }

  suspend fun exportRulesToJson(): String {
    val rules = ruleDao.getAllRulesOnce()
    val whitelist = whitelistDao.observeAll().first()
    return RuleBackupCodec.encodeToJson(rules, whitelist)
  }

  suspend fun importRulesFromJson(rawJson: String): RuleImportResult {
    val bundle = RuleBackupCodec.decodeFromJson(rawJson)
    val existingRules = ruleDao.getAllRulesOnce()
    var addedRules = 0
    var lastAdded: BlockingRuleEntity? = null
    val allMatchingInbox = linkedMapOf<Long, ConversationEntity>()

    for (incomingRule in bundle.rules) {
      val duplicate =
        existingRules.any {
          it.ruleType == incomingRule.ruleType &&
            it.pattern.equals(incomingRule.pattern, ignoreCase = true) &&
            it.rangeEnd.orEmpty() == incomingRule.rangeEnd.orEmpty() &&
            it.prefixForRange.orEmpty() == incomingRule.prefixForRange.orEmpty()
        }
      if (!duplicate) {
        val (saved, matches) = saveRuleAndFindExistingMatches(incomingRule)
        addedRules++
        lastAdded = saved
        matches.forEach { allMatchingInbox[it.id] = it }
      }
    }

    var addedWhitelist = 0
    val existingWl = whitelistDao.getAllNormalizedOnce().toSet()
    for (entry in bundle.whitelist) {
      if (entry.normalizedAddress !in existingWl) {
        whitelistDao.insert(entry)
        addedWhitelist++
      }
    }

    return RuleImportResult(
      importedRulesCount = addedRules,
      importedWhitelistCount = addedWhitelist,
      matchingInboxConversations = allMatchingInbox.values.toList(),
      lastImportedRule = lastAdded,
    )
  }

  fun listDeviceContacts(): List<DeviceContact> = DefaultSmsHelper.listDeviceContacts(context)

  suspend fun syncDeviceSmsInbox(): Int {
    val deviceRecords = DefaultSmsHelper.readDeviceSmsMessages(context)
    if (deviceRecords.isEmpty()) return 0
    var imported = 0
    for (record in deviceRecords.sortedBy { it.timestamp }) {
      if (messageDao.getBySystemSmsId(record.systemId) != null) continue
      if (record.isIncoming) {
        processIncomingMessage(
          rawAddress = record.address,
          body = record.body,
          timestamp = record.timestamp,
          isSimulated = true,
          systemSmsId = record.systemId,
        )
      } else {
        val convId = startOrGetConversation(record.address)
        val conv = conversationDao.getByIdOnce(convId)
        messageDao.insert(
          MessageEntity(
            conversationId = convId,
            address = record.address,
            body = record.body,
            timestamp = record.timestamp,
            direction = MessageDirection.OUTGOING,
            status = MessageStatus.SENT,
            isRead = true,
            systemSmsId = record.systemId,
          )
        )
        if (conv != null && record.timestamp >= conv.lastMessageTimestamp) {
          conversationDao.update(
            conv.copy(snippet = "You: ${record.body}", lastMessageTimestamp = record.timestamp)
          )
        }
      }
      imported++
    }
    return imported
  }

  suspend fun loadSampleRulesAndMessages() {
    val existingRules = ruleDao.getAllRulesOnce()
    if (existingRules.isEmpty()) {
      ruleDao.insert(
        BlockingRuleEntity(
          label = "Toll-free telemarketers",
          ruleType = RuleType.PREFIX,
          pattern = "+1800",
          isEnabled = true,
        )
      )
      ruleDao.insert(
        BlockingRuleEntity(
          label = "UK scam wave",
          ruleType = RuleType.COUNTRY_CODE,
          pattern = "+44",
          isEnabled = true,
        )
      )
      ruleDao.insert(
        BlockingRuleEntity(
          label = "Promo 0000 endings",
          ruleType = RuleType.SUFFIX,
          pattern = "0000",
          isEnabled = true,
        )
      )
      ruleDao.insert(
        BlockingRuleEntity(
          label = "Robo-dialer series",
          ruleType = RuleType.NUMBER_RANGE,
          prefixForRange = "+1555",
          pattern = "0100",
          rangeEnd = "0199",
          isEnabled = true,
        )
      )
    }

    val now = System.currentTimeMillis()
    val inbox1 = startOrGetConversation("+1 (415) 555-2671", "Maya Lin")
    val conv1 = conversationDao.getByIdOnce(inbox1)
    if (conv1 != null && conv1.snippet.isEmpty()) {
      messageDao.insert(
        MessageEntity(
          conversationId = inbox1,
          address = "+14155552671",
          body = "Hey! Are we still meeting for coffee at 4 PM?",
          timestamp = now - 86_400_000L - 3_600_000L,
          direction = MessageDirection.INCOMING,
          status = MessageStatus.RECEIVED,
          isRead = true,
        )
      )
      messageDao.insert(
        MessageEntity(
          conversationId = inbox1,
          address = "+14155552671",
          body = "Your verification code for the cafe wifi is 482910. Valid for 10 mins.",
          timestamp = now - 1_800_000L,
          direction = MessageDirection.INCOMING,
          status = MessageStatus.RECEIVED,
          isRead = false,
        )
      )
      conversationDao.update(
        conv1.copy(
          snippet = "Your verification code for the cafe wifi is 482910. Valid for 10 mins.",
          lastMessageTimestamp = now - 1_800_000L,
          unreadCount = 1,
          isPinned = true,
        )
      )
    }

    val inbox2 = startOrGetConversation("+1 (650) 555-8820", "Alex Rivera")
    val conv2 = conversationDao.getByIdOnce(inbox2)
    if (conv2 != null && conv2.snippet.isEmpty()) {
      messageDao.insert(
        MessageEntity(
          conversationId = inbox2,
          address = "+16505558820",
          body = "Sent over the project notes—let me know what you think.",
          timestamp = now - 7_200_000L,
          direction = MessageDirection.OUTGOING,
          status = MessageStatus.DELIVERED,
          isRead = true,
        )
      )
      conversationDao.update(
        conv2.copy(
          snippet = "You: Sent over the project notes—let me know what you think.",
          lastMessageTimestamp = now - 7_200_000L,
          unreadCount = 0,
        )
      )
    }

    processIncomingMessage(
      rawAddress = "+18005550142",
      body = "FINAL NOTICE: Claim your complimentary gift card reward today at bit.ly/claim99",
      timestamp = now - 1_800_000L,
      isSimulated = true,
    )
    processIncomingMessage(
      rawAddress = "+447700900123",
      body = "URGENT: Your parcel delivery fee is overdue. Claim reward or pay at bit.ly/parcel22",
      timestamp = now - 900_000L,
      isSimulated = true,
    )
    processIncomingMessage(
      rawAddress = "+15550148",
      body = "FINAL NOTICE: Pre-approved gift card reward waiting! Visit bit.ly/loan88",
      timestamp = now - 400_000L,
      isSimulated = true,
    )
  }

  private fun stripDiacritics(input: String): String {
    val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
    return normalized.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
  }
}
