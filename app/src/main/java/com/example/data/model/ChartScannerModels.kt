package com.example.data.model

data class CandleData(
    val timestamp: Long,
    val open: Float,
    val high: Float,
    val low: Float,
    val close: Float,
    val volume: Float
) {
    val isBullish: Boolean get() = close >= open
}

enum class SignalType(val label: String) {
    STRONG_BUY("STRONG BUY"),
    BUY("BUY"),
    NEUTRAL("NEUTRAL"),
    SELL("SELL"),
    STRONG_SELL("STRONG SELL")
}

data class TradingAsset(
    val symbol: String,
    val name: String,
    val price: Double,
    val changePercent: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24h: String,
    val signal: SignalType,
    val confidence: Int,
    val patternName: String,
    val targetPrice: Double,
    val stopLoss: Double,
    val rsi: Double,
    val timeframe: String = "15m"
)

data class AIScanResult(
    val asset: TradingAsset,
    val detectedPatterns: List<String>,
    val breakoutProbability: Int,
    val recommendation: String,
    val keySupport: Double,
    val keyResistance: Double,
    val scanTimestamp: Long = System.currentTimeMillis()
)
