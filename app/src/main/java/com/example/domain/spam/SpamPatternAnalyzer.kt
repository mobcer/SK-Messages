package com.example.domain.spam

import com.example.data.local.BlockingRuleEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.MessageDirection
import com.example.data.local.MessageEntity
import kotlin.math.ln
import kotlin.math.roundToInt

data class PatternSuggestion(
  val id: String,
  val suggestedRule: BlockingRuleEntity,
  val categoryLabel: String,
  val confidencePercent: Int,
  val evidenceSummary: String,
  val methodTag: String,
)

data class SpamAnalysisReport(
  val analyzedMessageCount: Int,
  val analyzedConversationCount: Int,
  val averageSpamRiskScore: Int,
  val detectedUrlCount: Int,
  val topSignals: List<String>,
  val suggestions: List<PatternSuggestion>,
)

/**
 * Proven statistical & structural SMS spam pattern analyzer combining:
 * 1. Contrastive TF-IDF & Laplace-smoothed Log-Odds (Multinomial Naive Bayes token contrast)
 *    between Spam messages and trusted Inbox ("ham") messages.
 * 2. Bigram phrase mining & known SMS phishing/urgency feature scoring.
 * 3. URL & shortener domain frequency extraction.
 * 4. Sender E.164 Longest-Common-Prefix, Suffix, and tight Numeric Range clustering.
 */
object SpamPatternAnalyzer {

  private val stopWords =
    setOf(
      "the", "and", "for", "are", "but", "not", "you", "your", "all", "can", "had", "her", "was",
      "one", "our", "out", "day", "get", "has", "him", "his", "how", "man", "new", "now", "old",
      "see", "two", "way", "who", "did", "its", "let", "put", "say", "she", "too", "use", "that",
      "with", "this", "from", "they", "will", "have", "been", "were", "what", "when", "make",
      "like", "time", "just", "know", "take", "into", "year", "good", "some", "could", "them",
      "than", "then", "look", "only", "come", "over", "think", "also", "back", "after", "work",
      "first", "well", "even", "want", "because", "these", "give", "most", "hey", "hello", "are",
      "still", "about", "today", "there", "here", "please", "reply", "http", "https", "www",
      // Farsi stop words
      "از", "به", "در", "با", "برای", "این", "آن", "است", "هست", "را", "که", "های", "ها",
      "می", "شد", "یک", "شما", "تا", "یا", "هم", "اگر", "اما", "خود", "روی", "فقط", "اینکه",
    )

  private val spamLexiconBoost =
    mapOf(
      "urgent" to 1.4,
      "claim" to 1.5,
      "prize" to 1.6,
      "winner" to 1.6,
      "reward" to 1.4,
      "overdue" to 1.5,
      "verify" to 1.4,
      "suspended" to 1.5,
      "lottery" to 1.7,
      "free" to 1.1,
      "gift" to 1.3,
      "loan" to 1.4,
      "approved" to 1.3,
      "parcel" to 1.3,
      "delivery" to 1.2,
      "fee" to 1.2,
      "confirm" to 1.1,
      "expire" to 1.4,
      "expires" to 1.4,
      "final" to 1.2,
      "notice" to 1.2,
      "bonus" to 1.4,
      "cash" to 1.4,
      "account" to 1.1,
      "bank" to 1.2,
      "click" to 1.3,
      // Farsi spam lexicon
      "جایزه" to 1.6,
      "برنده" to 1.6,
      "قرعه" to 1.5,
      "قرعه‌کشی" to 1.7,
      "وام" to 1.4,
      "فوری" to 1.5,
      "مسدود" to 1.4,
      "لینک" to 1.3,
      "رایگان" to 1.3,
      "هدیه" to 1.4,
      "پرداخت" to 1.3,
      "مرسوله" to 1.3,
      "تخفیف" to 1.3,
      "ثبت‌نام" to 1.2,
      "کسب" to 1.1,
      "سود" to 1.3,
      "بدهکار" to 1.4,
      "اخطار" to 1.5,
    )

  private val urlShorteners =
    setOf("bit.ly", "tinyurl.com", "t.co", "goo.gl", "ow.ly", "is.gd", "buff.ly", "rb.gy", "cutt.ly")

  fun computeMessageSpamScore(body: String): Int {
    if (body.isBlank()) return 0
    var score = 0
    val lower = body.lowercase()
    val domains = SpamRuleMatcher.extractDomains(body)
    if (domains.isNotEmpty()) score += 28
    if (domains.any { it in urlShorteners || it.endsWith(".xyz") || it.endsWith(".top") }) {
      score += 22
    }
    val tokens = tokenize(body)
    val lexiconHits = tokens.distinct().count { it in spamLexiconBoost }
    score += (lexiconHits * 14).coerceAtMost(42)
    if (body.contains("$") || body.contains("£") || body.contains("€") || body.contains("%")) {
      score += 12
    }
    val uppercaseWords = body.split(" ").count { it.length >= 4 && it.all { c -> !c.isLowerCase() } }
    if (uppercaseWords >= 1) score += 10
    if (lower.contains("reply yes") || lower.contains("stop to opt")) score += 12
    return score.coerceIn(5, 99)
  }

  fun analyze(
    spamConversations: List<ConversationEntity>,
    spamMessages: List<MessageEntity>,
    inboxMessages: List<MessageEntity>,
    existingRules: List<BlockingRuleEntity>,
    defaultCountryDialCode: String,
    isFarsi: Boolean = false,
  ): SpamAnalysisReport {
    val incomingSpamTexts =
      spamMessages
        .filter { it.direction == MessageDirection.INCOMING && it.body.isNotBlank() }
        .map { it.body }
        .ifEmpty { spamConversations.map { it.snippet }.filter { it.isNotBlank() } }

    val inboxTexts =
      inboxMessages
        .filter { it.body.isNotBlank() }
        .map { it.body }

    if (incomingSpamTexts.isEmpty() && spamConversations.isEmpty()) {
      return SpamAnalysisReport(
        analyzedMessageCount = 0,
        analyzedConversationCount = 0,
        averageSpamRiskScore = 0,
        detectedUrlCount = 0,
        topSignals = emptyList(),
        suggestions = emptyList(),
      )
    }

    val riskScores = incomingSpamTexts.map(::computeMessageSpamScore)
    val avgRisk = if (riskScores.isNotEmpty()) riskScores.average().roundToInt() else 0
    val allDomains = incomingSpamTexts.flatMap { SpamRuleMatcher.extractDomains(it) }
    val domainCounts = allDomains.groupingBy { it }.eachCount()

    val suggestions = mutableListOf<PatternSuggestion>()
    val topSignals = mutableListOf<String>()

    // 1. URL & Suspicious Link Domain Analysis
    val inboxDomains = inboxTexts.flatMap { SpamRuleMatcher.extractDomains(it) }.toSet()
    val sortedDomains =
      domainCounts.entries
        .sortedWith(
          compareByDescending<Map.Entry<String, Int>> {
            it.value + (if (it.key in urlShorteners) 2 else 0)
          }
        )

    for ((domain, count) in sortedDomains.take(3)) {
      if (domain !in inboxDomains && (count >= 1 && (domain in urlShorteners || count >= 2 || avgRisk >= 45))) {
        val rule =
          BlockingRuleEntity(
            label = if (isFarsi) "لینک هرزنامه ($domain)" else "Spam link ($domain)",
            ruleType = RuleType.LINK_DOMAIN,
            pattern = domain,
            isEnabled = true,
          )
        if (!isAlreadyCovered(rule, existingRules, defaultCountryDialCode)) {
          val conf = (72 + count * 8 + if (domain in urlShorteners) 12 else 0).coerceAtMost(98)
          suggestions.add(
            PatternSuggestion(
              id = "link_$domain",
              suggestedRule = rule,
              categoryLabel = if (isFarsi) "لینک مشکوک" else "Suspicious Link",
              confidencePercent = conf,
              evidenceSummary =
                if (isFarsi)
                  "یافت‌شده در $count از ${incomingSpamTexts.size} پیام هرزنامه • ۰ مورد در صندوق ورودی"
                else
                  "Found in $count of ${incomingSpamTexts.size} spam text(s) • 0 Inbox occurrences",
              methodTag = if (isFarsi) "استخراج دامنه لینک" else "URL Domain Extractor",
            )
          )
          topSignals.add(if (isFarsi) "دامنه: $domain ($count)" else "Domain: $domain ($count)")
        }
      }
    }

    // If multiple spam messages contain links and Inbox rarely has links, suggest wildcard link blocker
    val spamWithUrls = incomingSpamTexts.count { SpamRuleMatcher.extractUrls(it).isNotEmpty() }
    val inboxWithUrls = inboxTexts.count { SpamRuleMatcher.extractUrls(it).isNotEmpty() }
    if (spamWithUrls >= 2 && inboxWithUrls == 0) {
      val wildcardLinkRule =
        BlockingRuleEntity(
          label = if (isFarsi) "مسدودسازی پیام‌های دارای لینک" else "Block messages with links",
          ruleType = RuleType.LINK_DOMAIN,
          pattern = "*",
          isEnabled = true,
        )
      if (!isAlreadyCovered(wildcardLinkRule, existingRules, defaultCountryDialCode)) {
        suggestions.add(
          PatternSuggestion(
            id = "link_wildcard",
            suggestedRule = wildcardLinkRule,
            categoryLabel = if (isFarsi) "تمام لینک‌های وب" else "All Web Links",
            confidencePercent = (70 + spamWithUrls * 7).coerceAtMost(94),
            evidenceSummary =
              if (isFarsi)
                "$spamWithUrls از ${incomingSpamTexts.size} پیام هرزنامه دارای لینک است (۰ در صندوق ورودی)"
              else
                "$spamWithUrls of ${incomingSpamTexts.size} spam messages contain URLs vs 0 in Inbox",
            methodTag = if (isFarsi) "مقایسه فراوانی لینک" else "URL Frequency Contrast",
          )
        )
      }
    }

    // 2. Contrastive TF-IDF + Laplace-Smoothed Log-Odds Keyword & Bigram Mining
    val spamDocCount = incomingSpamTexts.size.coerceAtLeast(1)
    val inboxDocCount = inboxTexts.size.coerceAtLeast(1)

    val spamUnigramDocs = mutableMapOf<String, Int>()
    val spamBigramDocs = mutableMapOf<String, Int>()
    incomingSpamTexts.forEach { text ->
      val tokens = tokenize(text)
      tokens.distinct().forEach { t -> spamUnigramDocs[t] = (spamUnigramDocs[t] ?: 0) + 1 }
      bigrams(tokens).distinct().forEach { b -> spamBigramDocs[b] = (spamBigramDocs[b] ?: 0) + 1 }
    }

    val inboxUnigramDocs = mutableMapOf<String, Int>()
    val inboxBigramDocs = mutableMapOf<String, Int>()
    inboxTexts.forEach { text ->
      val tokens = tokenize(text)
      tokens.distinct().forEach { t -> inboxUnigramDocs[t] = (inboxUnigramDocs[t] ?: 0) + 1 }
      bigrams(tokens).distinct().forEach { b -> inboxBigramDocs[b] = (inboxBigramDocs[b] ?: 0) + 1 }
    }

    data class ScoredTerm(
      val term: String,
      val isBigram: Boolean,
      val spamHits: Int,
      val inboxHits: Int,
      val score: Double,
    )

    val scoredTerms = mutableListOf<ScoredTerm>()

    for ((bigram, sHits) in spamBigramDocs) {
      val iHits = inboxBigramDocs[bigram] ?: 0
      if (iHits == 0 && (sHits >= 2 || bigram.split(" ").any { it in spamLexiconBoost })) {
        val logOdds =
          ln(((sHits + 0.5) / (spamDocCount + 1.0)) / ((iHits + 0.5) / (inboxDocCount + 1.0)))
        val boost = bigram.split(" ").sumOf { spamLexiconBoost[it] ?: 0.0 }
        val tfidf = (sHits.toDouble() / spamDocCount) * (1.0 + logOdds + boost)
        if (tfidf > 0.75) {
          scoredTerms.add(ScoredTerm(bigram, isBigram = true, sHits, iHits, tfidf))
        }
      }
    }

    for ((word, sHits) in spamUnigramDocs) {
      val iHits = inboxUnigramDocs[word] ?: 0
      if (iHits > 0 && sHits <= iHits) continue
      val logOdds =
        ln(((sHits + 0.5) / (spamDocCount + 1.0)) / ((iHits + 0.5) / (inboxDocCount + 1.0)))
      val boost = spamLexiconBoost[word] ?: 0.0
      val tfidf = (sHits.toDouble() / spamDocCount) * (logOdds + boost)
      if ((sHits >= 2 || boost >= 1.2) && logOdds > 0.25) {
        scoredTerms.add(ScoredTerm(word, isBigram = false, sHits, iHits, tfidf))
      }
    }

    val selectedKeywords = mutableListOf<ScoredTerm>()
    for (candidate in scoredTerms.sortedByDescending { it.score }) {
      val subsumed =
        selectedKeywords.any {
          it.term.contains(candidate.term) || candidate.term.contains(it.term)
        }
      if (!subsumed) {
        selectedKeywords.add(candidate)
        if (selectedKeywords.size >= 4) break
      }
    }

    selectedKeywords.forEach { term ->
      val rule =
        BlockingRuleEntity(
          label =
            if (isFarsi) {
              if (term.isBigram) "عبارت: ${term.term}" else "کلیدواژه هرزنامه: ${term.term}"
            } else {
              if (term.isBigram) "Phrase: ${term.term}" else "Spam keyword: ${term.term}"
            },
          ruleType = RuleType.KEYWORD,
          pattern = term.term,
          rangeEnd = if (term.isBigram) null else "WHOLE_WORD",
          isEnabled = true,
        )
      if (!isAlreadyCovered(rule, existingRules, defaultCountryDialCode)) {
        val conf = (68 + (term.score * 11).roundToInt()).coerceIn(66, 97)
        suggestions.add(
          PatternSuggestion(
            id = "kw_${term.term}",
            suggestedRule = rule,
            categoryLabel =
              if (isFarsi) {
                if (term.isBigram) "عبارت هرزنامه" else "کلیدواژه هرزنامه"
              } else {
                if (term.isBigram) "Spam Phrase" else "Spam Keyword"
              },
            confidencePercent = conf,
            evidenceSummary =
              if (isFarsi)
                "در ${term.spamHits}/$spamDocCount هرزنامه • ${term.inboxHits} مورد در صندوق ورودی • تقابل TF-IDF"
              else
                "In ${term.spamHits}/$spamDocCount spam texts • ${term.inboxHits} Inbox hits • TF-IDF contrast",
            methodTag = "TF-IDF + Log-Odds",
          )
        )
        topSignals.add("\"${term.term}\" (${term.spamHits}/$spamDocCount)")
      }
    }

    // 3. Sender Number Structural Clustering (Prefix, Country Code, Suffix, Number Range)
    val spamPhones =
      spamConversations.map {
        PhoneNumberNormalizer.normalize(it.address, defaultCountryDialCode)
      }

    // Prefix clusters (length 4..7 on e164)
    val prefixGroups =
      spamPhones
        .filter { it.e164.startsWith("+") && it.e164.length >= 6 }
        .groupBy { it.e164.take(5) } // e.g. "+1800" or "+1555"
        .filter { it.value.size >= 2 }

    for ((prefix, members) in prefixGroups) {
      // Check if they also form a tight numeric range
      val remainders =
        members.mapNotNull { m ->
          val rem = m.e164.removePrefix(prefix)
          if (rem.length in 3..6 && rem.all { it.isDigit() }) rem else null
        }
      val numericValues = remainders.mapNotNull { it.toLongOrNull() }
      val width = remainders.maxOfOrNull { it.length } ?: 0
      val canBeRange =
        numericValues.size >= 2 &&
          remainders.all { it.length == width } &&
          (numericValues.max() - numericValues.min()) in 1..500

      if (canBeRange) {
        val minStr = numericValues.min().toString().padStart(width, '0')
        val maxStr = numericValues.max().toString().padStart(width, '0')
        val rangeRule =
          BlockingRuleEntity(
            label = if (isFarsi) "سری شناسایی‌شده ($prefix)" else "Detected series ($prefix)",
            ruleType = RuleType.NUMBER_RANGE,
            prefixForRange = prefix,
            pattern = minStr,
            rangeEnd = maxStr,
            isEnabled = true,
          )
        if (!isAlreadyCovered(rangeRule, existingRules, defaultCountryDialCode)) {
          suggestions.add(
            PatternSuggestion(
              id = "range_${prefix}_$minStr",
              suggestedRule = rangeRule,
              categoryLabel = if (isFarsi) "بازه سری فرستنده" else "Sender Series Range",
              confidencePercent = 91,
              evidenceSummary =
                if (isFarsi)
                  "${members.size} فرستنده هرزنامه با $prefix شروع شده و بین $minStr–$maxStr هستند"
                else
                  "${members.size} spam senders share $prefix and span $minStr–$maxStr",
              methodTag = if (isFarsi) "خوشه‌بندی بازه" else "Range Clustering",
            )
          )
          topSignals.add(if (isFarsi) "سری $prefix[$minStr–$maxStr]" else "Series $prefix[$minStr–$maxStr]")
        }
      } else {
        val prefixRule =
          BlockingRuleEntity(
            label = if (isFarsi) "پیشوند شناسایی‌شده ($prefix*)" else "Detected prefix ($prefix*)",
            ruleType = RuleType.PREFIX,
            pattern = prefix,
            isEnabled = true,
          )
        if (!isAlreadyCovered(prefixRule, existingRules, defaultCountryDialCode)) {
          suggestions.add(
            PatternSuggestion(
              id = "prefix_$prefix",
              suggestedRule = prefixRule,
              categoryLabel = if (isFarsi) "پیشوند فرستنده" else "Sender Prefix",
              confidencePercent = (78 + members.size * 6).coerceAtMost(96),
              evidenceSummary =
                if (isFarsi) "${members.size} فرستنده قرنطینه‌شده با $prefix شروع می‌شوند"
                else "${members.size} quarantined senders begin with $prefix",
              methodTag = if (isFarsi) "خوشه‌بندی پیشوند" else "Prefix Clustering",
            )
          )
          topSignals.add(if (isFarsi) "پیشوند $prefix*" else "Prefix $prefix*")
        }
      }
    }

    // Suffix clusters (trailing 4 digits)
    val suffixGroups =
      spamPhones
        .filter { it.digitsOnly.length >= 7 }
        .groupBy { it.digitsOnly.takeLast(4) }
        .filter { it.value.size >= 2 }

    for ((suffix, members) in suffixGroups.entries.take(2)) {
      val suffixRule =
        BlockingRuleEntity(
          label = if (isFarsi) "پسوند شناسایی‌شده (*$suffix)" else "Detected suffix (*$suffix)",
          ruleType = RuleType.SUFFIX,
          pattern = suffix,
          isEnabled = true,
        )
      if (!isAlreadyCovered(suffixRule, existingRules, defaultCountryDialCode)) {
        suggestions.add(
          PatternSuggestion(
            id = "suffix_$suffix",
            suggestedRule = suffixRule,
            categoryLabel = if (isFarsi) "پسوند فرستنده" else "Sender Suffix",
            confidencePercent = (76 + members.size * 6).coerceAtMost(94),
            evidenceSummary =
              if (isFarsi) "${members.size} فرستنده هرزنامه به $suffix ختم می‌شوند"
              else "${members.size} spam senders end with $suffix",
            methodTag = if (isFarsi) "خوشه‌بندی پسوند" else "Suffix Clustering",
          )
        )
        topSignals.add(if (isFarsi) "پسوند *$suffix" else "Suffix *$suffix")
      }
    }

    // Foreign country-code cluster
    val homeDigits = defaultCountryDialCode.filter { it.isDigit() }
    CountryCatalog.countries.forEach { country ->
      val codeDigits = country.dialCode.filter { it.isDigit() }
      if (codeDigits != homeDigits) {
        val hits = spamPhones.count { it.e164.startsWith("+${codeDigits}") }
        if (hits >= 2) {
          val countryRule =
            BlockingRuleEntity(
              label = if (isFarsi) "موج هرزنامه ${country.name}" else "${country.name} spam wave",
              ruleType = RuleType.COUNTRY_CODE,
              pattern = country.dialCode,
              isEnabled = true,
            )
          if (!isAlreadyCovered(countryRule, existingRules, defaultCountryDialCode)) {
            suggestions.add(
              PatternSuggestion(
                id = "country_${country.dialCode}",
                suggestedRule = countryRule,
                categoryLabel = if (isFarsi) "کد کشور" else "Country Code",
                confidencePercent = (80 + hits * 5).coerceAtMost(95),
                evidenceSummary =
                  if (isFarsi) "$hits فرستنده هرزنامه از کشور ${country.dialCode} هستند"
                  else "$hits spam senders originate from ${country.name} (${country.dialCode})",
                methodTag = if (isFarsi) "خوشه‌بندی مبدا" else "Origin Clustering",
              )
            )
            topSignals.add(if (isFarsi) "مبدا ${country.dialCode} ($hits)" else "Origin ${country.dialCode} ($hits)")
          }
        }
      }
    }

    return SpamAnalysisReport(
      analyzedMessageCount = incomingSpamTexts.size,
      analyzedConversationCount = spamConversations.size,
      averageSpamRiskScore = avgRisk,
      detectedUrlCount = allDomains.size,
      topSignals = topSignals.distinct().take(6),
      suggestions = suggestions.sortedByDescending { it.confidencePercent },
    )
  }

  private fun isAlreadyCovered(
    candidate: BlockingRuleEntity,
    existingRules: List<BlockingRuleEntity>,
    defaultCountryDialCode: String,
  ): Boolean {
    return existingRules.any { existing ->
      existing.ruleType == candidate.ruleType &&
        existing.pattern.equals(candidate.pattern, ignoreCase = true) &&
        existing.rangeEnd.orEmpty() == candidate.rangeEnd.orEmpty() &&
        existing.prefixForRange.orEmpty() == candidate.prefixForRange.orEmpty()
    } ||
      (candidate.ruleType == RuleType.KEYWORD &&
        existingRules.any { existing ->
          existing.isEnabled &&
            existing.ruleType == RuleType.KEYWORD &&
            SpamRuleMatcher.matchesSingleRule(
              rawAddress = "",
              body = candidate.pattern,
              rule = existing,
              defaultCountryDialCode = defaultCountryDialCode,
            )
        })
  }

  private fun tokenize(text: String): List<String> {
    return text
      .lowercase()
      .replace(Regex("https?://\\S+|www\\.\\S+"), " ")
      .split(Regex("[^\\p{L}\\p{N}\\u200c]+"))
      .filter { it.length >= 2 && it !in stopWords && !it.all { ch -> ch.isDigit() } }
  }

  private fun bigrams(tokens: List<String>): List<String> {
    if (tokens.size < 2) return emptyList()
    return (0 until tokens.lastIndex).map { "${tokens[it]} ${tokens[it + 1]}" }
  }
}
