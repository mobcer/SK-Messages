package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.data.SpamStats
import com.example.data.local.BlockingRuleEntity
import com.example.data.local.WhitelistedSenderEntity
import com.example.domain.spam.CountryCatalog
import com.example.domain.spam.PhoneNumberNormalizer
import com.example.domain.spam.RuleType
import com.example.domain.spam.SpamRuleMatcher
import com.example.ui.components.SpamStatsSummaryCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.localizedDescription
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.localizedShortTag
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockingRulesScreen(
  rules: List<BlockingRuleEntity>,
  whitelist: List<WhitelistedSenderEntity>,
  spamStats: SpamStats,
  spamProtectionEnabled: Boolean,
  onEnableSpamProtection: () -> Unit,
  onBack: () -> Unit,
  onSaveRule: (BlockingRuleEntity) -> Unit,
  onToggleRule: (Long, Boolean) -> Unit,
  onDeleteRule: (BlockingRuleEntity) -> Unit,
  onRemoveWhitelist: (String) -> Unit,
  onPreviewDraftMatch: (String, String, BlockingRuleEntity) -> Boolean,
  onExportToUri: (Uri) -> Unit,
  onImportFromUri: (Uri) -> Unit,
  onGetRulesJson: suspend () -> String,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val s = LocalAppStrings.current
  val scope = rememberCoroutineScope()
  var selectedTab by remember { mutableIntStateOf(0) }
  var editingRule by remember { mutableStateOf<BlockingRuleEntity?>(null) }
  var showBuilderSheet by remember { mutableStateOf(false) }
  var overflowExpanded by remember { mutableStateOf(false) }

  val exportLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) {
      uri ->
      if (uri != null) onExportToUri(uri)
    }

  val importLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) onImportFromUri(uri)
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
          IconButton(onClick = onBack, modifier = Modifier.testTag("rules_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.back)
          }
        },
        title = {
          Column {
            Text(s.blockedNumbersAndRulesTitle, style = MaterialTheme.typography.titleLarge)
            Text(
              text = s.blockedRulesSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        actions = {
          IconButton(
            onClick = { exportLauncher.launch("sk-messages-rules-backup.json") },
            modifier = Modifier.testTag("export_rules_button"),
          ) {
            Icon(Icons.Default.FileUpload, contentDescription = s.exportRulesJsonDesc)
          }
          Box {
            IconButton(
              onClick = { overflowExpanded = true },
              modifier = Modifier.testTag("rules_overflow_button"),
            ) {
              Icon(Icons.Default.MoreVert, contentDescription = s.ruleBackupOptionsDesc)
            }
            DropdownMenu(
              expanded = overflowExpanded,
              onDismissRequest = { overflowExpanded = false },
            ) {
              DropdownMenuItem(
                text = { Text(s.exportRulesJsonFile) },
                leadingIcon = { Icon(Icons.Default.FileUpload, contentDescription = null) },
                onClick = {
                  overflowExpanded = false
                  exportLauncher.launch("sk-messages-rules-backup.json")
                },
              )
              DropdownMenuItem(
                text = { Text(s.importRulesJsonFile) },
                leadingIcon = { Icon(Icons.Default.FileDownload, contentDescription = null) },
                onClick = {
                  overflowExpanded = false
                  importLauncher.launch(arrayOf("application/json", "text/plain"))
                },
              )
              DropdownMenuItem(
                text = { Text(s.copyRulesJsonClipboard) },
                leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                onClick = {
                  overflowExpanded = false
                  scope.launch {
                    val json = onGetRulesJson()
                    val clipboard =
                      context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText(s.appName, json))
                    onShowMessage(s.copiedRulesClipboardSnackbar(rules.size))
                  }
                },
              )
            }
          }
        },
      )
    },
    floatingActionButton = {
      if (selectedTab == 0) {
        ExtendedFloatingActionButton(
          onClick = {
            editingRule = null
            showBuilderSheet = true
          },
          icon = { Icon(Icons.Default.Add, contentDescription = null) },
          text = { Text(s.addBlockingRule) },
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.navigationBarsPadding().testTag("add_rule_fab"),
        )
      }
    },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      SpamStatsSummaryCard(
        stats = spamStats,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
      )
      if (!spamProtectionEnabled) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.Warning,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = s.spamPausedBanner,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onEnableSpamProtection) { Text(s.turnOn) }
          }
        }
      }

      PrimaryTabRow(selectedTabIndex = selectedTab) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text(s.tabRules(rules.size)) },
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text(s.tabTrusted(whitelist.size)) },
        )
      }

      if (selectedTab == 0) {
        if (rules.isEmpty()) {
          Box(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
              )
              Text(text = s.noRulesTitle, style = MaterialTheme.typography.titleMedium)
              Text(
                text = s.noRulesBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Button(
                onClick = {
                  editingRule = null
                  showBuilderSheet = true
                }
              ) {
                Text(s.createFirstRule)
              }
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(rules, key = { it.id }) { rule ->
              RuleCard(
                rule = rule,
                onClick = {
                  editingRule = rule
                  showBuilderSheet = true
                },
                onToggle = { enabled -> onToggleRule(rule.id, enabled) },
                onDelete = { onDeleteRule(rule) },
              )
            }
          }
        }
      } else {
        if (whitelist.isEmpty()) {
          Box(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = s.noWhitelistBody,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(whitelist, key = { it.normalizedAddress }) { entry ->
              Card(
                colors =
                  CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                  )
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = entry.displayAddress,
                      style =
                        MaterialTheme.typography.titleSmall.copy(
                          fontFamily = MonoFontFamily,
                          textDirection = TextDirection.Ltr,
                        ),
                    )
                    Text(
                      text = s.alwaysAllowedInInbox,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  IconButton(onClick = { onRemoveWhitelist(entry.normalizedAddress) }) {
                    Icon(
                      imageVector = Icons.Default.DeleteOutline,
                      contentDescription = s.removeTrustedSenderDesc,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showBuilderSheet) {
    GuidedRuleBuilderSheet(
      initialRule = editingRule,
      onDismiss = { showBuilderSheet = false },
      onPreviewDraftMatch = onPreviewDraftMatch,
      onSave = { rule ->
        onSaveRule(rule)
        showBuilderSheet = false
      },
    )
  }
}

@Composable
private fun RuleCard(
  rule: BlockingRuleEntity,
  onClick: () -> Unit,
  onToggle: (Boolean) -> Unit,
  onDelete: () -> Unit,
) {
  val s = LocalAppStrings.current
  val patternPreview =
    when (rule.ruleType) {
      RuleType.ALLOW_EXCEPTION ->
        if (rule.rangeEnd == "KEYWORD") s.allowTextPreview(rule.pattern)
        else s.allowNumberPreview(rule.pattern)
      RuleType.COUNTRY_CODE ->
        if (rule.pattern.startsWith("+")) "${rule.pattern} •••" else "+${rule.pattern} •••"
      RuleType.PREFIX -> "${rule.pattern}*"
      RuleType.SUFFIX -> "*${rule.pattern}"
      RuleType.SERIES_CONTAINS -> "*${rule.pattern}*"
      RuleType.NUMBER_RANGE -> {
        val p = rule.prefixForRange?.takeIf { it.isNotBlank() } ?: ""
        "$p[${rule.pattern} – ${rule.rangeEnd.orEmpty()}]"
      }
      RuleType.EXACT -> rule.pattern
      RuleType.KEYWORD -> "\"${rule.pattern}\""
      RuleType.LINK_DOMAIN ->
        if (rule.pattern.trim() == "*") s.anyWebLinkLabel else rule.pattern
    }

  val isNumericPatternPreview =
    rule.ruleType in
      listOf(
        RuleType.COUNTRY_CODE,
        RuleType.PREFIX,
        RuleType.SUFFIX,
        RuleType.SERIES_CONTAINS,
        RuleType.NUMBER_RANGE,
        RuleType.EXACT,
      ) || (rule.ruleType == RuleType.LINK_DOMAIN && rule.pattern.trim() != "*")

  val badgeContainer =
    when (rule.ruleType) {
      RuleType.ALLOW_EXCEPTION -> MaterialTheme.colorScheme.primaryContainer
      RuleType.COUNTRY_CODE -> MaterialTheme.colorScheme.tertiaryContainer
      RuleType.KEYWORD,
      RuleType.LINK_DOMAIN -> MaterialTheme.colorScheme.secondaryContainer
      else -> MaterialTheme.colorScheme.errorContainer
    }
  val badgeContent =
    when (rule.ruleType) {
      RuleType.ALLOW_EXCEPTION -> MaterialTheme.colorScheme.onPrimaryContainer
      RuleType.COUNTRY_CODE -> MaterialTheme.colorScheme.onTertiaryContainer
      RuleType.KEYWORD,
      RuleType.LINK_DOMAIN -> MaterialTheme.colorScheme.onSecondaryContainer
      else -> MaterialTheme.colorScheme.onErrorContainer
    }

  Card(
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (rule.isEnabled) MaterialTheme.colorScheme.surfaceContainerLow
          else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f)
      ),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(color = badgeContainer, shape = RoundedCornerShape(8.dp)) {
            Text(
              text = rule.ruleType.localizedShortTag(s.isFarsi),
              style = MaterialTheme.typography.labelSmall,
              color = badgeContent,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          if (rule.matchCount > 0) {
            Text(
              text = s.filteredCount(rule.matchCount),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Text(
          text = patternPreview,
          style =
            MaterialTheme.typography.titleMedium.copy(
              fontFamily = MonoFontFamily,
              textDirection =
                if (isNumericPatternPreview) TextDirection.Ltr else TextDirection.Content,
            ),
          fontWeight = FontWeight.SemiBold,
        )
        if (rule.label.isNotBlank()) {
          Text(
            text = rule.label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Switch(checked = rule.isEnabled, onCheckedChange = onToggle)
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Default.DeleteOutline,
          contentDescription = s.deleteRuleDesc,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GuidedRuleBuilderSheet(
  initialRule: BlockingRuleEntity?,
  onDismiss: () -> Unit,
  onPreviewDraftMatch: (String, String, BlockingRuleEntity) -> Boolean,
  onSave: (BlockingRuleEntity) -> Unit,
) {
  val s = LocalAppStrings.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var ruleType by remember(initialRule) {
    mutableStateOf(initialRule?.ruleType ?: RuleType.PREFIX)
  }
  var pattern by remember(initialRule) { mutableStateOf(initialRule?.pattern ?: "") }
  var rangeEnd by remember(initialRule) { mutableStateOf(initialRule?.rangeEnd ?: "") }
  var rangePrefix by remember(initialRule) { mutableStateOf(initialRule?.prefixForRange ?: "") }
  var wholeWordOnly by remember(initialRule) {
    mutableStateOf(initialRule?.rangeEnd == "WHOLE_WORD")
  }
  var allowSubtypeKeyword by remember(initialRule) {
    mutableStateOf(initialRule?.rangeEnd == "KEYWORD")
  }
  var label by remember(initialRule) { mutableStateOf(initialRule?.label ?: "") }
  var countrySearch by remember { mutableStateOf("") }
  var testNumber by remember { mutableStateOf("+18005550142") }
  var testBody by remember { mutableStateOf("URGENT: Claim your gift card at bit.ly/claim") }

  val filteredCountries =
    remember(countrySearch, s.isFarsi) {
      CountryCatalog.countries.filter {
        countrySearch.isBlank() ||
          it.name.contains(countrySearch, ignoreCase = true) ||
          it.localizedName(s.isFarsi).contains(countrySearch, ignoreCase = true) ||
          it.dialCode.contains(countrySearch)
      }
    }

  val draftRule =
    remember(
      initialRule,
      ruleType,
      pattern,
      rangeEnd,
      rangePrefix,
      wholeWordOnly,
      allowSubtypeKeyword,
      label,
    ) {
      val cleanPattern =
        when (ruleType) {
          RuleType.COUNTRY_CODE -> {
            val d = pattern.filter { it.isDigit() }
            if (d.isEmpty()) "" else "+$d"
          }
          RuleType.NUMBER_RANGE -> pattern.filter { it.isDigit() }
          RuleType.EXACT,
          RuleType.KEYWORD,
          RuleType.LINK_DOMAIN -> pattern.trim()
          RuleType.ALLOW_EXCEPTION ->
            if (allowSubtypeKeyword) pattern.trim()
            else PhoneNumberNormalizer.normalizePattern(pattern)
          else -> PhoneNumberNormalizer.normalizePattern(pattern)
        }
      val resolvedRangeEnd =
        when (ruleType) {
          RuleType.NUMBER_RANGE -> rangeEnd.filter { it.isDigit() }
          RuleType.KEYWORD -> if (wholeWordOnly) "WHOLE_WORD" else null
          RuleType.ALLOW_EXCEPTION -> if (allowSubtypeKeyword) "KEYWORD" else "NUMBER"
          else -> null
        }
      BlockingRuleEntity(
        id = initialRule?.id ?: 0L,
        label = label.trim(),
        ruleType = ruleType,
        pattern = cleanPattern,
        rangeEnd = resolvedRangeEnd,
        prefixForRange =
          if (ruleType == RuleType.NUMBER_RANGE)
            PhoneNumberNormalizer.normalizePattern(rangePrefix)
          else null,
        isEnabled = initialRule?.isEnabled ?: true,
        matchCount = initialRule?.matchCount ?: 0,
        createdAt = initialRule?.createdAt ?: System.currentTimeMillis(),
      )
    }

  val isValid =
    when (ruleType) {
      RuleType.NUMBER_RANGE ->
        draftRule.pattern.isNotEmpty() && !draftRule.rangeEnd.isNullOrEmpty()
      else -> draftRule.pattern.isNotEmpty()
    }

  val liveMatch =
    remember(testNumber, testBody, draftRule, isValid) {
      isValid && onPreviewDraftMatch(testNumber, testBody, draftRule)
    }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = if (initialRule == null) s.createBlockingRule else s.editBlockingRule,
        style = MaterialTheme.typography.titleLarge,
      )

      Text(
        text = s.stepChooseMatch,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        RuleType.entries.forEach { type ->
          FilterChip(
            selected = ruleType == type,
            onClick = {
              ruleType = type
              when (type) {
                RuleType.COUNTRY_CODE -> {
                  if (!pattern.startsWith("+")) pattern = "+44"
                  testNumber = "+447700900123"
                }
                RuleType.PREFIX -> testNumber = "+18005550142"
                RuleType.SUFFIX -> testNumber = "09123450000"
                RuleType.NUMBER_RANGE -> testNumber = "+15550148"
                RuleType.KEYWORD ->
                  testBody =
                    if (s.isFarsi) "تبریک! جایزه ویژه شما آماده است bit.ly/claim"
                    else "URGENT: Claim your gift card at bit.ly/claim"
                RuleType.LINK_DOMAIN -> testBody = "Track your parcel at bit.ly/pkg99"
                RuleType.ALLOW_EXCEPTION -> testNumber = "+18005550199"
                else -> Unit
              }
            },
            label = { Text(type.localizedShortTag(s.isFarsi)) },
          )
        }
      }

      Text(
        text = ruleType.localizedDescription(s.isFarsi),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      when (ruleType) {
        RuleType.ALLOW_EXCEPTION -> {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = !allowSubtypeKeyword,
              onClick = { allowSubtypeKeyword = false },
              label = { Text(s.trustedNumberPrefixChip) },
            )
            FilterChip(
              selected = allowSubtypeKeyword,
              onClick = { allowSubtypeKeyword = true },
              label = { Text(s.trustedKeywordChip) },
            )
          }
          OutlinedTextField(
            value = pattern,
            onValueChange = { pattern = it },
            label = {
              Text(
                if (allowSubtypeKeyword) s.allowedPhraseLabel else s.allowedNumberPrefixLabel
              )
            },
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                fontFamily = MonoFontFamily,
                textDirection =
                  if (allowSubtypeKeyword) TextDirection.Content else TextDirection.Ltr,
              ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("rule_pattern_input"),
          )
        }

        RuleType.COUNTRY_CODE -> {
          OutlinedTextField(
            value = pattern,
            onValueChange = { pattern = it },
            label = { Text(s.countryDialCodeLabel) },
            leadingIcon = { Icon(Icons.Default.Public, contentDescription = null) },
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                fontFamily = MonoFontFamily,
                textDirection = TextDirection.Ltr,
              ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("rule_pattern_input"),
          )
          OutlinedTextField(
            value = countrySearch,
            onValueChange = { countrySearch = it },
            label = { Text(s.quickPickCountryLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            filteredCountries.take(10).forEach { country ->
              AssistChip(
                onClick = {
                  pattern = country.dialCode
                  if (label.isBlank()) {
                    label = s.countryBlockSuffix(country.localizedName(s.isFarsi))
                  }
                },
                label = { Text("${country.dialCode} ${country.isoCode}") },
              )
            }
          }
        }

        RuleType.PREFIX,
        RuleType.SUFFIX,
        RuleType.SERIES_CONTAINS -> {
          val fieldLabel =
            when (ruleType) {
              RuleType.PREFIX -> s.startsWithLabel
              RuleType.SUFFIX -> s.endsWithLabel
              else -> s.seriesContainsLabel
            }
          OutlinedTextField(
            value = pattern,
            onValueChange = { pattern = it },
            label = { Text(fieldLabel) },
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                fontFamily = MonoFontFamily,
                textDirection = TextDirection.Ltr,
              ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("rule_pattern_input"),
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = s.wildcardHelpers,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AssistChip(onClick = { pattern += "*" }, label = { Text(s.anyDigitsChip) })
            AssistChip(onClick = { pattern += "?" }, label = { Text(s.oneDigitChip) })
          }
        }

        RuleType.NUMBER_RANGE -> {
          OutlinedTextField(
            value = rangePrefix,
            onValueChange = { rangePrefix = it },
            label = { Text(s.rangePrefixLabel) },
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                fontFamily = MonoFontFamily,
                textDirection = TextDirection.Ltr,
              ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = pattern,
              onValueChange = { pattern = it },
              label = { Text(s.rangeStartLabel) },
              textStyle =
                MaterialTheme.typography.bodyLarge.copy(
                  fontFamily = MonoFontFamily,
                  textDirection = TextDirection.Ltr,
                ),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("rule_range_start_input"),
            )
            OutlinedTextField(
              value = rangeEnd,
              onValueChange = { rangeEnd = it },
              label = { Text(s.rangeEndLabel) },
              textStyle =
                MaterialTheme.typography.bodyLarge.copy(
                  fontFamily = MonoFontFamily,
                  textDirection = TextDirection.Ltr,
                ),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("rule_range_end_input"),
            )
          }
        }

        RuleType.EXACT -> {
          OutlinedTextField(
            value = pattern,
            onValueChange = { pattern = it },
            label = { Text(s.exactNumberLabel) },
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                fontFamily = MonoFontFamily,
                textDirection = TextDirection.Ltr,
              ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("rule_pattern_input"),
          )
        }

        RuleType.KEYWORD -> {
          OutlinedTextField(
            value = pattern,
            onValueChange = { pattern = it },
            label = { Text(s.keywordsLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("rule_pattern_input"),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(text = s.matchWholeWordsOnly, style = MaterialTheme.typography.bodyMedium)
            Switch(checked = wholeWordOnly, onCheckedChange = { wholeWordOnly = it })
          }
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            s.keywordPresets.forEach { preset ->
              AssistChip(onClick = { pattern = preset }, label = { Text(preset) })
            }
          }
        }

        RuleType.LINK_DOMAIN -> {
          OutlinedTextField(
            value = pattern,
            onValueChange = { pattern = it },
            label = { Text(s.domainLabel) },
            leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                fontFamily = MonoFontFamily,
                textDirection = TextDirection.Ltr,
              ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("rule_pattern_input"),
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AssistChip(onClick = { pattern = "*" }, label = { Text(s.blockAllLinksChip) })
            AssistChip(onClick = { pattern = "bit.ly" }, label = { Text("bit.ly") })
            AssistChip(onClick = { pattern = "tinyurl.com" }, label = { Text("tinyurl.com") })
            AssistChip(onClick = { pattern = ".xyz" }, label = { Text(".xyz") })
          }
        }
      }

      OutlinedTextField(
        value = label,
        onValueChange = { label = it },
        label = { Text(s.ruleLabelOptional) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("rule_label_input"),
      )

      HorizontalDivider()

      Text(
        text = s.stepLiveTest,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )

      OutlinedTextField(
        value = testNumber,
        onValueChange = { testNumber = it },
        label = { Text(s.sampleSenderNumber) },
        textStyle =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = MonoFontFamily,
            textDirection = TextDirection.Ltr,
          ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("rule_test_number_input"),
      )

      if (ruleType in listOf(RuleType.KEYWORD, RuleType.LINK_DOMAIN, RuleType.ALLOW_EXCEPTION)) {
        OutlinedTextField(
          value = testBody,
          onValueChange = { testBody = it },
          label = { Text(s.sampleMessageText) },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("rule_test_body_input"),
        )
      }

      Surface(
        color =
          if (liveMatch) {
            if (ruleType == RuleType.ALLOW_EXCEPTION) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.errorContainer
          } else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector =
              if (liveMatch && ruleType != RuleType.ALLOW_EXCEPTION) Icons.Default.Shield
              else Icons.Default.CheckCircle,
            contentDescription = null,
            tint =
              if (liveMatch && ruleType != RuleType.ALLOW_EXCEPTION) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text =
                if (!isValid) s.enterRuleToTest
                else if (liveMatch && ruleType == RuleType.ALLOW_EXCEPTION) s.liveAllowedMsg
                else if (liveMatch) s.liveMatchedMsg
                else s.liveNoMatchMsg,
              style = MaterialTheme.typography.titleSmall,
            )
            if (isValid) {
              Text(
                text = SpamRuleMatcher.formatReason(draftRule, s.isFarsi),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Button(
        onClick = { onSave(draftRule) },
        enabled = isValid,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_rule_button"),
      ) {
        Text(if (initialRule == null) s.saveRule else s.updateRule)
      }
    }
  }
}
