package com.example

import com.example.domain.StockCalculators
import com.example.domain.StockCalculators.AraArbMode
import com.example.domain.StockCalculators.TradingDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StockCalculatorsTest {

    @Test
    fun lotFromShares_handlesFullAndOddLotsCorrectly() {
        val result = StockCalculators.calculateLotFromShares(
            shares = 1250L,
            pricePerShare = 4000.0,
            isSell = false,
            buyFeePercent = 0.15,
            sellFeePercent = 0.25,
            includeFee = true
        )
        assertEquals(12.5, result.exactLots, 0.0001)
        assertEquals(12L, result.fullLots)
        assertEquals(50L, result.oddLotShares)
        assertEquals(13L, result.ceilLots)
        assertEquals(5_000_000.0, result.grossExactSharesValue, 0.01)
        assertEquals(7_500.0, result.brokerFee, 0.01)
        assertEquals(5_007_500.0, result.netTransactionValue, 0.01)
    }

    @Test
    fun lotFromCapital_calculatesMaxLotsAndRemainingCash() {
        val result = StockCalculators.calculateLotFromCapital(
            capital = 10_000_000.0,
            pricePerShare = 4500.0,
            buyFeePercent = 0.15,
            includeFee = true
        )
        // Cost per lot = 450,000 * 1.0015 = 450,675 -> 22 lots = 9,914,850
        assertEquals(22L, result.lots)
        assertEquals(2200L, result.shares)
        assertEquals(9_900_000.0, result.grossValue, 0.01)
        assertEquals(14_850.0, result.brokerFee, 0.01)
        assertEquals(85_150.0, result.remainingCash, 0.01)
    }

    @Test
    fun dividendByShares_calculatesGrossTaxNetAndYield() {
        val result = StockCalculators.calculateDividendByShares(
            shares = 5000L,
            avgBuyPrice = 4000.0,
            dividendPerShare = 200.0,
            taxPercent = 10.0
        )
        assertEquals(1_000_000.0, result.grossDividend, 0.01)
        assertEquals(100_000.0, result.taxAmount, 0.01)
        assertEquals(900_000.0, result.netDividend, 0.01)
        assertEquals(5.0, result.grossYieldPercent, 0.01)
        assertEquals(4.5, result.netYieldPercent, 0.01)
    }

    @Test
    fun tradingCostAnalyzer_computesAllCostComponents() {
        val result = StockCalculators.calculateTradingCost(
            direction = TradingDirection.ROUND_TRIP,
            pricePerShare = 5000.0,
            lots = 20L, // 2000 shares -> gross 10,000,000
            buyBrokerFeePercent = 0.15,
            sellBrokerFeePercent = 0.15,
            taxPercent = 0.10,
            levyPercent = 0.043,
            otherFixedFeeRp = 10_000.0
        )
        assertEquals(10_000_000.0, result.grossTradeValue, 0.01)
        assertEquals(30_000.0, result.brokerFeeAmount, 0.01) // 0.30%
        assertEquals(10_000.0, result.taxAmount, 0.01) // 0.10%
        assertEquals(8_600.0, result.levyAmount, 0.01) // 0.043% * 2
        assertEquals(10_000.0, result.otherFixedCost, 0.01)
        assertEquals(58_600.0, result.totalCost, 0.01)
        assertEquals(0.586, result.effectiveCostPercent, 0.001)
    }

    @Test
    fun araArb_respectsIdxTickSizes() {
        val result = StockCalculators.calculateAraArb(1000L, AraArbMode.SYMMETRIC, days = 5)
        assertEquals(5L, result.tickSize)
        assertEquals(25, result.araPercentRule)
        assertEquals(1250L, result.araPrice)
        assertEquals(750L, result.arbPrice)
        assertEquals(5, result.projectionDays.size)
    }

    @Test
    fun averageAndTargetAverage_workAccurately() {
        val avg = StockCalculators.calculateAverage(listOf(5000.0 to 10L, 4000.0 to 10L))
        assertEquals(4500.0, avg.averagePrice, 0.01)
        assertEquals(20L, avg.totalLots)

        val target = StockCalculators.calculateTargetAverage(
            currentLots = 10L,
            currentAvgPrice = 5000.0,
            marketPrice = 4000.0,
            desiredAvgPrice = 4500.0
        )
        assertTrue(target.isPossible)
        assertEquals(10L, target.additionalLotsNeeded)
        assertEquals(4500.0, target.resultingAveragePrice, 0.01)
    }
}
