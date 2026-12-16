package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CalculationResult
import com.example.domain.CalculatorTab
import com.example.domain.IndianNumberFormatter
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun BreakdownTableCard(
  result: CalculationResult,
  modifier: Modifier = Modifier,
) {
  var showAllRows by remember(result.yearlyBreakdown.size) { mutableStateOf(false) }
  val allRows = result.yearlyBreakdown
  val showStepUpCol = result.tab == CalculatorTab.SIP && result.stepUpEnabled
  val visibleRows =
    if (showAllRows || allRows.size <= 12) allRows
    else allRows.take(10) + allRows.last()

  Surface(
    modifier = modifier.fillMaxWidth().testTag("breakdown_table_card"),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.table_breakdown_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${allRows.size} ${if (allRows.size == 1) "Period" else "Periods"}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      val hScroll = rememberScrollState()
      Column(
        modifier = Modifier.fillMaxWidth().horizontalScroll(hScroll),
      ) {
        // Table Header
        Row(
          modifier =
            Modifier
              .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small,
              )
              .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TableCellHeader("Period", Modifier.width(84.dp), TextAlign.Start)
          if (showStepUpCol) {
            TableCellHeader("Monthly SIP", Modifier.width(116.dp), TextAlign.End)
          }
          TableCellHeader("Invested", Modifier.width(126.dp), TextAlign.End)
          TableCellHeader("Returns", Modifier.width(126.dp), TextAlign.End)
          TableCellHeader("Maturity", Modifier.width(136.dp), TextAlign.End)
        }

        visibleRows.forEachIndexed { idx, row ->
          val isEllipsisBoundary =
            !showAllRows && allRows.size > 12 && idx == 10
          if (isEllipsisBoundary) {
            Text(
              text = "⋯  ${allRows.size - 11} intermediate years hidden  ⋯",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          }

          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = row.label,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.width(84.dp),
            )
            if (showStepUpCol) {
              Text(
                text = IndianNumberFormatter.formatCompact(row.monthlySip),
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.tertiary,
                textAlign = TextAlign.End,
                modifier = Modifier.width(116.dp),
              )
            }
            Text(
              text = IndianNumberFormatter.formatCompact(row.totalInvested),
              style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
              color = MaterialTheme.colorScheme.secondary,
              textAlign = TextAlign.End,
              modifier = Modifier.width(126.dp),
            )
            Text(
              text = IndianNumberFormatter.formatCompact(row.estimatedReturns),
              style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
              color = MaterialTheme.colorScheme.primary,
              textAlign = TextAlign.End,
              modifier = Modifier.width(126.dp),
            )
            Text(
              text = IndianNumberFormatter.formatCompact(row.maturityValue),
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                ),
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.End,
              modifier = Modifier.width(136.dp),
            )
          }
          if (idx < visibleRows.lastIndex) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
          }
        }
      }

      if (allRows.size > 12) {
        TextButton(
          onClick = { showAllRows = !showAllRows },
          modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp),
        ) {
          Text(
            text =
              if (showAllRows) "Show Compact View"
              else "Show All ${allRows.size} Periods",
          )
        }
      }
    }
  }
}

@Composable
private fun TableCellHeader(
  text: String,
  modifier: Modifier = Modifier,
  align: TextAlign = TextAlign.Start,
) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = align,
    modifier = modifier,
  )
}
