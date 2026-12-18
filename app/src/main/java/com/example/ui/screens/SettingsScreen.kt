package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppSettingsState
import com.example.data.preferences.AutomaticPreviewMode
import com.example.data.preferences.BubblesMode
import com.example.data.preferences.GroupMessagingMode
import com.example.data.preferences.NotificationPreviewMode
import com.example.data.preferences.SwipeAction
import com.example.data.preferences.ThemeMode
import com.example.domain.spam.CountryCatalog
import com.example.ui.MessagesViewModel

enum class SettingsSection(val title: String) {
  ROOT("Messages settings"),
  NOTIFICATIONS("Notifications"),
  RCS("RCS chats"),
  SPAM("Spam protection"),
  SWIPE("Swipe actions"),
  ADVANCED("Advanced"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  section: SettingsSection,
  settings: AppSettingsState,
  isDefaultSmsApp: Boolean,
  activeRuleCount: Int,
  viewModel: MessagesViewModel,
  onNavigateSection: (SettingsSection) -> Unit,
  onOpenBlockingRules: () -> Unit,
  onRequestDefaultSms: () -> Unit,
  onSyncDeviceSms: () -> Unit,
  onExportRulesToUri: (Uri) -> Unit,
  onImportRulesFromUri: (Uri) -> Unit,
  onBack: () -> Unit,
) {
  var showThemeDialog by remember { mutableStateOf(false) }
  var showBubblesDialog by remember { mutableStateOf(false) }
  var showPreviewDialog by remember { mutableStateOf(false) }
  var showCountryDialog by remember { mutableStateOf(false) }
  var showNotifPreviewDialog by remember { mutableStateOf(false) }
  var showSwipeLeftDialog by remember { mutableStateOf(false) }
  var showSwipeRightDialog by remember { mutableStateOf(false) }
  var showGroupMmsDialog by remember { mutableStateOf(false) }
  var showAutoPurgeDialog by remember { mutableStateOf(false) }

  val exportLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) {
      uri ->
      if (uri != null) onExportRulesToUri(uri)
    }

  val importLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) onImportRulesFromUri(uri)
    }

  Scaffold(
    contentWindowInsets = WindowInsets.statusBars,
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
          ),
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        title = { Text(section.title, style = MaterialTheme.typography.titleLarge) },
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState())
    ) {
      when (section) {
        SettingsSection.ROOT -> {
          SettingsCategoryHeader("Messaging & identity")
          SettingsActionRow(
            icon = Icons.Default.Sms,
            title = "Default SMS app",
            subtitle =
              if (isDefaultSmsApp) "SK Messages is your default SMS app"
              else "Tap to set SK Messages as default SMS app",
            onClick = onRequestDefaultSms,
            testTag = "settings_default_sms_row",
          )
          SettingsActionRow(
            icon = Icons.AutoMirrored.Filled.Chat,
            title = "RCS chats",
            subtitle = if (settings.rcsEnabled) "Connected • Read receipts & typing" else "Off",
            trailingChevron = true,
            onClick = { onNavigateSection(SettingsSection.RCS) },
            testTag = "settings_rcs_row",
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

          SettingsCategoryHeader("General")
          SettingsActionRow(
            icon = Icons.Default.Notifications,
            title = "Notifications",
            subtitle =
              if (settings.notificationsEnabled) settings.notificationPreviewMode.label
              else "Off",
            trailingChevron = true,
            onClick = { onNavigateSection(SettingsSection.NOTIFICATIONS) },
            testTag = "settings_notifications_row",
          )
          SettingsActionRow(
            icon = Icons.Default.Brightness6,
            title = "Choose theme",
            subtitle = settings.themeMode.label,
            onClick = { showThemeDialog = true },
            testTag = "settings_theme_row",
          )
          SettingsSwitchRow(
            title = "Dynamic color (Material You)",
            subtitle = "Adapt app colors to your Android wallpaper",
            checked = settings.dynamicColor,
            onCheckedChange = viewModel::setDynamicColor,
          )
          SettingsActionRow(
            icon = Icons.Default.BubbleChart,
            title = "Bubbles",
            subtitle = settings.bubblesMode.label,
            onClick = { showBubblesDialog = true },
          )
          SettingsSwitchRow(
            icon = Icons.Default.VolumeUp,
            title = "Hear outgoing message sounds",
            subtitle = "Play subtle tone when sending messages",
            checked = settings.outgoingMessageSounds,
            onCheckedChange = viewModel::setOutgoingSounds,
          )
          val countryDisplay =
            CountryCatalog.findByDialCode(settings.currentCountryCode)?.let {
              "${it.name} (${it.dialCode})"
            } ?: settings.currentCountryCode
          SettingsActionRow(
            icon = Icons.Default.Public,
            title = "Your current country",
            subtitle = "$countryDisplay • Used to normalize local & international spam rules",
            onClick = { showCountryDialog = true },
            testTag = "settings_country_row",
          )
          SettingsActionRow(
            icon = Icons.Default.Link,
            title = "Automatic previews",
            subtitle = settings.automaticPreviews.label,
            onClick = { showPreviewDialog = true },
          )
          SettingsActionRow(
            icon = Icons.Default.Shield,
            title = "Spam protection",
            subtitle =
              if (settings.spamProtectionEnabled)
                "Active • $activeRuleCount rule(s) • Auto-purge ${if (settings.autoPurgeSpamDays > 0) "${settings.autoPurgeSpamDays}d" else "off"}"
              else "Paused",
            trailingChevron = true,
            onClick = { onNavigateSection(SettingsSection.SPAM) },
            testTag = "settings_spam_row",
          )
          SettingsActionRow(
            icon = Icons.Default.Swipe,
            title = "Swipe actions",
            subtitle =
              "Left: ${settings.swipeLeftAction.label} • Right: ${settings.swipeRightAction.label}",
            trailingChevron = true,
            onClick = { onNavigateSection(SettingsSection.SWIPE) },
            testTag = "settings_swipe_row",
          )
          SettingsSwitchRow(
            icon = Icons.Default.ZoomIn,
            title = "Pinch to zoom conversation text",
            subtitle = "Resize message bubbles using two-finger pinch",
            checked = settings.pinchToZoomText,
            onCheckedChange = viewModel::setPinchToZoomText,
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
          SettingsActionRow(
            icon = Icons.Default.Settings,
            title = "Advanced",
            subtitle = "Group messaging, MMS auto-download, delivery reports",
            trailingChevron = true,
            onClick = { onNavigateSection(SettingsSection.ADVANCED) },
            testTag = "settings_advanced_row",
          )
          Spacer(modifier = Modifier.height(24.dp))
        }

        SettingsSection.NOTIFICATIONS -> {
          SettingsSwitchRow(
            title = "Show notifications",
            subtitle = "Alert for incoming Inbox messages (Spam stays silent)",
            checked = settings.notificationsEnabled,
            onCheckedChange = viewModel::setNotificationsEnabled,
          )
          SettingsActionRow(
            icon = Icons.Default.Notifications,
            title = "Notification preview",
            subtitle = settings.notificationPreviewMode.label,
            onClick = { showNotifPreviewDialog = true },
          )
          SettingsSwitchRow(
            title = "In-app notification sounds",
            subtitle = "Play sound when receiving a message while in a thread",
            checked = settings.inAppSounds,
            onCheckedChange = viewModel::setInAppSounds,
          )
        }

        SettingsSection.RCS -> {
          SettingsSwitchRow(
            title = "Turn on RCS chats",
            subtitle = "Rich messaging status indicators and read receipts",
            checked = settings.rcsEnabled,
            onCheckedChange = viewModel::setRcsEnabled,
          )
          SettingsSwitchRow(
            title = "Send read receipts",
            subtitle = "Let others know when you have read their message",
            checked = settings.sendReadReceipts,
            enabled = settings.rcsEnabled,
            onCheckedChange = viewModel::setSendReadReceipts,
          )
          SettingsSwitchRow(
            title = "Show typing indicators",
            subtitle = "Let others see when you are typing",
            checked = settings.showTypingIndicators,
            enabled = settings.rcsEnabled,
            onCheckedChange = viewModel::setShowTypingIndicators,
          )
          SettingsSwitchRow(
            title = "Auto-download files over Wi-Fi",
            subtitle = "Automatically retrieve shared media on Wi-Fi",
            checked = settings.autoDownloadOverWifi,
            enabled = settings.rcsEnabled,
            onCheckedChange = viewModel::setAutoDownloadOverWifi,
          )
        }

        SettingsSection.SPAM -> {
          SettingsSwitchRow(
            title = "Enable spam protection",
            subtitle = "Automatically filter messages matching your custom rules",
            checked = settings.spamProtectionEnabled,
            onCheckedChange = viewModel::setSpamProtectionEnabled,
            testTag = "spam_protection_master_switch",
          )
          SettingsSwitchRow(
            title = "Silent filtering to Spam & blocked",
            subtitle = "Suppress sound, vibration, and notifications for matched spam",
            checked = settings.silentSpamFiltering,
            enabled = settings.spamProtectionEnabled,
            onCheckedChange = viewModel::setSilentSpamFiltering,
          )
          SettingsSwitchRow(
            title = "Block unknown senders",
            subtitle = "Filter numbers not saved in your device contacts",
            checked = settings.blockUnknownSenders,
            enabled = settings.spamProtectionEnabled,
            onCheckedChange = viewModel::setBlockUnknownSenders,
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
          SettingsCategoryHeader("Spam retention & rules")
          SettingsActionRow(
            icon = Icons.Default.AutoDelete,
            title = "Auto-purge Spam & blocked",
            subtitle =
              if (settings.autoPurgeSpamDays == 0) "Off • Keep spam messages until manually deleted"
              else "Automatically delete spam older than ${settings.autoPurgeSpamDays} days",
            onClick = { showAutoPurgeDialog = true },
            testTag = "settings_auto_purge_row",
          )
          if (settings.autoPurgeSpamDays > 0) {
            SettingsActionRow(
              icon = Icons.Default.DeleteSweep,
              title = "Purge expired spam now",
              subtitle = "Remove spam threads older than ${settings.autoPurgeSpamDays} days",
              onClick = viewModel::purgeExpiredSpamNow,
            )
          }
          SettingsActionRow(
            icon = Icons.Default.Shield,
            title = "Manage blocking rules & blocked numbers",
            subtitle =
              "$activeRuleCount active rule(s) • Prefixes, suffixes, series, keywords & links",
            trailingChevron = true,
            onClick = onOpenBlockingRules,
            testTag = "settings_manage_rules_row",
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
          SettingsCategoryHeader("Rule backup & restore")
          SettingsActionRow(
            icon = Icons.Default.FileUpload,
            title = "Export blocking rules (JSON)",
            subtitle = "Save all custom rules and trusted senders to a backup file",
            onClick = { exportLauncher.launch("sk-messages-rules-backup.json") },
            testTag = "settings_export_rules_row",
          )
          SettingsActionRow(
            icon = Icons.Default.FileDownload,
            title = "Import blocking rules (JSON)",
            subtitle = "Restore rules from a previously exported backup file",
            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
            testTag = "settings_import_rules_row",
          )
        }

        SettingsSection.SWIPE -> {
          SettingsActionRow(
            icon = Icons.Default.Swipe,
            title = "Swipe left",
            subtitle = settings.swipeLeftAction.label,
            onClick = { showSwipeLeftDialog = true },
          )
          SettingsActionRow(
            icon = Icons.Default.Swipe,
            title = "Swipe right",
            subtitle = settings.swipeRightAction.label,
            onClick = { showSwipeRightDialog = true },
          )
        }

        SettingsSection.ADVANCED -> {
          SettingsActionRow(
            icon = Icons.Default.Sms,
            title = "Group messaging",
            subtitle = settings.groupMessagingMode.label,
            onClick = { showGroupMmsDialog = true },
          )
          SettingsSwitchRow(
            title = "Auto-download MMS",
            subtitle = "Automatically retrieve MMS messages when mobile data is on",
            checked = settings.autoDownloadMms,
            onCheckedChange = viewModel::setAutoDownloadMms,
          )
          SettingsSwitchRow(
            title = "Auto-download MMS when roaming",
            subtitle = "Additional carrier charges may apply",
            checked = settings.autoDownloadMmsRoaming,
            onCheckedChange = viewModel::setAutoDownloadMmsRoaming,
          )
          SettingsSwitchRow(
            title = "Use simple characters",
            subtitle = "Convert accented characters in outgoing SMS messages",
            checked = settings.useSimpleCharacters,
            onCheckedChange = viewModel::setUseSimpleCharacters,
          )
          SettingsSwitchRow(
            title = "Get SMS delivery reports",
            subtitle = "Request delivery confirmation for outgoing SMS",
            checked = settings.deliveryReports,
            onCheckedChange = viewModel::setDeliveryReports,
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
          SettingsActionRow(
            icon = Icons.Default.Sync,
            title = "Sync device SMS inbox",
            subtitle = "Import existing SMS threads from Android Telephony storage",
            onClick = onSyncDeviceSms,
          )
        }
      }
    }
  }

  if (showAutoPurgeDialog) {
    val options = listOf(0, 7, 14, 30)
    RadioOptionDialog(
      title = "Auto-purge Spam & blocked",
      options = options,
      selected = settings.autoPurgeSpamDays,
      labelOf = { days -> if (days == 0) "Off (keep forever)" else "After $days days" },
      onSelect = {
        viewModel.setAutoPurgeSpamDays(it)
        showAutoPurgeDialog = false
      },
      onDismiss = { showAutoPurgeDialog = false },
    )
  }

  if (showThemeDialog) {
    RadioOptionDialog(
      title = "Choose theme",
      options = ThemeMode.entries,
      selected = settings.themeMode,
      labelOf = { it.label },
      onSelect = {
        viewModel.updateThemeMode(it)
        showThemeDialog = false
      },
      onDismiss = { showThemeDialog = false },
    )
  }

  if (showBubblesDialog) {
    RadioOptionDialog(
      title = "Bubbles",
      options = BubblesMode.entries,
      selected = settings.bubblesMode,
      labelOf = { it.label },
      onSelect = {
        viewModel.setBubblesMode(it)
        showBubblesDialog = false
      },
      onDismiss = { showBubblesDialog = false },
    )
  }

  if (showPreviewDialog) {
    RadioOptionDialog(
      title = "Automatic previews",
      options = AutomaticPreviewMode.entries,
      selected = settings.automaticPreviews,
      labelOf = { it.label },
      onSelect = {
        viewModel.setAutomaticPreviews(it)
        showPreviewDialog = false
      },
      onDismiss = { showPreviewDialog = false },
    )
  }

  if (showNotifPreviewDialog) {
    RadioOptionDialog(
      title = "Notification preview",
      options = NotificationPreviewMode.entries,
      selected = settings.notificationPreviewMode,
      labelOf = { it.label },
      onSelect = {
        viewModel.setNotificationPreviewMode(it)
        showNotifPreviewDialog = false
      },
      onDismiss = { showNotifPreviewDialog = false },
    )
  }

  if (showSwipeLeftDialog) {
    RadioOptionDialog(
      title = "Swipe left action",
      options = SwipeAction.entries,
      selected = settings.swipeLeftAction,
      labelOf = { it.label },
      onSelect = {
        viewModel.setSwipeLeftAction(it)
        showSwipeLeftDialog = false
      },
      onDismiss = { showSwipeLeftDialog = false },
    )
  }

  if (showSwipeRightDialog) {
    RadioOptionDialog(
      title = "Swipe right action",
      options = SwipeAction.entries,
      selected = settings.swipeRightAction,
      labelOf = { it.label },
      onSelect = {
        viewModel.setSwipeRightAction(it)
        showSwipeRightDialog = false
      },
      onDismiss = { showSwipeRightDialog = false },
    )
  }

  if (showGroupMmsDialog) {
    RadioOptionDialog(
      title = "Group messaging",
      options = GroupMessagingMode.entries,
      selected = settings.groupMessagingMode,
      labelOf = { it.label },
      onSelect = {
        viewModel.setGroupMessagingMode(it)
        showGroupMmsDialog = false
      },
      onDismiss = { showGroupMmsDialog = false },
    )
  }

  if (showCountryDialog) {
    var search by remember { mutableStateOf("") }
    val countries =
      remember(search) {
        CountryCatalog.countries.filter {
          search.isBlank() ||
            it.name.contains(search, ignoreCase = true) ||
            it.dialCode.contains(search)
        }
      }
    AlertDialog(
      onDismissRequest = { showCountryDialog = false },
      title = { Text("Your current country") },
      text = {
        Column(modifier = Modifier.height(360.dp)) {
          OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Search country or dial code") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(modifier = Modifier.height(8.dp))
          LazyColumn {
            items(countries, key = { it.isoCode }) { country ->
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable {
                      viewModel.setCurrentCountryCode(country.dialCode)
                      showCountryDialog = false
                    }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RadioButton(
                  selected = settings.currentCountryCode == country.dialCode,
                  onClick = {
                    viewModel.setCurrentCountryCode(country.dialCode)
                    showCountryDialog = false
                  },
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "${country.name} (${country.dialCode})",
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showCountryDialog = false }) { Text("Close") }
      },
    )
  }
}

@Composable
private fun SettingsCategoryHeader(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
    fontWeight = FontWeight.SemiBold,
    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
  )
}

@Composable
private fun SettingsActionRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  trailingChevron: Boolean = false,
  testTag: String? = null,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .clickable(onClick = onClick)
        .padding(horizontal = 20.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.width(18.dp))
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(text = title, style = MaterialTheme.typography.bodyLarge)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    if (trailingChevron) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SettingsSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  enabled: Boolean = true,
  icon: ImageVector? = null,
  testTag: String? = null,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .clickable(enabled = enabled) { onCheckedChange(!checked) }
        .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.width(18.dp))
    }
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        color =
          if (enabled) MaterialTheme.colorScheme.onSurface
          else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color =
          if (enabled) MaterialTheme.colorScheme.onSurfaceVariant
          else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
  }
}

@Composable
private fun <T> RadioOptionDialog(
  title: String,
  options: List<T>,
  selected: T,
  labelOf: (T) -> String,
  onSelect: (T) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
      Column {
        options.forEach { option ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onSelect(option) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RadioButton(selected = option == selected, onClick = { onSelect(option) })
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = labelOf(option), style = MaterialTheme.typography.bodyMedium)
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
