package com.example.domain.spam

enum class RuleType(val displayName: String, val shortTag: String, val description: String) {
  ALLOW_EXCEPTION(
    displayName = "Allow exception",
    shortTag = "Allow",
    description = "Always allow matching numbers or keywords, overriding spam blocking rules.",
  ),
  COUNTRY_CODE(
    displayName = "Country code",
    shortTag = "Country",
    description = "Block all numbers originating from a specific country dialing code.",
  ),
  PREFIX(
    displayName = "Prefix (starts with)",
    shortTag = "Prefix",
    description = "Block numbers starting with a sequence (supports * and ? wildcards).",
  ),
  SUFFIX(
    displayName = "Suffix (ends with)",
    shortTag = "Suffix",
    description = "Block numbers ending with specific digits (supports * and ? wildcards).",
  ),
  SERIES_CONTAINS(
    displayName = "Series / contains",
    shortTag = "Series",
    description = "Block numbers containing a digit sequence anywhere (supports * and ?).",
  ),
  NUMBER_RANGE(
    displayName = "Number series range",
    shortTag = "Range",
    description = "Block a sequential range of numbers (e.g., 555-0100 to 555-0199).",
  ),
  EXACT(
    displayName = "Exact number",
    shortTag = "Exact",
    description = "Block one specific phone number.",
  ),
  KEYWORD(
    displayName = "Keyword / phrase",
    shortTag = "Keyword",
    description = "Block messages whose text contains specific spam words or phrases.",
  ),
  LINK_DOMAIN(
    displayName = "Link / URL domain",
    shortTag = "Link",
    description = "Block messages containing suspicious domains, shorteners, or any web link (*).",
  ),
}

data class CountryDialCode(
  val isoCode: String,
  val name: String,
  val dialCode: String,
)

object CountryCatalog {
  val countries: List<CountryDialCode> =
    listOf(
      CountryDialCode("US", "United States / Canada", "+1"),
      CountryDialCode("GB", "United Kingdom", "+44"),
      CountryDialCode("DE", "Germany", "+49"),
      CountryDialCode("FR", "France", "+33"),
      CountryDialCode("ES", "Spain", "+34"),
      CountryDialCode("IT", "Italy", "+39"),
      CountryDialCode("NL", "Netherlands", "+31"),
      CountryDialCode("SE", "Sweden", "+46"),
      CountryDialCode("CH", "Switzerland", "+41"),
      CountryDialCode("AU", "Australia", "+61"),
      CountryDialCode("NZ", "New Zealand", "+64"),
      CountryDialCode("IN", "India", "+91"),
      CountryDialCode("PK", "Pakistan", "+92"),
      CountryDialCode("BD", "Bangladesh", "+880"),
      CountryDialCode("IR", "Iran", "+98"),
      CountryDialCode("TR", "Turkey", "+90"),
      CountryDialCode("AE", "United Arab Emirates", "+971"),
      CountryDialCode("SA", "Saudi Arabia", "+966"),
      CountryDialCode("EG", "Egypt", "+20"),
      CountryDialCode("NG", "Nigeria", "+234"),
      CountryDialCode("ZA", "South Africa", "+27"),
      CountryDialCode("JP", "Japan", "+81"),
      CountryDialCode("KR", "South Korea", "+82"),
      CountryDialCode("CN", "China", "+86"),
      CountryDialCode("ID", "Indonesia", "+62"),
      CountryDialCode("PH", "Philippines", "+63"),
      CountryDialCode("VN", "Vietnam", "+84"),
      CountryDialCode("BR", "Brazil", "+55"),
      CountryDialCode("MX", "Mexico", "+52"),
      CountryDialCode("RU", "Russia", "+7"),
    )

  fun findByDialCode(dialCode: String): CountryDialCode? {
    val normalized = if (dialCode.startsWith("+")) dialCode else "+$dialCode"
    return countries.firstOrNull { it.dialCode == normalized }
  }
}
