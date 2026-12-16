package com.example.domain

enum class CalculatorTab(val title: String) {
  SIP("SIP Calculator"),
  LUMP_SUM("Lump Sum Calculator"),
}

enum class DurationUnit(val label: String) {
  YEARS("Years"),
  MONTHS("Months"),
}

enum class StepUpMode(val symbol: String, val label: String) {
  PERCENTAGE("%", "Annual %"),
  FIXED_AMOUNT("₹", "Fixed ₹"),
}

data class GrowthYearPoint(
  val yearNumber: Int,
  val monthsCompleted: Int,
  val label: String,
  val monthlySip: Double,
  val yearlyContribution: Double,
  val totalInvested: Double,
  val estimatedReturns: Double,
  val maturityValue: Double,
)

data class CalculationResult(
  val tab: CalculatorTab,
  val baseInvestmentAmount: Double,
  val annualRatePercent: Double,
  val durationMonths: Int,
  val stepUpEnabled: Boolean,
  val stepUpMode: StepUpMode,
  val stepUpValue: Double,
  val totalInvested: Double,
  val estimatedReturns: Double,
  val totalMaturityValue: Double,
  val wealthGainRatio: Double,
  val yearlyBreakdown: List<GrowthYearPoint>,
)

data class CalculatorUiState(
  val activeTab: CalculatorTab = CalculatorTab.SIP,
  val sipAmount: Double = 10_000.0,
  val sipAmountInput: String = "10000",
  val lumpSumAmount: Double = 5_00_000.0,
  val lumpSumAmountInput: String = "500000",
  val annualRatePercent: Double = 12.0,
  val annualRateInput: String = "12",
  val durationMonths: Int = 120,
  val durationUnit: DurationUnit = DurationUnit.YEARS,
  val durationInput: String = "10",
  val stepUpEnabled: Boolean = false,
  val stepUpMode: StepUpMode = StepUpMode.PERCENTAGE,
  val stepUpPercent: Double = 10.0,
  val stepUpPercentInput: String = "10",
  val stepUpFixedAmount: Double = 1_000.0,
  val stepUpFixedAmountInput: String = "1000",
  val result: CalculationResult = InvestmentCalculator.calculate(
    tab = CalculatorTab.SIP,
    investmentAmount = 10_000.0,
    annualRatePercent = 12.0,
    durationMonths = 120,
    stepUpEnabled = false,
    stepUpMode = StepUpMode.PERCENTAGE,
    stepUpValue = 10.0,
  ),
) {
  val currentAmount: Double
    get() = if (activeTab == CalculatorTab.SIP) sipAmount else lumpSumAmount

  val currentAmountInput: String
    get() = if (activeTab == CalculatorTab.SIP) sipAmountInput else lumpSumAmountInput

  val currentStepUpValue: Double
    get() = if (stepUpMode == StepUpMode.PERCENTAGE) stepUpPercent else stepUpFixedAmount

  val currentStepUpInput: String
    get() = if (stepUpMode == StepUpMode.PERCENTAGE) stepUpPercentInput else stepUpFixedAmountInput
}
