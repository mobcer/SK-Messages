package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.SpamStats
import com.example.data.local.ConversationEntity
import com.example.data.local.ConversationFolder
import com.example.data.preferences.SwipeAction
import com.example.domain.spam.PhoneNumberNormalizer
import com.example.sms.DefaultSmsHelper
import com.example.sms.DeviceContact
import com.example.ui.PendingRetroactiveMatch
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.theme.AvatarColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnSpamBadgeRed
import com.example.ui.theme.SpamBadgeRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun ContactAvatar(
  displayName: String?,
  address: String,
  colorSeed: Int,
  isSpam: Boolean,
  isSelected: Boolean = false,
  size: Dp = 46.dp,
) {
  val s = LocalAppStrings.current
  val bgColor =
    when {
      isSelected -> MaterialTheme.colorScheme.primary
      isSpam -> MaterialTheme.colorScheme.errorContainer
      else -> AvatarColors[abs(colorSeed) % AvatarColors.size].copy(alpha = 0.16f)
    }
  val contentColor =
    when {
      isSelected -> MaterialTheme.colorScheme.onPrimary
      isSpam -> MaterialTheme.colorScheme.error
      else -> AvatarColors[abs(colorSeed) % AvatarColors.size]
    }

  Box(
    modifier = Modifier.size(size).clip(CircleShape).background(bgColor),
    contentAlignment = Alignment.Center,
  ) {
    when {
      isSelected ->
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = s.selectedDesc,
          tint = contentColor,
          modifier = Modifier.size(22.dp),
        )
      isSpam ->
        Icon(
          imageVector = Icons.Default.Shield,
          contentDescription = s.navSpamBlocked,
          tint = contentColor,
          modifier = Modifier.size(22.dp),
        )
      !displayName.isNullOrBlank() -> {
        val initials =
          displayName
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .map { it.first().uppercaseChar() }
            .joinToString("")
        Text(
          text = initials.ifEmpty { "#" },
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = contentColor,
        )
      }
      else ->
        Icon(
          imageVector = Icons.Outlined.Person,
          contentDescription = address,
          tint = contentColor,
          modifier = Modifier.size(22.dp),
        )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ConversationListItem(
  conversation: ConversationEntity,
  isSelected: Boolean,
  swipeLeftAction: SwipeAction,
  swipeRightAction: SwipeAction,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onSwipe: (SwipeAction) -> Unit,
  modifier: Modifier = Modifier,
  spamReasonOverride: String? = null,
) {
  val s = LocalAppStrings.current
  val isSpam = conversation.folder == ConversationFolder.SPAM
  val isUnread = conversation.unreadCount > 0 && !isSpam
  val isNumericTitle = conversation.contactName.isNullOrBlank()
  val displayTitle =
    conversation.contactName?.takeIf { it.isNotBlank() }
      ?: PhoneNumberNormalizer.formatForDisplay(conversation.address)

  val dismissState =
    rememberSwipeToDismissBoxState(
      confirmValueChange = { value ->
        when (value) {
          SwipeToDismissBoxValue.StartToEnd -> {
            if (swipeRightAction != SwipeAction.OFF) {
              onSwipe(swipeRightAction)
              swipeRightAction != SwipeAction.MARK_READ_UNREAD
            } else false
          }
          SwipeToDismissBoxValue.EndToStart -> {
            if (swipeLeftAction != SwipeAction.OFF) {
              onSwipe(swipeLeftAction)
              swipeLeftAction != SwipeAction.MARK_READ_UNREAD
            } else false
          }
          SwipeToDismissBoxValue.Settled -> false
        }
      }
    )

  LaunchedEffect(conversation.id, conversation.folder) {
    if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
      dismissState.snapTo(SwipeToDismissBoxValue.Settled)
    }
  }

  val rowContent: @Composable () -> Unit = {
    val containerColor by
      animateColorAsState(
        targetValue =
          if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.surface,
        label = "rowColor",
      )

    Row(
      modifier =
        modifier
          .fillMaxWidth()
          .background(containerColor)
          .combinedClickable(onClick = onClick, onLongClick = onLongClick)
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ContactAvatar(
        displayName = conversation.contactName,
        address = conversation.address,
        colorSeed = conversation.avatarColorSeed,
        isSpam = isSpam,
        isSelected = isSelected,
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = displayTitle,
            style =
              if (isNumericTitle)
                MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr)
              else MaterialTheme.typography.titleMedium,
            fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (conversation.isPinned) {
              Icon(
                imageVector = Icons.Default.PushPin,
                contentDescription = s.pinnedDesc,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp).padding(end = 4.dp),
              )
            }
            if (conversation.isMuted) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = s.mutedDesc,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp).padding(end = 4.dp),
              )
            }
            Text(
              text = formatRelativeTimestamp(conversation.lastMessageTimestamp, s),
              style = MaterialTheme.typography.bodySmall,
              fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Normal,
              color =
                if (isUnread) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = conversation.snippet.ifBlank { s.noMessagesYet },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Normal,
            color =
              if (isUnread) MaterialTheme.colorScheme.onSurface
              else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (isUnread) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
              modifier =
                Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
            )
          }
        }
        val resolvedReason = spamReasonOverride ?: conversation.matchedRuleSummary
        if (isSpam && !resolvedReason.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(6.dp))
          Surface(
            color = SpamBadgeRed,
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.testTag("spam_reason_badge"),
          ) {
            Text(
              text = resolvedReason,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Medium,
              color = OnSpamBadgeRed,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }
    }
  }

  if (
    !isSpam &&
      (swipeLeftAction != SwipeAction.OFF || swipeRightAction != SwipeAction.OFF)
  ) {
    SwipeToDismissBox(
      state = dismissState,
      enableDismissFromStartToEnd = swipeRightAction != SwipeAction.OFF,
      enableDismissFromEndToStart = swipeLeftAction != SwipeAction.OFF,
      backgroundContent = {
        val direction = dismissState.dismissDirection
        val action =
          when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> swipeRightAction
            SwipeToDismissBoxValue.EndToStart -> swipeLeftAction
            SwipeToDismissBoxValue.Settled -> SwipeAction.OFF
          }
        val bg =
          when (action) {
            SwipeAction.DELETE -> MaterialTheme.colorScheme.errorContainer
            SwipeAction.ARCHIVE -> MaterialTheme.colorScheme.primaryContainer
            SwipeAction.MARK_READ_UNREAD -> MaterialTheme.colorScheme.tertiaryContainer
            SwipeAction.OFF -> Color.Transparent
          }
        val icon =
          when (action) {
            SwipeAction.DELETE -> Icons.Default.Delete
            SwipeAction.ARCHIVE -> Icons.Default.Archive
            SwipeAction.MARK_READ_UNREAD -> Icons.Default.MarkEmailUnread
            SwipeAction.OFF -> Icons.Default.Archive
          }
        val alignment =
          if (direction == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart
          else Alignment.CenterEnd

        Box(
          modifier = Modifier.fillMaxSize().background(bg).padding(horizontal = 24.dp),
          contentAlignment = alignment,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = action.localizedLabel(s.isFarsi),
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
      },
      content = { rowContent() },
    )
  } else {
    rowContent()
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SimulateSmsSheet(
  onDismiss: () -> Unit,
  onEvaluatePreview: (String, String) -> String?,
  onSimulate: (String, String) -> Unit,
) {
  val s = LocalAppStrings.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var sender by remember { mutableStateOf("+18005550142") }
  var body by remember { mutableStateOf("URGENT: Claim your gift card reward at bit.ly/claim99") }

  val matchedReason = remember(sender, body, s.isFarsi) { onEvaluatePreview(sender, body) }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.Science,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = s.simulatorTitle,
          style = MaterialTheme.typography.titleLarge,
        )
      }
      Text(
        text = s.simulatorSubtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        s.simulatorPresets.forEach { (num, label, sampleBody) ->
          AssistChip(
            onClick = {
              sender = num
              body = sampleBody
            },
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
          )
        }
      }

      OutlinedTextField(
        value = sender,
        onValueChange = { sender = it },
        label = { Text(s.senderPhoneNumber) },
        textStyle =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = MonoFontFamily,
            textDirection = TextDirection.Ltr,
          ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("simulator_sender_input"),
      )

      OutlinedTextField(
        value = body,
        onValueChange = { body = it },
        label = { Text(s.messageBodyLabel) },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("simulator_body_input"),
      )

      Surface(
        color =
          if (matchedReason != null) MaterialTheme.colorScheme.errorContainer
          else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector =
              if (matchedReason != null) Icons.Default.Shield else Icons.Default.CheckCircle,
            contentDescription = null,
            tint =
              if (matchedReason != null) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text =
                if (matchedReason != null) s.wouldFilterSpam
                else s.wouldDeliverInbox,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (matchedReason != null) {
              Text(
                text = matchedReason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
              )
            }
          }
        }
      }

      Button(
        onClick = {
          onSimulate(sender, body)
          onDismiss()
        },
        enabled = sender.isNotBlank() && body.isNotBlank(),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("simulator_deliver_button"),
      ) {
        Text(s.simulateIncomingBtn)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewConversationSheet(
  deviceContacts: List<DeviceContact>,
  recentContacts: List<ConversationEntity>,
  onRefreshContacts: () -> Unit,
  onDismiss: () -> Unit,
  onStartChat: (String, String?) -> Unit,
) {
  val s = LocalAppStrings.current
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var queryOrNumber by remember { mutableStateOf("") }
  var hasContactsPerm by remember { mutableStateOf(DefaultSmsHelper.hasContactsPermission(context)) }

  val permLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasContactsPerm = granted
      if (granted) onRefreshContacts()
    }

  LaunchedEffect(hasContactsPerm) {
    if (hasContactsPerm) onRefreshContacts()
  }

  val mergedContacts =
    remember(deviceContacts, recentContacts, queryOrNumber) {
      val fromThreads =
        recentContacts.map {
          DeviceContact(
            name = it.contactName ?: PhoneNumberNormalizer.formatForDisplay(it.address),
            phoneNumber = it.address,
          )
        }
      val all = (deviceContacts + fromThreads).distinctBy {
        it.phoneNumber.filter { ch -> ch.isDigit() || ch == '+' }
      }
      all.filter {
        queryOrNumber.isBlank() ||
          it.name.contains(queryOrNumber, ignoreCase = true) ||
          it.phoneNumber.contains(queryOrNumber, ignoreCase = true)
      }
    }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(text = s.newConversationTitle, style = MaterialTheme.typography.titleLarge)
      OutlinedTextField(
        value = queryOrNumber,
        onValueChange = { queryOrNumber = it },
        label = { Text(s.typeNameOrNumber) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("new_chat_number_input"),
      )

      if (queryOrNumber.any { it.isDigit() }) {
        Button(
          onClick = {
            onStartChat(queryOrNumber.trim(), null)
            onDismiss()
          },
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("new_chat_confirm_button"),
        ) {
          Text(s.sendMessageTo(queryOrNumber.trim()))
        }
      }

      if (!hasContactsPerm) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.Contacts,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = s.allowContactsPrompt,
              style = MaterialTheme.typography.bodySmall,
              modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { permLauncher.launch(Manifest.permission.READ_CONTACTS) }) {
              Text(s.allow)
            }
          }
        }
      }

      if (mergedContacts.isNotEmpty()) {
        Text(
          text = if (deviceContacts.isNotEmpty()) s.contactsHeader else s.recentContactsHeader,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp)) {
          items(mergedContacts, key = { "${it.name}_${it.phoneNumber}" }) { contact ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable {
                    onStartChat(contact.phoneNumber, contact.name)
                    onDismiss()
                  }
                  .padding(vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              ContactAvatar(
                displayName = contact.name,
                address = contact.phoneNumber,
                colorSeed = contact.name.hashCode(),
                isSpam = false,
                size = 40.dp,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = contact.name,
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = contact.phoneNumber,
                  style =
                    MaterialTheme.typography.bodySmall.copy(
                      fontFamily = MonoFontFamily,
                      textDirection = TextDirection.Ltr,
                    ),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            HorizontalDivider(
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
            )
          }
        }
      }
    }
  }
}

@Composable
fun RetroactiveMatchDialog(
  pending: PendingRetroactiveMatch,
  onConfirmMove: () -> Unit,
  onKeepInInbox: () -> Unit,
) {
  val s = LocalAppStrings.current
  AlertDialog(
    onDismissRequest = onKeepInInbox,
    icon = {
      Icon(
        imageVector = Icons.Default.Shield,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
      )
    },
    title = {
      Text(
        text = s.moveExistingDialogTitle(pending.matches.size),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = s.moveExistingDialogBody(pending.rule.label.ifBlank { pending.rule.pattern }),
          style = MaterialTheme.typography.bodyMedium,
        )
        pending.matches.take(4).forEach { conv ->
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = conv.contactName?.let { "$it (${conv.address})" } ?: conv.address,
              style =
                MaterialTheme.typography.bodySmall.copy(
                  fontFamily = MonoFontFamily,
                  textDirection = TextDirection.Ltr,
                ),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
        if (pending.matches.size > 4) {
          Text(
            text = s.andMoreCount(pending.matches.size - 4),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirmMove,
        modifier = Modifier.testTag("retroactive_move_button"),
      ) {
        Text(s.moveToSpamBtn)
      }
    },
    dismissButton = { OutlinedButton(onClick = onKeepInInbox) { Text(s.futureOnlyBtn) } },
  )
}

fun formatRelativeTimestamp(timestamp: Long, s: AppStrings? = null): String {
  val now = System.currentTimeMillis()
  val diff = now - timestamp
  val locale = if (s?.isFarsi == true) Locale("fa") else Locale.getDefault()
  return when {
    diff < 60_000L -> s?.nowLabel ?: "Now"
    diff < 86_400_000L -> SimpleDateFormat("h:mm a", locale).format(Date(timestamp))
    diff < 604_800_000L -> SimpleDateFormat("EEE", locale).format(Date(timestamp))
    else -> SimpleDateFormat("MMM d", locale).format(Date(timestamp))
  }
}

@Composable
fun SpamStatsSummaryCard(
  stats: SpamStats,
  modifier: Modifier = Modifier,
) {
  val s = LocalAppStrings.current
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    shape = RoundedCornerShape(14.dp),
    modifier = modifier.fillMaxWidth().testTag("spam_stats_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = SpamBadgeRed,
        shape = CircleShape,
        modifier = Modifier.size(34.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = OnSpamBadgeRed,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = stats.blockedToday.toString(),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = SpamBadgeRed,
        )
        Text(
          text = s.blockedTodayLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      VerticalDivider(
        modifier = Modifier.height(34.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
      )
      Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = stats.blockedAllTime.toString(),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = s.blockedAllTimeLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
