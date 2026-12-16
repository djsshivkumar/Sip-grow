package com.example.domain

import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToLong

object InvestmentCalculator {

  const val MIN_AMOUNT = 1.0
  const val MAX_AMOUNT = 1_000_000_000.0 // ₹100 Crores
  const val MIN_RATE = 1.0
  const val MAX_RATE = 100.0
  const val MIN_MONTHS = 1
  const val MAX_MONTHS = 1000
  const val MAX_STEP_UP_PERCENT = 50.0
  const val MAX_STEP_UP_FIXED = 10_000_000.0 // ₹1 Crore annual step-up

  /**
   * Computes SIP or Lump Sum growth using annual compounding.
   *
   * - Lump Sum: A = P * (1 + r)^(months / 12.0)
   * - SIP (annual compounding): effective monthly rate i = (1 + r)^(1/12) - 1,
   *   with each monthly installment compounding from the start of that month.
   * - Yearly Step-Up SIP increases the monthly installment at the start of every 12-month year.
   */
  fun calculate(
    tab: CalculatorTab,
    investmentAmount: Double,
    annualRatePercent: Double,
    durationMonths: Int,
    stepUpEnabled: Boolean,
    stepUpMode: StepUpMode,
    stepUpValue: Double,
  ): CalculationResult {
    val cleanAmount = investmentAmount.coerceIn(MIN_AMOUNT, MAX_AMOUNT)
    val cleanRate = annualRatePercent.coerceIn(MIN_RATE, MAX_RATE)
    val cleanMonths = durationMonths.coerceIn(MIN_MONTHS, MAX_MONTHS)
    val annualRate = cleanRate / 100.0

    return when (tab) {
      CalculatorTab.LUMP_SUM ->
        calculateLumpSum(
          principal = cleanAmount,
          annualRatePercent = cleanRate,
          annualRate = annualRate,
          durationMonths = cleanMonths,
        )
      CalculatorTab.SIP ->
        calculateSip(
          baseMonthlySip = cleanAmount,
          annualRatePercent = cleanRate,
          annualRate = annualRate,
          durationMonths = cleanMonths,
          stepUpEnabled = stepUpEnabled,
          stepUpMode = stepUpMode,
          stepUpValue = stepUpValue.coerceAtLeast(0.0),
        )
    }
  }

  private fun calculateLumpSum(
    principal: Double,
    annualRatePercent: Double,
    annualRate: Double,
    durationMonths: Int,
  ): CalculationResult {
    val breakdown = mutableListOf<GrowthYearPoint>()
    var yearCounter = 1
    var month = 12
    while (month < durationMonths) {
      val corpus = principal * (1.0 + annualRate).pow(month / 12.0)
      breakdown.add(
        GrowthYearPoint(
          yearNumber = yearCounter,
          monthsCompleted = month,
          label = "Yr $yearCounter",
          monthlySip = 0.0,
          yearlyContribution = if (yearCounter == 1) principal else 0.0,
          totalInvested = principal,
          estimatedReturns = corpus - principal,
          maturityValue = corpus,
        )
      )
      yearCounter++
      month += 12
    }

    val finalCorpus = principal * (1.0 + annualRate).pow(durationMonths / 12.0)
    val remMonths = durationMonths % 12
    val finalLabel =
      if (remMonths == 0) {
        "Yr $yearCounter"
      } else if (yearCounter == 1) {
        "${remMonths}m"
      } else {
        "Yr ${yearCounter - 1} + ${remMonths}m"
      }

    breakdown.add(
      GrowthYearPoint(
        yearNumber = yearCounter,
        monthsCompleted = durationMonths,
        label = finalLabel,
        monthlySip = 0.0,
        yearlyContribution = if (yearCounter == 1) principal else 0.0,
        totalInvested = principal,
        estimatedReturns = finalCorpus - principal,
        maturityValue = finalCorpus,
      )
    )

    val returns = (finalCorpus - principal).coerceAtLeast(0.0)
    return CalculationResult(
      tab = CalculatorTab.LUMP_SUM,
      baseInvestmentAmount = principal,
      annualRatePercent = annualRatePercent,
      durationMonths = durationMonths,
      stepUpEnabled = false,
      stepUpMode = StepUpMode.PERCENTAGE,
      stepUpValue = 0.0,
      totalInvested = principal,
      estimatedReturns = returns,
      totalMaturityValue = finalCorpus,
      wealthGainRatio = if (principal > 0) returns / principal else 0.0,
      yearlyBreakdown = breakdown,
    )
  }

  private fun calculateSip(
    baseMonthlySip: Double,
    annualRatePercent: Double,
    annualRate: Double,
    durationMonths: Int,
    stepUpEnabled: Boolean,
    stepUpMode: StepUpMode,
    stepUpValue: Double,
  ): CalculationResult {
    // Effective monthly compounding rate equivalent to annual compounding rate
    val monthlyFactor = (1.0 + annualRate).pow(1.0 / 12.0)

    var totalInvested = 0.0
    var corpus = 0.0
    var yearlyContribution = 0.0
    val breakdown = mutableListOf<GrowthYearPoint>()

    for (month in 1..durationMonths) {
      val yearIndex = (month - 1) / 12 // 0-indexed
      val installment =
        if (!stepUpEnabled || yearIndex == 0) {
          baseMonthlySip
        } else {
          when (stepUpMode) {
            StepUpMode.PERCENTAGE ->
              baseMonthlySip * (1.0 + stepUpValue / 100.0).pow(yearIndex)
            StepUpMode.FIXED_AMOUNT ->
              baseMonthlySip + yearIndex * stepUpValue
          }
        }.coerceAtMost(MAX_AMOUNT)

      totalInvested += installment
      yearlyContribution += installment
      corpus = (corpus + installment) * monthlyFactor

      val isYearEnd = month % 12 == 0
      val isLastMonth = month == durationMonths
      if (isYearEnd || isLastMonth) {
        val yearNum = yearIndex + 1
        val remMonths = month % 12
        val label =
          when {
            remMonths == 0 -> "Yr $yearNum"
            yearNum == 1 -> "${remMonths}m"
            else -> "Yr ${yearNum - 1} + ${remMonths}m"
          }
        breakdown.add(
          GrowthYearPoint(
            yearNumber = yearNum,
            monthsCompleted = month,
            label = label,
            monthlySip = installment,
            yearlyContribution = yearlyContribution,
            totalInvested = totalInvested,
            estimatedReturns = (corpus - totalInvested).coerceAtLeast(0.0),
            maturityValue = corpus,
          )
        )
        yearlyContribution = 0.0
      }
    }

    val returns = (corpus - totalInvested).coerceAtLeast(0.0)
    return CalculationResult(
      tab = CalculatorTab.SIP,
      baseInvestmentAmount = baseMonthlySip,
      annualRatePercent = annualRatePercent,
      durationMonths = durationMonths,
      stepUpEnabled = stepUpEnabled,
      stepUpMode = stepUpMode,
      stepUpValue = stepUpValue,
      totalInvested = totalInvested,
      estimatedReturns = returns,
      totalMaturityValue = corpus,
      wealthGainRatio = if (totalInvested > 0) returns / totalInvested else 0.0,
      yearlyBreakdown = breakdown,
    )
  }

  /**
   * Maps ₹1 .. ₹100 Cr logarithmically to 0f..1f slider position so both small SIPs (₹500)
   * and large Lump Sums (₹50 Cr) have smooth, controllable drag precision.
   */
  fun amountToSliderFraction(amount: Double): Float {
    val clamped = amount.coerceIn(MIN_AMOUNT, MAX_AMOUNT)
    val maxLog = ln(MAX_AMOUNT)
    return (ln(clamped) / maxLog).toFloat().coerceIn(0f, 1f)
  }

  fun sliderFractionToAmount(fraction: Float): Double {
    val f = fraction.coerceIn(0f, 1f)
    if (f <= 0f) return MIN_AMOUNT
    if (f >= 1f) return MAX_AMOUNT
    val raw = exp(f * ln(MAX_AMOUNT))
    val snapped =
      when {
        raw < 100 -> raw.roundToLong().toDouble()
        raw < 1_000 -> ((raw / 50.0).roundToLong() * 50.0)
        raw < 10_000 -> ((raw / 500.0).roundToLong() * 500.0)
        raw < 100_000 -> ((raw / 1_000.0).roundToLong() * 1_000.0)
        raw < 1_000_000 -> ((raw / 10_000.0).roundToLong() * 10_000.0)
        raw < 10_000_000 -> ((raw / 100_000.0).roundToLong() * 100_000.0)
        raw < 100_000_000 -> ((raw / 500_000.0).roundToLong() * 500_000.0)
        else -> ((raw / 5_000_000.0).roundToLong() * 5_000_000.0)
      }
    return snapped.coerceIn(MIN_AMOUNT, MAX_AMOUNT)
  }
}
