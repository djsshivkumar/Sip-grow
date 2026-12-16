package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CalculatorTab
import com.example.domain.CalculatorUiState
import com.example.domain.DurationUnit
import com.example.domain.IndianNumberFormatter
import com.example.domain.InvestmentCalculator
import com.example.domain.StepUpMode
import com.example.ui.theme.JetBrainsMonoFamily

private data class AmountPreset(val label: String, val amount: Double)

private val SipPresets =
  listOf(
    AmountPreset("₹2,000", 2_000.0),
    AmountPreset("₹5,000", 5_000.0),
    AmountPreset("₹10,000", 10_000.0),
    AmountPreset("₹25,000", 25_000.0),
    AmountPreset("₹50,000", 50_000.0),
    AmountPreset("₹1 L", 100_000.0),
    AmountPreset("₹5 L", 500_000.0),
  )

private val LumpSumPresets =
  listOf(
    AmountPreset("₹10,000", 10_000.0),
    AmountPreset("₹1 L", 100_000.0),
    AmountPreset("₹5 L", 500_000.0),
    AmountPreset("₹10 L", 1_000_000.0),
    AmountPreset("₹50 L", 5_000_000.0),
    AmountPreset("₹1 Cr", 10_000_000.0),
    AmountPreset("₹10 Cr", 100_000_000.0),
  )

@Composable
fun InputControlsCard(
  state: CalculatorUiState,
  onAmountSliderChange: (Float) -> Unit,
  onAmountInputChange: (String) -> Unit,
  onAmountPresetSelect: (Double) -> Unit,
  onAmountBlur: () -> Unit,
  onRateSliderChange: (Float) -> Unit,
  onRateInputChange: (String) -> Unit,
  onRateBlur: () -> Unit,
  onDurationUnitChange: (DurationUnit) -> Unit,
  onDurationMonthsSliderChange: (Float) -> Unit,
  onDurationInputChange: (String) -> Unit,
  onDurationBlur: () -> Unit,
  onStepUpToggle: (Boolean) -> Unit,
  onStepUpModeChange: (StepUpMode) -> Unit,
  onStepUpSliderChange: (Float) -> Unit,
  onStepUpInputChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // 1. Investment Amount (₹1 to ₹100 Crores)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val amountLabel =
          if (state.activeTab == CalculatorTab.SIP) {
            stringResource(R.string.monthly_investment_label)
          } else {
            stringResource(R.string.lumpsum_investment_label)
          }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = amountLabel,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.small,
          ) {
            Text(
              text = IndianNumberFormatter.formatLakhsCroresSubtitle(state.currentAmount),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                ),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        OutlinedTextField(
          value = state.currentAmountInput,
          onValueChange = onAmountInputChange,
          modifier =
            Modifier
              .fillMaxWidth()
              .testTag("amount_input")
              .onFocusChanged { if (!it.isFocused) onAmountBlur() },
          singleLine = true,
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.CurrencyRupee,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          suffix = {
            Text(
              text = IndianNumberFormatter.formatCurrency(state.currentAmount),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          textStyle =
            MaterialTheme.typography.titleMedium.copy(
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.SemiBold,
            ),
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Number,
              imeAction = ImeAction.Done,
            ),
          keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
          shape = MaterialTheme.shapes.medium,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )

        Slider(
          value = InvestmentCalculator.amountToSliderFraction(state.currentAmount),
          onValueChange = onAmountSliderChange,
          valueRange = 0f..1f,
          modifier = Modifier.fillMaxWidth().testTag("amount_slider"),
          colors =
            SliderDefaults.colors(
              thumbColor = MaterialTheme.colorScheme.primary,
              activeTrackColor = MaterialTheme.colorScheme.primary,
              inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "₹1",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "₹100 Crores",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        val presets = if (state.activeTab == CalculatorTab.SIP) SipPresets else LumpSumPresets
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
        ) {
          items(presets) { preset ->
            val selected = state.currentAmount == preset.amount
            FilterChip(
              selected = selected,
              onClick = { onAmountPresetSelect(preset.amount) },
              label = {
                Text(
                  text = preset.label,
                  style = MaterialTheme.typography.labelMedium,
                )
              },
              modifier = Modifier.heightIn(min = 48.dp),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // 2. Expected Annual Return Rate (1% to 100%)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.expected_return_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${IndianNumberFormatter.formatPercentage(state.annualRatePercent)} p.a.",
            style =
              MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
              ),
            color = MaterialTheme.colorScheme.primary,
          )
        }

        OutlinedTextField(
          value = state.annualRateInput,
          onValueChange = onRateInputChange,
          modifier =
            Modifier
              .fillMaxWidth()
              .testTag("rate_input")
              .onFocusChanged { if (!it.isFocused) onRateBlur() },
          singleLine = true,
          trailingIcon = {
            Icon(
              imageVector = Icons.Rounded.Percent,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          textStyle =
            MaterialTheme.typography.titleMedium.copy(
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.SemiBold,
            ),
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Decimal,
              imeAction = ImeAction.Done,
            ),
          keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
          shape = MaterialTheme.shapes.medium,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )

        Slider(
          value = state.annualRatePercent.toFloat(),
          onValueChange = onRateSliderChange,
          valueRange = InvestmentCalculator.MIN_RATE.toFloat()..InvestmentCalculator.MAX_RATE.toFloat(),
          modifier = Modifier.fillMaxWidth().testTag("rate_slider"),
          colors =
            SliderDefaults.colors(
              thumbColor = MaterialTheme.colorScheme.primary,
              activeTrackColor = MaterialTheme.colorScheme.primary,
              inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "1% p.a.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "100% p.a.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // 3. Time Period (1 month to 1000 months, with Years / Months toggle)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.time_period_label),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = IndianNumberFormatter.formatDuration(state.durationMonths),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }

          SingleChoiceSegmentedButtonRow {
            DurationUnit.entries.forEachIndexed { index, unit ->
              SegmentedButton(
                selected = state.durationUnit == unit,
                onClick = { onDurationUnitChange(unit) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = DurationUnit.entries.size),
                modifier = Modifier.testTag("duration_unit_${unit.name.lowercase()}"),
              ) {
                Text(
                  text = unit.label,
                  style = MaterialTheme.typography.labelMedium,
                )
              }
            }
          }
        }

        OutlinedTextField(
          value = state.durationInput,
          onValueChange = onDurationInputChange,
          modifier =
            Modifier
              .fillMaxWidth()
              .testTag("duration_input")
              .onFocusChanged { if (!it.isFocused) onDurationBlur() },
          singleLine = true,
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.CalendarMonth,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          suffix = {
            Text(
              text = state.durationUnit.label,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          textStyle =
            MaterialTheme.typography.titleMedium.copy(
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.SemiBold,
            ),
          keyboardOptions =
            KeyboardOptions(
              keyboardType =
                if (state.durationUnit == DurationUnit.YEARS) KeyboardType.Decimal
                else KeyboardType.Number,
              imeAction = ImeAction.Done,
            ),
          keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
          shape = MaterialTheme.shapes.medium,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )

        Slider(
          value = state.durationMonths.toFloat(),
          onValueChange = onDurationMonthsSliderChange,
          valueRange = InvestmentCalculator.MIN_MONTHS.toFloat()..InvestmentCalculator.MAX_MONTHS.toFloat(),
          modifier = Modifier.fillMaxWidth().testTag("duration_slider"),
          colors =
            SliderDefaults.colors(
              thumbColor = MaterialTheme.colorScheme.primary,
              activeTrackColor = MaterialTheme.colorScheme.primary,
              inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "1 Month",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "1000 Months (83.3 Yrs)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // 4. Yearly Step-Up SIP Options (SIP Tab only)
      AnimatedVisibility(
        visible = state.activeTab == CalculatorTab.SIP,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            shape = MaterialTheme.shapes.medium,
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(
                      text = stringResource(R.string.step_up_title),
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = stringResource(R.string.step_up_subtitle),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Switch(
                  checked = state.stepUpEnabled,
                  onCheckedChange = onStepUpToggle,
                  modifier = Modifier.testTag("step_up_switch"),
                )
              }

              AnimatedVisibility(
                visible = state.stepUpEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    StepUpMode.entries.forEachIndexed { index, mode ->
                      SegmentedButton(
                        selected = state.stepUpMode == mode,
                        onClick = { onStepUpModeChange(mode) },
                        shape =
                          SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = StepUpMode.entries.size,
                          ),
                        modifier = Modifier.testTag("step_up_mode_${mode.name.lowercase()}"),
                      ) {
                        Text(
                          text = mode.label,
                          style = MaterialTheme.typography.labelMedium,
                        )
                      }
                    }
                  }

                  OutlinedTextField(
                    value = state.currentStepUpInput,
                    onValueChange = onStepUpInputChange,
                    modifier = Modifier.fillMaxWidth().testTag("step_up_input"),
                    singleLine = true,
                    label = {
                      Text(
                        text =
                          if (state.stepUpMode == StepUpMode.PERCENTAGE) {
                            stringResource(R.string.step_up_rate_label)
                          } else {
                            stringResource(R.string.step_up_amount_label)
                          }
                      )
                    },
                    suffix = {
                      Text(
                        text =
                          if (state.stepUpMode == StepUpMode.PERCENTAGE) "% / yr"
                          else "₹ / yr",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    },
                    textStyle =
                      MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                      ),
                    keyboardOptions =
                      KeyboardOptions(
                        keyboardType =
                          if (state.stepUpMode == StepUpMode.PERCENTAGE) KeyboardType.Decimal
                          else KeyboardType.Number,
                        imeAction = ImeAction.Done,
                      ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    shape = MaterialTheme.shapes.medium,
                  )

                  val sliderMax =
                    if (state.stepUpMode == StepUpMode.PERCENTAGE) {
                      InvestmentCalculator.MAX_STEP_UP_PERCENT.toFloat()
                    } else {
                      100_000f
                    }
                  Slider(
                    value = state.currentStepUpValue.toFloat().coerceIn(0f, sliderMax),
                    onValueChange = onStepUpSliderChange,
                    valueRange = 0f..sliderMax,
                    modifier = Modifier.fillMaxWidth().testTag("step_up_slider"),
                    colors =
                      SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.tertiary,
                        activeTrackColor = MaterialTheme.colorScheme.tertiary,
                      ),
                  )

                  val finalSip = state.result.yearlyBreakdown.lastOrNull()?.monthlySip ?: state.sipAmount
                  Text(
                    text =
                      "Year 1 SIP: ${IndianNumberFormatter.formatCurrency(state.sipAmount)}/mo  •  " +
                        "Final Year SIP: ${IndianNumberFormatter.formatCurrency(finalSip)}/mo",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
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
