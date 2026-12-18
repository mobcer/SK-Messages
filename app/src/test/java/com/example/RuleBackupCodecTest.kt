package com.example

import com.example.data.local.BlockingRuleEntity
import com.example.data.local.WhitelistedSenderEntity
import com.example.domain.spam.RuleBackupCodec
import com.example.domain.spam.RuleType
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RuleBackupCodecTest {

  @Test
  fun roundTripsRulesAndWhitelistJson() {
    val rules =
      listOf(
        BlockingRuleEntity(
          label = "Gift scam",
          ruleType = RuleType.KEYWORD,
          pattern = "gift card",
          rangeEnd = "WHOLE_WORD",
          isEnabled = true,
        ),
        BlockingRuleEntity(
          label = "Robo range",
          ruleType = RuleType.NUMBER_RANGE,
          prefixForRange = "+1555",
          pattern = "0100",
          rangeEnd = "0199",
          isEnabled = false,
        ),
      )
    val whitelist =
      listOf(WhitelistedSenderEntity(normalizedAddress = "+14155552671", displayAddress = "Maya"))

    val json = RuleBackupCodec.encodeToJson(rules, whitelist)
    val decoded = RuleBackupCodec.decodeFromJson(json)

    assertEquals(2, decoded.rules.size)
    assertEquals(RuleType.KEYWORD, decoded.rules[0].ruleType)
    assertEquals("gift card", decoded.rules[0].pattern)
    assertEquals(RuleType.NUMBER_RANGE, decoded.rules[1].ruleType)
    assertEquals("+1555", decoded.rules[1].prefixForRange)
    assertEquals(1, decoded.whitelist.size)
    assertEquals("+14155552671", decoded.whitelist[0].normalizedAddress)
  }
}
