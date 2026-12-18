package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.domain.spam.RuleType

class Converters {
  @TypeConverter fun fromFolder(value: ConversationFolder): String = value.name

  @TypeConverter
  fun toFolder(value: String): ConversationFolder = ConversationFolder.valueOf(value)

  @TypeConverter fun fromDirection(value: MessageDirection): String = value.name

  @TypeConverter
  fun toDirection(value: String): MessageDirection = MessageDirection.valueOf(value)

  @TypeConverter fun fromStatus(value: MessageStatus): String = value.name

  @TypeConverter fun toStatus(value: String): MessageStatus = MessageStatus.valueOf(value)

  @TypeConverter fun fromRuleType(value: RuleType?): String? = value?.name

  @TypeConverter fun toRuleType(value: String?): RuleType? = value?.let { RuleType.valueOf(it) }
}

@Database(
  entities =
    [
      ConversationEntity::class,
      MessageEntity::class,
      BlockingRuleEntity::class,
      WhitelistedSenderEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
  abstract fun conversationDao(): ConversationDao

  abstract fun messageDao(): MessageDao

  abstract fun blockingRuleDao(): BlockingRuleDao

  abstract fun whitelistDao(): WhitelistDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "shield_messages.db",
              )
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
