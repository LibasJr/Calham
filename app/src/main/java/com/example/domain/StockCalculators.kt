package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sqrt

const val SHARES_PER_LOT = 100L
const val IDX_MIN_PRICE = 50L

object StockFormatter {
    private val indonesianSymbols = DecimalFormatSymbols(Locale.forLanguageTag("id-ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val intFormat = DecimalFormat("#,##0", indonesianSymbols)
    private val dec2Format = DecimalFormat("#,##0.##", indonesianSymbols)
    private val fixed2Format = DecimalFormat("#,##0.00", indonesianSymbols)

    fun rupiah(amount: Double, showSign: Boolean = false): String {
        if (amount.isNaN() || amount.isInfinite()) return "Rp 0"
        val rounded = amount.roundToLong()
        val prefix = when {
            rounded < 0 -> "-Rp "
            showSign && rounded > 0 -> "+Rp "
            else -> "Rp "
        }
        return "$prefix${intFormat.format(abs(rounded))}"
    }

    fun rupiahCompact(amount: Double): String {
        if (amount.isNaN() || amount.isInfinite()) return "Rp 0"
        val sign = if (amount < 0) "-" else ""
        val value = abs(amount)
        return when {
            value >= 1_000_000_000_000.0 -> "${sign}Rp ${dec2Format.format(value / 1_000_000_000_000.0)} T"
            value >= 1_000_000_000.0 -> "${sign}Rp ${dec2Format.format(value / 1_000_000_000.0)} M"
            value >= 1_000_000.0 -> "${sign}Rp ${dec2Format.format(value / 1_000_000.0)} Jt"
            else -> rupiah(amount)
        }
    }

    fun integer(value: Long): String = intFormat.format(value)

    fun decimal(value: Double, fixedTwo: Boolean = false): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        return if (fixedTwo) fixed2Format.format(value) else dec2Format.format(value)
    }

    fun percent(value: Double, showSign: Boolean = false): String {
        if (value.isNaN() || value.isInfinite()) return "0%"
        val prefix = if (showSign && value > 0) "+" else ""
        return "$prefix${fixed2Format.format(value)}%"
    }

    fun parseNumber(input: String): Double {
        val cleaned = input.trim()
            .replace("Rp", "", ignoreCase = true)
            .replace(" ", "")
        if (cleaned.isEmpty()) return 0.0
        // If input contains both dot and comma, assume dot = thousand separator, comma = decimal
        val normalized = when {
            cleaned.contains('.') && cleaned.contains(',') ->
                cleaned.replace(".", "").replace(',', '.')
            cleaned.contains(',') ->
                cleaned.replace(',', '.')
            else -> cleaned
        }
        return normalized.toDoubleOrNull() ?: 0.0
    }

    fun parseWholeNumber(input: String): Long {
        val digits = input.filter { it.isDigit() }
        return digits.toLongOrNull() ?: 0L
    }

    fun formatDigitsWithDots(digits: String): String {
        val clean = digits.filter { it.isDigit() }.trimStart('0')
        if (clean.isEmpty()) return if (digits.contains('0')) "0" else ""
        val value = clean.toLongOrNull() ?: return clean
        return intFormat.format(value)
    }
}

// 1. LOT & MODAL CALCULATOR
data class LotCalculationResult(
    val lots: Long = 0L,
    val shares: Long = 0L,
    val grossValue: Double = 0.0,
    val brokerFee: Double = 0.0,
    val totalRequired: Double = 0.0,
    val remainingCash: Double = 0.0,
    val usedRatio: Float = 0f,
    val feeRatio: Float = 0f
)

object StockCalculators {

    fun calculateLotFromCapital(
        capital: Double,
        pricePerShare: Double,
        buyFeePercent: Double,
        includeFee: Boolean
    ): LotCalculationResult {
        if (capital <= 0.0 || pricePerShare <= 0.0) return LotCalculationResult()
        val feeRate = if (includeFee) max(0.0, buyFeePercent) / 100.0 else 0.0
        val costPerLot = pricePerShare * SHARES_PER_LOT * (1.0 + feeRate)
        if (costPerLot <= 0.0) return LotCalculationResult()

        val maxLots = floor(capital / costPerLot).toLong().coerceAtLeast(0L)
        val shares = maxLots * SHARES_PER_LOT
        val gross = shares * pricePerShare
        val fee = gross * feeRate
        val total = gross + fee
        val remaining = (capital - total).coerceAtLeast(0.0)

        return LotCalculationResult(
            lots = maxLots,
            shares = shares,
            grossValue = gross,
            brokerFee = fee,
            totalRequired = total,
            remainingCash = remaining,
            usedRatio = (gross / capital).toFloat().coerceIn(0f, 1f),
            feeRatio = (fee / capital).toFloat().coerceIn(0f, 1f)
        )
    }

    fun calculateCapitalFromLot(
        lots: Long,
        pricePerShare: Double,
        buyFeePercent: Double,
        includeFee: Boolean
    ): LotCalculationResult {
        if (lots <= 0L || pricePerShare <= 0.0) return LotCalculationResult()
        val feeRate = if (includeFee) max(0.0, buyFeePercent) / 100.0 else 0.0
        val shares = lots * SHARES_PER_LOT
        val gross = shares * pricePerShare
        val fee = gross * feeRate
        val total = gross + fee

        return LotCalculationResult(
            lots = lots,
            shares = shares,
            grossValue = gross,
            brokerFee = fee,
            totalRequired = total,
            remainingCash = 0.0,
            usedRatio = if (total > 0) (gross / total).toFloat().coerceIn(0f, 1f) else 0f,
            feeRatio = if (total > 0) (fee / total).toFloat().coerceIn(0f, 1f) else 0f
        )
    }

    data class SharesToLotResult(
        val inputShares: Long = 0L,
        val exactLots: Double = 0.0,
        val fullLots: Long = 0L,
        val oddLotShares: Long = 0L,
        val ceilLots: Long = 0L,
        val grossFullLotsValue: Double = 0.0,
        val grossExactSharesValue: Double = 0.0,
        val brokerFee: Double = 0.0,
        val netTransactionValue: Double = 0.0
    )

    fun calculateLotFromShares(
        shares: Long,
        pricePerShare: Double,
        isSell: Boolean,
        buyFeePercent: Double,
        sellFeePercent: Double,
        includeFee: Boolean
    ): SharesToLotResult {
        if (shares <= 0L) return SharesToLotResult()
        val exactLots = shares.toDouble() / SHARES_PER_LOT.toDouble()
        val fullLots = shares / SHARES_PER_LOT
        val oddShares = shares % SHARES_PER_LOT
        val ceilLots = if (oddShares == 0L) fullLots else fullLots + 1L

        val safePrice = max(0.0, pricePerShare)
        val grossExact = shares * safePrice
        val grossFull = fullLots * SHARES_PER_LOT * safePrice
        val activeRate = if (!includeFee) 0.0 else {
            max(0.0, if (isSell) sellFeePercent else buyFeePercent) / 100.0
        }
        val fee = grossExact * activeRate
        val netValue = if (isSell) (grossExact - fee).coerceAtLeast(0.0) else grossExact + fee

        return SharesToLotResult(
            inputShares = shares,
            exactLots = exactLots,
            fullLots = fullLots,
            oddLotShares = oddShares,
            ceilLots = ceilLots,
            grossFullLotsValue = grossFull,
            grossExactSharesValue = grossExact,
            brokerFee = fee,
            netTransactionValue = netValue
        )
    }

    // 1B. TRADING COST ANALYZER (Biaya Broker, Pajak, Levy Bursa, Biaya Lainnya)
    enum class TradingDirection {
        BUY, SELL, ROUND_TRIP
    }

    data class TradingCostResult(
        val shares: Long = 0L,
        val grossTradeValue: Double = 0.0,
        val brokerFeeAmount: Double = 0.0,
        val taxAmount: Double = 0.0,
        val levyAmount: Double = 0.0,
        val otherFixedCost: Double = 0.0,
        val totalCost: Double = 0.0,
        val effectiveCostPercent: Double = 0.0,
        val netSettlementAmount: Double = 0.0,
        val minGainToBreakEvenPercent: Double = 0.0,
        val brokerRatio: Float = 0f,
        val taxRatio: Float = 0f,
        val levyRatio: Float = 0f,
        val otherRatio: Float = 0f
    )

    fun calculateTradingCost(
        direction: TradingDirection,
        pricePerShare: Double,
        lots: Long,
        buyBrokerFeePercent: Double,
        sellBrokerFeePercent: Double,
        taxPercent: Double,
        levyPercent: Double,
        otherFixedFeeRp: Double
    ): TradingCostResult {
        if (pricePerShare <= 0.0 || lots <= 0L) return TradingCostResult()
        val shares = lots * SHARES_PER_LOT
        val gross = pricePerShare * shares

        val buyBrokerRate = max(0.0, buyBrokerFeePercent) / 100.0
        val sellBrokerRate = max(0.0, sellBrokerFeePercent) / 100.0
        val taxRate = max(0.0, taxPercent) / 100.0
        val levyRate = max(0.0, levyPercent) / 100.0
        val fixedFee = max(0.0, otherFixedFeeRp)

        val brokerAmt = when (direction) {
            TradingDirection.BUY -> gross * buyBrokerRate
            TradingDirection.SELL -> gross * sellBrokerRate
            TradingDirection.ROUND_TRIP -> gross * (buyBrokerRate + sellBrokerRate)
        }
        val taxAmt = when (direction) {
            TradingDirection.BUY -> gross * taxRate
            TradingDirection.SELL -> gross * taxRate
            TradingDirection.ROUND_TRIP -> gross * taxRate
        }
        val levyAmt = when (direction) {
            TradingDirection.BUY -> gross * levyRate
            TradingDirection.SELL -> gross * levyRate
            TradingDirection.ROUND_TRIP -> gross * levyRate * 2.0
        }
        val otherAmt = fixedFee
        val totalCost = brokerAmt + taxAmt + levyAmt + otherAmt
        val effectivePct = if (gross > 0.0) (totalCost / gross) * 100.0 else 0.0
        val netSettlement = when (direction) {
            TradingDirection.BUY -> gross + totalCost
            TradingDirection.SELL -> (gross - totalCost).coerceAtLeast(0.0)
            TradingDirection.ROUND_TRIP -> gross - totalCost
        }
        val minGainBepPct = if (gross > 0.0) (totalCost / gross) * 100.0 else 0.0

        val denom = if (totalCost > 0.0) totalCost else 1.0
        return TradingCostResult(
            shares = shares,
            grossTradeValue = gross,
            brokerFeeAmount = brokerAmt,
            taxAmount = taxAmt,
            levyAmount = levyAmt,
            otherFixedCost = otherAmt,
            totalCost = totalCost,
            effectiveCostPercent = effectivePct,
            netSettlementAmount = netSettlement,
            minGainToBreakEvenPercent = minGainBepPct,
            brokerRatio = (brokerAmt / denom).toFloat().coerceIn(0f, 1f),
            taxRatio = (taxAmt / denom).toFloat().coerceIn(0f, 1f),
            levyRatio = (levyAmt / denom).toFloat().coerceIn(0f, 1f),
            otherRatio = (otherAmt / denom).toFloat().coerceIn(0f, 1f)
        )
    }

    // 2. DIVIDEND CALCULATOR
    data class DividendResult(
        val shares: Long = 0L,
        val investmentValue: Double = 0.0,
        val grossDividend: Double = 0.0,
        val taxAmount: Double = 0.0,
        val netDividend: Double = 0.0,
        val grossYieldPercent: Double = 0.0,
        val netYieldPercent: Double = 0.0,
        val monthlyEquivalent: Double = 0.0,
        val paybackYears: Double? = null
    )

    fun calculateDividend(
        lots: Long,
        avgBuyPrice: Double,
        dividendPerShare: Double,
        taxPercent: Double
    ): DividendResult = calculateDividendByShares(
        shares = lots * SHARES_PER_LOT,
        avgBuyPrice = avgBuyPrice,
        dividendPerShare = dividendPerShare,
        taxPercent = taxPercent
    )

    fun calculateDividendByShares(
        shares: Long,
        avgBuyPrice: Double,
        dividendPerShare: Double,
        taxPercent: Double
    ): DividendResult {
        if (shares <= 0L || dividendPerShare <= 0.0) return DividendResult()
        val gross = shares * dividendPerShare
        val taxRate = taxPercent.coerceIn(0.0, 100.0) / 100.0
        val tax = gross * taxRate
        val net = (gross - tax).coerceAtLeast(0.0)
        val investment = if (avgBuyPrice > 0.0) shares * avgBuyPrice else 0.0
        val grossYield = if (investment > 0.0) (gross / investment) * 100.0 else 0.0
        val netYield = if (investment > 0.0) (net / investment) * 100.0 else 0.0
        val payback = if (investment > 0.0 && net > 0.0) investment / net else null

        return DividendResult(
            shares = shares,
            investmentValue = investment,
            grossDividend = gross,
            taxAmount = tax,
            netDividend = net,
            grossYieldPercent = grossYield,
            netYieldPercent = netYield,
            monthlyEquivalent = net / 12.0,
            paybackYears = payback
        )
    }

    data class TargetDividendResult(
        val requiredLots: Long = 0L,
        val requiredShares: Long = 0L,
        val requiredCapital: Double = 0.0,
        val netDividendPerShare: Double = 0.0,
        val netYieldPercent: Double = 0.0,
        val actualAnnualNetDividend: Double = 0.0
    )

    fun calculateTargetDividend(
        targetAnnualNetDividend: Double,
        stockPrice: Double,
        dividendPerShare: Double,
        taxPercent: Double
    ): TargetDividendResult {
        if (targetAnnualNetDividend <= 0.0 || dividendPerShare <= 0.0) return TargetDividendResult()
        val netFactor = 1.0 - (taxPercent.coerceIn(0.0, 99.9) / 100.0)
        val netDps = dividendPerShare * netFactor
        if (netDps <= 0.0) return TargetDividendResult()

        val netPerLot = netDps * SHARES_PER_LOT
        val requiredLots = ceil(targetAnnualNetDividend / netPerLot).toLong().coerceAtLeast(1L)
        val requiredShares = requiredLots * SHARES_PER_LOT
        val requiredCapital = if (stockPrice > 0.0) requiredShares * stockPrice else 0.0
        val netYield = if (stockPrice > 0.0) (netDps / stockPrice) * 100.0 else 0.0
        val actualNet = requiredShares * netDps

        return TargetDividendResult(
            requiredLots = requiredLots,
            requiredShares = requiredShares,
            requiredCapital = requiredCapital,
            netDividendPerShare = netDps,
            netYieldPercent = netYield,
            actualAnnualNetDividend = actualNet
        )
    }

    // 3. PROFIT / LOSS & BEP CALCULATOR
    data class TargetScenario(
        val changePercent: Double,
        val targetPrice: Double,
        val netProfit: Double,
        val netReturnPercent: Double
    )

    data class ProfitLossResult(
        val shares: Long = 0L,
        val buyGross: Double = 0.0,
        val buyFee: Double = 0.0,
        val totalBuyCost: Double = 0.0,
        val sellGross: Double = 0.0,
        val sellFee: Double = 0.0,
        val totalSellProceeds: Double = 0.0,
        val totalBrokerFees: Double = 0.0,
        val netProfitLoss: Double = 0.0,
        val netReturnPercent: Double = 0.0,
        val grossReturnPercent: Double = 0.0,
        val breakEvenPrice: Double = 0.0,
        val scenarios: List<TargetScenario> = emptyList()
    )

    fun calculateProfitLoss(
        buyPrice: Double,
        sellPrice: Double,
        lots: Long,
        buyFeePercent: Double,
        sellFeePercent: Double
    ): ProfitLossResult {
        if (buyPrice <= 0.0 || lots <= 0L) return ProfitLossResult()
        val shares = lots * SHARES_PER_LOT
        val buyFeeRate = max(0.0, buyFeePercent) / 100.0
        val sellFeeRate = max(0.0, sellFeePercent) / 100.0

        val buyGross = buyPrice * shares
        val buyFee = buyGross * buyFeeRate
        val totalBuy = buyGross + buyFee

        val effectiveSellPrice = max(0.0, sellPrice)
        val sellGross = effectiveSellPrice * shares
        val sellFee = sellGross * sellFeeRate
        val totalSell = (sellGross - sellFee).coerceAtLeast(0.0)

        val netProfit = totalSell - totalBuy
        val netReturn = if (totalBuy > 0.0) (netProfit / totalBuy) * 100.0 else 0.0
        val grossReturn = if (buyPrice > 0.0) ((effectiveSellPrice - buyPrice) / buyPrice) * 100.0 else 0.0

        // Break-Even Price: P_sell * (1 - sellFeeRate) = P_buy * (1 + buyFeeRate)
        val bep = if (sellFeeRate < 1.0) {
            buyPrice * (1.0 + buyFeeRate) / (1.0 - sellFeeRate)
        } else 0.0

        val scenarioPercents = listOf(-10.0, -5.0, 5.0, 10.0, 20.0, 50.0)
        val scenarios = scenarioPercents.map { pct ->
            val p = buyPrice * (1.0 + pct / 100.0)
            val sGross = p * shares
            val sNet = sGross * (1.0 - sellFeeRate)
            val profit = sNet - totalBuy
            val roi = if (totalBuy > 0.0) (profit / totalBuy) * 100.0 else 0.0
            TargetScenario(
                changePercent = pct,
                targetPrice = p,
                netProfit = profit,
                netReturnPercent = roi
            )
        }

        return ProfitLossResult(
            shares = shares,
            buyGross = buyGross,
            buyFee = buyFee,
            totalBuyCost = totalBuy,
            sellGross = sellGross,
            sellFee = sellFee,
            totalSellProceeds = totalSell,
            totalBrokerFees = buyFee + sellFee,
            netProfitLoss = netProfit,
            netReturnPercent = netReturn,
            grossReturnPercent = grossReturn,
            breakEvenPrice = bep,
            scenarios = scenarios
        )
    }

    // 4. AVERAGE DOWN / UP CALCULATOR
    data class AverageLayerInput(
        val id: Int,
        val label: String,
        val priceText: String,
        val lotsText: String
    )

    data class AverageResult(
        val averagePrice: Double = 0.0,
        val totalLots: Long = 0L,
        val totalShares: Long = 0L,
        val totalCapital: Double = 0.0,
        val firstLayerPrice: Double = 0.0,
        val changeFromFirstPercent: Double = 0.0,
        val latestPrice: Double = 0.0,
        val floatingProfitLoss: Double = 0.0,
        val floatingPercent: Double = 0.0
    )

    fun calculateAverage(
        layers: List<Pair<Double, Long>>
    ): AverageResult {
        val valid = layers.filter { it.first > 0.0 && it.second > 0L }
        if (valid.isEmpty()) return AverageResult()

        var totalShares = 0L
        var totalCost = 0.0
        for ((price, lots) in valid) {
            val shares = lots * SHARES_PER_LOT
            totalShares += shares
            totalCost += price * shares
        }
        val avgPrice = if (totalShares > 0L) totalCost / totalShares else 0.0
        val firstPrice = valid.first().first
        val latestPrice = valid.last().first
        val changeFromFirst = if (firstPrice > 0.0) ((avgPrice - firstPrice) / firstPrice) * 100.0 else 0.0
        val currentMarketValue = latestPrice * totalShares
        val floatingPl = currentMarketValue - totalCost
        val floatingPct = if (totalCost > 0.0) (floatingPl / totalCost) * 100.0 else 0.0

        return AverageResult(
            averagePrice = avgPrice,
            totalLots = totalShares / SHARES_PER_LOT,
            totalShares = totalShares,
            totalCapital = totalCost,
            firstLayerPrice = firstPrice,
            changeFromFirstPercent = changeFromFirst,
            latestPrice = latestPrice,
            floatingProfitLoss = floatingPl,
            floatingPercent = floatingPct
        )
    }

    data class TargetAverageResult(
        val isPossible: Boolean = false,
        val errorMessage: String? = null,
        val additionalLotsNeeded: Long = 0L,
        val additionalCapitalNeeded: Double = 0.0,
        val resultingTotalLots: Long = 0L,
        val resultingAveragePrice: Double = 0.0
    )

    fun calculateTargetAverage(
        currentLots: Long,
        currentAvgPrice: Double,
        marketPrice: Double,
        desiredAvgPrice: Double
    ): TargetAverageResult {
        if (currentLots <= 0L || currentAvgPrice <= 0.0 || marketPrice <= 0.0 || desiredAvgPrice <= 0.0) {
            return TargetAverageResult(isPossible = false)
        }
        // Desired average must strictly lie between marketPrice and currentAvgPrice
        val isAvgDown = marketPrice < currentAvgPrice && desiredAvgPrice > marketPrice && desiredAvgPrice < currentAvgPrice
        val isAvgUp = marketPrice > currentAvgPrice && desiredAvgPrice < marketPrice && desiredAvgPrice > currentAvgPrice
        if (!isAvgDown && !isAvgUp) {
            val msg = if (marketPrice < currentAvgPrice) {
                "Target harga rata-rata harus berada di antara Harga Pasar (${StockFormatter.rupiah(marketPrice)}) dan Avg Awal (${StockFormatter.rupiah(currentAvgPrice)})."
            } else if (marketPrice > currentAvgPrice) {
                "Target harga rata-rata harus berada di antara Avg Awal (${StockFormatter.rupiah(currentAvgPrice)}) dan Harga Pasar (${StockFormatter.rupiah(marketPrice)})."
            } else {
                "Harga Pasar dan Avg Awal sama, sehingga harga rata-rata tidak berubah."
            }
            return TargetAverageResult(isPossible = false, errorMessage = msg)
        }

        // (currentLots * currentAvg + addLots * marketPrice) / (currentLots + addLots) = desiredAvg
        // addLots * (desiredAvg - marketPrice) = currentLots * (currentAvg - desiredAvg)
        val rawLots = currentLots * (currentAvgPrice - desiredAvgPrice) / (desiredAvgPrice - marketPrice)
        val neededLots = ceil(rawLots).toLong().coerceAtLeast(1L)
        val additionalCapital = neededLots * SHARES_PER_LOT * marketPrice
        val totalLots = currentLots + neededLots
        val resultingAvg = ((currentLots * currentAvgPrice) + (neededLots * marketPrice)) / totalLots

        return TargetAverageResult(
            isPossible = true,
            additionalLotsNeeded = neededLots,
            additionalCapitalNeeded = additionalCapital,
            resultingTotalLots = totalLots,
            resultingAveragePrice = resultingAvg
        )
    }

    // 5. ARA & ARB CALCULATOR (IDX / BEI Rules + Official Tick Size)
    enum class AraArbMode {
        SYMMETRIC, // Aturan BEI Normal (Simetris 35% / 25% / 20%)
        ASYMMETRIC // Simulasi Asimetris (ARB 15%)
    }

    data class AraArbDayStep(
        val day: Int,
        val araPrice: Long,
        val araCumulativePercent: Double,
        val arbPrice: Long,
        val arbCumulativePercent: Double
    )

    data class AraArbResult(
        val referencePrice: Long = 0L,
        val tickSize: Long = 1L,
        val araPercentRule: Int = 25,
        val arbPercentRule: Int = 25,
        val araPrice: Long = 0L,
        val araChangePercent: Double = 0.0,
        val arbPrice: Long = 0L,
        val arbChangePercent: Double = 0.0,
        val projectionDays: List<AraArbDayStep> = emptyList()
    )

    fun idxTickSize(price: Long): Long = when {
        price < 200L -> 1L
        price < 500L -> 2L
        price < 2_000L -> 5L
        price < 5_000L -> 10L
        else -> 25L
    }

    fun idxAraPercent(price: Long): Int = when {
        price <= 200L -> 35
        price <= 5_000L -> 25
        else -> 20
    }

    private fun floorToIdxTick(rawPrice: Double): Long {
        val base = floor(rawPrice).toLong().coerceAtLeast(IDX_MIN_PRICE)
        val tick = idxTickSize(base)
        return ((base / tick) * tick).coerceAtLeast(IDX_MIN_PRICE)
    }

    private fun ceilToIdxTick(rawPrice: Double): Long {
        val base = ceil(rawPrice).toLong().coerceAtLeast(IDX_MIN_PRICE)
        val tick = idxTickSize(base)
        val remainder = base % tick
        val adjusted = if (remainder == 0L) base else base + (tick - remainder)
        return adjusted.coerceAtLeast(IDX_MIN_PRICE)
    }

    private fun computeSingleDayAra(refPrice: Long): Long {
        val pct = idxAraPercent(refPrice)
        val raw = refPrice * (1.0 + pct / 100.0)
        return floorToIdxTick(raw)
    }

    private fun computeSingleDayArb(refPrice: Long, mode: AraArbMode): Long {
        val pct = when (mode) {
            AraArbMode.SYMMETRIC -> idxAraPercent(refPrice)
            AraArbMode.ASYMMETRIC -> 15
        }
        val raw = refPrice * (1.0 - pct / 100.0)
        return ceilToIdxTick(raw)
    }

    fun calculateAraArb(
        referencePrice: Long,
        mode: AraArbMode,
        days: Int = 5
    ): AraArbResult {
        if (referencePrice <= 0L) return AraArbResult()
        val araPct = idxAraPercent(referencePrice)
        val arbPct = if (mode == AraArbMode.SYMMETRIC) araPct else 15
        val day1Ara = computeSingleDayAra(referencePrice)
        val day1Arb = computeSingleDayArb(referencePrice, mode)

        val steps = mutableListOf<AraArbDayStep>()
        var currentAra = referencePrice
        var currentArb = referencePrice
        for (d in 1..days) {
            currentAra = computeSingleDayAra(currentAra)
            currentArb = computeSingleDayArb(currentArb, mode)
            steps.add(
                AraArbDayStep(
                    day = d,
                    araPrice = currentAra,
                    araCumulativePercent = ((currentAra - referencePrice).toDouble() / referencePrice) * 100.0,
                    arbPrice = currentArb,
                    arbCumulativePercent = ((currentArb - referencePrice).toDouble() / referencePrice) * 100.0
                )
            )
        }

        return AraArbResult(
            referencePrice = referencePrice,
            tickSize = idxTickSize(referencePrice),
            araPercentRule = araPct,
            arbPercentRule = arbPct,
            araPrice = day1Ara,
            araChangePercent = ((day1Ara - referencePrice).toDouble() / referencePrice) * 100.0,
            arbPrice = day1Arb,
            arbChangePercent = ((day1Arb - referencePrice).toDouble() / referencePrice) * 100.0,
            projectionDays = steps
        )
    }

    // 6. COMPOUNDING / NABUNG SAHAM (DCA)
    data class CompoundYearPoint(
        val year: Int,
        val totalContributed: Double,
        val totalValue: Double,
        val totalGain: Double
    )

    data class CompoundResult(
        val finalValue: Double = 0.0,
        val totalContributed: Double = 0.0,
        val totalGain: Double = 0.0,
        val gainPercent: Double = 0.0,
        val yearlyPoints: List<CompoundYearPoint> = emptyList()
    )

    fun calculateCompounding(
        initialCapital: Double,
        monthlyContribution: Double,
        annualReturnPercent: Double,
        years: Int
    ): CompoundResult {
        val safeYears = years.coerceIn(1, 40)
        val init = max(0.0, initialCapital)
        val monthly = max(0.0, monthlyContribution)
        val monthlyRate = (annualReturnPercent / 100.0) / 12.0

        val points = mutableListOf<CompoundYearPoint>()
        var balance = init
        var contributed = init

        for (y in 1..safeYears) {
            for (m in 1..12) {
                balance = balance * (1.0 + monthlyRate) + monthly
                contributed += monthly
            }
            points.add(
                CompoundYearPoint(
                    year = y,
                    totalContributed = contributed,
                    totalValue = balance,
                    totalGain = (balance - contributed).coerceAtLeast(0.0)
                )
            )
        }

        val gain = balance - contributed
        val gainPct = if (contributed > 0.0) (gain / contributed) * 100.0 else 0.0

        return CompoundResult(
            finalValue = balance,
            totalContributed = contributed,
            totalGain = gain,
            gainPercent = gainPct,
            yearlyPoints = points
        )
    }

    // 7. RISK / REWARD & POSITION SIZING
    data class RiskRewardResult(
        val isValid: Boolean = false,
        val errorMessage: String? = null,
        val maxRiskRupiah: Double = 0.0,
        val riskPerShare: Double = 0.0,
        val rewardPerShare: Double = 0.0,
        val riskRewardRatio: Double = 0.0,
        val recommendedLots: Long = 0L,
        val positionValue: Double = 0.0,
        val portfolioAllocationPercent: Double = 0.0,
        val potentialLoss: Double = 0.0,
        val potentialProfit: Double = 0.0
    )

    fun calculateRiskReward(
        portfolioCapital: Double,
        riskPercent: Double,
        entryPrice: Double,
        stopLossPrice: Double,
        takeProfitPrice: Double
    ): RiskRewardResult {
        if (portfolioCapital <= 0.0 || entryPrice <= 0.0 || stopLossPrice <= 0.0 || takeProfitPrice <= 0.0) {
            return RiskRewardResult(isValid = false)
        }
        if (stopLossPrice >= entryPrice) {
            return RiskRewardResult(
                isValid = false,
                errorMessage = "Harga Stop Loss harus lebih rendah dari Harga Entry."
            )
        }
        if (takeProfitPrice <= entryPrice) {
            return RiskRewardResult(
                isValid = false,
                errorMessage = "Harga Take Profit harus lebih tinggi dari Harga Entry."
            )
        }

        val maxRiskRp = portfolioCapital * (riskPercent.coerceIn(0.1, 100.0) / 100.0)
        val riskPerShare = entryPrice - stopLossPrice
        val rewardPerShare = takeProfitPrice - entryPrice
        val rrRatio = rewardPerShare / riskPerShare

        val maxLotsByRisk = floor(maxRiskRp / (riskPerShare * SHARES_PER_LOT)).toLong().coerceAtLeast(0L)
        val maxLotsByCapital = floor(portfolioCapital / (entryPrice * SHARES_PER_LOT)).toLong().coerceAtLeast(0L)
        val recommendedLots = minOf(maxLotsByRisk, maxLotsByCapital)

        val shares = recommendedLots * SHARES_PER_LOT
        val posValue = shares * entryPrice
        val allocationPct = if (portfolioCapital > 0.0) (posValue / portfolioCapital) * 100.0 else 0.0

        return RiskRewardResult(
            isValid = true,
            maxRiskRupiah = maxRiskRp,
            riskPerShare = riskPerShare,
            rewardPerShare = rewardPerShare,
            riskRewardRatio = rrRatio,
            recommendedLots = recommendedLots,
            positionValue = posValue,
            portfolioAllocationPercent = allocationPct,
            potentialLoss = shares * riskPerShare,
            potentialProfit = shares * rewardPerShare
        )
    }

    // 8. VALUATION (PER, PBV, GRAHAM NUMBER & MARGIN OF SAFETY)
    data class ValuationResult(
        val per: Double? = null,
        val pbv: Double? = null,
        val earningYieldPercent: Double? = null,
        val impliedRoePercent: Double? = null,
        val grahamFairValue: Double? = null,
        val marginOfSafetyPercent: Double? = null,
        val statusLabel: String = "-"
    )

    fun calculateValuation(
        stockPrice: Double,
        eps: Double,
        bvps: Double
    ): ValuationResult {
        if (stockPrice <= 0.0) return ValuationResult()
        val per = if (eps > 0.0) stockPrice / eps else null
        val pbv = if (bvps > 0.0) stockPrice / bvps else null
        val earningYield = if (eps > 0.0) (eps / stockPrice) * 100.0 else null
        val impliedRoe = if (eps > 0.0 && bvps > 0.0) (eps / bvps) * 100.0 else null

        val graham = if (eps > 0.0 && bvps > 0.0) sqrt(22.5 * eps * bvps) else null
        val mos = if (graham != null && graham > 0.0) ((graham - stockPrice) / graham) * 100.0 else null

        val status = when {
            mos == null -> "Masukkan EPS & BVPS positif"
            mos >= 25.0 -> "Undervalued (Diskon Besar)"
            mos >= 0.0 -> "Wajar / Sedikit Murah"
            mos >= -20.0 -> "Cukup Mahal (Premium)"
            else -> "Overvalued (Mahal)"
        }

        return ValuationResult(
            per = per,
            pbv = pbv,
            earningYieldPercent = earningYield,
            impliedRoePercent = impliedRoe,
            grahamFairValue = graham,
            marginOfSafetyPercent = mos,
            statusLabel = status
        )
    }
}
