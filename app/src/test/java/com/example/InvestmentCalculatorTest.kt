package com.example

import com.example.domain.CalculatorTab
import com.example.domain.DurationUnit
import com.example.domain.IndianNumberFormatter
import com.example.domain.InvestmentCalculator
import com.example.domain.StepUpMode
import com.example.export.ReportExporter
import com.example.ui.CalculatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InvestmentCalculatorTest {

  @Test
  fun `lump sum annual compounding 1 year matches exact formula`() {
    val result =
      InvestmentCalculator.calculate(
        tab = CalculatorTab.LUMP_SUM,
        investmentAmount = 100_000.0,
        annualRatePercent = 12.0,
        durationMonths = 12,
        stepUpEnabled = false,
        stepUpMode = StepUpMode.PERCENTAGE,
        stepUpValue = 0.0,
      )
    assertEquals(100_000.0, result.totalInvested, 0.01)
    assertEquals(112_000.0, result.totalMaturityValue, 0.01)
    assertEquals(12_000.0, result.estimatedReturns, 0.01)
  }

  @Test
  fun `lump sum annual compounding 2 years matches exact formula`() {
    val result =
      InvestmentCalculator.calculate(
        tab = CalculatorTab.LUMP_SUM,
        investmentAmount = 100_000.0,
        annualRatePercent = 12.0,
        durationMonths = 24,
        stepUpEnabled = false,
        stepUpMode = StepUpMode.PERCENTAGE,
        stepUpValue = 0.0,
      )
    assertEquals(125_440.0, result.totalMaturityValue, 0.01)
    assertEquals(2, result.yearlyBreakdown.size)
  }

  @Test
  fun `sip with yearly percentage step up increases total invested and maturity`() {
    val base =
      InvestmentCalculator.calculate(
        tab = CalculatorTab.SIP,
        investmentAmount = 10_000.0,
        annualRatePercent = 12.0,
        durationMonths = 36,
        stepUpEnabled = false,
        stepUpMode = StepUpMode.PERCENTAGE,
        stepUpValue = 10.0,
      )
    val stepped =
      InvestmentCalculator.calculate(
        tab = CalculatorTab.SIP,
        investmentAmount = 10_000.0,
        annualRatePercent = 12.0,
        durationMonths = 36,
        stepUpEnabled = true,
        stepUpMode = StepUpMode.PERCENTAGE,
        stepUpValue = 10.0,
      )
    assertEquals(360_000.0, base.totalInvested, 0.01)
    assertEquals(397_200.0, stepped.totalInvested, 0.01)
    assertTrue(stepped.totalMaturityValue > base.totalMaturityValue)
  }

  @Test
  fun `sip with fixed rupee step up increases monthly installment each year`() {
    val stepped =
      InvestmentCalculator.calculate(
        tab = CalculatorTab.SIP,
        investmentAmount = 5_000.0,
        annualRatePercent = 10.0,
        durationMonths = 24,
        stepUpEnabled = true,
        stepUpMode = StepUpMode.FIXED_AMOUNT,
        stepUpValue = 2_000.0,
      )
    assertEquals(144_000.0, stepped.totalInvested, 0.01)
    assertEquals(5_000.0, stepped.yearlyBreakdown[0].monthlySip, 0.01)
    assertEquals(7_000.0, stepped.yearlyBreakdown[1].monthlySip, 0.01)
  }

  @Test
  fun `max boundaries 100 crores 100 percent 1000 months remain finite and valid`() {
    val result =
      InvestmentCalculator.calculate(
        tab = CalculatorTab.LUMP_SUM,
        investmentAmount = 1_000_000_000.0,
        annualRatePercent = 100.0,
        durationMonths = 1000,
        stepUpEnabled = false,
        stepUpMode = StepUpMode.PERCENTAGE,
        stepUpValue = 0.0,
      )
    assertTrue(result.totalMaturityValue.isFinite())
    assertTrue(result.totalMaturityValue > result.totalInvested)
    val formatted = IndianNumberFormatter.formatCurrency(result.totalMaturityValue)
    assertTrue(formatted.startsWith("₹"))
  }

  @Test
  fun `indian numbering formatter formats thousands lakhs crores accurately`() {
    assertEquals("₹1", IndianNumberFormatter.formatCurrency(1.0))
    assertEquals("₹10,000", IndianNumberFormatter.formatCurrency(10_000.0))
    assertEquals("₹1,00,000", IndianNumberFormatter.formatCurrency(100_000.0))
    assertEquals("₹1,00,00,000", IndianNumberFormatter.formatCurrency(10_000_000.0))
    assertEquals("₹1,00,00,00,000", IndianNumberFormatter.formatCurrency(1_000_000_000.0))
    assertEquals("₹1.50 L", IndianNumberFormatter.formatCompact(150_000.0))
    assertEquals("₹2.50 Cr", IndianNumberFormatter.formatCompact(25_000_000.0))
  }

  @Test
  fun `viewmodel updates duration units step up and generates complete share text`() {
    val vm = CalculatorViewModel()
    vm.onAmountInputChange("25000")
    vm.onRateInputChange("15")
    vm.onDurationUnitChange(DurationUnit.MONTHS)
    vm.onDurationInputChange("180")
    vm.onStepUpToggle(true)
    vm.onStepUpInputChange("10")

    val state = vm.uiState.value
    assertEquals(25_000.0, state.sipAmount, 0.01)
    assertEquals(15.0, state.annualRatePercent, 0.01)
    assertEquals(180, state.durationMonths)
    assertTrue(state.stepUpEnabled)

    val shareText = ReportExporter.buildWhatsAppShareText(state.result)
    assertTrue(shareText.contains("SIP Calculator"))
    assertTrue(shareText.contains("Yearly Step-Up SIP"))
    assertTrue(shareText.contains("Total Maturity Value"))
    assertTrue(shareText.contains("₹25,000"))
  }
}
