package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BlockingRuleEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.ConversationFolder
import com.example.data.local.MessageDirection
import com.example.data.local.MessageEntity
import com.example.data.local.MessageStatus
import com.example.data.preferences.AppSettingsState
import com.example.domain.spam.PhoneNumberNormalizer
import com.example.domain.spam.SpamRuleMatcher
import com.example.ui.components.ContactAvatar
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnSpamBadgeRed
import com.example.ui.theme.SpamBadgeRed
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
  conversation: ConversationEntity?,
  messages: List<MessageEntity>,
  settings: AppSettingsState,
  showBackButton: Boolean,
  onBack: () -> Unit,
  onSendMessage: (String) -> Unit,
  onSimulateIncomingReply: (String, String) -> Unit,
  onToggleMute: () -> Unit,
  onArchive: () -> Unit,
  onBlockAndReportSpam: () -> Unit,
  onMarkNotSpam: () -> Unit,
  onDelete: () -> Unit,
  onTextScaleChanged: (Float) -> Unit,
  onShowMessage: (String) -> Unit = {},
  rules: List<BlockingRuleEntity> = emptyList(),
) {
  val context = LocalContext.current
  val s = LocalAppStrings.current
  var composerText by remember { mutableStateOf("") }
  var menuExpanded by remember { mutableStateOf(false) }
  var showDetailsDialog by remember { mutableStateOf(false) }
  var localScale by remember(settings.messageTextScale) {
    mutableFloatStateOf(settings.messageTextScale)
  }
  val listState = rememberLazyListState()

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  if (conversation == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text(
        text = s.selectConversation,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    return
  }

  val isSpam = conversation.folder == ConversationFolder.SPAM
  val localizedSpamReason =
    remember(
      conversation.matchedRuleId,
      conversation.matchedRuleType,
      conversation.matchedRuleSummary,
      rules,
      s.isFarsi,
    ) {
      SpamRuleMatcher.resolveLocalizedReason(
        matchedRuleId = conversation.matchedRuleId,
        matchedRuleType = conversation.matchedRuleType,
        storedSummary = conversation.matchedRuleSummary,
        rules = rules,
        isFarsi = s.isFarsi,
      )
    }
  val isNumericTitle = conversation.contactName.isNullOrBlank()
  val title =
    conversation.contactName?.takeIf { it.isNotBlank() }
      ?: PhoneNumberNormalizer.formatForDisplay(conversation.address)

  Scaffold(
    contentWindowInsets = WindowInsets.statusBars,
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
          ),
        navigationIcon = {
          if (showBackButton) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("thread_back_button")) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.back)
            }
          }
        },
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            ContactAvatar(
              displayName = conversation.contactName,
              address = conversation.address,
              colorSeed = conversation.avatarColorSeed,
              isSpam = isSpam,
              size = 38.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = title,
                style =
                  if (isNumericTitle)
                    MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr)
                  else MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  if (isSpam) s.navSpamBlocked
                  else if (settings.rcsEnabled) "${s.rcsLabel} • ${conversation.address}"
                  else "${s.smsLabel} • ${conversation.address}",
                style = MaterialTheme.typography.bodySmall,
                color =
                  if (isSpam) MaterialTheme.colorScheme.error
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        },
        actions = {
          IconButton(
            onClick = {
              val dialIntent =
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:${conversation.address}"))
              runCatching { context.startActivity(dialIntent) }
            }
          ) {
            Icon(Icons.Default.Call, contentDescription = s.callSender)
          }
          Box {
            IconButton(
              onClick = { menuExpanded = true },
              modifier = Modifier.testTag("thread_overflow_button"),
            ) {
              Icon(Icons.Default.MoreVert, contentDescription = s.conversationOptions)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
              DropdownMenuItem(
                text = { Text(s.details) },
                leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  showDetailsDialog = true
                },
              )
              DropdownMenuItem(
                text = {
                  Text(if (conversation.isMuted) s.unmuteNotifications else s.muteNotifications)
                },
                leadingIcon = {
                  Icon(
                    if (conversation.isMuted) Icons.AutoMirrored.Filled.VolumeUp
                    else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = null,
                  )
                },
                onClick = {
                  menuExpanded = false
                  onToggleMute()
                },
              )
              if (isSpam) {
                DropdownMenuItem(
                  text = { Text(s.notSpamMoveToInbox) },
                  leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                  onClick = {
                    menuExpanded = false
                    onMarkNotSpam()
                  },
                )
              } else {
                DropdownMenuItem(
                  text = { Text(s.archive) },
                  leadingIcon = { Icon(Icons.Default.Archive, contentDescription = null) },
                  onClick = {
                    menuExpanded = false
                    onArchive()
                    onBack()
                  },
                )
                DropdownMenuItem(
                  text = { Text(s.blockAndReportSpam) },
                  leadingIcon = {
                    Icon(
                      Icons.Default.Shield,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.error,
                    )
                  },
                  onClick = {
                    menuExpanded = false
                    onBlockAndReportSpam()
                  },
                )
              }
              DropdownMenuItem(
                text = { Text(s.simulateReplyFromSender) },
                leadingIcon = { Icon(Icons.Default.Science, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  val timeStr =
                    SimpleDateFormat(
                        "h:mm a",
                        if (s.isFarsi) Locale("fa") else Locale.getDefault(),
                      )
                      .format(Date())
                  onSimulateIncomingReply(
                    conversation.address,
                    s.simulatedFollowUpBody(timeStr),
                  )
                },
              )
              DropdownMenuItem(
                text = { Text(s.delete) },
                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  onDelete()
                  onBack()
                },
              )
            }
          }
        },
      )
    },
    bottomBar = {
      if (isSpam) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedButton(
              onClick = {
                onDelete()
                onBack()
              },
              modifier = Modifier.weight(1f).height(48.dp),
            ) {
              Text(s.delete)
            }
            Button(
              onClick = onMarkNotSpam,
              colors =
                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
              modifier = Modifier.weight(1f).height(48.dp).testTag("thread_not_spam_button"),
            ) {
              Text(s.notSpam)
            }
          }
        }
      } else {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
          ) {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              shape = RoundedCornerShape(24.dp),
              modifier = Modifier.weight(1f),
            ) {
              TextField(
                value = composerText,
                onValueChange = { composerText = it },
                placeholder = {
                  Text(if (settings.rcsEnabled) s.rcsMessageHint else s.textMessageHint)
                },
                maxLines = 5,
                colors =
                  TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                  ),
                modifier = Modifier.fillMaxWidth().testTag("composer_input"),
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledIconButton(
              onClick = {
                val text = composerText.trim()
                if (text.isNotEmpty()) {
                  onSendMessage(text)
                  composerText = ""
                }
              },
              enabled = composerText.isNotBlank(),
              modifier = Modifier.size(48.dp).testTag("send_message_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.Send, contentDescription = s.send)
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .let { base ->
            if (settings.pinchToZoomText) {
              base.pointerInput(Unit) {
                detectTransformGestures { _, _, zoom, _ ->
                  if (zoom != 1f) {
                    val updated = (localScale * zoom).coerceIn(0.8f, 1.8f)
                    localScale = updated
                    onTextScaleChanged(updated)
                  }
                }
              }
            } else {
              base
            }
          }
    ) {
      if (isSpam) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = s.spamBannerTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
              )
              if (!localizedSpamReason.isNullOrBlank()) {
                Surface(color = SpamBadgeRed, shape = RoundedCornerShape(6.dp)) {
                  Text(
                    text = s.reasonPrefix(localizedSpamReason),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = OnSpamBadgeRed,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }
          }
        }
      }

      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        itemsIndexed(messages, key = { _, msg -> msg.id }) { index, msg ->
          val showDateHeader =
            index == 0 || !isSameDay(messages[index - 1].timestamp, msg.timestamp)
          if (showDateHeader) {
            DateDividerPill(timestamp = msg.timestamp, s = s)
          }
          MessageBubble(
            message = msg,
            textScale = localScale,
            showReadStatus = settings.sendReadReceipts,
            s = s,
            onCopyOtp = { code ->
              val clipboard =
                context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
              clipboard?.setPrimaryClip(ClipData.newPlainText("OTP Code", code))
              onShowMessage(s.copiedCodeSnackbar(code))
            },
          )
        }
      }
    }
  }

  if (showDetailsDialog) {
    AlertDialog(
      onDismissRequest = { showDetailsDialog = false },
      title = { Text(s.conversationDetailsTitle) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = s.detailNumber(conversation.address),
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
          )
          Text(
            text = s.detailNormalized(conversation.normalizedAddress),
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = s.detailFolder(conversation.folder),
            style = MaterialTheme.typography.bodyMedium,
          )
          if (!localizedSpamReason.isNullOrBlank()) {
            Surface(color = SpamBadgeRed, shape = RoundedCornerShape(6.dp)) {
              Text(
                text = s.detailMatchedRule(localizedSpamReason),
                style = MaterialTheme.typography.labelMedium,
                color = OnSpamBadgeRed,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showDetailsDialog = false }) { Text(s.close) }
      },
    )
  }
}

@Composable
private fun DateDividerPill(timestamp: Long, s: AppStrings) {
  Box(
    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      shape = RoundedCornerShape(12.dp),
    ) {
      Text(
        text = formatDayDivider(timestamp, s),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
      )
    }
  }
}

@Composable
private fun MessageBubble(
  message: MessageEntity,
  textScale: Float,
  showReadStatus: Boolean,
  s: AppStrings,
  onCopyOtp: (String) -> Unit,
) {
  val isOutgoing = message.direction == MessageDirection.OUTGOING
  val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl || s.isFarsi
  // Explicitly map sender/receiver sides physically so bubbles flip horizontally between LTR (EN) & RTL (FA)
  val bubbleOnRight = if (isRtl) !isOutgoing else isOutgoing
  val alignment = if (bubbleOnRight) AbsoluteAlignment.Right else AbsoluteAlignment.Left
  val bubbleColor =
    when {
      isOutgoing -> MaterialTheme.colorScheme.primaryContainer
      message.isSpamFiltered -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
      else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
  val textColor =
    when {
      isOutgoing -> MaterialTheme.colorScheme.onPrimaryContainer
      message.isSpamFiltered -> MaterialTheme.colorScheme.onErrorContainer
      else -> MaterialTheme.colorScheme.onSurface
    }
  val shape =
    if (bubbleOnRight) {
      AbsoluteRoundedCornerShape(
        topLeft = 20.dp,
        topRight = 20.dp,
        bottomRight = 6.dp,
        bottomLeft = 20.dp,
      )
    } else {
      AbsoluteRoundedCornerShape(
        topLeft = 20.dp,
        topRight = 20.dp,
        bottomRight = 20.dp,
        bottomLeft = 6.dp,
      )
    }

  val otpCode =
    remember(message.body, isOutgoing, message.isSpamFiltered) {
      if (!isOutgoing && !message.isSpamFiltered) extractOtpCode(message.body) else null
    }
  val locale = if (s.isFarsi) Locale("fa") else Locale.getDefault()

  Column(
    modifier = Modifier.fillMaxWidth().testTag(if (isOutgoing) "bubble_outgoing" else "bubble_incoming"),
    horizontalAlignment = alignment,
  ) {
    Surface(
      color = bubbleColor,
      shape = shape,
      modifier = Modifier.widthIn(max = 310.dp),
    ) {
      Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
        Text(
          text = message.body,
          style = MaterialTheme.typography.bodyLarge.copy(fontSize = (15.5f * textScale).sp),
          color = textColor,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.End,
        ) {
          Text(
            text = SimpleDateFormat("h:mm a", locale).format(Date(message.timestamp)),
            style = MaterialTheme.typography.labelSmall,
            color = textColor.copy(alpha = 0.7f),
          )
          if (isOutgoing && showReadStatus) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Default.DoneAll,
              contentDescription = message.status.name,
              tint =
                if (message.status == MessageStatus.DELIVERED) MaterialTheme.colorScheme.primary
                else textColor.copy(alpha = 0.6f),
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }
    }

    if (otpCode != null) {
      Spacer(modifier = Modifier.height(4.dp))
      AssistChip(
        onClick = { onCopyOtp(otpCode) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        label = { Text(s.copyCode(otpCode)) },
        modifier = Modifier.testTag("copy_otp_chip"),
      )
    }
  }
}

private fun extractOtpCode(body: String): String? {
  val lower = body.lowercase()
  val hasContext =
    listOf(
        "code",
        "otp",
        "pin",
        "verification",
        "verify",
        "passcode",
        "security",
        "کد",
        "رمز",
        "تایید",
        "اعتبارسنجی",
        "ورود",
      )
      .any { lower.contains(it) }
  if (!hasContext) return null
  val match = Regex("""\b(\d{4,8})\b""").find(body)
  return match?.groupValues?.getOrNull(1)
}

private fun isSameDay(t1: Long, t2: Long): Boolean {
  val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
  val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
  return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
    c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}

private fun formatDayDivider(timestamp: Long, s: AppStrings): String {
  val now = System.currentTimeMillis()
  val locale = if (s.isFarsi) Locale("fa") else Locale.getDefault()
  return when {
    isSameDay(timestamp, now) -> s.todayLabel
    isSameDay(timestamp, now - 86_400_000L) -> s.yesterdayLabel
    else -> SimpleDateFormat("EEE, MMM d", locale).format(Date(timestamp))
  }
}
