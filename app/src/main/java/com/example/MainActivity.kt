package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.ThemeMode
import com.example.sms.DefaultSmsHelper
import com.example.ui.MessagesViewModel
import com.example.ui.components.NewConversationSheet
import com.example.ui.components.RetroactiveMatchDialog
import com.example.ui.components.SimulateSmsSheet
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.BlockingRulesScreen
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SettingsSection
import com.example.ui.screens.SpamAndBlockedScreen
import com.example.ui.theme.MessagesTheme
import kotlinx.coroutines.launch

object AppRoutes {
  const val INBOX = "inbox"
  const val ARCHIVED = "archived"
  const val SPAM = "spam"
  const val RULES = "rules"
  const val THREAD = "thread/{conversationId}"
  const val SETTINGS = "settings/{section}"

  fun thread(conversationId: Long): String = "thread/$conversationId"

  fun settings(section: SettingsSection = SettingsSection.ROOT): String = "settings/${section.name}"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val initialConversationId = intent?.getLongExtra("conversation_id", -1L)?.takeIf { it > 0L }
    val initialRecipient = extractRecipientFromIntent(intent)

    setContent {
      val viewModel: MessagesViewModel = viewModel()
      val settings by viewModel.settings.collectAsStateWithLifecycle()

      MessagesTheme(
        themeMode = settings.themeMode,
        dynamicColor = settings.dynamicColor,
        appLanguage = settings.appLanguage,
      ) {
        MessagesAppRoot(
          viewModel = viewModel,
          initialConversationId = initialConversationId,
          initialRecipient = initialRecipient,
        )
      }
    }
  }

  private fun extractRecipientFromIntent(intent: Intent?): String? {
    val data = intent?.data ?: return null
    val scheme = data.scheme?.lowercase()
    return if (scheme in listOf("sms", "smsto", "mms", "mmsto")) {
      data.schemeSpecificPart?.substringBefore("?")?.takeIf { it.isNotBlank() }
    } else null
  }
}

@Composable
private fun MessagesAppRoot(
  viewModel: MessagesViewModel,
  initialConversationId: Long?,
  initialRecipient: String?,
) {
  val context = LocalContext.current
  val s = LocalAppStrings.current
  val navController = rememberNavController()
  val drawerState = rememberDrawerState(DrawerValue.Closed)
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val inboxConversations by viewModel.inboxConversations.collectAsStateWithLifecycle()
  val archivedConversations by viewModel.archivedConversations.collectAsStateWithLifecycle()
  val spamConversations by viewModel.spamConversations.collectAsStateWithLifecycle()
  val rules by viewModel.rules.collectAsStateWithLifecycle()
  val whitelist by viewModel.whitelist.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val unreadOnly by viewModel.unreadOnly.collectAsStateWithLifecycle()
  val spamFilter by viewModel.spamFilter.collectAsStateWithLifecycle()
  val isDefaultSmsApp by viewModel.isDefaultSmsApp.collectAsStateWithLifecycle()
  val spamCount by viewModel.spamCount.collectAsStateWithLifecycle()
  val unreadCount by viewModel.unreadInboxCount.collectAsStateWithLifecycle()
  val activeRuleCount by viewModel.activeRuleCount.collectAsStateWithLifecycle()
  val spamStats by viewModel.spamStats.collectAsStateWithLifecycle()
  val pendingRetroactive by viewModel.pendingRetroactiveMatch.collectAsStateWithLifecycle()
  val analysisReport by viewModel.analysisReport.collectAsStateWithLifecycle()
  val deviceContacts by viewModel.deviceContacts.collectAsStateWithLifecycle()

  var showSimulatorSheet by remember { mutableStateOf(false) }
  var showNewChatSheet by remember { mutableStateOf(false) }
  var wideSelectedConversationId by remember { mutableStateOf<Long?>(null) }

  val permissionsLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
      viewModel.syncDeviceSmsIfPermitted()
      viewModel.refreshDeviceContacts()
    }

  val defaultSmsRoleLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      viewModel.refreshDefaultSmsStatus()
      val needed = buildList {
        add(Manifest.permission.READ_SMS)
        add(Manifest.permission.RECEIVE_SMS)
        add(Manifest.permission.SEND_SMS)
        add(Manifest.permission.READ_CONTACTS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          add(Manifest.permission.POST_NOTIFICATIONS)
        }
      }
      permissionsLauncher.launch(needed.toTypedArray())
    }

  val requestDefaultSmsFlow: () -> Unit = {
    val roleIntent = DefaultSmsHelper.createRequestDefaultSmsIntent(context)
    if (roleIntent != null) {
      defaultSmsRoleLauncher.launch(roleIntent)
    }
  }

  LaunchedEffect(Unit) {
    viewModel.refreshDefaultSmsStatus()
    viewModel.refreshDeviceContacts()
    if (DefaultSmsHelper.hasSmsPermissions(context)) {
      viewModel.syncDeviceSmsIfPermitted()
    }
  }

  LaunchedEffect(initialConversationId, initialRecipient) {
    if (initialConversationId != null) {
      navController.navigate(AppRoutes.thread(initialConversationId))
    } else if (initialRecipient != null) {
      val convId = viewModel.startOrOpenConversation(initialRecipient)
      navController.navigate(AppRoutes.thread(convId))
    }
  }

  LaunchedEffect(Unit) {
    viewModel.snackbarEvents.collect { message -> snackbarHostState.showSnackbar(message) }
  }

  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  ModalNavigationDrawer(
    drawerState = drawerState,
    gesturesEnabled =
      currentRoute in listOf(AppRoutes.INBOX, AppRoutes.ARCHIVED, AppRoutes.SPAM),
    drawerContent = {
      ModalDrawerSheet {
        // Branded Lion & Sun Crest Drawer Header with quick EN/FA switcher
        Surface(
          color = Color(0xFF132B4F),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(48.dp),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.ic_sk_lion_sun),
                  contentDescription = s.brandCrestDescription,
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.fillMaxSize().padding(3.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = s.appName,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Text(
                  text = s.brandSubtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFF3C969),
                )
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilterChip(
                selected = !s.isFarsi,
                onClick = { viewModel.setAppLanguage(AppLanguage.ENGLISH) },
                label = { Text(s.languageShortToggleEn) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFF3C969),
                    selectedLabelColor = Color(0xFF132B4F),
                    containerColor = Color.White.copy(alpha = 0.12f),
                    labelColor = Color.White,
                  ),
                modifier = Modifier.testTag("drawer_lang_en"),
              )
              FilterChip(
                selected = s.isFarsi,
                onClick = { viewModel.setAppLanguage(AppLanguage.FARSI) },
                label = { Text("فارسی") },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFF3C969),
                    selectedLabelColor = Color(0xFF132B4F),
                    containerColor = Color.White.copy(alpha = 0.12f),
                    labelColor = Color.White,
                  ),
                modifier = Modifier.testTag("drawer_lang_fa"),
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              val themeOptions =
                listOf(
                  Triple(ThemeMode.SYSTEM, s.themeShortSystem, Icons.Default.BrightnessAuto),
                  Triple(ThemeMode.LIGHT, s.themeShortLight, Icons.Default.LightMode),
                  Triple(ThemeMode.DARK, s.themeShortDark, Icons.Default.DarkMode),
                )
              themeOptions.forEach { (mode, label, icon) ->
                FilterChip(
                  selected = settings.themeMode == mode,
                  onClick = { viewModel.updateThemeMode(mode) },
                  leadingIcon = {
                    Icon(
                      imageVector = icon,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                  },
                  label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = Color.White,
                      selectedLabelColor = Color(0xFF132B4F),
                      selectedLeadingIconColor = Color(0xFF132B4F),
                      containerColor = Color.White.copy(alpha = 0.12f),
                      labelColor = Color.White,
                      iconColor = Color.White,
                    ),
                  modifier = Modifier.testTag("drawer_theme_${mode.name.lowercase()}"),
                )
              }
            }
          }
        }
        NavigationDrawerItem(
          label = { Text(s.navMessages) },
          icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null) },
          badge = { if (unreadCount > 0) Badge { Text(unreadCount.toString()) } },
          selected = currentRoute == AppRoutes.INBOX,
          onClick = {
            scope.launch { drawerState.close() }
            navController.navigate(AppRoutes.INBOX) {
              popUpTo(AppRoutes.INBOX) { inclusive = true }
            }
          },
          modifier = Modifier.padding(horizontal = 12.dp),
        )
        NavigationDrawerItem(
          label = { Text(s.navArchived) },
          icon = { Icon(Icons.Default.Archive, contentDescription = null) },
          selected = currentRoute == AppRoutes.ARCHIVED,
          onClick = {
            scope.launch { drawerState.close() }
            navController.navigate(AppRoutes.ARCHIVED) { launchSingleTop = true }
          },
          modifier = Modifier.padding(horizontal = 12.dp),
        )
        NavigationDrawerItem(
          label = { Text(s.navSpamBlocked) },
          icon = {
            Icon(
              Icons.Default.Shield,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
            )
          },
          badge = { if (spamCount > 0) Badge { Text(spamCount.toString()) } },
          selected = currentRoute == AppRoutes.SPAM,
          onClick = {
            scope.launch { drawerState.close() }
            navController.navigate(AppRoutes.SPAM) { launchSingleTop = true }
          },
          modifier = Modifier.padding(horizontal = 12.dp),
        )
        NavigationDrawerItem(
          label = { Text(s.navBlockingRules) },
          icon = { Icon(Icons.Default.Tune, contentDescription = null) },
          badge = { if (activeRuleCount > 0) Badge { Text(activeRuleCount.toString()) } },
          selected = currentRoute == AppRoutes.RULES,
          onClick = {
            scope.launch { drawerState.close() }
            navController.navigate(AppRoutes.RULES) { launchSingleTop = true }
          },
          modifier = Modifier.padding(horizontal = 12.dp),
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
        NavigationDrawerItem(
          label = { Text(s.markAllAsRead) },
          icon = { Icon(Icons.Default.MarkEmailRead, contentDescription = null) },
          selected = false,
          onClick = {
            scope.launch { drawerState.close() }
            viewModel.markAllInboxRead()
          },
          modifier = Modifier.padding(horizontal = 12.dp),
        )
        NavigationDrawerItem(
          label = { Text(s.simulateSms) },
          icon = { Icon(Icons.Default.Science, contentDescription = null) },
          selected = false,
          onClick = {
            scope.launch { drawerState.close() }
            showSimulatorSheet = true
          },
          modifier = Modifier.padding(horizontal = 12.dp),
        )
        NavigationDrawerItem(
          label = { Text(s.navSettings) },
          icon = { Icon(Icons.Default.Settings, contentDescription = null) },
          selected = currentRoute?.startsWith("settings") == true,
          onClick = {
            scope.launch { drawerState.close() }
            navController.navigate(AppRoutes.settings(SettingsSection.ROOT)) {
              launchSingleTop = true
            }
          },
          modifier = Modifier.padding(horizontal = 12.dp),
        )
      }
    },
  ) {
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { outerPadding ->
      BoxWithConstraints(
        modifier =
          Modifier.fillMaxSize().padding(bottom = outerPadding.calculateBottomPadding())
      ) {
        val isExpandedPane = maxWidth >= 840.dp

        NavHost(navController = navController, startDestination = AppRoutes.INBOX) {
          composable(AppRoutes.INBOX) {
            val openThread: (Long) -> Unit = { id ->
              viewModel.markConversationRead(id)
              if (isExpandedPane) {
                wideSelectedConversationId = id
              } else {
                navController.navigate(AppRoutes.thread(id))
              }
            }

            if (isExpandedPane) {
              Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.width(380.dp).fillMaxHeight()) {
                  InboxScreen(
                    title = s.appName,
                    isArchivedView = false,
                    conversations = inboxConversations,
                    settings = settings,
                    searchQuery = searchQuery,
                    unreadOnly = unreadOnly,
                    isDefaultSmsApp = isDefaultSmsApp,
                    spamCount = spamCount,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onToggleUnreadOnly = viewModel::toggleUnreadOnly,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onOpenConversation = openThread,
                    onStartNewChat = { showNewChatSheet = true },
                    onOpenSimulator = { showSimulatorSheet = true },
                    onOpenSpamFolder = { navController.navigate(AppRoutes.SPAM) },
                    onOpenBlockingRules = { navController.navigate(AppRoutes.RULES) },
                    onOpenArchived = { navController.navigate(AppRoutes.ARCHIVED) },
                    onOpenSettings = {
                      navController.navigate(AppRoutes.settings(SettingsSection.ROOT))
                    },
                    onMarkAllRead = viewModel::markAllInboxRead,
                    onLoadSampleData = viewModel::loadSampleData,
                    onRequestDefaultSms = requestDefaultSmsFlow,
                    onDismissDefaultBanner = viewModel::dismissDefaultSmsBanner,
                    onSwipeConversation = viewModel::handleSwipe,
                    onPinConversations = { list -> list.forEach(viewModel::togglePin) },
                    onMuteConversations = { list -> list.forEach(viewModel::toggleMute) },
                    onArchiveOrUnarchive = { list ->
                      list.forEach { viewModel.archiveConversation(it.id) }
                    },
                    onBlockAndReportSpam = { list ->
                      list.forEach { viewModel.blockAndReportSpam(it.id) }
                    },
                    onDeleteConversations = { list ->
                      list.forEach { viewModel.deleteConversation(it.id) }
                    },
                    selectedConversationId = wideSelectedConversationId,
                  )
                }
                VerticalDivider()
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                  val selectedId = wideSelectedConversationId
                  val conv by
                    if (selectedId != null) {
                      viewModel.observeConversation(selectedId).collectAsStateWithLifecycle(null)
                    } else {
                      remember { mutableStateOf(null) }
                    }
                  val msgs by
                    if (selectedId != null) {
                      viewModel.observeMessages(selectedId).collectAsStateWithLifecycle(emptyList())
                    } else {
                      remember { mutableStateOf(emptyList()) }
                    }
                  ConversationScreen(
                    conversation = conv,
                    messages = msgs,
                    settings = settings,
                    showBackButton = false,
                    onBack = { wideSelectedConversationId = null },
                    onSendMessage = { body ->
                      if (selectedId != null) viewModel.sendMessage(selectedId, body)
                    },
                    onSimulateIncomingReply = { addr, body ->
                      viewModel.simulateIncomingMessage(addr, body)
                    },
                    onToggleMute = { conv?.let(viewModel::toggleMute) },
                    onArchive = {
                      if (selectedId != null) viewModel.archiveConversation(selectedId)
                    },
                    onBlockAndReportSpam = {
                      if (selectedId != null) viewModel.blockAndReportSpam(selectedId)
                    },
                    onMarkNotSpam = {
                      if (selectedId != null) viewModel.markNotSpam(selectedId)
                    },
                    onDelete = {
                      if (selectedId != null) {
                        viewModel.deleteConversation(selectedId)
                        wideSelectedConversationId = null
                      }
                    },
                    onTextScaleChanged = viewModel::setMessageTextScale,
                    onShowMessage = viewModel::showMessage,
                    rules = rules,
                  )
                }
              }
            } else {
              InboxScreen(
                title = s.appName,
                isArchivedView = false,
                conversations = inboxConversations,
                settings = settings,
                searchQuery = searchQuery,
                unreadOnly = unreadOnly,
                isDefaultSmsApp = isDefaultSmsApp,
                spamCount = spamCount,
                onSearchQueryChange = viewModel::setSearchQuery,
                onToggleUnreadOnly = viewModel::toggleUnreadOnly,
                onOpenDrawer = { scope.launch { drawerState.open() } },
                onOpenConversation = openThread,
                onStartNewChat = { showNewChatSheet = true },
                onOpenSimulator = { showSimulatorSheet = true },
                onOpenSpamFolder = { navController.navigate(AppRoutes.SPAM) },
                onOpenBlockingRules = { navController.navigate(AppRoutes.RULES) },
                onOpenArchived = { navController.navigate(AppRoutes.ARCHIVED) },
                onOpenSettings = {
                  navController.navigate(AppRoutes.settings(SettingsSection.ROOT))
                },
                onMarkAllRead = viewModel::markAllInboxRead,
                onLoadSampleData = viewModel::loadSampleData,
                onRequestDefaultSms = requestDefaultSmsFlow,
                onDismissDefaultBanner = viewModel::dismissDefaultSmsBanner,
                onSwipeConversation = viewModel::handleSwipe,
                onPinConversations = { list -> list.forEach(viewModel::togglePin) },
                onMuteConversations = { list -> list.forEach(viewModel::toggleMute) },
                onArchiveOrUnarchive = { list ->
                  list.forEach { viewModel.archiveConversation(it.id) }
                },
                onBlockAndReportSpam = { list ->
                  list.forEach { viewModel.blockAndReportSpam(it.id) }
                },
                onDeleteConversations = { list ->
                  list.forEach { viewModel.deleteConversation(it.id) }
                },
              )
            }
          }

          composable(AppRoutes.ARCHIVED) {
            InboxScreen(
              title = s.navArchived,
              isArchivedView = true,
              conversations = archivedConversations,
              settings = settings,
              searchQuery = searchQuery,
              unreadOnly = false,
              isDefaultSmsApp = isDefaultSmsApp,
              spamCount = spamCount,
              onSearchQueryChange = viewModel::setSearchQuery,
              onToggleUnreadOnly = {},
              onOpenDrawer = { scope.launch { drawerState.open() } },
              onOpenConversation = { id ->
                viewModel.markConversationRead(id)
                navController.navigate(AppRoutes.thread(id))
              },
              onStartNewChat = { showNewChatSheet = true },
              onOpenSimulator = { showSimulatorSheet = true },
              onOpenSpamFolder = { navController.navigate(AppRoutes.SPAM) },
              onOpenBlockingRules = { navController.navigate(AppRoutes.RULES) },
              onOpenArchived = {},
              onOpenSettings = {
                navController.navigate(AppRoutes.settings(SettingsSection.ROOT))
              },
              onMarkAllRead = viewModel::markAllInboxRead,
              onLoadSampleData = viewModel::loadSampleData,
              onRequestDefaultSms = requestDefaultSmsFlow,
              onDismissDefaultBanner = viewModel::dismissDefaultSmsBanner,
              onSwipeConversation = { conv, _ -> viewModel.unarchiveConversation(conv.id) },
              onPinConversations = { list -> list.forEach(viewModel::togglePin) },
              onMuteConversations = { list -> list.forEach(viewModel::toggleMute) },
              onArchiveOrUnarchive = { list ->
                list.forEach { viewModel.unarchiveConversation(it.id) }
              },
              onBlockAndReportSpam = { list ->
                list.forEach { viewModel.blockAndReportSpam(it.id) }
              },
              onDeleteConversations = { list ->
                list.forEach { viewModel.deleteConversation(it.id) }
              },
            )
          }

          composable(AppRoutes.SPAM) {
            SpamAndBlockedScreen(
              spamConversations = spamConversations,
              rules = rules,
              spamStats = spamStats,
              activeFilter = spamFilter,
              activeRuleCount = activeRuleCount,
              autoPurgeDays = settings.autoPurgeSpamDays,
              analysisReport = analysisReport,
              onSelectFilter = viewModel::setSpamFilter,
              onBack = { navController.popBackStack() },
              onOpenConversation = { id -> navController.navigate(AppRoutes.thread(id)) },
              onOpenBlockingRules = { navController.navigate(AppRoutes.RULES) },
              onOpenSimulator = { showSimulatorSheet = true },
              onOpenSpamSettings = {
                navController.navigate(AppRoutes.settings(SettingsSection.SPAM))
              },
              onAnalyzeSpam = viewModel::analyzeMatchedSpam,
              onDismissAnalysis = viewModel::dismissAnalysisReport,
              onApplySuggestion = viewModel::applyPatternSuggestion,
              onApplyAllSuggestions = viewModel::applyAllPatternSuggestions,
              onEmptySpam = viewModel::emptySpamFolder,
              onPurgeExpiredNow = viewModel::purgeExpiredSpamNow,
              onMarkNotSpam = viewModel::markNotSpam,
              onDeleteConversation = viewModel::deleteConversation,
            )
          }

          composable(AppRoutes.RULES) {
            BlockingRulesScreen(
              rules = rules,
              whitelist = whitelist,
              spamStats = spamStats,
              spamProtectionEnabled = settings.spamProtectionEnabled,
              onEnableSpamProtection = { viewModel.setSpamProtectionEnabled(true) },
              onBack = { navController.popBackStack() },
              onSaveRule = viewModel::saveBlockingRule,
              onToggleRule = viewModel::toggleRuleEnabled,
              onDeleteRule = viewModel::deleteRule,
              onRemoveWhitelist = viewModel::removeWhitelistEntry,
              onPreviewDraftMatch = viewModel::previewDraftRuleMatch,
              onExportToUri = viewModel::exportRulesToUri,
              onImportFromUri = viewModel::importRulesFromUri,
              onGetRulesJson = viewModel::getRulesJsonString,
              onShowMessage = viewModel::showMessage,
            )
          }

          composable(
            route = AppRoutes.THREAD,
            arguments = listOf(navArgument("conversationId") { type = NavType.LongType }),
          ) { entry ->
            val conversationId = entry.arguments?.getLong("conversationId") ?: 0L
            val conversation by
              viewModel.observeConversation(conversationId).collectAsStateWithLifecycle(null)
            val messages by
              viewModel.observeMessages(conversationId).collectAsStateWithLifecycle(emptyList())

            LaunchedEffect(conversationId) { viewModel.markConversationRead(conversationId) }

            ConversationScreen(
              conversation = conversation,
              messages = messages,
              settings = settings,
              showBackButton = true,
              onBack = { navController.popBackStack() },
              onSendMessage = { body -> viewModel.sendMessage(conversationId, body) },
              onSimulateIncomingReply = { addr, body ->
                viewModel.simulateIncomingMessage(addr, body)
              },
              onToggleMute = { conversation?.let(viewModel::toggleMute) },
              onArchive = { viewModel.archiveConversation(conversationId) },
              onBlockAndReportSpam = { viewModel.blockAndReportSpam(conversationId) },
              onMarkNotSpam = { viewModel.markNotSpam(conversationId) },
              onDelete = { viewModel.deleteConversation(conversationId) },
              onTextScaleChanged = viewModel::setMessageTextScale,
              onShowMessage = viewModel::showMessage,
              rules = rules,
            )
          }

          composable(
            route = AppRoutes.SETTINGS,
            arguments = listOf(navArgument("section") { type = NavType.StringType }),
          ) { entry ->
            val sectionName = entry.arguments?.getString("section") ?: SettingsSection.ROOT.name
            val section =
              SettingsSection.entries.firstOrNull { it.name == sectionName }
                ?: SettingsSection.ROOT

            SettingsScreen(
              section = section,
              settings = settings,
              isDefaultSmsApp = isDefaultSmsApp,
              activeRuleCount = activeRuleCount,
              viewModel = viewModel,
              onNavigateSection = { next -> navController.navigate(AppRoutes.settings(next)) },
              onOpenBlockingRules = { navController.navigate(AppRoutes.RULES) },
              onRequestDefaultSms = requestDefaultSmsFlow,
              onSyncDeviceSms = {
                if (DefaultSmsHelper.hasSmsPermissions(context)) {
                  viewModel.syncDeviceSmsIfPermitted()
                } else {
                  permissionsLauncher.launch(
                    arrayOf(
                      Manifest.permission.READ_SMS,
                      Manifest.permission.RECEIVE_SMS,
                      Manifest.permission.SEND_SMS,
                      Manifest.permission.READ_CONTACTS,
                    )
                  )
                }
              },
              onExportRulesToUri = viewModel::exportRulesToUri,
              onImportRulesFromUri = viewModel::importRulesFromUri,
              onBack = { navController.popBackStack() },
            )
          }
        }
      }
    }
  }

  if (showSimulatorSheet) {
    SimulateSmsSheet(
      onDismiss = { showSimulatorSheet = false },
      onEvaluatePreview = viewModel::previewRuleEvaluation,
      onSimulate = viewModel::simulateIncomingMessage,
    )
  }

  if (showNewChatSheet) {
    NewConversationSheet(
      deviceContacts = deviceContacts,
      recentContacts = inboxConversations + archivedConversations,
      onRefreshContacts = viewModel::refreshDeviceContacts,
      onDismiss = { showNewChatSheet = false },
      onStartChat = { number, name ->
        scope.launch {
          val id = viewModel.startOrOpenConversation(number, name)
          navController.navigate(AppRoutes.thread(id))
        }
      },
    )
  }

  pendingRetroactive?.let { pending ->
    RetroactiveMatchDialog(
      pending = pending,
      onConfirmMove = viewModel::confirmRetroactiveMove,
      onKeepInInbox = viewModel::dismissRetroactiveMove,
    )
  }
}
