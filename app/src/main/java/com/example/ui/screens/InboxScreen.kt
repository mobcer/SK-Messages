package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ConversationEntity
import com.example.data.preferences.AppSettingsState
import com.example.data.preferences.SwipeAction
import com.example.ui.components.ConversationListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
  title: String,
  isArchivedView: Boolean,
  conversations: List<ConversationEntity>,
  settings: AppSettingsState,
  searchQuery: String,
  unreadOnly: Boolean,
  isDefaultSmsApp: Boolean,
  spamCount: Int,
  onSearchQueryChange: (String) -> Unit,
  onToggleUnreadOnly: () -> Unit,
  onOpenDrawer: () -> Unit,
  onOpenConversation: (Long) -> Unit,
  onStartNewChat: () -> Unit,
  onOpenSimulator: () -> Unit,
  onOpenSpamFolder: () -> Unit,
  onOpenArchived: () -> Unit,
  onOpenSettings: () -> Unit,
  onMarkAllRead: () -> Unit,
  onLoadSampleData: () -> Unit,
  onRequestDefaultSms: () -> Unit,
  onDismissDefaultBanner: () -> Unit,
  onSwipeConversation: (ConversationEntity, SwipeAction) -> Unit,
  onPinConversations: (List<ConversationEntity>) -> Unit,
  onMuteConversations: (List<ConversationEntity>) -> Unit,
  onArchiveOrUnarchive: (List<ConversationEntity>) -> Unit,
  onBlockAndReportSpam: (List<ConversationEntity>) -> Unit,
  onDeleteConversations: (List<ConversationEntity>) -> Unit,
  selectedConversationId: Long? = null,
) {
  var selectedIds by remember { mutableStateOf(setOf<Long>()) }
  var overflowExpanded by remember { mutableStateOf(false) }

  val inSelectionMode = selectedIds.isNotEmpty()
  val selectedItems =
    remember(conversations, selectedIds) { conversations.filter { it.id in selectedIds } }

  Scaffold(
    contentWindowInsets = WindowInsets.statusBars,
    topBar = {
      if (inSelectionMode) {
        TopAppBar(
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
          navigationIcon = {
            IconButton(onClick = { selectedIds = emptySet() }) {
              Icon(Icons.Default.Close, contentDescription = "Clear selection")
            }
          },
          title = { Text("${selectedIds.size} selected") },
          actions = {
            IconButton(
              onClick = {
                onPinConversations(selectedItems)
                selectedIds = emptySet()
              }
            ) {
              Icon(Icons.Default.PushPin, contentDescription = "Pin")
            }
            IconButton(
              onClick = {
                onMuteConversations(selectedItems)
                selectedIds = emptySet()
              }
            ) {
              Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = "Mute")
            }
            IconButton(
              onClick = {
                onArchiveOrUnarchive(selectedItems)
                selectedIds = emptySet()
              }
            ) {
              Icon(
                imageVector = if (isArchivedView) Icons.Default.Unarchive else Icons.Default.Archive,
                contentDescription = if (isArchivedView) "Unarchive" else "Archive",
              )
            }
            IconButton(
              onClick = {
                onBlockAndReportSpam(selectedItems)
                selectedIds = emptySet()
              }
            ) {
              Icon(Icons.Default.Shield, contentDescription = "Block & report spam")
            }
            IconButton(
              onClick = {
                onDeleteConversations(selectedItems)
                selectedIds = emptySet()
              }
            ) {
              Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
          },
        )
      } else {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
          // Android 15 Google Messages Pill Search Bar
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("drawer_menu_button"),
              ) {
                Icon(Icons.Default.Menu, contentDescription = "Open navigation menu")
              }
              TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                  Text(
                    text = if (isArchivedView) "Search archived" else stringResource(R.string.search_messages_hint),
                    style = MaterialTheme.typography.bodyLarge,
                  )
                },
                singleLine = true,
                colors =
                  TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                  ),
                modifier = Modifier.weight(1f).testTag("inbox_search_input"),
              )
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                  Icon(Icons.Default.Close, contentDescription = "Clear search")
                }
              }
              IconButton(
                onClick = onOpenSimulator,
                modifier = Modifier.testTag("open_simulator_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Science,
                  contentDescription = stringResource(R.string.simulate_sms),
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              Box {
                IconButton(
                  onClick = { overflowExpanded = true },
                  modifier = Modifier.testTag("inbox_overflow_button"),
                ) {
                  Icon(Icons.Default.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(
                  expanded = overflowExpanded,
                  onDismissRequest = { overflowExpanded = false },
                ) {
                  if (!isArchivedView) {
                    DropdownMenuItem(
                      text = { Text(stringResource(R.string.mark_all_as_read)) },
                      leadingIcon = { Icon(Icons.Default.MarkEmailRead, contentDescription = null) },
                      onClick = {
                        overflowExpanded = false
                        onMarkAllRead()
                      },
                    )
                    DropdownMenuItem(
                      text = { Text(stringResource(R.string.nav_archived)) },
                      leadingIcon = { Icon(Icons.Default.Archive, contentDescription = null) },
                      onClick = {
                        overflowExpanded = false
                        onOpenArchived()
                      },
                    )
                  }
                  DropdownMenuItem(
                    text = {
                      Text(
                        if (spamCount > 0) "Spam & blocked ($spamCount)"
                        else stringResource(R.string.nav_spam_blocked)
                      )
                    },
                    leadingIcon = {
                      Icon(
                        Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                      )
                    },
                    onClick = {
                      overflowExpanded = false
                      onOpenSpamFolder()
                    },
                  )
                  DropdownMenuItem(
                    text = { Text(stringResource(R.string.nav_settings)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    onClick = {
                      overflowExpanded = false
                      onOpenSettings()
                    },
                  )
                  DropdownMenuItem(
                    text = { Text("Load sample chats & rules") },
                    leadingIcon = { Icon(Icons.Default.Sms, contentDescription = null) },
                    onClick = {
                      overflowExpanded = false
                      onLoadSampleData()
                    },
                  )
                }
              }
            }
          }

          if (!isArchivedView) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              FilterChip(
                selected = !unreadOnly,
                onClick = { if (unreadOnly) onToggleUnreadOnly() },
                label = { Text("All") },
              )
              FilterChip(
                selected = unreadOnly,
                onClick = { if (!unreadOnly) onToggleUnreadOnly() },
                label = { Text("Unread") },
              )
              Spacer(modifier = Modifier.weight(1f))
              if (spamCount > 0) {
                Surface(
                  onClick = onOpenSpamFolder,
                  shape = RoundedCornerShape(20.dp),
                  color = MaterialTheme.colorScheme.errorContainer,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Default.Shield,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.error,
                      modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                      text = "$spamCount spam",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                  }
                }
              }
            }
          } else {
            Text(
              text = title,
              style = MaterialTheme.typography.titleLarge,
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            )
          }
        }
      }
    },
    floatingActionButton = {
      if (!isArchivedView) {
        ExtendedFloatingActionButton(
          onClick = onStartNewChat,
          icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null) },
          text = { Text(stringResource(R.string.start_chat)) },
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.navigationBarsPadding().testTag("start_chat_fab"),
        )
      }
    },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      AnimatedVisibility(
        visible = !isArchivedView && !isDefaultSmsApp && !settings.defaultSmsBannerDismissed
      ) {
        Card(
          colors =
            CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            ),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text(
              text = "Use as your default SMS app",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text =
                "Enable full SMS/MMS delivery and automatic carrier spam blocking, or test rules anytime with the simulator.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = onRequestDefaultSms,
                modifier = Modifier.height(40.dp).testTag("set_default_sms_button"),
              ) {
                Text("Set as default")
              }
              TextButton(
                onClick = onDismissDefaultBanner,
                modifier = Modifier.height(40.dp),
              ) {
                Text("Not now")
              }
            }
          }
        }
      }

      if (conversations.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize().padding(28.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
              modifier = Modifier.size(72.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector =
                    if (isArchivedView) Icons.Default.Archive else Icons.AutoMirrored.Filled.Chat,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(34.dp),
                )
              }
            }
            Text(
              text =
                if (isArchivedView) "No archived conversations"
                else if (searchQuery.isNotBlank()) "No matching messages"
                else "Your inbox is ready",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text =
                if (isArchivedView) "Archived threads appear here."
                else "Start a chat, simulate an incoming SMS, or load sample conversations and blocking rules.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!isArchivedView && searchQuery.isBlank()) {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onLoadSampleData, modifier = Modifier.testTag("load_sample_button")) {
                  Text("Load sample chats")
                }
                OutlinedButton(onClick = onOpenSimulator) {
                  Text("Simulate SMS")
                }
              }
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(bottom = 96.dp),
        ) {
          items(conversations, key = { it.id }) { conv ->
            val isSelected = conv.id in selectedIds || conv.id == selectedConversationId
            ConversationListItem(
              conversation = conv,
              isSelected = isSelected,
              swipeLeftAction = settings.swipeLeftAction,
              swipeRightAction = settings.swipeRightAction,
              onClick = {
                if (inSelectionMode) {
                  selectedIds =
                    if (conv.id in selectedIds) selectedIds - conv.id else selectedIds + conv.id
                } else {
                  onOpenConversation(conv.id)
                }
              },
              onLongClick = {
                selectedIds =
                  if (conv.id in selectedIds) selectedIds - conv.id else selectedIds + conv.id
              },
              onSwipe = { action -> onSwipeConversation(conv, action) },
            )
            HorizontalDivider(
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
              modifier = Modifier.padding(start = 76.dp),
            )
          }
        }
      }
    }
  }
}
