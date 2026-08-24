package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AIScanResult
import com.example.data.model.AppReleaseInfo
import com.example.data.model.CandleData
import com.example.data.model.DownloadState
import com.example.data.model.SignalType
import com.example.data.model.TradingAsset
import com.example.ui.components.TradingCandleChart
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ChartConfig
import com.example.viewmodel.PaperPosition

@Composable
fun HomeScreen(
    releaseInfo: AppReleaseInfo,
    downloadState: DownloadState,
    selectedAsset: TradingAsset,
    assetsList: List<TradingAsset>,
    candles: List<CandleData>,
    scanResult: AIScanResult?,
    isScanning: Boolean,
    selectedCategory: String,
    chartConfig: ChartConfig,
    paperBalance: Double,
    paperPositions: List<PaperPosition>,
    isLiveTicking: Boolean,
    onCategorySelected: (String) -> Unit,
    onTimeframeSelected: (String) -> Unit,
    onToggleIndicator: (String) -> Unit,
    onToggleLiveTicks: () -> Unit,
    onAssetSelected: (TradingAsset) -> Unit,
    onBuyOrder: () -> Unit,
    onSellOrder: () -> Unit,
    onClosePosition: (String) -> Unit,
    onRunScan: () -> Unit,
    onNavigateToDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(scrollState)
            .padding(bottom = 90.dp)
    ) {
        // App Top Header with Logo & Live Status
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.img_am_power_logo),
                    contentDescription = "AM Power Logo",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AM Power",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "AI Trading & Signals Engine",
                        fontSize = 11.sp,
                        color = NeonCyan,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Live status toggle
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp))
                    .clickable { onToggleLiveTicks() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isLiveTicking) Icons.Default.FiberManualRecord else Icons.Default.Pause,
                    contentDescription = null,
                    tint = if (isLiveTicking) BullishGreen else TextMuted,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isLiveTicking) "LIVE FEED" else "PAUSED",
                    fontSize = 11.sp,
                    color = if (isLiveTicking) BullishGreen else TextMuted,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Category Filter Chips
        val categories = listOf(
            "ALL",
            "ALL OTC",
            "OTC FOREX",
            "OTC CRYPTO",
            "OTC COMMODITIES",
            "OTC STOCKS",
            "CRYPTO",
            "FOREX",
            "STOCKS",
            "COMMODITIES"
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                val isOtcCat = cat.contains("OTC")
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isSelected) (if (isOtcCat) ElectricGold.copy(alpha = 0.25f) else NeonCyan.copy(alpha = 0.2f))
                            else DarkSurfaceVariant
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) (if (isOtcCat) ElectricGold else NeonCyan) else DarkCardBorder,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { onCategorySelected(cat) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) (if (isOtcCat) ElectricGold else NeonCyan) else TextSecondary
                    )
                }
            }
        }

        // Horizontal Asset Selector Cards
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(assetsList) { asset ->
                val isSelected = asset.symbol == selectedAsset.symbol
                val isOtc = asset.symbol.contains("OTC")
                Card(
                    modifier = Modifier
                        .width(155.dp)
                        .clickable { onAssetSelected(asset) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) DarkSurface.copy(alpha = 0.95f) else DarkSurfaceVariant
                    ),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(
                            if (isSelected) listOf(if (isOtc) ElectricGold else NeonCyan, ElectricGold) else listOf(DarkCardBorder, DarkCardBorder)
                        ),
                        width = if (isSelected) 1.5.dp else 1.dp
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = asset.symbol,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            val isPos = asset.changePercent >= 0
                            Text(
                                text = "${if (isPos) "+" else ""}${String.format("%.2f", asset.changePercent)}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPos) BullishGreen else BearishRed
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$${if (asset.price < 5) String.format("%.5f", asset.price) else if (asset.price < 100) String.format("%.2f", asset.price) else String.format("%,.2f", asset.price)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Signal tag
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when (asset.signal) {
                                            SignalType.STRONG_BUY, SignalType.BUY -> BullishGreen.copy(alpha = 0.2f)
                                            SignalType.STRONG_SELL, SignalType.SELL -> BearishRed.copy(alpha = 0.2f)
                                            else -> ElectricGold.copy(alpha = 0.2f)
                                        }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = asset.signal.label,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (asset.signal) {
                                        SignalType.STRONG_BUY, SignalType.BUY -> BullishGreen
                                        SignalType.STRONG_SELL, SignalType.SELL -> BearishRed
                                        else -> ElectricGold
                                    }
                                )
                            }

                            if (isOtc) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(ElectricGold.copy(alpha = 0.15f))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "OTC",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ElectricGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // ACTIVE CHART & TECHNICAL ANALYSIS CARD
        // ==========================================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.linearGradient(listOf(DarkCardBorder, DarkCardBorder))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header of active asset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = selectedAsset.symbol,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = selectedAsset.name,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "$${if (selectedAsset.price < 10) String.format("%.4f", selectedAsset.price) else String.format("%,.2f", selectedAsset.price)}",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selectedAsset.changePercent >= 0) BullishGreen else BearishRed
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "24h High: $${String.format("%,.2f", selectedAsset.high24h)}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "24h Low: $${String.format("%,.2f", selectedAsset.low24h)}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "24h Vol: ${selectedAsset.volume24h}",
                            fontSize = 11.sp,
                            color = NeonCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Timeframe Bar with 5s, 10s, 15s fast scalping options
                val timeframes = listOf("5s", "10s", "15s", "1m", "5m", "15m", "1h", "4h", "1D")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceVariant)
                        .horizontalScroll(rememberScrollState())
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    timeframes.forEach { tf ->
                        val isSelected = chartConfig.timeframe == tf
                        val isFastSeconds = tf.endsWith("s")
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isSelected && isFastSeconds -> ElectricGold
                                        isSelected -> NeonCyan
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable { onTimeframeSelected(tf) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isFastSeconds) {
                                    Icon(
                                        imageVector = Icons.Default.TrendingUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(10.dp),
                                        tint = if (isSelected) Color.Black else ElectricGold
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                }
                                Text(
                                    text = tf,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else if (isFastSeconds) ElectricGold else TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Indicator Toggles Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IndicatorChip(label = "EMA 20", active = chartConfig.showEma20) { onToggleIndicator("EMA20") }
                    IndicatorChip(label = "EMA 50", active = chartConfig.showEma50) { onToggleIndicator("EMA50") }
                    IndicatorChip(label = "VOLUME", active = chartConfig.showVolume) { onToggleIndicator("VOL") }
                    IndicatorChip(label = "TP/SL LEVELS", active = chartConfig.showLevels) { onToggleIndicator("LEVELS") }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // The Candlestick Chart
                TradingCandleChart(
                    candles = candles,
                    targetPrice = selectedAsset.targetPrice,
                    stopLoss = selectedAsset.stopLoss,
                    showEma20 = chartConfig.showEma20,
                    showEma50 = chartConfig.showEma50,
                    showVolume = chartConfig.showVolume,
                    showLevels = chartConfig.showLevels
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Key Trading Levels Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceVariant)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Target (TP)", fontSize = 10.sp, color = ElectricGold, fontWeight = FontWeight.SemiBold)
                        Text(text = "$${String.format("%,.2f", selectedAsset.targetPrice)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Column {
                        Text(text = "Stop Loss (SL)", fontSize = 10.sp, color = BearishRed, fontWeight = FontWeight.SemiBold)
                        Text(text = "$${String.format("%,.2f", selectedAsset.stopLoss)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Column {
                        Text(text = "RSI (14)", fontSize = 10.sp, color = NeonCyan, fontWeight = FontWeight.SemiBold)
                        Text(text = "${selectedAsset.rsi}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Column {
                        Text(text = "Confidence", fontSize = 10.sp, color = BullishGreen, fontWeight = FontWeight.SemiBold)
                        Text(text = "${selectedAsset.confidence}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BullishGreen)
                    }
                }
            }
        }

        // ==========================================
        // PAPER TRADING CONSOLE & ORDER SIMULATION
        // ==========================================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.linearGradient(listOf(DarkCardBorder, DarkCardBorder))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Live Paper Trading",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "Balance: $${String.format("%,.2f", paperBalance)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElectricGold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Buy / Sell Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onBuyOrder,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("buy_order_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BullishGreen)
                    ) {
                        Icon(imageVector = Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "BUY / LONG ($500)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                    }

                    Button(
                        onClick = onSellOrder,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("sell_order_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BearishRed)
                    ) {
                        Icon(imageVector = Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "SELL / SHORT ($500)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    }
                }

                // Active Open Positions
                if (paperPositions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Active Positions (${paperPositions.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    paperPositions.forEach { pos ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkSurfaceVariant)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${pos.symbol} • ${pos.type}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (pos.type.contains("BUY")) BullishGreen else BearishRed
                                )
                                Text(
                                    text = "Entry: $${String.format("%,.2f", pos.entryPrice)} | Now: $${String.format("%,.2f", pos.currentPrice)}",
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val isGain = pos.pnl >= 0
                                Text(
                                    text = "${if (isGain) "+" else ""}$${String.format("%.2f", pos.pnl)} (${String.format("%.1f", pos.pnlPercent)}%)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isGain) BullishGreen else BearishRed
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = { onClosePosition(pos.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close Position",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // AI PATTERN SCANNER CARD
        // ==========================================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.linearGradient(listOf(DarkCardBorder, DarkCardBorder))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Pattern Scanner",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Button(
                        onClick = onRunScan,
                        enabled = !isScanning,
                        modifier = Modifier.height(34.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = Color.Black,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = if (isScanning) "Analyzing..." else "Scan AI Patterns",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                scanResult?.let { result ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        result.detectedPatterns.forEach { pattern ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(DarkSurfaceVariant)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = ElectricGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = pattern,
                                    fontSize = 12.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = result.recommendation,
                            fontSize = 12.sp,
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // ==========================================
        // DOWNLOAD / INSTALL AM POWER BANNER
        // ==========================================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clickable { onNavigateToDownload() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2038)),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.6f), ElectricGold.copy(alpha = 0.6f)))
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AM Power APK Center (v1.2.4)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Download standalone APK, share, or check updates",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ShowChart,
                    contentDescription = null,
                    tint = ElectricGold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun IndicatorChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) NeonCyan.copy(alpha = 0.15f) else DarkSurfaceVariant)
            .border(
                width = 1.dp,
                color = if (active) NeonCyan else DarkCardBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            color = if (active) NeonCyan else TextSecondary
        )
    }
}
