package com.example.domain.spam

import com.example.data.local.BlockingRuleEntity
import com.example.data.local.WhitelistedSenderEntity
import org.json.JSONArray
import org.json.JSONObject

data class RuleBackupBundle(
  val rules: List<BlockingRuleEntity>,
  val whitelist: List<WhitelistedSenderEntity>,
)

object RuleBackupCodec {
  private const val SCHEMA_VERSION = 1

  fun encodeToJson(
    rules: List<BlockingRuleEntity>,
    whitelist: List<WhitelistedSenderEntity>,
  ): String {
    val root = JSONObject()
    root.put("schemaVersion", SCHEMA_VERSION)
    root.put("app", "SK Messages")
    root.put("exportedAt", System.currentTimeMillis())

    val rulesArray = JSONArray()
    rules.forEach { r ->
      val obj = JSONObject()
      obj.put("label", r.label)
      obj.put("ruleType", r.ruleType.name)
      obj.put("pattern", r.pattern)
      if (r.rangeEnd != null) obj.put("rangeEnd", r.rangeEnd)
      if (r.prefixForRange != null) obj.put("prefixForRange", r.prefixForRange)
      obj.put("isEnabled", r.isEnabled)
      rulesArray.put(obj)
    }
    root.put("rules", rulesArray)

    val wlArray = JSONArray()
    whitelist.forEach { w ->
      val obj = JSONObject()
      obj.put("normalizedAddress", w.normalizedAddress)
      obj.put("displayAddress", w.displayAddress)
      wlArray.put(obj)
    }
    root.put("whitelist", wlArray)

    return root.toString(2)
  }

  fun decodeFromJson(rawJson: String): RuleBackupBundle {
    val root = JSONObject(rawJson)
    val rules = mutableListOf<BlockingRuleEntity>()
    val rulesArray = root.optJSONArray("rules") ?: JSONArray()
    for (i in 0 until rulesArray.length()) {
      val obj = rulesArray.optJSONObject(i) ?: continue
      val typeName = obj.optString("ruleType", "")
      val ruleType = RuleType.entries.firstOrNull { it.name == typeName } ?: continue
      val pattern = obj.optString("pattern", "")
      if (pattern.isBlank()) continue
      rules.add(
        BlockingRuleEntity(
          label = obj.optString("label", ""),
          ruleType = ruleType,
          pattern = pattern,
          rangeEnd = obj.optString("rangeEnd", "").takeIf { it.isNotBlank() },
          prefixForRange = obj.optString("prefixForRange", "").takeIf { it.isNotBlank() },
          isEnabled = obj.optBoolean("isEnabled", true),
        )
      )
    }

    val whitelist = mutableListOf<WhitelistedSenderEntity>()
    val wlArray = root.optJSONArray("whitelist") ?: JSONArray()
    for (i in 0 until wlArray.length()) {
      val obj = wlArray.optJSONObject(i) ?: continue
      val norm = obj.optString("normalizedAddress", "")
      if (norm.isBlank()) continue
      whitelist.add(
        WhitelistedSenderEntity(
          normalizedAddress = norm,
          displayAddress = obj.optString("displayAddress", norm),
        )
      )
    }

    return RuleBackupBundle(rules = rules, whitelist = whitelist)
  }
}
