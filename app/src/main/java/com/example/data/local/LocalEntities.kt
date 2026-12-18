package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.spam.RuleType

enum class ConversationFolder {
  INBOX,
  ARCHIVED,
  SPAM,
}

enum class MessageDirection {
  INCOMING,
  OUTGOING,
}

enum class MessageStatus {
  SENDING,
  SENT,
  DELIVERED,
  RECEIVED,
  FAILED,
}

@Entity(
  tableName = "conversations",
  indices = [Index(value = ["normalizedAddress"], unique = true), Index(value = ["folder"])],
)
data class ConversationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val address: String,
  val normalizedAddress: String,
  val contactName: String? = null,
  val snippet: String = "",
  val lastMessageTimestamp: Long = System.currentTimeMillis(),
  val unreadCount: Int = 0,
  val folder: ConversationFolder = ConversationFolder.INBOX,
  val isPinned: Boolean = false,
  val isMuted: Boolean = false,
  val isBlocked: Boolean = false,
  val matchedRuleId: Long? = null,
  val matchedRuleType: RuleType? = null,
  val matchedRuleSummary: String? = null,
  val avatarColorSeed: Int = 0,
)

@Entity(
  tableName = "messages",
  indices = [Index(value = ["conversationId"]), Index(value = ["systemSmsId"])],
)
data class MessageEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val conversationId: Long,
  val address: String,
  val body: String,
  val timestamp: Long = System.currentTimeMillis(),
  val direction: MessageDirection = MessageDirection.INCOMING,
  val status: MessageStatus = MessageStatus.RECEIVED,
  val isRead: Boolean = false,
  val isSpamFiltered: Boolean = false,
  val matchedRuleSummary: String? = null,
  val systemSmsId: Long? = null,
)

@Entity(tableName = "blocking_rules")
data class BlockingRuleEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val label: String,
  val ruleType: RuleType,
  val pattern: String,
  val rangeEnd: String? = null,
  val prefixForRange: String? = null,
  val isEnabled: Boolean = true,
  val matchCount: Int = 0,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "whitelisted_senders")
data class WhitelistedSenderEntity(
  @PrimaryKey val normalizedAddress: String,
  val displayAddress: String,
  val addedAt: Long = System.currentTimeMillis(),
)
