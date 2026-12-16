package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.CalculatorTab
import com.example.export.ReportExporter
import com.example.ui.components.AllocationDonutCard
import com.example.ui.components.BreakdownTableCard
import com.example.ui.components.GrowthOverTimeCard
import com.example.ui.components.InputControlsCard
import com.example.ui.components.ResultsSummaryCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
  viewModel: CalculatorViewModel,
  isDarkMode: Boolean,
  onToggleDarkMode: () -> Unit,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val pdfErrorMsg = stringResource(R.string.pdf_share_error)
  val whatsappErrorMsg = stringResource(R.string.whatsapp_share_error)

  val onExportPdf: () -> Unit = {
    val ok = ReportExporter.exportAndSharePdf(context, uiState.result)
    if (!ok) {
      scope.launch { snackbarHostState.showSnackbar(pdfErrorMsg) }
    }
  }

  val onShareWhatsApp: () -> Unit = {
    val ok = ReportExporter.shareOnWhatsApp(context, uiState.result)
    if (!ok) {
      scope.launch { snackbarHostState.showSnackbar(whatsappErrorMsg) }
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
        CenterAlignedTopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = stringResource(R.string.compounding_badge),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          },
          actions = {
            IconButton(
              onClick = onToggleDarkMode,
              modifier = Modifier.testTag("dark_mode_toggle"),
            ) {
              Icon(
                imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = stringResource(R.string.dark_mode_toggle_desc),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          },
          colors =
            TopAppBarDefaults.centerAlignedTopAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface,
            ),
        )

        PrimaryTabRow(
          selectedTabIndex = uiState.activeTab.ordinal,
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = MaterialTheme.colorScheme.primary,
        ) {
          CalculatorTab.entries.forEach { tab ->
            val tag = if (tab == CalculatorTab.SIP) "tab_sip" else "tab_lumpsum"
            Tab(
              selected = uiState.activeTab == tab,
              onClick = { viewModel.selectTab(tab) },
              modifier = Modifier.testTag(tag),
              text = {
                Text(
                  text = tab.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight =
                    if (uiState.activeTab == tab) FontWeight.Bold else FontWeight.Medium,
                )
              },
            )
          }
        }
      }
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      val isWideLayout = maxWidth >= 840.dp

      if (isWideLayout) {
        // Two-pane desktop / tablet dashboard
        Row(
          modifier =
            Modifier
              .fillMaxSize()
              .widthIn(max = 1280.dp)
              .padding(horizontal = 24.dp, vertical = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
          Column(
            modifier =
              Modifier
                .weight(0.45f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            InputControlsCard(
              state = uiState,
              onAmountSliderChange = viewModel::onAmountSliderChange,
              onAmountInputChange = viewModel::onAmountInputChange,
              onAmountPresetSelect = viewModel::onAmountPresetSelect,
              onAmountBlur = viewModel::normalizeAmountInputOnBlur,
              onRateSliderChange = viewModel::onRateSliderChange,
              onRateInputChange = viewModel::onRateInputChange,
              onRateBlur = viewModel::normalizeRateInputOnBlur,
              onDurationUnitChange = viewModel::onDurationUnitChange,
              onDurationMonthsSliderChange = viewModel::onDurationMonthsSliderChange,
              onDurationInputChange = viewModel::onDurationInputChange,
              onDurationBlur = viewModel::normalizeDurationInputOnBlur,
              onStepUpToggle = viewModel::onStepUpToggle,
              onStepUpModeChange = viewModel::onStepUpModeChange,
              onStepUpSliderChange = viewModel::onStepUpSliderChange,
              onStepUpInputChange = viewModel::onStepUpInputChange,
            )
            Spacer(modifier = Modifier.height(16.dp))
          }

          Column(
            modifier =
              Modifier
                .weight(0.55f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            ResultsSummaryCard(
              result = uiState.result,
              onExportPdf = onExportPdf,
              onShareWhatsApp = onShareWhatsApp,
            )
            AllocationDonutCard(result = uiState.result)
            GrowthOverTimeCard(result = uiState.result)
            BreakdownTableCard(result = uiState.result)
            Spacer(modifier = Modifier.height(16.dp))
          }
        }
      } else {
        // Single-column mobile / compact layout
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .widthIn(max = 640.dp)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          InputControlsCard(
            state = uiState,
            onAmountSliderChange = viewModel::onAmountSliderChange,
            onAmountInputChange = viewModel::onAmountInputChange,
            onAmountPresetSelect = viewModel::onAmountPresetSelect,
            onAmountBlur = viewModel::normalizeAmountInputOnBlur,
            onRateSliderChange = viewModel::onRateSliderChange,
            onRateInputChange = viewModel::onRateInputChange,
            onRateBlur = viewModel::normalizeRateInputOnBlur,
            onDurationUnitChange = viewModel::onDurationUnitChange,
            onDurationMonthsSliderChange = viewModel::onDurationMonthsSliderChange,
            onDurationInputChange = viewModel::onDurationInputChange,
            onDurationBlur = viewModel::normalizeDurationInputOnBlur,
            onStepUpToggle = viewModel::onStepUpToggle,
            onStepUpModeChange = viewModel::onStepUpModeChange,
            onStepUpSliderChange = viewModel::onStepUpSliderChange,
            onStepUpInputChange = viewModel::onStepUpInputChange,
          )
          ResultsSummaryCard(
            result = uiState.result,
            onExportPdf = onExportPdf,
            onShareWhatsApp = onShareWhatsApp,
          )
          AllocationDonutCard(result = uiState.result)
          GrowthOverTimeCard(result = uiState.result)
          BreakdownTableCard(result = uiState.result)
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}
