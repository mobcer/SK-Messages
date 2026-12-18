package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ConversationEntity
import com.example.data.preferences.SwipeAction
import com.example.domain.spam.PatternSuggestion
import com.example.domain.spam.SpamAnalysisReport
import com.example.domain.spam.SpamRuleMatcher
import com.example.ui.SpamFilterCategory
import com.example.ui.components.ConversationListItem
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpamAndBlockedScreen(
  spamConversations: List<ConversationEntity>,
  activeFilter: SpamFilterCategory,
  activeRuleCount: Int,
  autoPurgeDays: Int,
  analysisReport: SpamAnalysisReport?,
  onSelectFilter: (SpamFilterCategory) -> Unit,
  onBack: () -> Unit,
  onOpenConversation: (Long) -> Unit,
  onOpenBlockingRules: () -> Unit,
  onOpenSimulator: () -> Unit,
  onOpenSpamSettings: () -> Unit,
  onAnalyzeSpam: () -> Unit,
  onDismissAnalysis: () -> Unit,
  onApplySuggestion: (PatternSuggestion) -> Unit,
  onApplyAllSuggestions: () -> Unit,
  onEmptySpam: () -> Unit,
  onPurgeExpiredNow: () -> Unit,
  onMarkNotSpam: (Long) -> Unit,
  onDeleteConversation: (Long) -> Unit,
  selectedConversationId: Long? = null,
) {
  val s = LocalAppStrings.current
  var menuExpanded by remember { mutableStateOf(false) }
  var confirmEmptyDialog by remember { mutableStateOf(false) }

  Scaffold(
    contentWindowInsets = WindowInsets.statusBars,
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
          ),
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("spam_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.back)
          }
        },
        title = {
          Column {
            Text(
              text = s.navSpamBlocked,
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = s.spamRulesSubtitle(activeRuleCount, autoPurgeDays),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        actions = {
          IconButton(
            onClick = onAnalyzeSpam,
            modifier = Modifier.testTag("spam_analyze_icon_button"),
          ) {
            Icon(
              imageVector = Icons.Default.QueryStats,
              contentDescription = s.analyzeSpamPatternsDesc,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onOpenSimulator,
            modifier = Modifier.testTag("spam_simulator_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Science,
              contentDescription = s.simulateSms,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onOpenBlockingRules,
            modifier = Modifier.testTag("spam_open_rules_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Tune,
              contentDescription = s.navBlockingRules,
            )
          }
          Box {
            IconButton(
              onClick = { menuExpanded = true },
              modifier = Modifier.testTag("spam_overflow_button"),
            ) {
              Icon(Icons.Default.MoreVert, contentDescription = s.moreSpamOptions)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
              DropdownMenuItem(
                text = { Text(s.analyzeSpamMenu) },
                leadingIcon = { Icon(Icons.Default.QueryStats, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  onAnalyzeSpam()
                },
              )
              DropdownMenuItem(
                text = { Text(s.manageBlockingRules) },
                leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  onOpenBlockingRules()
                },
              )
              DropdownMenuItem(
                text = { Text(s.spamProtectionSettings) },
                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                onClick = {
                  menuExpanded = false
                  onOpenSpamSettings()
                },
              )
              if (autoPurgeDays > 0) {
                DropdownMenuItem(
                  text = { Text(s.purgeExpiredMenu(autoPurgeDays)) },
                  leadingIcon = { Icon(Icons.Default.DeleteSweep, contentDescription = null) },
                  onClick = {
                    menuExpanded = false
                    onPurgeExpiredNow()
                  },
                )
              }
              if (spamConversations.isNotEmpty()) {
                DropdownMenuItem(
                  text = { Text(s.emptySpamFolder) },
                  leadingIcon = {
                    Icon(
                      Icons.Default.DeleteSweep,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.error,
                    )
                  },
                  onClick = {
                    menuExpanded = false
                    confirmEmptyDialog = true
                  },
                )
              }
            }
          }
        },
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = onOpenBlockingRules,
        icon = { Icon(Icons.Default.Shield, contentDescription = null) },
        text = { Text(s.blockingRulesFab) },
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.navigationBarsPadding().testTag("manage_rules_fab"),
      )
    },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = s.spamSilentBanner,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
            )
          }
          if (spamConversations.isNotEmpty()) {
            FilledTonalButton(
              onClick = onAnalyzeSpam,
              modifier = Modifier.fillMaxWidth().height(42.dp).testTag("analyze_spam_button"),
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(s.analyzeSpamButton)
            }
          }
        }
      }

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SpamFilterCategory.entries.forEach { category ->
          FilterChip(
            selected = activeFilter == category,
            onClick = { onSelectFilter(category) },
            label = { Text(category.localizedLabel(s)) },
          )
        }
      }

      if (spamConversations.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize().padding(28.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_spam_empty),
              contentDescription = s.spamIllustrationDesc,
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(width = 200.dp, height = 150.dp).clip(RoundedCornerShape(20.dp)),
            )
            Text(
              text = s.noSpamTitle,
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = s.noSpamBody,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Button(onClick = onOpenBlockingRules) { Text(s.addRuleBtn) }
              OutlinedButton(onClick = onOpenSimulator) { Text(s.testSimulatorBtn) }
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(bottom = 96.dp),
        ) {
          items(spamConversations, key = { it.id }) { conv ->
            Column {
              ConversationListItem(
                conversation = conv,
                isSelected = conv.id == selectedConversationId,
                swipeLeftAction = SwipeAction.OFF,
                swipeRightAction = SwipeAction.OFF,
                onClick = { onOpenConversation(conv.id) },
                onLongClick = {},
                onSwipe = {},
              )
              Row(
                modifier = Modifier.fillMaxWidth().padding(start = 76.dp, end = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                TextButton(
                  onClick = { onMarkNotSpam(conv.id) },
                  modifier = Modifier.height(40.dp),
                ) {
                  Text(s.notSpam)
                }
                TextButton(
                  onClick = { onDeleteConversation(conv.id) },
                  modifier = Modifier.height(40.dp),
                ) {
                  Text(s.delete, color = MaterialTheme.colorScheme.error)
                }
              }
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

  if (confirmEmptyDialog) {
    AlertDialog(
      onDismissRequest = { confirmEmptyDialog = false },
      title = { Text(s.emptySpamDialogTitle) },
      text = {
        Text(s.emptySpamDialogBody(spamConversations.size))
      },
      confirmButton = {
        Button(
          onClick = {
            confirmEmptyDialog = false
            onEmptySpam()
          }
        ) {
          Text(s.deleteAll)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmEmptyDialog = false }) { Text(s.cancel) }
      },
    )
  }

  if (analysisReport != null) {
    SpamAnalysisSheet(
      report = analysisReport,
      onDismiss = onDismissAnalysis,
      onApplySuggestion = onApplySuggestion,
      onApplyAll = onApplyAllSuggestions,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpamAnalysisSheet(
  report: SpamAnalysisReport,
  onDismiss: () -> Unit,
  onApplySuggestion: (PatternSuggestion) -> Unit,
  onApplyAll: () -> Unit,
) {
  val s = LocalAppStrings.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.QueryStats,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = s.analysisTitle,
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = s.analysisSubtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = "${report.analyzedMessageCount}",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = s.statSpamTexts,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Column {
            Text(
              text = "${report.averageSpamRiskScore}%",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.error,
            )
            Text(
              text = s.statAvgRiskScore,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Column {
            Text(
              text = "${report.detectedUrlCount}",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = s.statLinksFound,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (report.topSignals.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          report.topSignals.forEach { signal ->
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = signal,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }
      }

      if (report.suggestions.isEmpty()) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text =
                if (report.analyzedMessageCount == 0) s.analysisEmptyMsg
                else s.analysisCoveredMsg,
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      } else {
        Text(
          text = s.suggestedRulesHeader(report.suggestions.size),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )

        LazyColumn(
          modifier = Modifier.fillMaxWidth().height(290.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(report.suggestions, key = { it.id }) { suggestion ->
            Card(
              colors =
                CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
              shape = RoundedCornerShape(14.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Surface(
                      color = MaterialTheme.colorScheme.errorContainer,
                      shape = RoundedCornerShape(6.dp),
                    ) {
                      Text(
                        text = suggestion.categoryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                    Text(
                      text = s.confidenceMatch(suggestion.confidencePercent, suggestion.methodTag),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                  Text(
                    text = SpamRuleMatcher.formatReason(suggestion.suggestedRule, s.isFarsi),
                    style =
                      MaterialTheme.typography.titleSmall.copy(
                        fontFamily = MonoFontFamily,
                        textDirection = TextDirection.Ltr,
                      ),
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = suggestion.evidenceSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                  onClick = { onApplySuggestion(suggestion) },
                  modifier = Modifier.height(40.dp).testTag("apply_suggestion_${suggestion.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(s.add)
                }
              }
            }
          }
        }

        if (report.suggestions.size > 1) {
          Button(
            onClick = onApplyAll,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("apply_all_suggestions_button"),
          ) {
            Text(s.addAllSuggestions(report.suggestions.size))
          }
        }
      }
    }
  }
}
