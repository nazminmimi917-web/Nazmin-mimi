package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.download.ApkInstallerManager
import com.example.data.model.AIScanResult
import com.example.data.model.AppReleaseInfo
import com.example.data.model.CandleData
import com.example.data.model.DownloadState
import com.example.data.model.SignalType
import com.example.data.model.TradingAsset
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import kotlin.random.Random

data class PaperPosition(
    val id: String,
    val symbol: String,
    val type: String, // "BUY / LONG" or "SELL / SHORT"
    val entryPrice: Double,
    val currentPrice: Double,
    val size: Double,
    val pnl: Double,
    val pnlPercent: Double
)

data class ChartConfig(
    val timeframe: String = "15m",
    val showEma20: Boolean = true,
    val showEma50: Boolean = true,
    val showVolume: Boolean = true,
    val showBollinger: Boolean = true,
    val showLevels: Boolean = true
)

class AMPowerViewModel(application: Application) : AndroidViewModel(application) {

    private val apkManager = ApkInstallerManager(application.applicationContext)

    private val _releaseInfo = MutableStateFlow(AppReleaseInfo())
    val releaseInfo: StateFlow<AppReleaseInfo> = _releaseInfo.asStateFlow()

    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _installPermissionPrompt = MutableStateFlow(false)
    val installPermissionPrompt: StateFlow<Boolean> = _installPermissionPrompt.asStateFlow()

    private val _statusSnackbar = MutableStateFlow<String?>(null)
    val statusSnackbar: StateFlow<String?> = _statusSnackbar.asStateFlow()

    private val _selectedCategory = MutableStateFlow("ALL")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _chartConfig = MutableStateFlow(ChartConfig())
    val chartConfig: StateFlow<ChartConfig> = _chartConfig.asStateFlow()

    private val _paperBalance = MutableStateFlow(10000.0)
    val paperBalance: StateFlow<Double> = _paperBalance.asStateFlow()

    private val _paperPositions = MutableStateFlow<List<PaperPosition>>(emptyList())
    val paperPositions: StateFlow<List<PaperPosition>> = _paperPositions.asStateFlow()

    private val _isLiveTicking = MutableStateFlow(true)
    val isLiveTicking: StateFlow<Boolean> = _isLiveTicking.asStateFlow()

    // Full catalog of trading assets with All OTC Markets
    private val masterAssets = listOf(
        // ==================== OTC FOREX MARKETS ====================
        TradingAsset(
            symbol = "EUR/USD (OTC)",
            name = "Euro / US Dollar OTC",
            price = 1.08725,
            changePercent = +0.48,
            high24h = 1.09150,
            low24h = 1.08420,
            volume24h = "$18.6B",
            signal = SignalType.STRONG_BUY,
            confidence = 94,
            patternName = "OTC Double Bottom Reversal + EMA 20 Push",
            targetPrice = 1.09450,
            stopLoss = 1.08350,
            rsi = 56.4,
            timeframe = "1m"
        ),
        TradingAsset(
            symbol = "GBP/USD (OTC)",
            name = "British Pound / USD OTC",
            price = 1.29480,
            changePercent = +0.65,
            high24h = 1.29950,
            low24h = 1.28900,
            volume24h = "$14.2B",
            signal = SignalType.BUY,
            confidence = 91,
            patternName = "Ascending Channel Bullish Bounce",
            targetPrice = 1.30250,
            stopLoss = 1.28850,
            rsi = 58.9,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "USD/BDT (OTC)",
            name = "US Dollar / Bangladeshi Taka OTC",
            price = 121.85,
            changePercent = +0.22,
            high24h = 122.40,
            low24h = 121.50,
            volume24h = "$2.45B",
            signal = SignalType.BUY,
            confidence = 88,
            patternName = "Upward Consolidation Breakout",
            targetPrice = 123.50,
            stopLoss = 120.90,
            rsi = 55.2,
            timeframe = "15s"
        ),
        TradingAsset(
            symbol = "USD/JPY (OTC)",
            name = "US Dollar / Yen OTC",
            price = 154.320,
            changePercent = -0.38,
            high24h = 155.100,
            low24h = 153.850,
            volume24h = "$12.8B",
            signal = SignalType.SELL,
            confidence = 87,
            patternName = "Bearish Pin Bar on Resistance",
            targetPrice = 153.200,
            stopLoss = 155.250,
            rsi = 44.1,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "AUD/CAD (OTC)",
            name = "Aussie / Canadian Dollar OTC",
            price = 0.91260,
            changePercent = +0.52,
            high24h = 0.91680,
            low24h = 0.90850,
            volume24h = "$6.4B",
            signal = SignalType.STRONG_BUY,
            confidence = 93,
            patternName = "Morning Star Candlestick Formation",
            targetPrice = 0.91950,
            stopLoss = 0.90750,
            rsi = 62.0,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "USD/CHF (OTC)",
            name = "US Dollar / Swiss Franc OTC",
            price = 0.88450,
            changePercent = -0.28,
            high24h = 0.88900,
            low24h = 0.88120,
            volume24h = "$5.8B",
            signal = SignalType.SELL,
            confidence = 84,
            patternName = "Double Top Rejection at EMA 50",
            targetPrice = 0.87850,
            stopLoss = 0.88950,
            rsi = 42.8,
            timeframe = "15s"
        ),
        TradingAsset(
            symbol = "NZD/USD (OTC)",
            name = "Kiwi / US Dollar OTC",
            price = 0.59140,
            changePercent = +0.72,
            high24h = 0.59550,
            low24h = 0.58700,
            volume24h = "$4.9B",
            signal = SignalType.STRONG_BUY,
            confidence = 92,
            patternName = "Bullish Flag Liquidity Sweep",
            targetPrice = 0.59800,
            stopLoss = 0.58650,
            rsi = 65.1,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "EUR/JPY (OTC)",
            name = "Euro / Yen OTC",
            price = 167.750,
            changePercent = +0.41,
            high24h = 168.400,
            low24h = 166.900,
            volume24h = "$8.1B",
            signal = SignalType.BUY,
            confidence = 89,
            patternName = "Higher Lows Trendline Bounce",
            targetPrice = 169.200,
            stopLoss = 166.800,
            rsi = 59.3,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "GBP/JPY (OTC)",
            name = "Pound / Yen OTC (Dragon)",
            price = 199.650,
            changePercent = +0.84,
            high24h = 200.800,
            low24h = 198.400,
            volume24h = "$9.5B",
            signal = SignalType.STRONG_BUY,
            confidence = 95,
            patternName = "Momentum Breakout above Key Level",
            targetPrice = 202.000,
            stopLoss = 198.200,
            rsi = 68.4,
            timeframe = "15s"
        ),
        TradingAsset(
            symbol = "AUD/USD (OTC)",
            name = "Australian Dollar / USD OTC",
            price = 0.65850,
            changePercent = +0.39,
            high24h = 0.66200,
            low24h = 0.65450,
            volume24h = "$7.3B",
            signal = SignalType.BUY,
            confidence = 86,
            patternName = "Cup and Handle Formation",
            targetPrice = 0.66500,
            stopLoss = 0.65350,
            rsi = 57.0,
            timeframe = "1m"
        ),
        TradingAsset(
            symbol = "EUR/GBP (OTC)",
            name = "Euro / British Pound OTC",
            price = 0.84050,
            changePercent = -0.15,
            high24h = 0.84400,
            low24h = 0.83800,
            volume24h = "$4.2B",
            signal = SignalType.NEUTRAL,
            confidence = 76,
            patternName = "Sideways Range Oscillation",
            targetPrice = 0.84500,
            stopLoss = 0.83700,
            rsi = 49.5,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "USD/INR (OTC)",
            name = "US Dollar / Indian Rupee OTC",
            price = 86.48,
            changePercent = +0.18,
            high24h = 86.80,
            low24h = 86.20,
            volume24h = "$3.1B",
            signal = SignalType.BUY,
            confidence = 85,
            patternName = "Ascending Support Baseline",
            targetPrice = 87.20,
            stopLoss = 85.95,
            rsi = 54.8,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "USD/PKR (OTC)",
            name = "US Dollar / Pakistani Rupee OTC",
            price = 278.60,
            changePercent = +0.12,
            high24h = 279.80,
            low24h = 277.90,
            volume24h = "$1.6B",
            signal = SignalType.NEUTRAL,
            confidence = 78,
            patternName = "Tight Range Compression",
            targetPrice = 281.00,
            stopLoss = 276.50,
            rsi = 51.2,
            timeframe = "15s"
        ),
        TradingAsset(
            symbol = "USD/BRL (OTC)",
            name = "US Dollar / Brazilian Real OTC",
            price = 5.7850,
            changePercent = +0.62,
            high24h = 5.8400,
            low24h = 5.7200,
            volume24h = "$2.9B",
            signal = SignalType.STRONG_BUY,
            confidence = 90,
            patternName = "Bullish Engulfing Pattern",
            targetPrice = 5.9200,
            stopLoss = 5.6900,
            rsi = 63.8,
            timeframe = "1m"
        ),
        TradingAsset(
            symbol = "USD/TRY (OTC)",
            name = "US Dollar / Turkish Lira OTC",
            price = 35.680,
            changePercent = +0.45,
            high24h = 36.100,
            low24h = 35.400,
            volume24h = "$2.1B",
            signal = SignalType.BUY,
            confidence = 88,
            patternName = "Steep Trendline Ascent",
            targetPrice = 36.500,
            stopLoss = 35.100,
            rsi = 66.2,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "CAD/JPY (OTC)",
            name = "Canadian Dollar / Yen OTC",
            price = 109.850,
            changePercent = +0.55,
            high24h = 110.600,
            low24h = 109.100,
            volume24h = "$3.8B",
            signal = SignalType.BUY,
            confidence = 89,
            patternName = "Inverse Head & Shoulders",
            targetPrice = 111.400,
            stopLoss = 108.900,
            rsi = 60.5,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "AUD/NZD (OTC)",
            name = "Aussie / Kiwi OTC",
            price = 1.11320,
            changePercent = -0.32,
            high24h = 1.11800,
            low24h = 1.10950,
            volume24h = "$2.5B",
            signal = SignalType.SELL,
            confidence = 83,
            patternName = "Descending Wedge Breakdown",
            targetPrice = 1.10400,
            stopLoss = 1.11900,
            rsi = 41.0,
            timeframe = "15s"
        ),

        // ==================== OTC CRYPTO MARKETS ====================
        TradingAsset(
            symbol = "BTC/USD (OTC)",
            name = "Bitcoin OTC 24/7",
            price = 98650.0,
            changePercent = +4.95,
            high24h = 99400.0,
            low24h = 95100.0,
            volume24h = "$6.85B",
            signal = SignalType.STRONG_BUY,
            confidence = 97,
            patternName = "Parabolic Trend Continuation + FVG Retest",
            targetPrice = 105000.0,
            stopLoss = 96400.0,
            rsi = 72.8,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "ETH/USD (OTC)",
            name = "Ethereum OTC 24/7",
            price = 3295.0,
            changePercent = +3.42,
            high24h = 3360.0,
            low24h = 3180.0,
            volume24h = "$3.40B",
            signal = SignalType.STRONG_BUY,
            confidence = 93,
            patternName = "Golden Cross on EMA 20/50",
            targetPrice = 3580.0,
            stopLoss = 3200.0,
            rsi = 64.2,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "SOL/USD (OTC)",
            name = "Solana OTC 24/7",
            price = 218.40,
            changePercent = +8.90,
            high24h = 226.50,
            low24h = 201.00,
            volume24h = "$2.95B",
            signal = SignalType.STRONG_BUY,
            confidence = 96,
            patternName = "Explosive Volume Breakout",
            targetPrice = 252.00,
            stopLoss = 208.00,
            rsi = 76.5,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "BNB/USD (OTC)",
            name = "Binance Coin OTC",
            price = 654.50,
            changePercent = +2.65,
            high24h = 668.00,
            low24h = 638.00,
            volume24h = "$1.12B",
            signal = SignalType.BUY,
            confidence = 88,
            patternName = "Ascending Triangle Accumulation",
            targetPrice = 695.00,
            stopLoss = 635.00,
            rsi = 59.4,
            timeframe = "15s"
        ),
        TradingAsset(
            symbol = "XRP/USD (OTC)",
            name = "Ripple OTC",
            price = 2.4580,
            changePercent = +12.40,
            high24h = 2.6200,
            low24h = 2.1800,
            volume24h = "$4.10B",
            signal = SignalType.STRONG_BUY,
            confidence = 98,
            patternName = "Multi-Year High Breakout",
            targetPrice = 2.9500,
            stopLoss = 2.2500,
            rsi = 81.2,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "DOGE/USD (OTC)",
            name = "Dogecoin OTC",
            price = 0.3845,
            changePercent = +6.80,
            high24h = 0.4120,
            low24h = 0.3580,
            volume24h = "$1.85B",
            signal = SignalType.BUY,
            confidence = 90,
            patternName = "Bullish Pennant Surge",
            targetPrice = 0.4600,
            stopLoss = 0.3520,
            rsi = 67.5,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "ADA/USD (OTC)",
            name = "Cardano OTC",
            price = 0.8420,
            changePercent = +5.15,
            high24h = 0.8850,
            low24h = 0.7950,
            volume24h = "$920M",
            signal = SignalType.BUY,
            confidence = 87,
            patternName = "Support Level Demand Zone",
            targetPrice = 0.9600,
            stopLoss = 0.7850,
            rsi = 61.3,
            timeframe = "15s"
        ),
        TradingAsset(
            symbol = "TON/USD (OTC)",
            name = "Toncoin OTC",
            price = 5.820,
            changePercent = +4.30,
            high24h = 6.100,
            low24h = 5.550,
            volume24h = "$680M",
            signal = SignalType.BUY,
            confidence = 89,
            patternName = "Rounding Bottom Recovery",
            targetPrice = 6.600,
            stopLoss = 5.450,
            rsi = 62.8,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "AVAX/USD (OTC)",
            name = "Avalanche OTC",
            price = 36.80,
            changePercent = +7.20,
            high24h = 38.50,
            low24h = 34.10,
            volume24h = "$840M",
            signal = SignalType.STRONG_BUY,
            confidence = 92,
            patternName = "Break of Structure (BOS) Upward",
            targetPrice = 42.50,
            stopLoss = 34.00,
            rsi = 69.1,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "LINK/USD (OTC)",
            name = "Chainlink OTC",
            price = 18.65,
            changePercent = +3.85,
            high24h = 19.40,
            low24h = 17.80,
            volume24h = "$510M",
            signal = SignalType.BUY,
            confidence = 86,
            patternName = "EMA Ribbon Expansion",
            targetPrice = 21.00,
            stopLoss = 17.50,
            rsi = 58.7,
            timeframe = "15s"
        ),

        // ==================== OTC COMMODITIES ====================
        TradingAsset(
            symbol = "XAU/USD (OTC)",
            name = "Gold OTC 24/7",
            price = 2754.60,
            changePercent = +0.82,
            high24h = 2772.00,
            low24h = 2738.00,
            volume24h = "$9.80B",
            signal = SignalType.STRONG_BUY,
            confidence = 95,
            patternName = "All-Time High Pullback & Re-Test Bounce",
            targetPrice = 2820.00,
            stopLoss = 2730.00,
            rsi = 66.8,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "XAG/USD (OTC)",
            name = "Silver OTC",
            price = 31.850,
            changePercent = +1.45,
            high24h = 32.400,
            low24h = 31.200,
            volume24h = "$2.40B",
            signal = SignalType.STRONG_BUY,
            confidence = 91,
            patternName = "Clean Breakout of Resistance Band",
            targetPrice = 33.500,
            stopLoss = 30.900,
            rsi = 68.2,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "US Crude (OTC)",
            name = "WTI Crude Oil OTC",
            price = 71.45,
            changePercent = -1.15,
            high24h = 73.20,
            low24h = 70.80,
            volume24h = "$5.10B",
            signal = SignalType.SELL,
            confidence = 85,
            patternName = "Bearish Head & Shoulders Formation",
            targetPrice = 68.80,
            stopLoss = 73.50,
            rsi = 39.4,
            timeframe = "15s"
        ),
        TradingAsset(
            symbol = "Brent Oil (OTC)",
            name = "Brent Crude Oil OTC",
            price = 75.30,
            changePercent = -0.95,
            high24h = 76.90,
            low24h = 74.60,
            volume24h = "$4.60B",
            signal = SignalType.SELL,
            confidence = 84,
            patternName = "Lower Highs Rejection",
            targetPrice = 72.50,
            stopLoss = 77.10,
            rsi = 41.8,
            timeframe = "1m"
        ),
        TradingAsset(
            symbol = "Natural Gas (OTC)",
            name = "Natural Gas OTC",
            price = 3.125,
            changePercent = +3.20,
            high24h = 3.280,
            low24h = 2.980,
            volume24h = "$1.10B",
            signal = SignalType.BUY,
            confidence = 87,
            patternName = "Seasonal Demand Spike Breakout",
            targetPrice = 3.450,
            stopLoss = 2.950,
            rsi = 63.4,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "Copper (OTC)",
            name = "High Grade Copper OTC",
            price = 4.185,
            changePercent = +1.10,
            high24h = 4.250,
            low24h = 4.110,
            volume24h = "$950M",
            signal = SignalType.BUY,
            confidence = 86,
            patternName = "Industrial Channel Upswing",
            targetPrice = 4.380,
            stopLoss = 4.080,
            rsi = 58.2,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "Platinum (OTC)",
            name = "Platinum Spot OTC",
            price = 965.20,
            changePercent = +0.75,
            high24h = 978.00,
            low24h = 954.00,
            volume24h = "$720M",
            signal = SignalType.NEUTRAL,
            confidence = 79,
            patternName = "Horizontal Range Equilibrium",
            targetPrice = 995.00,
            stopLoss = 945.00,
            rsi = 52.0,
            timeframe = "15s"
        ),

        // ==================== OTC STOCKS & INDICES ====================
        TradingAsset(
            symbol = "AAPL (OTC)",
            name = "Apple Inc OTC",
            price = 232.80,
            changePercent = +1.45,
            high24h = 235.40,
            low24h = 229.80,
            volume24h = "$7.20B",
            signal = SignalType.BUY,
            confidence = 92,
            patternName = "Bullish Continuation on High Vol",
            targetPrice = 246.00,
            stopLoss = 228.00,
            rsi = 62.5,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "MSFT (OTC)",
            name = "Microsoft OTC",
            price = 422.60,
            changePercent = +1.80,
            high24h = 427.00,
            low24h = 416.50,
            volume24h = "$5.80B",
            signal = SignalType.STRONG_BUY,
            confidence = 94,
            patternName = "AI Cloud Revenue Breakout",
            targetPrice = 445.00,
            stopLoss = 414.00,
            rsi = 65.0,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "TSLA (OTC)",
            name = "Tesla Inc OTC",
            price = 268.90,
            changePercent = +4.10,
            high24h = 276.00,
            low24h = 258.00,
            volume24h = "$8.90B",
            signal = SignalType.STRONG_BUY,
            confidence = 95,
            patternName = "Robotaxi & Autopilot Surge",
            targetPrice = 295.00,
            stopLoss = 255.00,
            rsi = 71.0,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "NVDA (OTC)",
            name = "NVIDIA Corp OTC",
            price = 144.50,
            changePercent = +3.25,
            high24h = 147.20,
            low24h = 139.80,
            volume24h = "$11.4B",
            signal = SignalType.STRONG_BUY,
            confidence = 96,
            patternName = "Blackwell Demand Supercycle",
            targetPrice = 162.00,
            stopLoss = 138.00,
            rsi = 69.4,
            timeframe = "15s"
        ),
        TradingAsset(
            symbol = "AMZN (OTC)",
            name = "Amazon.com OTC",
            price = 204.80,
            changePercent = +2.10,
            high24h = 208.50,
            low24h = 201.20,
            volume24h = "$4.90B",
            signal = SignalType.BUY,
            confidence = 90,
            patternName = "E-Commerce & AWS Margins Boost",
            targetPrice = 220.00,
            stopLoss = 198.00,
            rsi = 61.2,
            timeframe = "1m"
        ),
        TradingAsset(
            symbol = "GOOGL (OTC)",
            name = "Alphabet Google OTC",
            price = 182.60,
            changePercent = +1.65,
            high24h = 185.80,
            low24h = 179.50,
            volume24h = "$4.10B",
            signal = SignalType.BUY,
            confidence = 88,
            patternName = "Gemini AI Search Monetization",
            targetPrice = 196.00,
            stopLoss = 177.00,
            rsi = 59.8,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "META (OTC)",
            name = "Meta Platforms OTC",
            price = 592.50,
            changePercent = +3.40,
            high24h = 604.00,
            low24h = 579.00,
            volume24h = "$5.60B",
            signal = SignalType.STRONG_BUY,
            confidence = 93,
            patternName = "Llama AI Ecosystem Expansion",
            targetPrice = 635.00,
            stopLoss = 575.00,
            rsi = 68.1,
            timeframe = "10s"
        ),
        TradingAsset(
            symbol = "INTC (OTC)",
            name = "Intel Corp OTC",
            price = 24.85,
            changePercent = -1.85,
            high24h = 25.80,
            low24h = 24.30,
            volume24h = "$1.40B",
            signal = SignalType.SELL,
            confidence = 82,
            patternName = "Foundry Restructuring Resistance",
            targetPrice = 22.50,
            stopLoss = 26.20,
            rsi = 38.5,
            timeframe = "15s"
        ),
        TradingAsset(
            symbol = "BA (OTC)",
            name = "Boeing Co OTC",
            price = 156.40,
            changePercent = -0.80,
            high24h = 160.20,
            low24h = 154.50,
            volume24h = "$1.65B",
            signal = SignalType.NEUTRAL,
            confidence = 77,
            patternName = "Production Resumption Base",
            targetPrice = 168.00,
            stopLoss = 151.00,
            rsi = 47.0,
            timeframe = "1m"
        ),
        TradingAsset(
            symbol = "US500 (OTC)",
            name = "S&P 500 OTC Index",
            price = 5982.50,
            changePercent = +0.75,
            high24h = 6010.00,
            low24h = 5940.00,
            volume24h = "$24.0B",
            signal = SignalType.STRONG_BUY,
            confidence = 95,
            patternName = "Index New Highs Momentum",
            targetPrice = 6120.00,
            stopLoss = 5920.00,
            rsi = 67.5,
            timeframe = "5s"
        ),
        TradingAsset(
            symbol = "USTEC (OTC)",
            name = "NASDAQ 100 OTC Index",
            price = 20980.0,
            changePercent = +1.15,
            high24h = 21150.0,
            low24h = 20750.0,
            volume24h = "$28.5B",
            signal = SignalType.STRONG_BUY,
            confidence = 96,
            patternName = "Tech Leaders All-Out Rally",
            targetPrice = 21600.0,
            stopLoss = 20700.0,
            rsi = 70.4,
            timeframe = "10s"
        ),

        // ==================== REGULAR MARKETS ====================
        TradingAsset(
            symbol = "BTC/USDT",
            name = "Bitcoin Spot",
            price = 98450.0,
            changePercent = +4.82,
            high24h = 99120.0,
            low24h = 94800.0,
            volume24h = "$4.28B",
            signal = SignalType.STRONG_BUY,
            confidence = 96,
            patternName = "Ascending Triangle Breakout + FVG",
            targetPrice = 104500.0,
            stopLoss = 96200.0,
            rsi = 64.5,
            timeframe = "15m"
        ),
        TradingAsset(
            symbol = "ETH/USDT",
            name = "Ethereum Spot",
            price = 3280.5,
            changePercent = +3.14,
            high24h = 3340.0,
            low24h = 3150.0,
            volume24h = "$2.15B",
            signal = SignalType.BUY,
            confidence = 91,
            patternName = "Bullish Engulfing on EMA 50 Support",
            targetPrice = 3520.0,
            stopLoss = 3180.0,
            rsi = 58.2,
            timeframe = "1h"
        ),
        TradingAsset(
            symbol = "SOL/USDT",
            name = "Solana Spot",
            price = 214.8,
            changePercent = +8.45,
            high24h = 221.0,
            low24h = 197.5,
            volume24h = "$1.84B",
            signal = SignalType.STRONG_BUY,
            confidence = 94,
            patternName = "Cup & Handle Clean Breakout",
            targetPrice = 245.0,
            stopLoss = 205.0,
            rsi = 71.2,
            timeframe = "4h"
        ),
        TradingAsset(
            symbol = "NVDA",
            name = "NVIDIA Corp Spot",
            price = 142.6,
            changePercent = +2.78,
            high24h = 144.2,
            low24h = 138.9,
            volume24h = "$8.40B",
            signal = SignalType.BUY,
            confidence = 89,
            patternName = "Double Bottom Reversal + High Vol",
            targetPrice = 158.0,
            stopLoss = 137.0,
            rsi = 61.8,
            timeframe = "1D"
        ),
        TradingAsset(
            symbol = "XAU/USD",
            name = "Gold Spot",
            price = 2748.2,
            changePercent = -0.42,
            high24h = 2765.0,
            low24h = 2735.0,
            volume24h = "$6.12B",
            signal = SignalType.NEUTRAL,
            confidence = 74,
            patternName = "Consolidation Range Boundary",
            targetPrice = 2780.0,
            stopLoss = 2720.0,
            rsi = 49.6,
            timeframe = "1h"
        ),
        TradingAsset(
            symbol = "EUR/USD",
            name = "Euro / US Dollar Spot",
            price = 1.0845,
            changePercent = +0.32,
            high24h = 1.0890,
            low24h = 1.0810,
            volume24h = "$12.4B",
            signal = SignalType.BUY,
            confidence = 85,
            patternName = "Liquidity Sweep + Bullish Shift",
            targetPrice = 1.0920,
            stopLoss = 1.0795,
            rsi = 54.0,
            timeframe = "15m"
        ),
        TradingAsset(
            symbol = "TSLA",
            name = "Tesla Inc Spot",
            price = 265.4,
            changePercent = -1.65,
            high24h = 272.0,
            low24h = 262.1,
            volume24h = "$4.92B",
            signal = SignalType.SELL,
            confidence = 82,
            patternName = "Head & Shoulders Breakdown",
            targetPrice = 248.0,
            stopLoss = 274.0,
            rsi = 41.5,
            timeframe = "1h"
        )
    )

    private val _assetsList = MutableStateFlow(masterAssets)
    val assetsList: StateFlow<List<TradingAsset>> = _assetsList.asStateFlow()

    private val _selectedAsset = MutableStateFlow(masterAssets.first())
    val selectedAsset: StateFlow<TradingAsset> = _selectedAsset.asStateFlow()

    private val _candleList = MutableStateFlow<List<CandleData>>(emptyList())
    val candleList: StateFlow<List<CandleData>> = _candleList.asStateFlow()

    private val _scanResult = MutableStateFlow<AIScanResult?>(null)
    val scanResult: StateFlow<AIScanResult?> = _scanResult.asStateFlow()

    private var downloadJob: Job? = null
    private var chartTickJob: Job? = null

    init {
        generateInitialCandles(_selectedAsset.value)
        startLivePriceTicks()
        runAiScanner(_selectedAsset.value)
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        val filtered = when (category) {
            "ALL OTC", "OTC ALL", "OTC" -> masterAssets.filter { it.symbol.contains("OTC") }
            "OTC FOREX" -> masterAssets.filter {
                it.symbol.contains("OTC") && (
                    it.symbol.contains("/") && !it.symbol.contains("BTC") && !it.symbol.contains("ETH") &&
                    !it.symbol.contains("SOL") && !it.symbol.contains("BNB") && !it.symbol.contains("XRP") &&
                    !it.symbol.contains("DOGE") && !it.symbol.contains("ADA") && !it.symbol.contains("TON") &&
                    !it.symbol.contains("AVAX") && !it.symbol.contains("LINK") && !it.symbol.contains("XAU") &&
                    !it.symbol.contains("XAG")
                )
            }
            "OTC CRYPTO" -> masterAssets.filter {
                it.symbol.contains("OTC") && (
                    it.symbol.contains("BTC") || it.symbol.contains("ETH") || it.symbol.contains("SOL") ||
                    it.symbol.contains("BNB") || it.symbol.contains("XRP") || it.symbol.contains("DOGE") ||
                    it.symbol.contains("ADA") || it.symbol.contains("TON") || it.symbol.contains("AVAX") ||
                    it.symbol.contains("LINK")
                )
            }
            "OTC COMMODITIES" -> masterAssets.filter {
                it.symbol.contains("OTC") && (
                    it.symbol.contains("XAU") || it.symbol.contains("XAG") || it.symbol.contains("Crude") ||
                    it.symbol.contains("Oil") || it.symbol.contains("Gas") || it.symbol.contains("Copper") ||
                    it.symbol.contains("Platinum")
                )
            }
            "OTC STOCKS" -> masterAssets.filter {
                it.symbol.contains("OTC") && (
                    it.symbol.contains("AAPL") || it.symbol.contains("MSFT") || it.symbol.contains("TSLA") ||
                    it.symbol.contains("NVDA") || it.symbol.contains("AMZN") || it.symbol.contains("GOOGL") ||
                    it.symbol.contains("META") || it.symbol.contains("INTC") || it.symbol.contains("BA") ||
                    it.symbol.contains("US500") || it.symbol.contains("USTEC")
                )
            }
            "CRYPTO" -> masterAssets.filter {
                it.symbol.contains("USDT") || it.symbol.contains("BTC") || it.symbol.contains("ETH") ||
                it.symbol.contains("SOL") || it.symbol.contains("BNB") || it.symbol.contains("XRP") ||
                it.symbol.contains("DOGE") || it.symbol.contains("ADA") || it.symbol.contains("TON") ||
                it.symbol.contains("AVAX") || it.symbol.contains("LINK")
            }
            "FOREX" -> masterAssets.filter {
                it.symbol.contains("EUR") || it.symbol.contains("GBP") || it.symbol.contains("JPY") ||
                it.symbol.contains("CAD") || it.symbol.contains("CHF") || it.symbol.contains("NZD") ||
                it.symbol.contains("AUD") || it.symbol.contains("BDT") || it.symbol.contains("INR") ||
                it.symbol.contains("PKR") || it.symbol.contains("BRL") || it.symbol.contains("TRY")
            }
            "STOCKS" -> masterAssets.filter {
                it.symbol in listOf("NVDA", "TSLA") || (
                    it.symbol.contains("OTC") && (
                        it.symbol.contains("AAPL") || it.symbol.contains("MSFT") || it.symbol.contains("TSLA") ||
                        it.symbol.contains("NVDA") || it.symbol.contains("AMZN") || it.symbol.contains("GOOGL") ||
                        it.symbol.contains("META") || it.symbol.contains("INTC") || it.symbol.contains("BA") ||
                        it.symbol.contains("US500") || it.symbol.contains("USTEC")
                    )
                )
            }
            "COMMODITIES" -> masterAssets.filter {
                it.symbol.contains("XAU") || it.symbol.contains("XAG") || it.symbol.contains("Crude") ||
                it.symbol.contains("Oil") || it.symbol.contains("Gas") || it.symbol.contains("Copper") ||
                it.symbol.contains("Platinum")
            }
            else -> masterAssets
        }
        _assetsList.value = filtered
    }

    fun setTimeframe(tf: String) {
        _chartConfig.update { it.copy(timeframe = tf) }
        generateInitialCandles(_selectedAsset.value)
        startLivePriceTicks()
        _statusSnackbar.value = "Timeframe switched to $tf"
    }

    fun toggleIndicator(name: String) {
        _chartConfig.update { current ->
            when (name) {
                "EMA20" -> current.copy(showEma20 = !current.showEma20)
                "EMA50" -> current.copy(showEma50 = !current.showEma50)
                "VOL" -> current.copy(showVolume = !current.showVolume)
                "BOLL" -> current.copy(showBollinger = !current.showBollinger)
                "LEVELS" -> current.copy(showLevels = !current.showLevels)
                else -> current
            }
        }
    }

    fun toggleLiveTicks() {
        _isLiveTicking.value = !_isLiveTicking.value
        if (_isLiveTicking.value) {
            startLivePriceTicks()
            _statusSnackbar.value = "Live market simulation resumed"
        } else {
            chartTickJob?.cancel()
            _statusSnackbar.value = "Live market feed paused"
        }
    }

    fun selectAsset(asset: TradingAsset) {
        _selectedAsset.value = asset
        generateInitialCandles(asset)
        runAiScanner(asset)
    }

    fun dismissUpdateDialog() {
        _showUpdateDialog.value = false
    }

    fun triggerCheckUpdateManually() {
        viewModelScope.launch {
            _downloadState.value = DownloadState.CheckingUpdate
            delay(600)
            _downloadState.value = DownloadState.Idle
            _showUpdateDialog.value = true
            _statusSnackbar.value = "AM Power v1.2.4 checked. Ready to update."
        }
    }

    fun executePaperOrder(isLong: Boolean) {
        val asset = _selectedAsset.value
        val amount = 500.0
        if (_paperBalance.value < amount) {
            _statusSnackbar.value = "Simulated wallet empty! Resetting balance."
            _paperBalance.value = 10000.0
            return
        }

        _paperBalance.update { it - amount }
        val newPosition = PaperPosition(
            id = System.currentTimeMillis().toString(),
            symbol = asset.symbol,
            type = if (isLong) "BUY / LONG" else "SELL / SHORT",
            entryPrice = asset.price,
            currentPrice = asset.price,
            size = amount,
            pnl = 0.0,
            pnlPercent = 0.0
        )
        _paperPositions.update { listOf(newPosition) + it }
        _statusSnackbar.value = "Opened ${newPosition.type} on ${asset.symbol} @ $${String.format("%,.2f", asset.price)}"
    }

    fun closePaperPosition(positionId: String) {
        val pos = _paperPositions.value.find { it.id == positionId } ?: return
        _paperBalance.update { it + pos.size + pos.pnl }
        _paperPositions.update { it.filter { p -> p.id != positionId } }
        _statusSnackbar.value = "Closed position | PnL: ${if (pos.pnl >= 0) "+" else ""}$${String.format("%.2f", pos.pnl)}"
    }

    fun startDownload() {
        if (_downloadState.value is DownloadState.Downloading) return

        _selectedTab.value = 1 // Switch to Download Screen
        _showUpdateDialog.value = false

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            apkManager.downloadApk(_releaseInfo.value).collect { state ->
                _downloadState.value = state
                if (state is DownloadState.DownloadComplete) {
                    _statusSnackbar.value = "AM Power APK ready in local storage!"
                }
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        _downloadState.value = DownloadState.Idle
        _statusSnackbar.value = "Download cancelled."
    }

    fun installDownloadedApk() {
        val currentState = _downloadState.value
        val apkFile = when (currentState) {
            is DownloadState.DownloadComplete -> currentState.apkFile
            is DownloadState.Installing -> currentState.apkFile
            else -> {
                startDownload()
                return
            }
        }

        if (!apkManager.isInstallPermissionGranted()) {
            _installPermissionPrompt.value = true
        }

        _downloadState.value = DownloadState.Installing(apkFile)
        val result = apkManager.launchApkInstallation(apkFile)
        result.onSuccess {
            _statusSnackbar.value = "Package installer opened."
        }.onFailure { error ->
            _statusSnackbar.value = "Note: ${error.message}"
        }

        // Return gracefully to completed state so UI is never locked
        viewModelScope.launch {
            delay(1200)
            if (_downloadState.value is DownloadState.Installing) {
                _downloadState.value = DownloadState.DownloadComplete(
                    apkFile = apkFile,
                    fileSizeFormatted = _releaseInfo.value.fileSizeFormatted,
                    isVerified = true,
                    sha256 = _releaseInfo.value.sha256Checksum
                )
            }
        }
    }

    fun grantInstallPermission() {
        _installPermissionPrompt.value = false
        apkManager.openInstallPermissionSettings()
    }

    fun dismissInstallPermissionDialog() {
        _installPermissionPrompt.value = false
    }

    fun shareApk() {
        val currentState = _downloadState.value
        val apkFile = when (currentState) {
            is DownloadState.DownloadComplete -> currentState.apkFile
            is DownloadState.Installing -> currentState.apkFile
            else -> null
        }
        if (apkFile != null) {
            apkManager.shareApkFile(apkFile)
        } else {
            _statusSnackbar.value = "Please download the APK package first."
        }
    }

    fun openBrowserSource() {
        apkManager.openInBrowser(_releaseInfo.value.officialDownloadUrl)
    }

    fun clearSnackbar() {
        _statusSnackbar.value = null
    }

    fun runAiScanner(asset: TradingAsset = _selectedAsset.value) {
        viewModelScope.launch {
            _isScanning.value = true
            delay(700)
            val patterns = listOf(
                "${asset.patternName} (Confirmed)",
                "Fair Value Gap (FVG) Retest on ${asset.timeframe}",
                "MACD Bullish Histogram Divergence",
                "EMA 20/50 Golden Trend Cross"
            )
            _scanResult.value = AIScanResult(
                asset = asset,
                detectedPatterns = patterns,
                breakoutProbability = asset.confidence,
                recommendation = "Entry: $${String.format("%,.2f", asset.price * 0.998)} | TP: $${String.format("%,.2f", asset.targetPrice)} | SL: $${String.format("%,.2f", asset.stopLoss)}",
                keySupport = asset.stopLoss,
                keyResistance = asset.targetPrice
            )
            _isScanning.value = false
        }
    }

    private fun getTimeframeIntervalMs(tf: String): Long {
        return when (tf) {
            "5s" -> 5_000L
            "10s" -> 10_000L
            "15s" -> 15_000L
            "1m" -> 60_000L
            "5m" -> 300_000L
            "15m" -> 900_000L
            "1h" -> 3_600_000L
            "4h" -> 14_400_000L
            "1D" -> 86_400_000L
            else -> 60_000L
        }
    }

    private fun generateInitialCandles(asset: TradingAsset) {
        val count = 30
        val basePrice = asset.price.toFloat()
        var currentPrice = basePrice * 0.96f
        val list = mutableListOf<CandleData>()
        val now = System.currentTimeMillis()
        val tf = _chartConfig.value.timeframe
        val intervalMs = getTimeframeIntervalMs(tf)
        val volatilityFactor = when (tf) {
            "5s" -> 0.003f
            "10s" -> 0.005f
            "15s" -> 0.007f
            "1m" -> 0.012f
            else -> 0.020f
        }

        for (i in 0 until count) {
            val delta = (Random.nextFloat() - 0.45f) * (basePrice * volatilityFactor)
            val open = currentPrice
            val close = (open + delta).coerceAtLeast(basePrice * 0.7f)
            val high = maxOf(open, close) + Random.nextFloat() * (basePrice * (volatilityFactor * 0.5f))
            val low = minOf(open, close) - Random.nextFloat() * (basePrice * (volatilityFactor * 0.5f))
            val volume = 100000f + Random.nextFloat() * 500000f

            list.add(
                CandleData(
                    open = open,
                    close = close,
                    high = high,
                    low = low,
                    volume = volume,
                    timestamp = now - (count - i) * intervalMs
                )
            )
            currentPrice = close
        }
        _candleList.value = list
    }

    private fun startLivePriceTicks() {
        chartTickJob?.cancel()
        chartTickJob = viewModelScope.launch {
            while (true) {
                val tf = _chartConfig.value.timeframe
                val delayMs = when (tf) {
                    "5s" -> 1000L
                    "10s" -> 1500L
                    "15s" -> 1800L
                    else -> 2000L
                }
                delay(delayMs)
                if (!_isLiveTicking.value) continue

                val current = _selectedAsset.value
                val tickVolatility = when (tf) {
                    "5s" -> 0.0012
                    "10s" -> 0.0018
                    "15s" -> 0.0022
                    else -> 0.0030
                }
                val pctDelta = (Random.nextDouble() - 0.48) * tickVolatility
                val newPrice = (current.price * (1.0 + pctDelta)).coerceAtLeast(0.00001)
                val newChange = current.changePercent + (pctDelta * 100)

                val updatedAsset = current.copy(
                    price = newPrice,
                    changePercent = Math.round(newChange * 100.0) / 100.0
                )
                _selectedAsset.value = updatedAsset

                // Update asset in list
                _assetsList.update { list ->
                    list.map { if (it.symbol == current.symbol) updatedAsset else it }
                }

                // Update positions PnL
                _paperPositions.update { positions ->
                    positions.map { pos ->
                        if (pos.symbol == updatedAsset.symbol) {
                            val diff = if (pos.type.contains("BUY")) (newPrice - pos.entryPrice) else (pos.entryPrice - newPrice)
                            val pnl = (diff / pos.entryPrice) * pos.size
                            val pnlPct = (diff / pos.entryPrice) * 100
                            pos.copy(currentPrice = newPrice, pnl = pnl, pnlPercent = pnlPct)
                        } else pos
                    }
                }

                // Append/Update candle based on interval
                val intervalMs = getTimeframeIntervalMs(tf)
                val now = System.currentTimeMillis()

                _candleList.update { currentCandles ->
                    if (currentCandles.isEmpty()) currentCandles
                    else {
                        val last = currentCandles.last()
                        if (now - last.timestamp >= intervalMs) {
                            // Start a brand new candle
                            val newCandle = CandleData(
                                open = last.close,
                                close = newPrice.toFloat(),
                                high = maxOf(last.close, newPrice.toFloat()),
                                low = minOf(last.close, newPrice.toFloat()),
                                volume = 50000f + Random.nextFloat() * 100000f,
                                timestamp = now
                            )
                            (currentCandles.drop(1) + newCandle)
                        } else {
                            // Update current running candle
                            val newHigh = maxOf(last.high, newPrice.toFloat())
                            val newLow = minOf(last.low, newPrice.toFloat())
                            val updatedLast = last.copy(
                                close = newPrice.toFloat(),
                                high = newHigh,
                                low = newLow
                            )
                            currentCandles.dropLast(1) + updatedLast
                        }
                    }
                }
            }
        }
    }
}
