package com.example

import com.example.data.local.BlockingRuleEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.ConversationFolder
import com.example.data.local.MessageDirection
import com.example.data.local.MessageEntity
import com.example.domain.spam.PhoneNumberNormalizer
import com.example.domain.spam.RuleType
import com.example.domain.spam.SpamPatternAnalyzer
import com.example.domain.spam.SpamRuleMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpamRuleMatcherTest {

  @Test
  fun normalizesInternationalAndLocalNumbers() {
    val usFormatted = PhoneNumberNormalizer.normalize("+1 (800) 555-0142", "+1")
    assertEquals("+18005550142", usFormatted.e164)

    val intlDoubleZero = PhoneNumberNormalizer.normalize("0044 7700 900123", "+1")
    assertEquals("+447700900123", intlDoubleZero.e164)

    val localTrunk = PhoneNumberNormalizer.normalize("0912 345 6789", "+98")
    assertEquals("+989123456789", localTrunk.e164)
  }

  @Test
  fun matchesCountryCodeWithPlusAndDoubleZero() {
    val ukRule =
      BlockingRuleEntity(id = 1, label = "UK", ruleType = RuleType.COUNTRY_CODE, pattern = "+44")

    assertTrue(SpamRuleMatcher.matchesSingleRule("+447700900123", "", ukRule, "+1"))
    assertTrue(SpamRuleMatcher.matchesSingleRule("0044 20 7946 0958", "", ukRule, "+1"))
    assertFalse(SpamRuleMatcher.matchesSingleRule("+14155552671", "", ukRule, "+1"))
    assertFalse(SpamRuleMatcher.matchesSingleRule("4477009001", "", ukRule, "+1"))
  }

  @Test
  fun matchesPrefixAndWildcards() {
    val tollFree =
      BlockingRuleEntity(id = 2, label = "800", ruleType = RuleType.PREFIX, pattern = "+1800")
    val wildcardPrefix =
      BlockingRuleEntity(id = 3, label = "Wild", ruleType = RuleType.PREFIX, pattern = "+18??555")

    assertTrue(SpamRuleMatcher.matchesSingleRule("+1 (800) 555-0142", "", tollFree, "+1"))
    assertTrue(SpamRuleMatcher.matchesSingleRule("8005550199", "", tollFree, "+1"))
    assertFalse(SpamRuleMatcher.matchesSingleRule("+14155552671", "", tollFree, "+1"))

    assertTrue(SpamRuleMatcher.matchesSingleRule("+18885551234", "", wildcardPrefix, "+1"))
    assertFalse(SpamRuleMatcher.matchesSingleRule("+19005551234", "", wildcardPrefix, "+1"))
  }

  @Test
  fun matchesSuffixAndWildcards() {
    val suffixRule =
      BlockingRuleEntity(id = 4, label = "Zeros", ruleType = RuleType.SUFFIX, pattern = "0000")
    val wildcardSuffix =
      BlockingRuleEntity(id = 5, label = "WildSuffix", ruleType = RuleType.SUFFIX, pattern = "99?9")

    assertTrue(SpamRuleMatcher.matchesSingleRule("09123450000", "", suffixRule, "+98"))
    assertFalse(SpamRuleMatcher.matchesSingleRule("09123450001", "", suffixRule, "+98"))

    assertTrue(SpamRuleMatcher.matchesSingleRule("+14155559929", "", wildcardSuffix, "+1"))
    assertFalse(SpamRuleMatcher.matchesSingleRule("+14155559921", "", wildcardSuffix, "+1"))
  }

  @Test
  fun matchesDigitSeriesContainsAndNumberRanges() {
    val seriesRule =
      BlockingRuleEntity(
        id = 6,
        label = "Repeating",
        ruleType = RuleType.SERIES_CONTAINS,
        pattern = "8888",
      )
    val rangeRule =
      BlockingRuleEntity(
        id = 7,
        label = "Robocall block",
        ruleType = RuleType.NUMBER_RANGE,
        prefixForRange = "+1555",
        pattern = "0100",
        rangeEnd = "0199",
      )

    assertTrue(SpamRuleMatcher.matchesSingleRule("+14158888123", "", seriesRule, "+1"))
    assertFalse(SpamRuleMatcher.matchesSingleRule("+14158881234", "", seriesRule, "+1"))

    assertTrue(SpamRuleMatcher.matchesSingleRule("+15550100", "", rangeRule, "+1"))
    assertTrue(SpamRuleMatcher.matchesSingleRule("+15550148", "", rangeRule, "+1"))
    assertTrue(SpamRuleMatcher.matchesSingleRule("+15550199", "", rangeRule, "+1"))
    assertFalse(SpamRuleMatcher.matchesSingleRule("+15550200", "", rangeRule, "+1"))
  }

  @Test
  fun matchesKeywordsLinksAndAllowExceptions() {
    val kwRule =
      BlockingRuleEntity(
        id = 9,
        label = "Gift scam",
        ruleType = RuleType.KEYWORD,
        pattern = "gift card, claim reward",
      )
    val linkRule =
      BlockingRuleEntity(
        id = 10,
        label = "Shortener",
        ruleType = RuleType.LINK_DOMAIN,
        pattern = "bit.ly",
      )
    val allowException =
      BlockingRuleEntity(
        id = 11,
        label = "Trusted 800 support",
        ruleType = RuleType.ALLOW_EXCEPTION,
        pattern = "+1800555*",
        rangeEnd = "NUMBER",
      )
    val block800 =
      BlockingRuleEntity(id = 12, label = "800", ruleType = RuleType.PREFIX, pattern = "+1800")

    val kwMatch =
      SpamRuleMatcher.evaluate(
        rawAddress = "+14155550101",
        body = "URGENT: Claim your gift card today!",
        rules = listOf(kwRule),
        whitelistedNormalizedAddresses = emptySet(),
        defaultCountryDialCode = "+1",
        spamProtectionEnabled = true,
        blockUnknownSenders = false,
        isKnownContact = false,
      )
    assertTrue(kwMatch.isMatched)

    val linkMatch =
      SpamRuleMatcher.evaluate(
        rawAddress = "+14155550101",
        body = "Tap https://bit.ly/claim99 now",
        rules = listOf(linkRule),
        whitelistedNormalizedAddresses = emptySet(),
        defaultCountryDialCode = "+1",
        spamProtectionEnabled = true,
        blockUnknownSenders = false,
        isKnownContact = false,
      )
    assertTrue(linkMatch.isMatched)

    // Allow exception overrides prefix block + keyword block
    val allowedResult =
      SpamRuleMatcher.evaluate(
        rawAddress = "+18005550199",
        body = "Your gift card receipt is ready",
        rules = listOf(block800, kwRule, allowException),
        whitelistedNormalizedAddresses = emptySet(),
        defaultCountryDialCode = "+1",
        spamProtectionEnabled = true,
        blockUnknownSenders = false,
        isKnownContact = false,
      )
    assertFalse(allowedResult.isMatched)
  }

  @Test
  fun analyzerRecognizesContentKeywordsLinksAndSenderClusters() {
    val spamConvs =
      listOf(
        ConversationEntity(
          id = 1,
          address = "+18005550110",
          normalizedAddress = "+18005550110",
          folder = ConversationFolder.SPAM,
        ),
        ConversationEntity(
          id = 2,
          address = "+18005550145",
          normalizedAddress = "+18005550145",
          folder = ConversationFolder.SPAM,
        ),
      )
    val spamMsgs =
      listOf(
        MessageEntity(
          id = 1,
          conversationId = 1,
          address = "+18005550110",
          body = "FINAL NOTICE: Claim your gift card reward at bit.ly/win1",
          direction = MessageDirection.INCOMING,
          isSpamFiltered = true,
        ),
        MessageEntity(
          id = 2,
          conversationId = 2,
          address = "+18005550145",
          body = "URGENT: Claim your gift card bonus today at bit.ly/win2",
          direction = MessageDirection.INCOMING,
          isSpamFiltered = true,
        ),
      )
    val inboxMsgs =
      listOf(
        MessageEntity(
          id = 3,
          conversationId = 3,
          address = "+14155552671",
          body = "Hey, are we still meeting for coffee at 4 PM?",
          direction = MessageDirection.INCOMING,
          isSpamFiltered = false,
        )
      )

    val report =
      SpamPatternAnalyzer.analyze(
        spamConversations = spamConvs,
        spamMessages = spamMsgs,
        inboxMessages = inboxMsgs,
        existingRules = emptyList(),
        defaultCountryDialCode = "+1",
      )

    assertTrue(report.suggestions.any { it.suggestedRule.ruleType == RuleType.LINK_DOMAIN })
    assertTrue(report.suggestions.any { it.suggestedRule.ruleType == RuleType.KEYWORD })
    assertTrue(
      report.suggestions.any {
        it.suggestedRule.ruleType == RuleType.NUMBER_RANGE ||
          it.suggestedRule.ruleType == RuleType.PREFIX
      }
    )
    assertTrue(report.averageSpamRiskScore >= 50)
  }

  @Test
  fun whitelistOverridesPatternRules() {
    val rule =
      BlockingRuleEntity(id = 8, label = "800", ruleType = RuleType.PREFIX, pattern = "+1800")
    val result =
      SpamRuleMatcher.evaluate(
        rawAddress = "+1 (800) 555-0100",
        body = "",
        rules = listOf(rule),
        whitelistedNormalizedAddresses = setOf("+18005550100"),
        defaultCountryDialCode = "+1",
        spamProtectionEnabled = true,
        blockUnknownSenders = true,
        isKnownContact = false,
      )
    assertFalse(result.isMatched)
  }

  @Test
  fun analyzerDetectsFarsiSpamKeywordsAndFormatsBilingualReasons() {
    val spamConvs =
      listOf(
        ConversationEntity(
          id = 10,
          address = "09123450000",
          normalizedAddress = "+989123450000",
          folder = ConversationFolder.SPAM,
        ),
        ConversationEntity(
          id = 11,
          address = "09129990000",
          normalizedAddress = "+989129990000",
          folder = ConversationFolder.SPAM,
        ),
      )
    val spamMsgs =
      listOf(
        MessageEntity(
          id = 10,
          conversationId = 10,
          address = "09123450000",
          body = "تبریک! شما برنده جایزه قرعه‌کشی فوری شدید. کلیک کنید.",
          direction = MessageDirection.INCOMING,
          isSpamFiltered = true,
        ),
        MessageEntity(
          id = 11,
          conversationId = 11,
          address = "09129990000",
          body = "جایزه ویژه قرعه‌کشی و وام فوری آماده دریافت است.",
          direction = MessageDirection.INCOMING,
          isSpamFiltered = true,
        ),
      )
    val inboxMsgs =
      listOf(
        MessageEntity(
          id = 12,
          conversationId = 12,
          address = "+989121112233",
          body = "سلام، ساعت ۵ قرار داریم؟",
          direction = MessageDirection.INCOMING,
          isSpamFiltered = false,
        )
      )

    val report =
      SpamPatternAnalyzer.analyze(
        spamConversations = spamConvs,
        spamMessages = spamMsgs,
        inboxMessages = inboxMsgs,
        existingRules = emptyList(),
        defaultCountryDialCode = "+98",
        isFarsi = true,
      )

    assertTrue(report.suggestions.any { it.suggestedRule.ruleType == RuleType.KEYWORD })
    assertTrue(report.suggestions.any { it.suggestedRule.ruleType == RuleType.SUFFIX })
    assertTrue(report.averageSpamRiskScore >= 40)

    val suffixRule =
      BlockingRuleEntity(id = 15, label = "", ruleType = RuleType.SUFFIX, pattern = "0000")
    val enReason = SpamRuleMatcher.formatReason(suffixRule, isFarsi = false)
    val faReason = SpamRuleMatcher.formatReason(suffixRule, isFarsi = true)
    assertTrue(enReason.contains("0000"))
    assertTrue(faReason.contains("0000") && faReason != enReason)
  }

  @Test
  fun resolvesLegacyAndLiveReasonsInFarsiAndEnglish() {
    val prefixRule =
      BlockingRuleEntity(
        id = 42,
        label = "Toll-free telemarketers",
        ruleType = RuleType.PREFIX,
        pattern = "+1800",
      )

    // Live lookup when rule exists
    val liveFa =
      SpamRuleMatcher.resolveLocalizedReason(
        matchedRuleId = 42,
        matchedRuleType = RuleType.PREFIX,
        storedSummary = "Toll-free telemarketers (Prefix +1800*)",
        rules = listOf(prefixRule),
        isFarsi = true,
      )
    assertEquals("تبلیغات شماره‌های رایگان (پیشوند +1800*)", liveFa)

    // Legacy stored English string when rule is gone
    val legacyFa =
      SpamRuleMatcher.resolveLocalizedReason(
        matchedRuleId = null,
        matchedRuleType = RuleType.COUNTRY_CODE,
        storedSummary = "UK scam wave (Country +44)",
        rules = emptyList(),
        isFarsi = true,
      )
    assertEquals("موج هرزنامه بریتانیا (کشور +44)", legacyFa)

    // Legacy manual block string translated both ways
    val manualFa =
      SpamRuleMatcher.resolveLocalizedReason(
        matchedRuleId = null,
        matchedRuleType = RuleType.EXACT,
        storedSummary = "Manually blocked (+15550199)",
        rules = emptyList(),
        isFarsi = true,
      )
    assertEquals("انتقال دستی به هرزنامه (+15550199)", manualFa)

    val unknownFa =
      SpamRuleMatcher.resolveLocalizedReason(
        matchedRuleId = null,
        matchedRuleType = null,
        storedSummary = "Blocked unknown sender (not in contacts)",
        rules = emptyList(),
        isFarsi = true,
      )
    assertEquals("فرستنده ناشناس (خارج از مخاطبین)", unknownFa)
  }
}
