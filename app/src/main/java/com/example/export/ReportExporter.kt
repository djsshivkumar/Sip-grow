package com.example.export

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.R
import com.example.domain.CalculationResult
import com.example.domain.CalculatorTab
import com.example.domain.IndianNumberFormatter
import com.example.domain.StepUpMode
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

  fun buildWhatsAppShareText(result: CalculationResult): String {
    val sb = StringBuilder()
    val modeTitle = result.tab.title
    sb.appendLine("*RupeeGrow — $modeTitle*")
    sb.appendLine("Compounding: Annual")
    sb.appendLine()
    sb.appendLine("*Investment Inputs*")
    val amountLabel =
      if (result.tab == CalculatorTab.SIP) "Monthly SIP" else "Lump Sum Amount"
    sb.appendLine(
      "• $amountLabel: ${IndianNumberFormatter.formatCurrency(result.baseInvestmentAmount)} " +
        "(${IndianNumberFormatter.formatLakhsCroresSubtitle(result.baseInvestmentAmount)})"
    )
    sb.appendLine(
      "• Expected Return: ${IndianNumberFormatter.formatPercentage(result.annualRatePercent)} p.a."
    )
    sb.appendLine("• Duration: ${IndianNumberFormatter.formatDuration(result.durationMonths)}")
    if (result.tab == CalculatorTab.SIP && result.stepUpEnabled) {
      val stepDesc =
        if (result.stepUpMode == StepUpMode.PERCENTAGE) {
          "${IndianNumberFormatter.formatPercentage(result.stepUpValue)} per year"
        } else {
          "${IndianNumberFormatter.formatCurrency(result.stepUpValue)} per year"
        }
      sb.appendLine("• Yearly Step-Up SIP: $stepDesc")
    }
    sb.appendLine()
    sb.appendLine("*Calculated Outputs*")
    sb.appendLine(
      "• Total Invested: ${IndianNumberFormatter.formatCurrency(result.totalInvested)} " +
        "(${IndianNumberFormatter.formatLakhsCroresSubtitle(result.totalInvested)})"
    )
    sb.appendLine(
      "• Estimated Returns: ${IndianNumberFormatter.formatCurrency(result.estimatedReturns)} " +
        "(${IndianNumberFormatter.formatLakhsCroresSubtitle(result.estimatedReturns)})"
    )
    sb.appendLine(
      "• *Total Maturity Value: ${IndianNumberFormatter.formatCurrency(result.totalMaturityValue)}* " +
        "(${IndianNumberFormatter.formatLakhsCroresSubtitle(result.totalMaturityValue)})"
    )

    if (result.yearlyBreakdown.isNotEmpty()) {
      sb.appendLine()
      sb.appendLine("*Growth Milestones*")
      val milestones = selectMilestones(result.yearlyBreakdown.size)
      for (idx in milestones) {
        val row = result.yearlyBreakdown[idx]
        sb.appendLine(
          "• ${row.label}: Inv ${IndianNumberFormatter.formatCompact(row.totalInvested)} → " +
            "Value ${IndianNumberFormatter.formatCompact(row.maturityValue)}"
        )
      }
    }
    return sb.toString().trim()
  }

  private fun selectMilestones(size: Int): List<Int> {
    if (size <= 6) return (0 until size).toList()
    val indices = linkedSetOf(0)
    val steps = 4
    for (i in 1..steps) {
      indices.add((i * (size - 1)) / (steps + 1))
    }
    indices.add(size - 1)
    return indices.toList()
  }

  fun shareOnWhatsApp(context: Context, result: CalculationResult): Boolean {
    val message = buildWhatsAppShareText(result)
    val baseIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "RupeeGrow — ${result.tab.title} Summary")
        putExtra(Intent.EXTRA_TEXT, message)
      }

    // Prefer WhatsApp, then WhatsApp Business, then system share sheet
    for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
      try {
        val waIntent = Intent(baseIntent).apply { setPackage(pkg) }
        context.startActivity(waIntent)
        return true
      } catch (_: ActivityNotFoundException) {
        // Try next package or fallback
      }
    }

    return try {
      val chooser =
        Intent.createChooser(baseIntent, context.getString(R.string.share_report_title))
      context.startActivity(chooser)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun generatePdfReport(context: Context, result: CalculationResult): File {
    val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val modeSlug = if (result.tab == CalculatorTab.SIP) "SIP" else "LumpSum"
    val file = File(reportsDir, "RupeeGrow_${modeSlug}_$stamp.pdf")

    val pdf = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842
    val margin = 40f

    val titlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 20f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    val subtitlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D2F4E6")
        textSize = 11f
      }
    val headingPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F1F1B")
        textSize = 13f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    val labelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4D635D")
        textSize = 10.5f
      }
    val valuePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F1F1B")
        textSize = 11.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    val emeraldPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0B6E52")
      }
    val cobaltPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2858B8")
      }
    val cardBgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F3F8F6")
      }
    val dividerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DCE6E2")
        strokeWidth = 1f
      }

    var pageNumber = 1
    var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
    var canvas: Canvas = page.canvas

    // Header Banner
    canvas.drawRect(0f, 0f, pageWidth.toFloat(), 88f, emeraldPaint)
    canvas.drawText("RupeeGrow Investment Report", margin, 38f, titlePaint)
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
    canvas.drawText(
      "${result.tab.title}  •  Annual Compounding  •  Generated $dateStr",
      margin,
      62f,
      subtitlePaint,
    )

    var y = 116f

    // Inputs Section
    canvas.drawText("Investment Parameters", margin, y, headingPaint)
    y += 12f
    val inputBoxRect = RectF(margin, y, pageWidth - margin, y + 84f)
    canvas.drawRoundRect(inputBoxRect, 10f, 10f, cardBgPaint)

    val amountLabel =
      if (result.tab == CalculatorTab.SIP) "Monthly SIP Amount" else "Lump Sum Investment"
    canvas.drawText(amountLabel, margin + 14f, y + 22f, labelPaint)
    canvas.drawText(
      "${IndianNumberFormatter.formatCurrency(result.baseInvestmentAmount)} " +
        "(${IndianNumberFormatter.formatLakhsCroresSubtitle(result.baseInvestmentAmount)})",
      margin + 14f,
      y + 38f,
      valuePaint,
    )

    canvas.drawText("Expected Annual Return", margin + 290f, y + 22f, labelPaint)
    canvas.drawText(
      "${IndianNumberFormatter.formatPercentage(result.annualRatePercent)} p.a.",
      margin + 290f,
      y + 38f,
      valuePaint,
    )

    canvas.drawText("Time Period", margin + 14f, y + 58f, labelPaint)
    canvas.drawText(
      IndianNumberFormatter.formatDuration(result.durationMonths),
      margin + 14f,
      y + 74f,
      valuePaint,
    )

    if (result.tab == CalculatorTab.SIP) {
      canvas.drawText("Yearly Step-Up SIP", margin + 290f, y + 58f, labelPaint)
      val stepText =
        if (!result.stepUpEnabled) "Disabled"
        else if (result.stepUpMode == StepUpMode.PERCENTAGE) {
          "${IndianNumberFormatter.formatPercentage(result.stepUpValue)} / year"
        } else {
          "${IndianNumberFormatter.formatCurrency(result.stepUpValue)} / year"
        }
      canvas.drawText(stepText, margin + 290f, y + 74f, valuePaint)
    }

    y += 108f

    // Output Summary + Mini Donut
    canvas.drawText("Maturity Summary", margin, y, headingPaint)
    y += 12f
    val summaryRect = RectF(margin, y, pageWidth - margin, y + 106f)
    canvas.drawRoundRect(summaryRect, 10f, 10f, cardBgPaint)

    canvas.drawText("Total Maturity Value", margin + 14f, y + 24f, labelPaint)
    val heroValPaint =
      Paint(valuePaint).apply {
        textSize = 18f
        color = Color.parseColor("#0B6E52")
      }
    canvas.drawText(
      IndianNumberFormatter.formatCurrency(result.totalMaturityValue),
      margin + 14f,
      y + 46f,
      heroValPaint,
    )
    canvas.drawText(
      IndianNumberFormatter.formatLakhsCroresSubtitle(result.totalMaturityValue),
      margin + 14f,
      y + 62f,
      labelPaint,
    )

    canvas.drawText("Total Invested", margin + 14f, y + 84f, labelPaint)
    canvas.drawText(
      IndianNumberFormatter.formatCompact(result.totalInvested),
      margin + 14f,
      y + 98f,
      valuePaint,
    )

    canvas.drawText("Estimated Returns", margin + 190f, y + 84f, labelPaint)
    canvas.drawText(
      IndianNumberFormatter.formatCompact(result.estimatedReturns),
      margin + 190f,
      y + 98f,
      valuePaint,
    )

    // Mini Donut Visual on the right of Summary Card
    val total = (result.totalInvested + result.estimatedReturns).coerceAtLeast(1.0)
    val invSweep = ((result.totalInvested / total) * 360.0).toFloat().coerceIn(0f, 360f)
    val donutCx = pageWidth - margin - 54f
    val donutCy = y + 53f
    val donutR = 32f
    val donutRect = RectF(donutCx - donutR, donutCy - donutR, donutCx + donutR, donutCy + donutR)
    val arcCobalt =
      Paint(cobaltPaint).apply {
        style = Paint.Style.STROKE
        strokeWidth = 14f
      }
    val arcEmerald =
      Paint(emeraldPaint).apply {
        style = Paint.Style.STROKE
        strokeWidth = 14f
      }
    canvas.drawArc(donutRect, -90f, invSweep, false, arcCobalt)
    canvas.drawArc(donutRect, -90f + invSweep, 360f - invSweep, false, arcEmerald)

    y += 130f

    // Year-by-Year Growth Schedule Table
    fun drawTableHeader(c: Canvas, topY: Float): Float {
      c.drawText("Year-by-Year Growth Schedule", margin, topY, headingPaint)
      val headerY = topY + 10f
      c.drawRect(margin, headerY, pageWidth - margin, headerY + 22f, cardBgPaint)
      val showSip = result.tab == CalculatorTab.SIP && result.stepUpEnabled
      c.drawText("Period", margin + 8f, headerY + 15f, labelPaint)
      if (showSip) {
        c.drawText("Monthly SIP", margin + 88f, headerY + 15f, labelPaint)
        c.drawText("Invested", margin + 195f, headerY + 15f, labelPaint)
        c.drawText("Returns", margin + 305f, headerY + 15f, labelPaint)
        c.drawText("Maturity", margin + 415f, headerY + 15f, labelPaint)
      } else {
        c.drawText("Total Invested", margin + 120f, headerY + 15f, labelPaint)
        c.drawText("Est. Returns", margin + 260f, headerY + 15f, labelPaint)
        c.drawText("Maturity Value", margin + 400f, headerY + 15f, labelPaint)
      }
      return headerY + 34f
    }

    y = drawTableHeader(canvas, y)
    val rowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F1F1B")
        textSize = 10f
      }
    val showSip = result.tab == CalculatorTab.SIP && result.stepUpEnabled

    for (row in result.yearlyBreakdown) {
      if (y > pageHeight - 50f) {
        pdf.finishPage(page)
        pageNumber++
        page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        canvas = page.canvas
        y = drawTableHeader(canvas, 44f)
      }

      canvas.drawText(row.label, margin + 8f, y, rowPaint)
      if (showSip) {
        canvas.drawText(IndianNumberFormatter.formatCompact(row.monthlySip), margin + 88f, y, rowPaint)
        canvas.drawText(IndianNumberFormatter.formatCompact(row.totalInvested), margin + 195f, y, rowPaint)
        canvas.drawText(IndianNumberFormatter.formatCompact(row.estimatedReturns), margin + 305f, y, rowPaint)
        canvas.drawText(IndianNumberFormatter.formatCompact(row.maturityValue), margin + 415f, y, rowPaint)
      } else {
        canvas.drawText(IndianNumberFormatter.formatCompact(row.totalInvested), margin + 120f, y, rowPaint)
        canvas.drawText(IndianNumberFormatter.formatCompact(row.estimatedReturns), margin + 260f, y, rowPaint)
        canvas.drawText(IndianNumberFormatter.formatCompact(row.maturityValue), margin + 400f, y, rowPaint)
      }
      canvas.drawLine(margin, y + 6f, pageWidth - margin, y + 6f, dividerPaint)
      y += 20f
    }

    pdf.finishPage(page)
    FileOutputStream(file).use { out -> pdf.writeTo(out) }
    pdf.close()
    return file
  }

  fun exportAndSharePdf(context: Context, result: CalculationResult): Boolean {
    return try {
      val pdfFile = generatePdfReport(context, result)
      val uri =
        FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          pdfFile,
        )
      val shareIntent =
        Intent(Intent.ACTION_SEND).apply {
          type = "application/pdf"
          putExtra(Intent.EXTRA_STREAM, uri)
          putExtra(Intent.EXTRA_SUBJECT, "RupeeGrow — ${result.tab.title} Report")
          putExtra(Intent.EXTRA_TEXT, "Attached is the ${result.tab.title} investment report.")
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      val chooser = Intent.createChooser(shareIntent, context.getString(R.string.export_pdf))
      context.startActivity(chooser)
      true
    } catch (_: Exception) {
      false
    }
  }
}
