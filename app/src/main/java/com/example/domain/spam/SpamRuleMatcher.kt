package com.example.domain.spam

import com.example.data.local.BlockingRuleEntity

data class SpamMatchResult(
  val isMatched: Boolean,
  val matchedRule: BlockingRuleEntity? = null,
  val reasonSummary: String? = null,
)

object SpamRuleMatcher {

  private val urlRegex =
    Regex(
      """((https?://|www\.)[^\s<>"{}|\\^`\[\]]+)|(\b[a-zA-Z0-9-]+\.(com|net|org|io|co|ly|xyz|top|click|info|biz|me|uk|us|ru|cc)(/[^\s<>"{}|\\^`\[\]]*)?)""",
      RegexOption.IGNORE_CASE,
    )

  fun extractUrls(body: String): List<String> =
    urlRegex.findAll(body).map { it.value.trimEnd('.', ',', ')', ']', '!', '?') }.toList()

  fun extractDomains(body: String): List<String> {
    return extractUrls(body)
      .mapNotNull { url ->
        val noScheme =
          url.lowercase().removePrefix("https://").removePrefix("http://").removePrefix("www.")
        val host = noScheme.substringBefore("/").substringBefore("?").substringBefore(":")
        host.takeIf { it.contains('.') && it.length >= 4 }
      }
      .distinct()
  }

  fun evaluate(
    rawAddress: String,
    body: String = "",
    rules: List<BlockingRuleEntity>,
    whitelistedNormalizedAddresses: Set<String>,
    defaultCountryDialCode: String,
    spamProtectionEnabled: Boolean,
    blockUnknownSenders: Boolean,
    isKnownContact: Boolean,
    isFarsi: Boolean = false,
  ): SpamMatchResult {
    val normalized = PhoneNumberNormalizer.normalize(rawAddress, defaultCountryDialCode)

    // Explicit "Not spam" whitelist overrides blocking rules
    if (
      normalized.e164 in whitelistedNormalizedAddresses ||
        normalized.compact in whitelistedNormalizedAddresses
    ) {
      return SpamMatchResult(isMatched = false)
    }

    val enabledRules = rules.filter { it.isEnabled }

    // Allow / exception rules override all blocking rules
    val allowRules = enabledRules.filter { it.ruleType == RuleType.ALLOW_EXCEPTION }
    for (allowRule in allowRules) {
      if (matchesAllowException(normalized, body, allowRule, defaultCountryDialCode)) {
        return SpamMatchResult(isMatched = false)
      }
    }

    // Evaluate blocking rules in deterministic priority
    val blockingRules =
      enabledRules
        .filter { it.ruleType != RuleType.ALLOW_EXCEPTION }
        .sortedBy { priorityOf(it.ruleType) }

    for (rule in blockingRules) {
      if (matchesRule(normalized, body, rule, defaultCountryDialCode)) {
        return SpamMatchResult(
          isMatched = true,
          matchedRule = rule,
          reasonSummary = formatReason(rule, isFarsi),
        )
      }
    }

    if (
      spamProtectionEnabled &&
        blockUnknownSenders &&
        !isKnownContact &&
        normalized.digitsOnly.isNotEmpty()
    ) {
      return SpamMatchResult(
        isMatched = true,
        matchedRule = null,
        reasonSummary =
          if (isFarsi) "فرستنده ناشناس مسدود شد (خارج از مخاطبین)"
          else "Blocked unknown sender (not in contacts)",
      )
    }

    return SpamMatchResult(isMatched = false)
  }

  fun matchesSingleRule(
    rawAddress: String,
    body: String = "",
    rule: BlockingRuleEntity,
    defaultCountryDialCode: String,
  ): Boolean {
    val normalized = PhoneNumberNormalizer.normalize(rawAddress, defaultCountryDialCode)
    if (rule.ruleType == RuleType.ALLOW_EXCEPTION) {
      return matchesAllowException(normalized, body, rule, defaultCountryDialCode)
    }
    return matchesRule(normalized, body, rule, defaultCountryDialCode)
  }

  fun formatReason(rule: BlockingRuleEntity, isFarsi: Boolean = false): String {
    val base =
      if (isFarsi) {
        when (rule.ruleType) {
          RuleType.ALLOW_EXCEPTION -> "مجاز: ${rule.pattern}"
          RuleType.COUNTRY_CODE -> "کشور ${ensurePlus(rule.pattern)}"
          RuleType.PREFIX -> "پیشوند ${rule.pattern}*"
          RuleType.SUFFIX -> "پسوند *${rule.pattern}"
          RuleType.SERIES_CONTAINS -> "سری ارقام *${rule.pattern}*"
          RuleType.NUMBER_RANGE -> {
            val prefix = rule.prefixForRange?.takeIf { it.isNotBlank() } ?: ""
            "بازه $prefix${rule.pattern}–$prefix${rule.rangeEnd.orEmpty()}"
          }
          RuleType.EXACT -> "مسدود ${rule.pattern}"
          RuleType.KEYWORD -> "کلیدواژه «${rule.pattern}»"
          RuleType.LINK_DOMAIN ->
            if (rule.pattern.trim() == "*") "دارای لینک وب" else "لینک ${rule.pattern}"
        }
      } else {
        when (rule.ruleType) {
          RuleType.ALLOW_EXCEPTION -> "Allowed: ${rule.pattern}"
          RuleType.COUNTRY_CODE -> "Country ${ensurePlus(rule.pattern)}"
          RuleType.PREFIX -> "Prefix ${rule.pattern}*"
          RuleType.SUFFIX -> "Suffix *${rule.pattern}"
          RuleType.SERIES_CONTAINS -> "Series *${rule.pattern}*"
          RuleType.NUMBER_RANGE -> {
            val prefix = rule.prefixForRange?.takeIf { it.isNotBlank() } ?: ""
            "Range $prefix${rule.pattern}–$prefix${rule.rangeEnd.orEmpty()}"
          }
          RuleType.EXACT -> "Blocked ${rule.pattern}"
          RuleType.KEYWORD -> "Keyword \"${rule.pattern}\""
          RuleType.LINK_DOMAIN ->
            if (rule.pattern.trim() == "*") "Contains web link" else "Link ${rule.pattern}"
        }
      }
    return if (rule.label.isNotBlank()) "${localizeSampleLabel(rule.label, isFarsi)} ($base)" else base
  }

  fun resolveLocalizedReason(
    matchedRuleId: Long?,
    matchedRuleType: RuleType?,
    storedSummary: String?,
    rules: List<BlockingRuleEntity>,
    isFarsi: Boolean,
  ): String? {
    // 1. Live lookup against the active rule ensures switching EN <-> FA always updates instantly
    if (matchedRuleId != null) {
      val rule = rules.firstOrNull { it.id == matchedRuleId }
      if (rule != null) {
        return formatReason(rule, isFarsi)
      }
    }

    val raw = storedSummary?.trim()?.takeIf { it.isNotEmpty() } ?: return null

    // 2. Translate legacy/stored manual block reasons
    if (raw.startsWith("Manually blocked (") && raw.endsWith(")")) {
      val addr = raw.removePrefix("Manually blocked (").removeSuffix(")")
      return if (isFarsi) "انتقال دستی به هرزنامه ($addr)" else "Manually moved to spam ($addr)"
    }
    if (raw.startsWith("مسدودشده به‌صورت دستی (") && raw.endsWith(")")) {
      val addr = raw.removePrefix("مسدودشده به‌صورت دستی (").removeSuffix(")")
      return if (isFarsi) "انتقال دستی به هرزنامه ($addr)" else "Manually moved to spam ($addr)"
    }
    if (raw.startsWith("Manually moved to spam (") && raw.endsWith(")")) {
      val addr = raw.removePrefix("Manually moved to spam (").removeSuffix(")")
      return if (isFarsi) "انتقال دستی به هرزنامه ($addr)" else raw
    }
    if (raw.startsWith("انتقال دستی به هرزنامه (") && raw.endsWith(")")) {
      val addr = raw.removePrefix("انتقال دستی به هرزنامه (").removeSuffix(")")
      return if (isFarsi) raw else "Manually moved to spam ($addr)"
    }

    // 3. Translate unknown-sender block reason
    if (
      raw.contains("unknown sender", ignoreCase = true) || raw.contains("فرستنده ناشناس")
    ) {
      return if (isFarsi) "فرستنده ناشناس (خارج از مخاطبین)"
      else "Unknown sender (not in contacts)"
    }

    // 4. Parse "Label (Base)" or standalone English/Farsi base phrases
    val parenOpen = raw.lastIndexOf('(')
    val parenClose = raw.lastIndexOf(')')
    if (parenOpen > 0 && parenClose == raw.lastIndex) {
      val label = raw.substring(0, parenOpen).trim()
      val base = raw.substring(parenOpen + 1, parenClose).trim()
      val localizedLabel = localizeSampleLabel(label, isFarsi)
      val localizedBase = translateReasonClause(base, isFarsi)
      return "$localizedLabel ($localizedBase)"
    }

    val translated = translateReasonClause(raw, isFarsi)
    if (translated != raw) return translated

    // 5. Fallback to rule type label in active language if the rule was later deleted
    if (matchedRuleType != null && isFarsi && raw.none { it in '\u0600'..'\u06FF' }) {
      val tag =
        when (matchedRuleType) {
          RuleType.ALLOW_EXCEPTION -> "مجاز"
          RuleType.COUNTRY_CODE -> "کد کشور"
          RuleType.PREFIX -> "پیشوند"
          RuleType.SUFFIX -> "پسوند"
          RuleType.SERIES_CONTAINS -> "سری ارقام"
          RuleType.NUMBER_RANGE -> "بازه شماره"
          RuleType.EXACT -> "شماره دقیق"
          RuleType.KEYWORD -> "کلیدواژه"
          RuleType.LINK_DOMAIN -> "لینک"
        }
      return "$tag: $raw"
    }

    return raw
  }

  private fun localizeSampleLabel(label: String, isFarsi: Boolean): String =
    when (label) {
      "Toll-free telemarketers",
      "تبلیغات شماره‌های رایگان" ->
        if (isFarsi) "تبلیغات شماره‌های رایگان" else "Toll-free telemarketers"
      "UK scam wave",
      "موج هرزنامه بریتانیا" ->
        if (isFarsi) "موج هرزنامه بریتانیا" else "UK scam wave"
      "Promo 0000 endings",
      "تبلیغات با پایان 0000" ->
        if (isFarsi) "تبلیغات با پایان 0000" else "Promo 0000 endings"
      "Robo-dialer series",
      "سری تماس‌گیرهای خودکار" ->
        if (isFarsi) "سری تماس‌گیرهای خودکار" else "Robo-dialer series"
      "Blocked number",
      "شماره مسدودشده" -> if (isFarsi) "شماره مسدودشده" else "Blocked number"
      else -> label
    }

  private fun translateReasonClause(clause: String, isFarsi: Boolean): String =
    when {
      clause.startsWith("Country ") ->
        if (isFarsi) "کشور ${clause.removePrefix("Country ")}" else clause
      clause.startsWith("کشور ") ->
        if (isFarsi) clause else "Country ${clause.removePrefix("کشور ")}"
      clause.startsWith("Prefix ") ->
        if (isFarsi) "پیشوند ${clause.removePrefix("Prefix ")}" else clause
      clause.startsWith("پیشوند ") ->
        if (isFarsi) clause else "Prefix ${clause.removePrefix("پیشوند ")}"
      clause.startsWith("Suffix ") ->
        if (isFarsi) "پسوند ${clause.removePrefix("Suffix ")}" else clause
      clause.startsWith("پسوند ") ->
        if (isFarsi) clause else "Suffix ${clause.removePrefix("پسوند ")}"
      clause.startsWith("Series ") ->
        if (isFarsi) "سری ارقام ${clause.removePrefix("Series ")}" else clause
      clause.startsWith("سری ارقام ") ->
        if (isFarsi) clause else "Series ${clause.removePrefix("سری ارقام ")}"
      clause.startsWith("Range ") ->
        if (isFarsi) "بازه ${clause.removePrefix("Range ")}" else clause
      clause.startsWith("بازه ") ->
        if (isFarsi) clause else "Range ${clause.removePrefix("بازه ")}"
      clause.startsWith("Blocked ") ->
        if (isFarsi) "مسدود ${clause.removePrefix("Blocked ")}" else clause
      clause.startsWith("مسدود ") ->
        if (isFarsi) clause else "Blocked ${clause.removePrefix("مسدود ")}"
      clause.startsWith("Keyword ") -> {
        val kw = clause.removePrefix("Keyword ").trim().trim('"', '«', '»')
        if (isFarsi) "کلیدواژه «$kw»" else "Keyword \"$kw\""
      }
      clause.startsWith("کلیدواژه ") -> {
        val kw = clause.removePrefix("کلیدواژه ").trim().trim('"', '«', '»')
        if (isFarsi) "کلیدواژه «$kw»" else "Keyword \"$kw\""
      }
      clause == "Contains web link" -> if (isFarsi) "دارای لینک وب" else clause
      clause == "دارای لینک وب" -> if (isFarsi) clause else "Contains web link"
      clause.startsWith("Link ") ->
        if (isFarsi) "لینک ${clause.removePrefix("Link ")}" else clause
      clause.startsWith("لینک ") ->
        if (isFarsi) clause else "Link ${clause.removePrefix("لینک ")}"
      clause.startsWith("Allowed: ") ->
        if (isFarsi) "مجاز: ${clause.removePrefix("Allowed: ")}" else clause
      clause.startsWith("مجاز: ") ->
        if (isFarsi) clause else "Allowed: ${clause.removePrefix("مجاز: ")}"
      else -> clause
    }

  private fun matchesAllowException(
    phone: NormalizedPhone,
    body: String,
    rule: BlockingRuleEntity,
    defaultCountryDialCode: String,
  ): Boolean {
    return if (rule.rangeEnd == "KEYWORD") {
      matchesKeyword(body, rule.pattern, wholeWord = false)
    } else {
      matchesPrefix(phone, rule.pattern, defaultCountryDialCode) ||
        matchesExact(phone, rule.pattern, defaultCountryDialCode)
    }
  }

  private fun matchesRule(
    phone: NormalizedPhone,
    body: String,
    rule: BlockingRuleEntity,
    defaultCountryDialCode: String,
  ): Boolean {
    return when (rule.ruleType) {
      RuleType.ALLOW_EXCEPTION -> false
      RuleType.COUNTRY_CODE ->
        phone.digitsOnly.isNotEmpty() && matchesCountryCode(phone, rule.pattern)
      RuleType.PREFIX ->
        phone.digitsOnly.isNotEmpty() && matchesPrefix(phone, rule.pattern, defaultCountryDialCode)
      RuleType.SUFFIX -> phone.digitsOnly.isNotEmpty() && matchesSuffix(phone, rule.pattern)
      RuleType.SERIES_CONTAINS ->
        phone.digitsOnly.isNotEmpty() && matchesContains(phone, rule.pattern)
      RuleType.NUMBER_RANGE ->
        phone.digitsOnly.isNotEmpty() && matchesRange(phone, rule, defaultCountryDialCode)
      RuleType.EXACT ->
        phone.digitsOnly.isNotEmpty() && matchesExact(phone, rule.pattern, defaultCountryDialCode)
      RuleType.KEYWORD -> matchesKeyword(body, rule.pattern, wholeWord = rule.rangeEnd == "WHOLE_WORD")
      RuleType.LINK_DOMAIN -> matchesLinkDomain(body, rule.pattern)
    }
  }

  private fun matchesKeyword(body: String, rawPattern: String, wholeWord: Boolean): Boolean {
    if (body.isBlank() || rawPattern.isBlank()) return false
    val terms = rawPattern.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    if (terms.isEmpty()) return false
    return terms.any { term ->
      if (wholeWord) {
        val escaped = Regex.escape(term)
        Regex("\\b$escaped\\b", RegexOption.IGNORE_CASE).containsMatchIn(body)
      } else {
        body.contains(term, ignoreCase = true)
      }
    }
  }

  private fun matchesLinkDomain(body: String, rawPattern: String): Boolean {
    if (body.isBlank() || rawPattern.isBlank()) return false
    val domains = extractDomains(body)
    val urls = extractUrls(body)
    val tokens = rawPattern.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return false
    for (token in tokens) {
      if (token == "*") {
        if (urls.isNotEmpty() || domains.isNotEmpty()) return true
      } else {
        val cleanDomain =
          token.removePrefix("https://").removePrefix("http://").removePrefix("www.")
        if (
          domains.any { it == cleanDomain || it.endsWith(".$cleanDomain") || it.contains(cleanDomain) } ||
            urls.any { it.contains(cleanDomain, ignoreCase = true) }
        ) {
          return true
        }
      }
    }
    return false
  }

  private fun matchesCountryCode(phone: NormalizedPhone, rawCode: String): Boolean {
    val dialDigits = rawCode.filter { it.isDigit() }
    if (dialDigits.isEmpty()) return false
    val targetPrefix = "+$dialDigits"
    return phone.e164.startsWith(targetPrefix)
  }

  private fun matchesPrefix(
    phone: NormalizedPhone,
    rawPattern: String,
    defaultCountryDialCode: String,
  ): Boolean {
    val pattern = PhoneNumberNormalizer.normalizePattern(rawPattern)
    if (pattern.isEmpty()) return false

    val candidates =
      buildSet {
        add(phone.compact)
        add(phone.digitsOnly)
        add(phone.e164)
        add(phone.e164.removePrefix("+"))
        add(phone.nationalDigits)
        val normalizedDefault = defaultCountryDialCode.filter { it.isDigit() }
        if (normalizedDefault.isNotEmpty() && phone.e164.startsWith("+$normalizedDefault")) {
          add("0" + phone.nationalDigits)
        }
      }.filter { it.isNotEmpty() }

    val regex = wildcardToRegex(pattern, anchorStart = true, anchorEnd = false)
    return candidates.any { regex.matches(it) }
  }

  private fun matchesSuffix(phone: NormalizedPhone, rawPattern: String): Boolean {
    val pattern = PhoneNumberNormalizer.normalizePattern(rawPattern).removePrefix("+")
    if (pattern.isEmpty()) return false
    val regex = wildcardToRegex(pattern, anchorStart = false, anchorEnd = true)
    return regex.matches(phone.digitsOnly) || regex.matches(phone.nationalDigits)
  }

  private fun matchesContains(phone: NormalizedPhone, rawPattern: String): Boolean {
    val pattern = PhoneNumberNormalizer.normalizePattern(rawPattern)
    if (pattern.isEmpty()) return false
    val regex = wildcardToRegex(pattern, anchorStart = false, anchorEnd = false)
    return regex.matches(phone.e164) ||
      regex.matches(phone.digitsOnly) ||
      regex.matches(phone.compact)
  }

  private fun matchesRange(
    phone: NormalizedPhone,
    rule: BlockingRuleEntity,
    defaultCountryDialCode: String,
  ): Boolean {
    val startStr = rule.pattern.filter { it.isDigit() }
    val endStr = rule.rangeEnd.orEmpty().filter { it.isDigit() }
    if (startStr.isEmpty() || endStr.isEmpty()) return false

    val startVal = startStr.toLongOrNull() ?: return false
    val endVal = endStr.toLongOrNull() ?: return false
    val low = minOf(startVal, endVal)
    val high = maxOf(startVal, endVal)
    val seriesWidth = maxOf(startStr.length, endStr.length)

    val prefixRaw = rule.prefixForRange.orEmpty()
    val normalizedPrefix = PhoneNumberNormalizer.normalizePattern(prefixRaw)

    if (normalizedPrefix.isNotEmpty()) {
      val candidates =
        listOf(
          phone.e164,
          phone.e164.removePrefix("+"),
          phone.compact,
          phone.digitsOnly,
          phone.nationalDigits,
        ).distinct()
      val prefixDigits = normalizedPrefix.removePrefix("+")
      for (candidate in candidates) {
        val cleanedCandidate =
          if (normalizedPrefix.startsWith("+")) candidate else candidate.removePrefix("+")
        val targetPrefix = if (normalizedPrefix.startsWith("+")) normalizedPrefix else prefixDigits
        if (cleanedCandidate.startsWith(targetPrefix)) {
          val remainder = cleanedCandidate.removePrefix(targetPrefix)
          if (remainder.length == seriesWidth && remainder.all { it.isDigit() }) {
            val value = remainder.toLongOrNull()
            if (value != null && value in low..high) return true
          }
        }
      }
      val defaultDigits = defaultCountryDialCode.filter { it.isDigit() }
      if (!normalizedPrefix.startsWith("+") && defaultDigits.isNotEmpty()) {
        val fullTarget = "+$defaultDigits${prefixDigits.removePrefix("0")}"
        if (phone.e164.startsWith(fullTarget)) {
          val remainder = phone.e164.removePrefix(fullTarget)
          if (remainder.length == seriesWidth && remainder.all { it.isDigit() }) {
            val value = remainder.toLongOrNull()
            if (value != null && value in low..high) return true
          }
        }
      }
      return false
    }

    if (phone.digitsOnly.length < seriesWidth) return false
    val trailing = phone.digitsOnly.takeLast(seriesWidth)
    val value = trailing.toLongOrNull() ?: return false
    return value in low..high
  }

  private fun matchesExact(
    phone: NormalizedPhone,
    rawPattern: String,
    defaultCountryDialCode: String,
  ): Boolean {
    val target = PhoneNumberNormalizer.normalize(rawPattern, defaultCountryDialCode)
    if (target.digitsOnly.isEmpty()) return false
    return phone.e164 == target.e164 ||
      phone.digitsOnly == target.digitsOnly ||
      (phone.nationalDigits.isNotEmpty() && phone.nationalDigits == target.nationalDigits)
  }

  private fun wildcardToRegex(
    pattern: String,
    anchorStart: Boolean,
    anchorEnd: Boolean,
  ): Regex {
    val body = buildString {
      if (!anchorStart) append(".*")
      for (ch in pattern) {
        when (ch) {
          '*' -> append("[0-9+]*")
          '?' -> append("[0-9]")
          '+' -> append("\\+")
          else -> if (ch.isDigit()) append(ch)
        }
      }
      if (!anchorEnd) append(".*")
    }
    return Regex("^$body$")
  }

  private fun ensurePlus(code: String): String {
    val digits = code.filter { it.isDigit() }
    return if (digits.isEmpty()) code else "+$digits"
  }

  private fun priorityOf(type: RuleType): Int =
    when (type) {
      RuleType.ALLOW_EXCEPTION -> -1
      RuleType.EXACT -> 0
      RuleType.COUNTRY_CODE -> 1
      RuleType.PREFIX -> 2
      RuleType.SUFFIX -> 3
      RuleType.NUMBER_RANGE -> 4
      RuleType.SERIES_CONTAINS -> 5
      RuleType.LINK_DOMAIN -> 6
      RuleType.KEYWORD -> 7
    }
}
