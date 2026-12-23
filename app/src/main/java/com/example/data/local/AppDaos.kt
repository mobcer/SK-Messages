package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.domain.spam.RuleType
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {
  @Query(
    """
    SELECT * FROM conversations
    WHERE folder = :folder
    ORDER BY isPinned DESC, lastMessageTimestamp DESC
    """
  )
  fun observeByFolder(folder: ConversationFolder): Flow<List<ConversationEntity>>

  @Query("SELECT * FROM conversations ORDER BY lastMessageTimestamp DESC")
  fun observeAll(): Flow<List<ConversationEntity>>

  @Query("SELECT * FROM conversations WHERE folder = :folder")
  suspend fun getByFolderOnce(folder: ConversationFolder): List<ConversationEntity>

  @Query("SELECT * FROM conversations WHERE id = :id LIMIT 1")
  fun observeById(id: Long): Flow<ConversationEntity?>

  @Query("SELECT * FROM conversations WHERE id = :id LIMIT 1")
  suspend fun getByIdOnce(id: Long): ConversationEntity?

  @Query("SELECT * FROM conversations WHERE normalizedAddress = :normalizedAddress LIMIT 1")
  suspend fun getByNormalizedAddress(normalizedAddress: String): ConversationEntity?

  @Query("SELECT COUNT(*) FROM conversations WHERE folder = 'SPAM'")
  fun observeSpamCount(): Flow<Int>

  @Query("SELECT COUNT(*) FROM conversations WHERE folder = 'INBOX' AND unreadCount > 0")
  fun observeUnreadInboxCount(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(conversation: ConversationEntity): Long

  @Update suspend fun update(conversation: ConversationEntity)

  @Query("UPDATE conversations SET unreadCount = 0 WHERE id = :id")
  suspend fun markRead(id: Long)

  @Query("UPDATE conversations SET unreadCount = 1 WHERE id = :id AND unreadCount = 0")
  suspend fun markUnread(id: Long)

  @Query("UPDATE conversations SET unreadCount = 0 WHERE folder = 'INBOX'")
  suspend fun markAllInboxRead()

  @Query(
    """
    UPDATE conversations
    SET folder = :folder,
        isBlocked = :isBlocked,
        matchedRuleId = :ruleId,
        matchedRuleType = :ruleType,
        matchedRuleSummary = :reason
    WHERE id = :id
    """
  )
  suspend fun moveFolder(
    id: Long,
    folder: ConversationFolder,
    isBlocked: Boolean,
    ruleId: Long?,
    ruleType: RuleType?,
    reason: String?,
  )

  @Query("DELETE FROM conversations WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM conversations WHERE folder = 'SPAM'")
  suspend fun deleteAllSpam()

  @Query("DELETE FROM conversations WHERE folder = 'SPAM' AND lastMessageTimestamp < :cutoffTimestamp")
  suspend fun deleteExpiredSpam(cutoffTimestamp: Long): Int
}

@Dao
interface MessageDao {
  @Query(
    "SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY timestamp ASC, id ASC"
  )
  fun observeForConversation(conversationId: Long): Flow<List<MessageEntity>>

  @Query(
    "SELECT * FROM messages WHERE isSpamFiltered = 1 OR conversationId IN (SELECT id FROM conversations WHERE folder = 'SPAM')"
  )
  suspend fun getSpamMessagesOnce(): List<MessageEntity>

  @Query(
    "SELECT * FROM messages WHERE isSpamFiltered = 0 AND conversationId IN (SELECT id FROM conversations WHERE folder = 'INBOX')"
  )
  suspend fun getInboxMessagesOnce(): List<MessageEntity>

  @Query("SELECT * FROM messages WHERE systemSmsId = :systemSmsId LIMIT 1")
  suspend fun getBySystemSmsId(systemSmsId: Long): MessageEntity?

  @Query(
    """
    SELECT * FROM messages
    WHERE conversationId = :conversationId
      AND direction = :direction
      AND body = :body
      AND timestamp BETWEEN :minTimestamp AND :maxTimestamp
    ORDER BY id ASC
    LIMIT 1
    """
  )
  suspend fun findDuplicate(
    conversationId: Long,
    direction: MessageDirection,
    body: String,
    minTimestamp: Long,
    maxTimestamp: Long,
  ): MessageEntity?

  @Query("UPDATE messages SET systemSmsId = :systemSmsId WHERE id = :messageId")
  suspend fun updateSystemSmsId(messageId: Long, systemSmsId: Long)

  @Query("SELECT * FROM messages ORDER BY conversationId ASC, timestamp ASC, id ASC")
  suspend fun getAllMessagesOnce(): List<MessageEntity>

  @Query("SELECT COUNT(*) FROM messages WHERE conversationId = :conversationId")
  suspend fun countMessagesForConversation(conversationId: Long): Int

  @Query("SELECT COUNT(*) FROM messages WHERE isSpamFiltered = 1 AND timestamp >= :startOfDayMillis")
  fun observeSpamMessageCountSince(startOfDayMillis: Long): Flow<Int>

  @Query("SELECT COUNT(*) FROM messages WHERE isSpamFiltered = 1")
  fun observeTotalSpamMessageCount(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(message: MessageEntity): Long

  @Query("UPDATE messages SET isRead = 1 WHERE conversationId = :conversationId")
  suspend fun markConversationMessagesRead(conversationId: Long)

  @Query("UPDATE messages SET isRead = 1 WHERE isSpamFiltered = 0")
  suspend fun markAllInboxMessagesRead()

  @Query("DELETE FROM messages WHERE conversationId = :conversationId")
  suspend fun deleteForConversation(conversationId: Long)

  @Query("DELETE FROM messages WHERE id = :messageId")
  suspend fun deleteById(messageId: Long)

  @Query(
    "DELETE FROM messages WHERE conversationId IN (SELECT id FROM conversations WHERE folder = 'SPAM')"
  )
  suspend fun deleteAllSpamMessages()

  @Query(
    "DELETE FROM messages WHERE conversationId IN (SELECT id FROM conversations WHERE folder = 'SPAM' AND lastMessageTimestamp < :cutoffTimestamp)"
  )
  suspend fun deleteExpiredSpamMessages(cutoffTimestamp: Long)
}

@Dao
interface BlockingRuleDao {
  @Query("SELECT * FROM blocking_rules ORDER BY createdAt DESC")
  fun observeAllRules(): Flow<List<BlockingRuleEntity>>

  @Query("SELECT * FROM blocking_rules ORDER BY createdAt DESC")
  suspend fun getAllRulesOnce(): List<BlockingRuleEntity>

  @Query("SELECT COUNT(*) FROM blocking_rules WHERE isEnabled = 1")
  fun observeActiveRuleCount(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(rule: BlockingRuleEntity): Long

  @Update suspend fun update(rule: BlockingRuleEntity)

  @Delete suspend fun delete(rule: BlockingRuleEntity)

  @Query("UPDATE blocking_rules SET isEnabled = :enabled WHERE id = :id")
  suspend fun setEnabled(id: Long, enabled: Boolean)

  @Query("UPDATE blocking_rules SET matchCount = matchCount + 1 WHERE id = :id")
  suspend fun incrementMatchCount(id: Long)
}

@Dao
interface WhitelistDao {
  @Query("SELECT * FROM whitelisted_senders ORDER BY addedAt DESC")
  fun observeAll(): Flow<List<WhitelistedSenderEntity>>

  @Query("SELECT normalizedAddress FROM whitelisted_senders")
  suspend fun getAllNormalizedOnce(): List<String>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entry: WhitelistedSenderEntity)

  @Query("DELETE FROM whitelisted_senders WHERE normalizedAddress = :normalizedAddress")
  suspend fun deleteByAddress(normalizedAddress: String)
}
