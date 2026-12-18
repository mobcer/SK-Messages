package com.example.domain.spam

data class NormalizedPhone(
  val raw: String,
  val compact: String,
  val digitsOnly: String,
  val e164: String,
  val nationalDigits: String,
)

object PhoneNumberNormalizer {

  /**
   * Normalizes arbitrary phone inputs like "+1 (800) 555-0199", "0044 7700 900123",
   * or local "0912 345 6789" into canonical representations for deterministic matching.
   */
  fun normalize(raw: String, defaultCountryDialCode: String = "+1"): NormalizedPhone {
    val trimmed = raw.trim()
    val hasLeadingPlus = trimmed.startsWith("+")
    val digitsOnly = trimmed.filter { it.isDigit() }

    if (digitsOnly.isEmpty()) {
      return NormalizedPhone(
        raw = trimmed,
        compact = trimmed,
        digitsOnly = "",
        e164 = trimmed,
        nationalDigits = "",
      )
    }

    val cleanDefaultCode =
      defaultCountryDialCode.filter { it.isDigit() }.let { if (it.isEmpty()) "1" else it }

    val (compact, e164) =
      when {
        hasLeadingPlus -> {
          "+$digitsOnly" to "+$digitsOnly"
        }
        digitsOnly.startsWith("00") && digitsOnly.length > 4 -> {
          val intlDigits = digitsOnly.drop(2)
          "+$intlDigits" to "+$intlDigits"
        }
        else -> {
          val national =
            if (digitsOnly.startsWith("0") && digitsOnly.length > 6) {
              digitsOnly.drop(1)
            } else {
              digitsOnly
            }
          digitsOnly to "+$cleanDefaultCode$national"
        }
      }

    val e164Digits = e164.removePrefix("+")
    val nationalDigits =
      if (e164.startsWith("+$cleanDefaultCode")) {
        e164Digits.removePrefix(cleanDefaultCode)
      } else {
        digitsOnly
      }

    return NormalizedPhone(
      raw = trimmed,
      compact = compact,
      digitsOnly = digitsOnly,
      e164 = e164,
      nationalDigits = nationalDigits,
    )
  }

  /**
   * Normalizes a user-entered pattern string while preserving wildcard characters '*' and '?'
   * and optional leading '+'. Converts leading '00' to '+' for international patterns.
   */
  fun normalizePattern(rawPattern: String): String {
    val trimmed = rawPattern.trim()
    val sb = StringBuilder()
    trimmed.forEachIndexed { index, ch ->
      when {
        ch == '+' && index == 0 -> sb.append('+')
        ch.isDigit() || ch == '*' || ch == '?' -> sb.append(ch)
      }
    }
    val cleaned = sb.toString()
    return if (!cleaned.startsWith("+") && cleaned.startsWith("00") && cleaned.length > 2) {
      "+" + cleaned.drop(2)
    } else {
      cleaned
    }
  }

  fun formatForDisplay(raw: String): String {
    val trimmed = raw.trim()
    val digits = trimmed.filter { it.isDigit() }
    if (trimmed.startsWith("+1") && digits.length == 11) {
      return "+1 (${digits.substring(1, 4)}) ${digits.substring(4, 7)}-${digits.substring(7)}"
    }
    if (!trimmed.startsWith("+") && digits.length == 10) {
      return "(${digits.substring(0, 3)}) ${digits.substring(3, 6)}-${digits.substring(6)}"
    }
    return trimmed
  }
}
