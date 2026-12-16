package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ThemePreferences
import com.example.domain.CalculatorTab
import com.example.domain.CalculatorUiState
import com.example.domain.DurationUnit
import com.example.domain.InvestmentCalculator
import com.example.domain.StepUpMode
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CalculatorViewModel(
  private val themePreferences: ThemePreferences? = null,
) : ViewModel() {

  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  val darkModePreference: StateFlow<Boolean?> =
    (themePreferences?.darkModeFlow ?: MutableStateFlow(null))
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  fun toggleDarkMode(currentlyDark: Boolean) {
    val next = !currentlyDark
    viewModelScope.launch {
      themePreferences?.setDarkMode(next)
    }
  }

  fun selectTab(tab: CalculatorTab) {
    updateState { it.copy(activeTab = tab) }
  }

  fun onAmountSliderChange(fraction: Float) {
    val amount = InvestmentCalculator.sliderFractionToAmount(fraction)
    val text = amount.roundToLong().toString()
    updateState { state ->
      if (state.activeTab == CalculatorTab.SIP) {
        state.copy(sipAmount = amount, sipAmountInput = text)
      } else {
        state.copy(lumpSumAmount = amount, lumpSumAmountInput = text)
      }
    }
  }

  fun onAmountInputChange(raw: String) {
    val sanitized = sanitizeNumericInput(raw, allowDecimal = false)
    val parsed = sanitized.toDoubleOrNull()
    updateState { state ->
      val nextAmount =
        parsed?.coerceIn(InvestmentCalculator.MIN_AMOUNT, InvestmentCalculator.MAX_AMOUNT)
          ?: state.currentAmount
      if (state.activeTab == CalculatorTab.SIP) {
        state.copy(sipAmount = nextAmount, sipAmountInput = sanitized)
      } else {
        state.copy(lumpSumAmount = nextAmount, lumpSumAmountInput = sanitized)
      }
    }
  }

  fun onAmountPresetSelect(amount: Double) {
    val clamped = amount.coerceIn(InvestmentCalculator.MIN_AMOUNT, InvestmentCalculator.MAX_AMOUNT)
    val text = clamped.roundToLong().toString()
    updateState { state ->
      if (state.activeTab == CalculatorTab.SIP) {
        state.copy(sipAmount = clamped, sipAmountInput = text)
      } else {
        state.copy(lumpSumAmount = clamped, lumpSumAmountInput = text)
      }
    }
  }

  fun normalizeAmountInputOnBlur() {
    updateState { state ->
      val parsed = state.currentAmountInput.toDoubleOrNull()
      val clamped =
        (parsed ?: state.currentAmount).coerceIn(
          InvestmentCalculator.MIN_AMOUNT,
          InvestmentCalculator.MAX_AMOUNT,
        )
      val text = clamped.roundToLong().toString()
      if (state.activeTab == CalculatorTab.SIP) {
        state.copy(sipAmount = clamped, sipAmountInput = text)
      } else {
        state.copy(lumpSumAmount = clamped, lumpSumAmountInput = text)
      }
    }
  }

  fun onRateSliderChange(rate: Float) {
    val rounded = (rate * 2.0f).roundToInt() / 2.0 // 0.5% step precision on slider
    val clamped = rounded.coerceIn(InvestmentCalculator.MIN_RATE, InvestmentCalculator.MAX_RATE)
    updateState {
      it.copy(
        annualRatePercent = clamped,
        annualRateInput = formatRateInput(clamped),
      )
    }
  }

  fun onRateInputChange(raw: String) {
    val sanitized = sanitizeNumericInput(raw, allowDecimal = true)
    val parsed = sanitized.toDoubleOrNull()
    updateState { state ->
      val nextRate =
        parsed?.coerceIn(InvestmentCalculator.MIN_RATE, InvestmentCalculator.MAX_RATE)
          ?: state.annualRatePercent
      state.copy(annualRatePercent = nextRate, annualRateInput = sanitized)
    }
  }

  fun normalizeRateInputOnBlur() {
    updateState { state ->
      val parsed = state.annualRateInput.toDoubleOrNull()
      val clamped =
        (parsed ?: state.annualRatePercent).coerceIn(
          InvestmentCalculator.MIN_RATE,
          InvestmentCalculator.MAX_RATE,
        )
      state.copy(annualRatePercent = clamped, annualRateInput = formatRateInput(clamped))
    }
  }

  fun onDurationUnitChange(unit: DurationUnit) {
    updateState { state ->
      val displayValue =
        when (unit) {
          DurationUnit.YEARS -> formatYearsInput(state.durationMonths / 12.0)
          DurationUnit.MONTHS -> state.durationMonths.toString()
        }
      state.copy(durationUnit = unit, durationInput = displayValue)
    }
  }

  fun onDurationMonthsSliderChange(monthsFloat: Float) {
    val months = monthsFloat.roundToInt().coerceIn(InvestmentCalculator.MIN_MONTHS, InvestmentCalculator.MAX_MONTHS)
    updateState { state ->
      val displayValue =
        when (state.durationUnit) {
          DurationUnit.YEARS -> formatYearsInput(months / 12.0)
          DurationUnit.MONTHS -> months.toString()
        }
      state.copy(durationMonths = months, durationInput = displayValue)
    }
  }

  fun onDurationInputChange(raw: String) {
    val allowDecimal = _uiState.value.durationUnit == DurationUnit.YEARS
    val sanitized = sanitizeNumericInput(raw, allowDecimal = allowDecimal)
    val parsed = sanitized.toDoubleOrNull()
    updateState { state ->
      val nextMonths =
        if (parsed != null) {
          when (state.durationUnit) {
            DurationUnit.YEARS -> (parsed * 12.0).roundToInt()
            DurationUnit.MONTHS -> parsed.roundToInt()
          }.coerceIn(InvestmentCalculator.MIN_MONTHS, InvestmentCalculator.MAX_MONTHS)
        } else {
          state.durationMonths
        }
      state.copy(durationMonths = nextMonths, durationInput = sanitized)
    }
  }

  fun normalizeDurationInputOnBlur() {
    updateState { state ->
      val parsed = state.durationInput.toDoubleOrNull()
      val nextMonths =
        if (parsed != null) {
          when (state.durationUnit) {
            DurationUnit.YEARS -> (parsed * 12.0).roundToInt()
            DurationUnit.MONTHS -> parsed.roundToInt()
          }.coerceIn(InvestmentCalculator.MIN_MONTHS, InvestmentCalculator.MAX_MONTHS)
        } else {
          state.durationMonths
        }
      val displayValue =
        when (state.durationUnit) {
          DurationUnit.YEARS -> formatYearsInput(nextMonths / 12.0)
          DurationUnit.MONTHS -> nextMonths.toString()
        }
      state.copy(durationMonths = nextMonths, durationInput = displayValue)
    }
  }

  fun onStepUpToggle(enabled: Boolean) {
    updateState { it.copy(stepUpEnabled = enabled) }
  }

  fun onStepUpModeChange(mode: StepUpMode) {
    updateState { it.copy(stepUpMode = mode) }
  }

  fun onStepUpSliderChange(value: Float) {
    updateState { state ->
      if (state.stepUpMode == StepUpMode.PERCENTAGE) {
        val clamped = value.roundToInt().toDouble().coerceIn(0.0, InvestmentCalculator.MAX_STEP_UP_PERCENT)
        state.copy(stepUpPercent = clamped, stepUpPercentInput = clamped.toInt().toString())
      } else {
        val snapped = ((value / 500.0).roundToLong() * 500.0).coerceIn(0.0, InvestmentCalculator.MAX_STEP_UP_FIXED)
        state.copy(stepUpFixedAmount = snapped, stepUpFixedAmountInput = snapped.roundToLong().toString())
      }
    }
  }

  fun onStepUpInputChange(raw: String) {
    val sanitized = sanitizeNumericInput(raw, allowDecimal = _uiState.value.stepUpMode == StepUpMode.PERCENTAGE)
    val parsed = sanitized.toDoubleOrNull()
    updateState { state ->
      if (state.stepUpMode == StepUpMode.PERCENTAGE) {
        val clamped = parsed?.coerceIn(0.0, InvestmentCalculator.MAX_STEP_UP_PERCENT) ?: state.stepUpPercent
        state.copy(stepUpPercent = clamped, stepUpPercentInput = sanitized)
      } else {
        val clamped = parsed?.coerceIn(0.0, InvestmentCalculator.MAX_STEP_UP_FIXED) ?: state.stepUpFixedAmount
        state.copy(stepUpFixedAmount = clamped, stepUpFixedAmountInput = sanitized)
      }
    }
  }

  private fun updateState(transform: (CalculatorUiState) -> CalculatorUiState) {
    _uiState.update { current ->
      val next = transform(current)
      val newResult =
        InvestmentCalculator.calculate(
          tab = next.activeTab,
          investmentAmount = next.currentAmount,
          annualRatePercent = next.annualRatePercent,
          durationMonths = next.durationMonths,
          stepUpEnabled = next.stepUpEnabled,
          stepUpMode = next.stepUpMode,
          stepUpValue = next.currentStepUpValue,
        )
      next.copy(result = newResult)
    }
  }

  private fun sanitizeNumericInput(raw: String, allowDecimal: Boolean): String {
    val builder = StringBuilder()
    var hasDot = false
    for (ch in raw) {
      if (ch.isDigit()) {
        builder.append(ch)
      } else if (allowDecimal && ch == '.' && !hasDot) {
        hasDot = true
        builder.append(ch)
      }
    }
    return builder.toString()
  }

  private fun formatRateInput(rate: Double): String {
    return if (rate % 1.0 == 0.0) rate.toInt().toString()
    else String.format(Locale.US, "%.1f", rate)
  }

  private fun formatYearsInput(years: Double): String {
    val rounded = (years * 100.0).roundToInt() / 100.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString()
    else String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
  }

  class Factory(private val themePreferences: ThemePreferences) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return CalculatorViewModel(themePreferences) as T
    }
  }
}
