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
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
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
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppSettingsState
import com.example.data.preferences.AutomaticPreviewMode
import com.example.data.preferences.BubblesMode
import com.example.data.preferences.GroupMessagingMode
import com.example.data.preferences.NotificationPreviewMode
import com.example.data.preferences.SwipeAction
import com.example.data.preferences.ThemeMode
import com.example.domain.spam.CountryCatalog
import com.example.ui.MessagesViewModel
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedName

enum class SettingsSection {
  ROOT,
  NOTIFICATIONS,
  RCS,
  SPAM,
  SWIPE,
  ADVANCED;

  fun localizedTitle(s: AppStrings): String =
    when (this) {
      ROOT -> s.settingsRootTitle
      NOTIFICATIONS -> s.settingsNotificationsTitle
      RCS -> s.settingsRcsTitle
      SPAM -> s.settingsSpamTitle
      SWIPE -> s.settingsSwipeTitle
      ADVANCED -> s.settingsAdvancedTitle
    }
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
  val s = LocalAppStrings.current
  var showLanguageDialog by remember { mutableStateOf(false) }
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
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.back)
          }
        },
        title = { Text(section.localizedTitle(s), style = MaterialTheme.typography.titleLarge) },
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState())
    ) {
      when (section) {
        SettingsSection.ROOT -> {
          SettingsCategoryHeader(s.catMessagingIdentity)
          SettingsActionRow(
            icon = Icons.Default.Sms,
            title = s.defaultSmsAppTitle,
            subtitle =
              if (isDefaultSmsApp) s.defaultSmsAppActiveSub else s.defaultSmsAppInactiveSub,
            onClick = onRequestDefaultSms,
            testTag = "settings_default_sms_row",
          )
          SettingsActionRow(
            icon = Icons.AutoMirrored.Filled.Chat,
            title = s.rcsChatsTitle,
            subtitle = if (settings.rcsEnabled) s.rcsConnectedSub else s.offLabel,
            trailingChevron = true,
            onClick = { onNavigateSection(SettingsSection.RCS) },
            testTag = "settings_rcs_row",
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

          SettingsCategoryHeader(s.catGeneral)
          SettingsActionRow(
            icon = Icons.Default.Language,
            title = s.languageTitle,
            subtitle = settings.appLanguage.localizedLabel(s.isFarsi),
            onClick = { showLanguageDialog = true },
            testTag = "settings_language_row",
          )
          SettingsActionRow(
            icon = Icons.Default.Notifications,
            title = s.notificationsTitle,
            subtitle =
              if (settings.notificationsEnabled)
                settings.notificationPreviewMode.localizedLabel(s.isFarsi)
              else s.offLabel,
            trailingChevron = true,
            onClick = { onNavigateSection(SettingsSection.NOTIFICATIONS) },
            testTag = "settings_notifications_row",
          )
          val themeIcon =
            when (settings.themeMode) {
              ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
              ThemeMode.LIGHT -> Icons.Default.LightMode
              ThemeMode.DARK -> Icons.Default.DarkMode
            }
          SettingsActionRow(
            icon = themeIcon,
            title = s.chooseThemeTitle,
            subtitle = settings.themeMode.localizedLabel(s.isFarsi),
            onClick = { showThemeDialog = true },
            testTag = "settings_theme_row",
          )
          SettingsSwitchRow(
            title = s.dynamicColorTitle,
            subtitle = s.dynamicColorSub,
            checked = settings.dynamicColor,
            onCheckedChange = viewModel::setDynamicColor,
          )
          SettingsActionRow(
            icon = Icons.Default.BubbleChart,
            title = s.bubblesTitle,
            subtitle = settings.bubblesMode.localizedLabel(s.isFarsi),
            onClick = { showBubblesDialog = true },
          )
          SettingsSwitchRow(
            icon = Icons.Default.VolumeUp,
            title = s.outgoingSoundsTitle,
            subtitle = s.outgoingSoundsSub,
            checked = settings.outgoingMessageSounds,
            onCheckedChange = viewModel::setOutgoingSounds,
          )
          val countryDisplay =
            CountryCatalog.findByDialCode(settings.currentCountryCode)?.let {
              "${it.localizedName(s.isFarsi)} (${it.dialCode})"
            } ?: settings.currentCountryCode
          SettingsActionRow(
            icon = Icons.Default.Public,
            title = s.currentCountryTitle,
            subtitle = s.currentCountrySub(countryDisplay),
            onClick = { showCountryDialog = true },
            testTag = "settings_country_row",
          )
          SettingsActionRow(
            icon = Icons.Default.Link,
            title = s.automaticPreviewsTitle,
            subtitle = settings.automaticPreviews.localizedLabel(s.isFarsi),
            onClick = { showPreviewDialog = true },
          )
          SettingsActionRow(
            icon = Icons.Default.Shield,
            title = s.spamProtectionTitle,
            subtitle =
              if (settings.spamProtectionEnabled)
                s.spamProtectionActiveSub(activeRuleCount, settings.autoPurgeSpamDays)
              else s.pausedLabel,
            trailingChevron = true,
            onClick = { onNavigateSection(SettingsSection.SPAM) },
            testTag = "settings_spam_row",
          )
          SettingsActionRow(
            icon = Icons.Default.Swipe,
            title = s.swipeActionsTitle,
            subtitle =
              s.swipeActionsSub(
                settings.swipeLeftAction.localizedLabel(s.isFarsi),
                settings.swipeRightAction.localizedLabel(s.isFarsi),
              ),
            trailingChevron = true,
            onClick = { onNavigateSection(SettingsSection.SWIPE) },
            testTag = "settings_swipe_row",
          )
          SettingsSwitchRow(
            icon = Icons.Default.ZoomIn,
            title = s.pinchToZoomTitle,
            subtitle = s.pinchToZoomSub,
            checked = settings.pinchToZoomText,
            onCheckedChange = viewModel::setPinchToZoomText,
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
          SettingsActionRow(
            icon = Icons.Default.Settings,
            title = s.advancedTitle,
            subtitle = s.advancedSub,
            trailingChevron = true,
            onClick = { onNavigateSection(SettingsSection.ADVANCED) },
            testTag = "settings_advanced_row",
          )
          Spacer(modifier = Modifier.height(24.dp))
        }

        SettingsSection.NOTIFICATIONS -> {
          SettingsSwitchRow(
            title = s.showNotificationsTitle,
            subtitle = s.showNotificationsSub,
            checked = settings.notificationsEnabled,
            onCheckedChange = viewModel::setNotificationsEnabled,
          )
          SettingsActionRow(
            icon = Icons.Default.Notifications,
            title = s.notificationPreviewTitle,
            subtitle = settings.notificationPreviewMode.localizedLabel(s.isFarsi),
            onClick = { showNotifPreviewDialog = true },
          )
          SettingsSwitchRow(
            title = s.inAppSoundsTitle,
            subtitle = s.inAppSoundsSub,
            checked = settings.inAppSounds,
            onCheckedChange = viewModel::setInAppSounds,
          )
        }

        SettingsSection.RCS -> {
          SettingsSwitchRow(
            title = s.turnOnRcsTitle,
            subtitle = s.turnOnRcsSub,
            checked = settings.rcsEnabled,
            onCheckedChange = viewModel::setRcsEnabled,
          )
          SettingsSwitchRow(
            title = s.sendReadReceiptsTitle,
            subtitle = s.sendReadReceiptsSub,
            checked = settings.sendReadReceipts,
            enabled = settings.rcsEnabled,
            onCheckedChange = viewModel::setSendReadReceipts,
          )
          SettingsSwitchRow(
            title = s.showTypingTitle,
            subtitle = s.showTypingSub,
            checked = settings.showTypingIndicators,
            enabled = settings.rcsEnabled,
            onCheckedChange = viewModel::setShowTypingIndicators,
          )
          SettingsSwitchRow(
            title = s.autoDownloadWifiTitle,
            subtitle = s.autoDownloadWifiSub,
            checked = settings.autoDownloadOverWifi,
            enabled = settings.rcsEnabled,
            onCheckedChange = viewModel::setAutoDownloadOverWifi,
          )
        }

        SettingsSection.SPAM -> {
          SettingsSwitchRow(
            title = s.enableSpamProtectionTitle,
            subtitle = s.enableSpamProtectionSub,
            checked = settings.spamProtectionEnabled,
            onCheckedChange = viewModel::setSpamProtectionEnabled,
            testTag = "spam_protection_master_switch",
          )
          SettingsSwitchRow(
            title = s.silentFilteringTitle,
            subtitle = s.silentFilteringSub,
            checked = settings.silentSpamFiltering,
            enabled = settings.spamProtectionEnabled,
            onCheckedChange = viewModel::setSilentSpamFiltering,
          )
          SettingsSwitchRow(
            title = s.blockUnknownSendersTitle,
            subtitle = s.blockUnknownSendersSub,
            checked = settings.blockUnknownSenders,
            enabled = settings.spamProtectionEnabled,
            onCheckedChange = viewModel::setBlockUnknownSenders,
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
          SettingsCategoryHeader(s.catSpamRetention)
          SettingsActionRow(
            icon = Icons.Default.AutoDelete,
            title = s.autoPurgeTitle,
            subtitle =
              if (settings.autoPurgeSpamDays == 0) s.autoPurgeOffSub
              else s.autoPurgeDaysSub(settings.autoPurgeSpamDays),
            onClick = { showAutoPurgeDialog = true },
            testTag = "settings_auto_purge_row",
          )
          if (settings.autoPurgeSpamDays > 0) {
            SettingsActionRow(
              icon = Icons.Default.DeleteSweep,
              title = s.purgeExpiredNowTitle,
              subtitle = s.purgeExpiredNowSub(settings.autoPurgeSpamDays),
              onClick = viewModel::purgeExpiredSpamNow,
            )
          }
          SettingsActionRow(
            icon = Icons.Default.Shield,
            title = s.manageRulesSettingsTitle,
            subtitle = s.manageRulesSettingsSub(activeRuleCount),
            trailingChevron = true,
            onClick = onOpenBlockingRules,
            testTag = "settings_manage_rules_row",
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
          SettingsCategoryHeader(s.catRuleBackup)
          SettingsActionRow(
            icon = Icons.Default.FileUpload,
            title = s.exportRulesSettingsTitle,
            subtitle = s.exportRulesSettingsSub,
            onClick = { exportLauncher.launch("sk-messages-rules-backup.json") },
            testTag = "settings_export_rules_row",
          )
          SettingsActionRow(
            icon = Icons.Default.FileDownload,
            title = s.importRulesSettingsTitle,
            subtitle = s.importRulesSettingsSub,
            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
            testTag = "settings_import_rules_row",
          )
        }

        SettingsSection.SWIPE -> {
          SettingsActionRow(
            icon = Icons.Default.Swipe,
            title = s.swipeLeftTitle,
            subtitle = settings.swipeLeftAction.localizedLabel(s.isFarsi),
            onClick = { showSwipeLeftDialog = true },
          )
          SettingsActionRow(
            icon = Icons.Default.Swipe,
            title = s.swipeRightTitle,
            subtitle = settings.swipeRightAction.localizedLabel(s.isFarsi),
            onClick = { showSwipeRightDialog = true },
          )
        }

        SettingsSection.ADVANCED -> {
          SettingsActionRow(
            icon = Icons.Default.Sms,
            title = s.groupMessagingTitle,
            subtitle = settings.groupMessagingMode.localizedLabel(s.isFarsi),
            onClick = { showGroupMmsDialog = true },
          )
          SettingsSwitchRow(
            title = s.autoDownloadMmsTitle,
            subtitle = s.autoDownloadMmsSub,
            checked = settings.autoDownloadMms,
            onCheckedChange = viewModel::setAutoDownloadMms,
          )
          SettingsSwitchRow(
            title = s.autoDownloadMmsRoamingTitle,
            subtitle = s.autoDownloadMmsRoamingSub,
            checked = settings.autoDownloadMmsRoaming,
            onCheckedChange = viewModel::setAutoDownloadMmsRoaming,
          )
          SettingsSwitchRow(
            title = s.useSimpleCharsTitle,
            subtitle = s.useSimpleCharsSub,
            checked = settings.useSimpleCharacters,
            onCheckedChange = viewModel::setUseSimpleCharacters,
          )
          SettingsSwitchRow(
            title = s.deliveryReportsTitle,
            subtitle = s.deliveryReportsSub,
            checked = settings.deliveryReports,
            onCheckedChange = viewModel::setDeliveryReports,
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
          SettingsActionRow(
            icon = Icons.Default.Sync,
            title = s.syncDeviceSmsTitle,
            subtitle = s.syncDeviceSmsSub,
            onClick = onSyncDeviceSms,
          )
        }
      }
    }
  }

  if (showLanguageDialog) {
    RadioOptionDialog(
      title = s.languageDialogTitle,
      options = AppLanguage.entries,
      selected = settings.appLanguage,
      labelOf = { it.localizedLabel(s.isFarsi) },
      cancelLabel = s.cancel,
      onSelect = {
        viewModel.setAppLanguage(it)
        showLanguageDialog = false
      },
      onDismiss = { showLanguageDialog = false },
    )
  }

  if (showAutoPurgeDialog) {
    val options = listOf(0, 7, 14, 30)
    RadioOptionDialog(
      title = s.autoPurgeTitle,
      options = options,
      selected = settings.autoPurgeSpamDays,
      labelOf = { days -> if (days == 0) s.autoPurgeOffOption else s.autoPurgeAfterDaysOption(days) },
      cancelLabel = s.cancel,
      onSelect = {
        viewModel.setAutoPurgeSpamDays(it)
        showAutoPurgeDialog = false
      },
      onDismiss = { showAutoPurgeDialog = false },
    )
  }

  if (showThemeDialog) {
    RadioOptionDialog(
      title = s.chooseThemeTitle,
      options = ThemeMode.entries,
      selected = settings.themeMode,
      labelOf = { it.localizedLabel(s.isFarsi) },
      iconOf = { mode ->
        when (mode) {
          ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
          ThemeMode.LIGHT -> Icons.Default.LightMode
          ThemeMode.DARK -> Icons.Default.DarkMode
        }
      },
      cancelLabel = s.cancel,
      onSelect = {
        viewModel.updateThemeMode(it)
        showThemeDialog = false
      },
      onDismiss = { showThemeDialog = false },
    )
  }

  if (showBubblesDialog) {
    RadioOptionDialog(
      title = s.bubblesTitle,
      options = BubblesMode.entries,
      selected = settings.bubblesMode,
      labelOf = { it.localizedLabel(s.isFarsi) },
      cancelLabel = s.cancel,
      onSelect = {
        viewModel.setBubblesMode(it)
        showBubblesDialog = false
      },
      onDismiss = { showBubblesDialog = false },
    )
  }

  if (showPreviewDialog) {
    RadioOptionDialog(
      title = s.automaticPreviewsTitle,
      options = AutomaticPreviewMode.entries,
      selected = settings.automaticPreviews,
      labelOf = { it.localizedLabel(s.isFarsi) },
      cancelLabel = s.cancel,
      onSelect = {
        viewModel.setAutomaticPreviews(it)
        showPreviewDialog = false
      },
      onDismiss = { showPreviewDialog = false },
    )
  }

  if (showNotifPreviewDialog) {
    RadioOptionDialog(
      title = s.notificationPreviewTitle,
      options = NotificationPreviewMode.entries,
      selected = settings.notificationPreviewMode,
      labelOf = { it.localizedLabel(s.isFarsi) },
      cancelLabel = s.cancel,
      onSelect = {
        viewModel.setNotificationPreviewMode(it)
        showNotifPreviewDialog = false
      },
      onDismiss = { showNotifPreviewDialog = false },
    )
  }

  if (showSwipeLeftDialog) {
    RadioOptionDialog(
      title = s.swipeLeftDialogTitle,
      options = SwipeAction.entries,
      selected = settings.swipeLeftAction,
      labelOf = { it.localizedLabel(s.isFarsi) },
      cancelLabel = s.cancel,
      onSelect = {
        viewModel.setSwipeLeftAction(it)
        showSwipeLeftDialog = false
      },
      onDismiss = { showSwipeLeftDialog = false },
    )
  }

  if (showSwipeRightDialog) {
    RadioOptionDialog(
      title = s.swipeRightDialogTitle,
      options = SwipeAction.entries,
      selected = settings.swipeRightAction,
      labelOf = { it.localizedLabel(s.isFarsi) },
      cancelLabel = s.cancel,
      onSelect = {
        viewModel.setSwipeRightAction(it)
        showSwipeRightDialog = false
      },
      onDismiss = { showSwipeRightDialog = false },
    )
  }

  if (showGroupMmsDialog) {
    RadioOptionDialog(
      title = s.groupMessagingTitle,
      options = GroupMessagingMode.entries,
      selected = settings.groupMessagingMode,
      labelOf = { it.localizedLabel(s.isFarsi) },
      cancelLabel = s.cancel,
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
      remember(search, s.isFarsi) {
        CountryCatalog.countries.filter {
          search.isBlank() ||
            it.name.contains(search, ignoreCase = true) ||
            it.localizedName(s.isFarsi).contains(search, ignoreCase = true) ||
            it.dialCode.contains(search)
        }
      }
    AlertDialog(
      onDismissRequest = { showCountryDialog = false },
      title = { Text(s.currentCountryTitle) },
      text = {
        Column(modifier = Modifier.height(360.dp)) {
          OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text(s.searchCountryLabel) },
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
                  text = "${country.localizedName(s.isFarsi)} (${country.dialCode})",
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showCountryDialog = false }) { Text(s.close) }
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
  cancelLabel: String,
  onSelect: (T) -> Unit,
  onDismiss: () -> Unit,
  iconOf: ((T) -> ImageVector)? = null,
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
            if (iconOf != null) {
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = iconOf(option),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = labelOf(option), style = MaterialTheme.typography.bodyMedium)
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } },
  )
}
