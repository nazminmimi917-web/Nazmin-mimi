package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.CandleData
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricGold
import com.example.ui.theme.NeonCyan

@Composable
fun TradingCandleChart(
    candles: List<CandleData>,
    targetPrice: Double,
    stopLoss: Double,
    showEma20: Boolean = true,
    showEma50: Boolean = true,
    showVolume: Boolean = true,
    showLevels: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .background(DarkSurfaceVariant, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        if (candles.isEmpty()) return@Box

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val chartHeight = if (showVolume) height * 0.78f else height
            val volumeHeight = if (showVolume) height * 0.22f else 0f

            val minPrice = candles.minOf { it.low }.coerceAtMost(stopLoss.toFloat() * 0.99f)
            val maxPrice = candles.maxOf { it.high }.coerceAtLeast(targetPrice.toFloat() * 1.01f)
            val priceRange = if (maxPrice > minPrice) maxPrice - minPrice else 1f

            val maxVolume = candles.maxOfOrNull { it.volume } ?: 1f

            // Draw grid lines
            val gridCount = 4
            for (i in 0..gridCount) {
                val y = chartHeight * (i.toFloat() / gridCount)
                drawLine(
                    color = DarkCardBorder.copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            }

            val candleCount = candles.size
            val slotWidth = width / candleCount
            val candleBodyWidth = (slotWidth * 0.65f).coerceIn(4f, 16f)

            // EMA 20 & EMA 50 Paths
            val ema20Path = Path()
            val ema50Path = Path()
            var ema20Started = false
            var ema50Started = false

            candles.forEachIndexed { index, candle ->
                val xCenter = index * slotWidth + (slotWidth / 2f)

                // Price coordinates
                val openY = chartHeight - ((candle.open - minPrice) / priceRange) * chartHeight
                val closeY = chartHeight - ((candle.close - minPrice) / priceRange) * chartHeight
                val highY = chartHeight - ((candle.high - minPrice) / priceRange) * chartHeight
                val lowY = chartHeight - ((candle.low - minPrice) / priceRange) * chartHeight

                val color = if (candle.isBullish) BullishGreen else BearishRed

                // Draw Wick
                drawLine(
                    color = color,
                    start = Offset(xCenter, highY),
                    end = Offset(xCenter, lowY),
                    strokeWidth = 2f
                )

                // Draw Body
                val bodyTop = minOf(openY, closeY)
                val bodyHeight = maxOf(Math.abs(openY - closeY), 3f)

                drawRect(
                    color = color,
                    topLeft = Offset(xCenter - (candleBodyWidth / 2f), bodyTop),
                    size = Size(candleBodyWidth, bodyHeight)
                )

                // Draw Volume Bar at bottom
                if (showVolume) {
                    val volRatio = (candle.volume / maxVolume).coerceIn(0.05f, 1f)
                    val volBarHeight = volRatio * (volumeHeight - 8f)
                    val volTop = height - volBarHeight

                    drawRect(
                        color = color.copy(alpha = 0.35f),
                        topLeft = Offset(xCenter - (candleBodyWidth / 2f), volTop),
                        size = Size(candleBodyWidth, volBarHeight)
                    )
                }

                // EMA 20 calculation
                val ema20Val = (candle.open * 0.4f + candle.close * 0.6f)
                val ema20Y = chartHeight - ((ema20Val - minPrice) / priceRange) * chartHeight
                if (!ema20Started) {
                    ema20Path.moveTo(xCenter, ema20Y)
                    ema20Started = true
                } else {
                    ema20Path.lineTo(xCenter, ema20Y)
                }

                // EMA 50 calculation
                val ema50Val = (candle.open * 0.7f + candle.close * 0.3f)
                val ema50Y = chartHeight - ((ema50Val - minPrice) / priceRange) * chartHeight
                if (!ema50Started) {
                    ema50Path.moveTo(xCenter, ema50Y)
                    ema50Started = true
                } else {
                    ema50Path.lineTo(xCenter, ema50Y)
                }
            }

            // Draw smoothed EMA 20 Neon Line
            if (showEma20) {
                drawPath(
                    path = ema20Path,
                    color = NeonCyan.copy(alpha = 0.9f),
                    style = Stroke(width = 2.5f)
                )
            }

            // Draw EMA 50 Purple Line
            if (showEma50) {
                drawPath(
                    path = ema50Path,
                    color = Color(0xFFA855F7).copy(alpha = 0.85f),
                    style = Stroke(width = 2f)
                )
            }

            if (showLevels) {
                // Draw Target Take Profit line (Gold)
                val tpY = chartHeight - ((targetPrice.toFloat() - minPrice) / priceRange) * chartHeight
                if (tpY in 0f..chartHeight) {
                    drawLine(
                        color = ElectricGold,
                        start = Offset(0f, tpY),
                        end = Offset(width, tpY),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f))
                    )
                }

                // Draw Stop Loss line (Red)
                val slY = chartHeight - ((stopLoss.toFloat() - minPrice) / priceRange) * chartHeight
                if (slY in 0f..chartHeight) {
                    drawLine(
                        color = BearishRed.copy(alpha = 0.85f),
                        start = Offset(0f, slY),
                        end = Offset(width, slY),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                    )
                }
            }
        }
    }
}
