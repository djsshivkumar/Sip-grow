package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CalculationResult
import com.example.domain.GrowthYearPoint
import com.example.domain.IndianNumberFormatter
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale
import kotlin.math.roundToInt

private enum class GrowthChartStyle(val label: String) {
  LINE("Growth Curve"),
  BAR("Yearly Bars"),
}

@Composable
fun AllocationDonutCard(
  result: CalculationResult,
  modifier: Modifier = Modifier,
) {
  val total = (result.totalInvested + result.estimatedReturns).coerceAtLeast(1.0)
  val investedFraction = (result.totalInvested / total).toFloat().coerceIn(0f, 1f)
  val returnsFraction = (1f - investedFraction).coerceIn(0f, 1f)

  val animatedInvestedSweep by
    animateFloatAsState(
      targetValue = investedFraction * 360f,
      animationSpec = tween(durationMillis = 450),
      label = "investedSweep",
    )

  val investedColor = MaterialTheme.colorScheme.secondary
  val returnsColor = MaterialTheme.colorScheme.primary
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  Surface(
    modifier = modifier.fillMaxWidth().testTag("donut_chart_card"),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = stringResource(R.string.chart_allocation_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        Box(
          modifier = Modifier.size(164.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val strokeWidth = 24.dp.toPx()
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

            // Base track
            drawArc(
              color = trackColor,
              startAngle = 0f,
              sweepAngle = 360f,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = strokeWidth),
            )

            // Invested slice
            if (animatedInvestedSweep > 0.5f) {
              drawArc(
                color = investedColor,
                startAngle = -90f,
                sweepAngle = animatedInvestedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
              )
            }

            // Returns slice
            val returnsSweep = (360f - animatedInvestedSweep).coerceAtLeast(0f)
            if (returnsSweep > 0.5f) {
              drawArc(
                color = returnsColor,
                startAngle = -90f + animatedInvestedSweep,
                sweepAngle = returnsSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
              )
            }
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "Maturity",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = IndianNumberFormatter.formatCompact(result.totalMaturityValue),
              style =
                MaterialTheme.typography.titleSmall.copy(
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                ),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          DonutLegendRow(
            color = investedColor,
            title = "Invested",
            percentage = investedFraction * 100f,
            value = IndianNumberFormatter.formatCompact(result.totalInvested),
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          DonutLegendRow(
            color = returnsColor,
            title = "Est. Returns",
            percentage = returnsFraction * 100f,
            value = IndianNumberFormatter.formatCompact(result.estimatedReturns),
          )
        }
      }
    }
  }
}

@Composable
private fun DonutLegendRow(
  color: Color,
  title: String,
  percentage: Float,
  value: String,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.weight(1f))
      Text(
        text = String.format(Locale.US, "%.1f%%", percentage),
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
          ),
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
    Text(
      text = value,
      style =
        MaterialTheme.typography.titleSmall.copy(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.SemiBold,
        ),
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(start = 18.dp),
    )
  }
}

@Composable
fun GrowthOverTimeCard(
  result: CalculationResult,
  modifier: Modifier = Modifier,
) {
  var chartStyle by remember { mutableStateOf(GrowthChartStyle.LINE) }
  var selectedIndex by remember(result.yearlyBreakdown) { mutableStateOf<Int?>(null) }

  val points = result.yearlyBreakdown
  val maxValue = (points.maxOfOrNull { it.maturityValue } ?: 1.0).coerceAtLeast(1.0)
  val activePoint = selectedIndex?.let { points.getOrNull(it) } ?: points.lastOrNull()

  val returnsColor = MaterialTheme.colorScheme.primary
  val investedColor = MaterialTheme.colorScheme.secondary
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val surfaceColor = MaterialTheme.colorScheme.surface

  Surface(
    modifier = modifier.fillMaxWidth().testTag("growth_chart_card"),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.chart_growth_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
        SingleChoiceSegmentedButtonRow {
          GrowthChartStyle.entries.forEachIndexed { index, style ->
            SegmentedButton(
              selected = chartStyle == style,
              onClick = { chartStyle = style },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = GrowthChartStyle.entries.size,
                ),
            ) {
              Text(text = style.label, style = MaterialTheme.typography.labelSmall)
            }
          }
        }
      }

      // Active scrubber readout pill
      if (activePoint != null) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = activePoint.label,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Inv: ${IndianNumberFormatter.formatCompact(activePoint.totalInvested)}",
              style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
              color = investedColor,
            )
            Text(
              text = "Total: ${IndianNumberFormatter.formatCompact(activePoint.maturityValue)}",
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                ),
              color = returnsColor,
            )
          }
        }
      }

      // Chart Area with Y-axis labels
      Row(
        modifier = Modifier.fillMaxWidth().height(210.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Y-Axis ticks
        Column(
          modifier = Modifier.padding(end = 8.dp).height(190.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.End,
        ) {
          Text(
            text = IndianNumberFormatter.formatCompact(maxValue),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = IndianNumberFormatter.formatCompact(maxValue * 0.5),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "₹0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Canvas(
          modifier =
            Modifier
              .weight(1f)
              .height(190.dp)
              .pointerInput(points) {
                detectTapGestures { offset ->
                  if (points.isNotEmpty()) {
                    val idx =
                      ((offset.x / size.width.coerceAtLeast(1)) * (points.size - 1))
                        .roundToInt()
                        .coerceIn(0, points.lastIndex)
                    selectedIndex = idx
                  }
                }
              }
              .pointerInput(points) {
                detectHorizontalDragGestures { change, _ ->
                  change.consume()
                  if (points.isNotEmpty()) {
                    val idx =
                      ((change.position.x / size.width.coerceAtLeast(1)) * (points.size - 1))
                        .roundToInt()
                        .coerceIn(0, points.lastIndex)
                    selectedIndex = idx
                  }
                }
              },
        ) {
          val w = size.width
          val h = size.height
          val padV = 8.dp.toPx()
          val chartH = (h - padV * 2f).coerceAtLeast(1f)

          // Horizontal guide lines
          listOf(0f, 0.5f, 1f).forEach { frac ->
            val y = padV + chartH * frac
            drawLine(
              color = gridColor,
              start = Offset(0f, y),
              end = Offset(w, y),
              strokeWidth = 1.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
            )
          }

          if (points.isEmpty()) return@Canvas

          if (chartStyle == GrowthChartStyle.LINE) {
            drawLineChart(
              points = points,
              maxValue = maxValue,
              width = w,
              padV = padV,
              chartH = chartH,
              investedColor = investedColor,
              returnsColor = returnsColor,
              surfaceColor = surfaceColor,
              selectedIndex = selectedIndex,
            )
          } else {
            drawStackedBarChart(
              points = points,
              maxValue = maxValue,
              width = w,
              padV = padV,
              chartH = chartH,
              investedColor = investedColor,
              returnsColor = returnsColor,
              selectedIndex = selectedIndex,
            )
          }
        }
      }

      // X-Axis Start / Mid / End Labels + Legend
      if (points.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 52.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = points.first().label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (points.size >= 3) {
            Text(
              text = points[points.size / 2].label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (points.size >= 2) {
            Text(
              text = points.last().label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(investedColor))
          Text(
            text = "Total Invested",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(returnsColor))
          Text(
            text = "Maturity Value",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLineChart(
  points: List<GrowthYearPoint>,
  maxValue: Double,
  width: Float,
  padV: Float,
  chartH: Float,
  investedColor: Color,
  returnsColor: Color,
  surfaceColor: Color,
  selectedIndex: Int?,
) {
  val count = points.size
  fun xFor(i: Int): Float =
    if (count == 1) width / 2f else (i.toFloat() / (count - 1)) * width

  fun yFor(value: Double): Float =
    padV + chartH * (1f - (value / maxValue).toFloat().coerceIn(0f, 1f))

  val maturityPath = Path()
  val maturityFillPath = Path()
  val investedPath = Path()

  points.forEachIndexed { idx, pt ->
    val x = xFor(idx)
    val yMat = yFor(pt.maturityValue)
    val yInv = yFor(pt.totalInvested)
    if (idx == 0) {
      maturityPath.moveTo(x, yMat)
      maturityFillPath.moveTo(x, padV + chartH)
      maturityFillPath.lineTo(x, yMat)
      investedPath.moveTo(x, yInv)
    } else {
      maturityPath.lineTo(x, yMat)
      maturityFillPath.lineTo(x, yMat)
      investedPath.lineTo(x, yInv)
    }
  }

  val lastX = xFor(points.lastIndex)
  maturityFillPath.lineTo(lastX, padV + chartH)
  maturityFillPath.close()

  drawPath(
    path = maturityFillPath,
    brush =
      Brush.verticalGradient(
        colors = listOf(returnsColor.copy(alpha = 0.28f), returnsColor.copy(alpha = 0.02f)),
        startY = padV,
        endY = padV + chartH,
      ),
  )

  drawPath(
    path = investedPath,
    color = investedColor,
    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
  )

  drawPath(
    path = maturityPath,
    color = returnsColor,
    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
  )

  // Highlight selected or final point
  val highlightIdx = selectedIndex ?: points.lastIndex
  val hp = points[highlightIdx]
  val hx = xFor(highlightIdx)
  val hyMat = yFor(hp.maturityValue)
  val hyInv = yFor(hp.totalInvested)

  drawLine(
    color = returnsColor.copy(alpha = 0.45f),
    start = Offset(hx, padV),
    end = Offset(hx, padV + chartH),
    strokeWidth = 1.5.dp.toPx(),
  )
  drawCircle(color = surfaceColor, radius = 6.dp.toPx(), center = Offset(hx, hyInv))
  drawCircle(color = investedColor, radius = 4.dp.toPx(), center = Offset(hx, hyInv))
  drawCircle(color = surfaceColor, radius = 7.dp.toPx(), center = Offset(hx, hyMat))
  drawCircle(color = returnsColor, radius = 5.dp.toPx(), center = Offset(hx, hyMat))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStackedBarChart(
  points: List<GrowthYearPoint>,
  maxValue: Double,
  width: Float,
  padV: Float,
  chartH: Float,
  investedColor: Color,
  returnsColor: Color,
  selectedIndex: Int?,
) {
  val count = points.size.coerceAtLeast(1)
  val slotWidth = width / count
  val barWidth = (slotWidth * 0.62f).coerceIn(2.dp.toPx(), 24.dp.toPx())
  val baselineY = padV + chartH

  points.forEachIndexed { idx, pt ->
    val centerX = idx * slotWidth + slotWidth / 2f
    val left = centerX - barWidth / 2f
    val totalH = (pt.maturityValue / maxValue).toFloat().coerceIn(0f, 1f) * chartH
    val invH = (pt.totalInvested / maxValue).toFloat().coerceIn(0f, 1f) * chartH
    val retH = (totalH - invH).coerceAtLeast(0f)

    val alpha = if (selectedIndex == null || selectedIndex == idx) 1f else 0.45f

    if (retH > 0.5f) {
      drawRoundRect(
        color = returnsColor.copy(alpha = alpha),
        topLeft = Offset(left, baselineY - totalH),
        size = Size(barWidth, retH + 2f),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
      )
    }
    if (invH > 0.5f) {
      drawRect(
        color = investedColor.copy(alpha = alpha),
        topLeft = Offset(left, baselineY - invH),
        size = Size(barWidth, invH),
      )
    }
  }
}
