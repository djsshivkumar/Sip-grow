package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong

object IndianNumberFormatter {

  private const val THOUSAND = 1_000.0
  private const val LAKH = 100_000.0
  private const val CRORE = 10_000_000.0
  private const val LAKH_CRORE = 1_000_000_000_000.0
  private const val MAX_FULL_GROUPING = 1_000_000_000_000_000.0 // 10^15

  /**
   * Formats a rupee amount using the Indian numbering system (e.g. ₹1,25,00,000).
   * Falls back cleanly to Crore/scientific notation for astronomical compounding values.
   */
  fun formatCurrency(amount: Double, showDecimals: Boolean = false): String {
    if (amount.isNaN() || amount.isInfinite()) return "₹—"
    val sign = if (amount < 0) "-" else ""
    val absVal = abs(amount)

    if (absVal >= MAX_FULL_GROUPING) {
      return "$sign${formatCompact(absVal)}"
    }

    val bd =
      BigDecimal.valueOf(absVal)
        .setScale(if (showDecimals) 2 else 0, RoundingMode.HALF_UP)
    val plain = bd.toPlainString()
    val parts = plain.split(".")
    val intPart = parts[0]
    val decPart = if (parts.size > 1 && showDecimals) ".${parts[1]}" else ""

    return "${sign}₹${groupIndianDigits(intPart)}$decPart"
  }

  /**
   * Formats digits in Indian 3-2-2-... grouping (e.g., "10000000" -> "1,00,00,000").
   */
  fun groupIndianDigits(digits: String): String {
    if (digits.length <= 3) return digits
    val lastThree = digits.takeLast(3)
    val remaining = digits.dropLast(3)
    val groupedRemaining =
      remaining.reversed().chunked(2).joinToString(",").reversed()
    return "$groupedRemaining,$lastThree"
  }

  /**
   * Formats in Indian short units: ₹45,000 | ₹12.50 L | ₹3.45 Cr | ₹1.20 Lakh Cr.
   */
  fun formatCompact(amount: Double): String {
    if (amount.isNaN() || amount.isInfinite()) return "₹—"
    val sign = if (amount < 0) "-" else ""
    val absVal = abs(amount)

    return when {
      absVal >= 1e18 -> {
        val crores = absVal / CRORE
        val exp = log10(crores).toInt()
        val mantissa = crores / 10.0.pow(exp)
        String.format(Locale.US, "%s₹%.2f×10^%d Cr", sign, mantissa, exp)
      }
      absVal >= LAKH_CRORE -> {
        String.format(Locale.US, "%s₹%.2f Lakh Cr", sign, absVal / LAKH_CRORE)
      }
      absVal >= CRORE -> {
        val crores = absVal / CRORE
        if (crores >= 1000) {
          val formattedCr = groupIndianDigits(crores.roundToLong().toString())
          "${sign}₹$formattedCr Cr"
        } else {
          String.format(Locale.US, "%s₹%.2f Cr", sign, crores)
        }
      }
      absVal >= LAKH -> {
        String.format(Locale.US, "%s₹%.2f L", sign, absVal / LAKH)
      }
      absVal >= THOUSAND -> {
        formatCurrency(absVal, showDecimals = false).let { "$sign${it.removePrefix("-")}" }
      }
      else -> {
        "${sign}₹${absVal.roundToLong()}"
      }
    }
  }

  /**
   * Returns a full readable unit label in Lakhs / Crores for display below or alongside figures.
   */
  fun formatLakhsCroresSubtitle(amount: Double): String {
    if (amount.isNaN() || amount.isInfinite()) return ""
    val absVal = abs(amount)
    return when {
      absVal >= 1e18 -> formatCompact(amount)
      absVal >= LAKH_CRORE ->
        String.format(Locale.US, "%.2f Lakh Crores", absVal / LAKH_CRORE)
      absVal >= CRORE -> {
        val cr = absVal / CRORE
        val label = if (cr == 1.0) "Crore" else "Crores"
        if (cr >= 1000) {
          "${groupIndianDigits(cr.roundToLong().toString())} $label"
        } else {
          String.format(Locale.US, "%.2f $label", cr)
        }
      }
      absVal >= LAKH -> {
        val lk = absVal / LAKH
        val label = if (lk == 1.0) "Lakh" else "Lakhs"
        String.format(Locale.US, "%.2f $label", lk)
      }
      else -> formatCurrency(amount)
    }
  }

  /**
   * Formats duration in months (1..1000) into human-friendly Years & Months text.
   */
  fun formatDuration(totalMonths: Int): String {
    val clamped = totalMonths.coerceIn(1, 1000)
    val years = clamped / 12
    val remMonths = clamped % 12
    return when {
      years == 0 -> if (remMonths == 1) "1 Month" else "$remMonths Months"
      remMonths == 0 -> {
        val yrLabel = if (years == 1) "1 Year" else "$years Years"
        "$yrLabel ($clamped Mos)"
      }
      else -> {
        val yrPart = if (years == 1) "1 Yr" else "$years Yrs"
        val moPart = if (remMonths == 1) "1 Mo" else "$remMonths Mos"
        "$yrPart $moPart ($clamped Mos)"
      }
    }
  }

  fun formatPercentage(value: Double): String {
    return if (value % 1.0 == 0.0) {
      "${value.toInt()}%"
    } else {
      String.format(Locale.US, "%.1f%%", value)
    }
  }
}
