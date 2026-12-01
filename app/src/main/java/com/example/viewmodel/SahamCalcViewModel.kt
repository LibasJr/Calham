package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FeePreferencesRepository
import com.example.data.UserSettings
import com.example.domain.SHARES_PER_LOT
import com.example.domain.StockCalculators.AraArbMode
import com.example.domain.StockCalculators.AverageLayerInput
import com.example.domain.StockCalculators.TradingDirection
import com.example.domain.StockFormatter
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MainTab {
    LOT, DIVIDEND, PROFIT, AVERAGE, MORE
}

enum class MoreTool {
    ARA_ARB, COMPOUND, RISK_REWARD, VALUATION
}

enum class LotMode {
    FROM_SHARES, FROM_CAPITAL, FROM_LOT
}

enum class DividendMode {
    ESTIMATE, TARGET
}

enum class ProfitMode {
    PROFIT_LOSS, TRADING_COST
}

enum class AverageMode {
    LAYERS, TARGET_AVG
}

data class HistoryEntry(
    val id: Long,
    val category: String,
    val headline: String,
    val details: String,
    val timestamp: String
)

data class LotUiState(
    val mode: LotMode = LotMode.FROM_SHARES,
    val sharesInput: String = "2500",
    val capitalInput: String = "10000000",
    val priceInput: String = "4500",
    val lotsInput: String = "20",
    val isSell: Boolean = false,
    val includeFee: Boolean = true
)

data class DividendUiState(
    val mode: DividendMode = DividendMode.ESTIMATE,
    val inputAsShares: Boolean = true,
    val sharesInput: String = "5000",
    val lotsInput: String = "50",
    val buyPriceInput: String = "4500",
    val dpsInput: String = "315",
    val taxInput: String = "10",
    val paymentDateMillis: Long = System.currentTimeMillis() + 14L * 24L * 60L * 60L * 1000L,
    val targetAnnualInput: String = "12000000",
    val targetStockPriceInput: String = "4500"
)

data class ProfitUiState(
    val mode: ProfitMode = ProfitMode.PROFIT_LOSS,
    val buyPriceInput: String = "4200",
    val sellPriceInput: String = "4850",
    val lotsInput: String = "30",
    val includeFees: Boolean = true,
    // Trading Cost Analyzer fields
    val costDirection: TradingDirection = TradingDirection.ROUND_TRIP,
    val costPriceInput: String = "4500",
    val costLotsInput: String = "50",
    val costBuyBrokerInput: String = "0.15",
    val costSellBrokerInput: String = "0.15",
    val costTaxInput: String = "0.10",
    val costLevyInput: String = "0.043",
    val costOtherFixedInput: String = "10000"
)

data class AverageUiState(
    val mode: AverageMode = AverageMode.LAYERS,
    val layers: List<AverageLayerInput> = listOf(
        AverageLayerInput(1, "Beli #1 (Posisi Awal)", "5200", "20"),
        AverageLayerInput(2, "Beli #2 (Avg Down)", "4400", "30")
    ),
    val nextLayerId: Int = 3,
    val targetCurrentLots: String = "20",
    val targetCurrentAvg: String = "5200",
    val targetMarketPrice: String = "4200",
    val targetDesiredAvg: String = "4600"
)

data class AraArbUiState(
    val referencePriceInput: String = "1250",
    val mode: AraArbMode = AraArbMode.SYMMETRIC
)

data class CompoundUiState(
    val initialCapitalInput: String = "10000000",
    val monthlyContributionInput: String = "2000000",
    val annualReturnInput: String = "12",
    val years: Int = 10
)

data class RiskRewardUiState(
    val portfolioCapitalInput: String = "50000000",
    val riskPercentInput: String = "2",
    val entryPriceInput: String = "4500",
    val stopLossInput: String = "4250",
    val takeProfitInput: String = "5250"
)

data class ValuationUiState(
    val stockPriceInput: String = "4500",
    val epsInput: String = "420",
    val bvpsInput: String = "2650"
)

class SahamCalcViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FeePreferencesRepository(application.applicationContext)

    val settings: StateFlow<UserSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    private val _activeTab = MutableStateFlow(MainTab.LOT)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _activeMoreTool = MutableStateFlow<MoreTool?>(null)
    val activeMoreTool: StateFlow<MoreTool?> = _activeMoreTool.asStateFlow()

    private val _lotState = MutableStateFlow(LotUiState())
    val lotState: StateFlow<LotUiState> = _lotState.asStateFlow()

    private val _dividendState = MutableStateFlow(DividendUiState())
    val dividendState: StateFlow<DividendUiState> = _dividendState.asStateFlow()

    private val _profitState = MutableStateFlow(ProfitUiState())
    val profitState: StateFlow<ProfitUiState> = _profitState.asStateFlow()

    private val _averageState = MutableStateFlow(AverageUiState())
    val averageState: StateFlow<AverageUiState> = _averageState.asStateFlow()

    private val _araArbState = MutableStateFlow(AraArbUiState())
    val araArbState: StateFlow<AraArbUiState> = _araArbState.asStateFlow()

    private val _compoundState = MutableStateFlow(CompoundUiState())
    val compoundState: StateFlow<CompoundUiState> = _compoundState.asStateFlow()

    private val _riskRewardState = MutableStateFlow(RiskRewardUiState())
    val riskRewardState: StateFlow<RiskRewardUiState> = _riskRewardState.asStateFlow()

    private val _valuationState = MutableStateFlow(ValuationUiState())
    val valuationState: StateFlow<ValuationUiState> = _valuationState.asStateFlow()

    private val _history = MutableStateFlow<List<HistoryEntry>>(emptyList())
    val history: StateFlow<List<HistoryEntry>> = _history.asStateFlow()

    // Navigation
    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
        if (tab != MainTab.MORE) {
            _activeMoreTool.value = null
        }
    }

    fun openTradingCostAnalyzer() {
        _activeTab.value = MainTab.PROFIT
        _activeMoreTool.value = null
        _profitState.update { it.copy(mode = ProfitMode.TRADING_COST) }
    }

    fun openMoreTool(tool: MoreTool) {
        _activeMoreTool.value = tool
    }

    fun closeMoreTool() {
        _activeMoreTool.value = null
    }

    // Settings
    fun saveSettings(buyFee: Double, sellFee: Double, divTax: Double) {
        viewModelScope.launch {
            repository.updateFees(buyFee, sellFee, divTax)
            _dividendState.update { it.copy(taxInput = StockFormatter.decimal(divTax)) }
            _profitState.update {
                it.copy(
                    costBuyBrokerInput = buyFee.toString(),
                    costSellBrokerInput = (sellFee - 0.10).coerceAtLeast(0.0).let { brokerOnly ->
                        String.format(Locale.US, "%.2f", brokerOnly)
                    }
                )
            }
        }
    }

    fun updateTheme(theme: ThemePreference) {
        viewModelScope.launch {
            repository.updateTheme(theme)
        }
    }

    // History
    fun addToHistory(category: String, headline: String, details: String) {
        val timeFmt = SimpleDateFormat("HH:mm", Locale.forLanguageTag("id-ID"))
        val entry = HistoryEntry(
            id = System.currentTimeMillis(),
            category = category,
            headline = headline,
            details = details,
            timestamp = timeFmt.format(Date())
        )
        _history.update { (listOf(entry) + it).take(30) }
    }

    fun removeHistoryItem(id: Long) {
        _history.update { list -> list.filterNot { it.id == id } }
    }

    fun clearHistory() {
        _history.value = emptyList()
    }

    // 1. Lot Actions
    fun setLotMode(mode: LotMode) = _lotState.update { it.copy(mode = mode) }
    fun setLotShares(v: String) = _lotState.update { it.copy(sharesInput = sanitizeDigits(v)) }
    fun setLotCapital(v: String) = _lotState.update { it.copy(capitalInput = sanitizeDigits(v)) }
    fun setLotPrice(v: String) = _lotState.update { it.copy(priceInput = sanitizeDigits(v)) }
    fun setLotCount(v: String) = _lotState.update { it.copy(lotsInput = sanitizeDigits(v)) }
    fun setLotIsSell(isSell: Boolean) = _lotState.update { it.copy(isSell = isSell) }
    fun setLotIncludeFee(include: Boolean) = _lotState.update { it.copy(includeFee = include) }
    fun resetLot() = _lotState.update {
        it.copy(sharesInput = "", capitalInput = "", priceInput = "", lotsInput = "")
    }

    // 2. Dividend Actions
    fun setDividendMode(mode: DividendMode) = _dividendState.update { it.copy(mode = mode) }

    fun setDividendUnitIsShares(asShares: Boolean) = _dividendState.update { state ->
        if (state.inputAsShares == asShares) return@update state
        if (asShares) {
            val lots = StockFormatter.parseWholeNumber(state.lotsInput)
            val syncedShares = if (lots > 0) (lots * SHARES_PER_LOT).toString() else ""
            state.copy(inputAsShares = true, sharesInput = syncedShares)
        } else {
            val shares = StockFormatter.parseWholeNumber(state.sharesInput)
            val syncedLots = if (shares > 0) (shares / SHARES_PER_LOT).toString() else ""
            state.copy(inputAsShares = false, lotsInput = syncedLots)
        }
    }

    fun setDividendShares(v: String) = _dividendState.update {
        val clean = sanitizeDigits(v)
        val shares = StockFormatter.parseWholeNumber(clean)
        it.copy(sharesInput = clean, lotsInput = if (shares > 0) (shares / SHARES_PER_LOT).toString() else "")
    }

    fun setDividendLots(v: String) = _dividendState.update {
        val clean = sanitizeDigits(v)
        val lots = StockFormatter.parseWholeNumber(clean)
        it.copy(lotsInput = clean, sharesInput = if (lots > 0) (lots * SHARES_PER_LOT).toString() else "")
    }

    fun setDividendBuyPrice(v: String) = _dividendState.update { it.copy(buyPriceInput = sanitizeDigits(v)) }
    fun setDividendDps(v: String) = _dividendState.update { it.copy(dpsInput = sanitizeDecimal(v)) }
    fun setDividendTax(v: String) = _dividendState.update { it.copy(taxInput = sanitizeDecimal(v)) }
    fun setDividendPaymentDate(millis: Long) = _dividendState.update { it.copy(paymentDateMillis = millis) }
    fun setDividendTargetAnnual(v: String) = _dividendState.update { it.copy(targetAnnualInput = sanitizeDigits(v)) }
    fun setDividendTargetPrice(v: String) = _dividendState.update { it.copy(targetStockPriceInput = sanitizeDigits(v)) }
    fun resetDividend() = _dividendState.update {
        it.copy(
            sharesInput = "",
            lotsInput = "",
            buyPriceInput = "",
            dpsInput = "",
            targetAnnualInput = "",
            targetStockPriceInput = ""
        )
    }

    // 3. Profit & Trading Cost Actions
    fun setProfitMode(mode: ProfitMode) = _profitState.update { it.copy(mode = mode) }
    fun setProfitBuyPrice(v: String) = _profitState.update { it.copy(buyPriceInput = sanitizeDigits(v)) }
    fun setProfitSellPrice(v: String) = _profitState.update { it.copy(sellPriceInput = sanitizeDigits(v)) }
    fun setProfitLots(v: String) = _profitState.update { it.copy(lotsInput = sanitizeDigits(v)) }
    fun setProfitIncludeFees(include: Boolean) = _profitState.update { it.copy(includeFees = include) }

    fun setCostDirection(dir: TradingDirection) = _profitState.update {
        val defaultTax = when (dir) {
            TradingDirection.BUY -> "0"
            TradingDirection.SELL, TradingDirection.ROUND_TRIP -> "0.10"
        }
        it.copy(costDirection = dir, costTaxInput = defaultTax)
    }
    fun setCostPrice(v: String) = _profitState.update { it.copy(costPriceInput = sanitizeDigits(v)) }
    fun setCostLots(v: String) = _profitState.update { it.copy(costLotsInput = sanitizeDigits(v)) }
    fun setCostBuyBroker(v: String) = _profitState.update { it.copy(costBuyBrokerInput = sanitizeDecimal(v)) }
    fun setCostSellBroker(v: String) = _profitState.update { it.copy(costSellBrokerInput = sanitizeDecimal(v)) }
    fun setCostTax(v: String) = _profitState.update { it.copy(costTaxInput = sanitizeDecimal(v)) }
    fun setCostLevy(v: String) = _profitState.update { it.copy(costLevyInput = sanitizeDecimal(v)) }
    fun setCostOtherFixed(v: String) = _profitState.update { it.copy(costOtherFixedInput = sanitizeDigits(v)) }

    fun resetProfit() = _profitState.update {
        if (it.mode == ProfitMode.PROFIT_LOSS) {
            it.copy(buyPriceInput = "", sellPriceInput = "", lotsInput = "")
        } else {
            it.copy(
                costPriceInput = "",
                costLotsInput = "",
                costBuyBrokerInput = "0.15",
                costSellBrokerInput = "0.15",
                costTaxInput = if (it.costDirection == TradingDirection.BUY) "0" else "0.10",
                costLevyInput = "0.043",
                costOtherFixedInput = "0"
            )
        }
    }

    // 4. Average Actions
    fun setAverageMode(mode: AverageMode) = _averageState.update { it.copy(mode = mode) }

    fun updateAverageLayer(id: Int, price: String? = null, lots: String? = null) {
        _averageState.update { state ->
            state.copy(
                layers = state.layers.map { layer ->
                    if (layer.id == id) {
                        layer.copy(
                            priceText = price?.let { sanitizeDigits(it) } ?: layer.priceText,
                            lotsText = lots?.let { sanitizeDigits(it) } ?: layer.lotsText
                        )
                    } else layer
                }
            )
        }
    }

    fun addAverageLayer() {
        _averageState.update { state ->
            if (state.layers.size >= 8) return@update state
            val newId = state.nextLayerId
            val num = state.layers.size + 1
            state.copy(
                layers = state.layers + AverageLayerInput(newId, "Beli #$num", "", ""),
                nextLayerId = newId + 1
            )
        }
    }

    fun removeAverageLayer(id: Int) {
        _averageState.update { state ->
            if (state.layers.size <= 2) return@update state
            val filtered = state.layers.filterNot { it.id == id }
                .mapIndexed { idx, item ->
                    val label = if (idx == 0) "Beli #1 (Posisi Awal)" else "Beli #${idx + 1}"
                    item.copy(label = label)
                }
            state.copy(layers = filtered)
        }
    }

    fun setTargetAvgCurrentLots(v: String) = _averageState.update { it.copy(targetCurrentLots = sanitizeDigits(v)) }
    fun setTargetAvgCurrentPrice(v: String) = _averageState.update { it.copy(targetCurrentAvg = sanitizeDigits(v)) }
    fun setTargetAvgMarketPrice(v: String) = _averageState.update { it.copy(targetMarketPrice = sanitizeDigits(v)) }
    fun setTargetAvgDesired(v: String) = _averageState.update { it.copy(targetDesiredAvg = sanitizeDigits(v)) }

    fun resetAverage() = _averageState.update {
        AverageUiState(
            mode = it.mode,
            layers = listOf(
                AverageLayerInput(1, "Beli #1 (Posisi Awal)", "", ""),
                AverageLayerInput(2, "Beli #2 (Avg Down)", "", "")
            ),
            nextLayerId = 3,
            targetCurrentLots = "",
            targetCurrentAvg = "",
            targetMarketPrice = "",
            targetDesiredAvg = ""
        )
    }

    // 5. ARA / ARB Actions
    fun setAraRefPrice(v: String) = _araArbState.update { it.copy(referencePriceInput = sanitizeDigits(v)) }
    fun setAraMode(mode: AraArbMode) = _araArbState.update { it.copy(mode = mode) }

    // 6. Compound Actions
    fun setCompoundInitial(v: String) = _compoundState.update { it.copy(initialCapitalInput = sanitizeDigits(v)) }
    fun setCompoundMonthly(v: String) = _compoundState.update { it.copy(monthlyContributionInput = sanitizeDigits(v)) }
    fun setCompoundReturn(v: String) = _compoundState.update { it.copy(annualReturnInput = sanitizeDecimal(v)) }
    fun setCompoundYears(years: Int) = _compoundState.update { it.copy(years = years.coerceIn(1, 35)) }

    // 7. Risk / Reward Actions
    fun setRrPortfolio(v: String) = _riskRewardState.update { it.copy(portfolioCapitalInput = sanitizeDigits(v)) }
    fun setRrRiskPercent(v: String) = _riskRewardState.update { it.copy(riskPercentInput = sanitizeDecimal(v)) }
    fun setRrEntry(v: String) = _riskRewardState.update { it.copy(entryPriceInput = sanitizeDigits(v)) }
    fun setRrStopLoss(v: String) = _riskRewardState.update { it.copy(stopLossInput = sanitizeDigits(v)) }
    fun setRrTakeProfit(v: String) = _riskRewardState.update { it.copy(takeProfitInput = sanitizeDigits(v)) }

    // 8. Valuation Actions
    fun setValPrice(v: String) = _valuationState.update { it.copy(stockPriceInput = sanitizeDigits(v)) }
    fun setValEps(v: String) = _valuationState.update { it.copy(epsInput = sanitizeDecimal(v)) }
    fun setValBvps(v: String) = _valuationState.update { it.copy(bvpsInput = sanitizeDecimal(v)) }

    private fun sanitizeDigits(raw: String): String = raw.filter { it.isDigit() }.take(14)

    private fun sanitizeDecimal(raw: String): String {
        val sb = StringBuilder()
        var hasDot = false
        for (ch in raw) {
            when {
                ch.isDigit() -> sb.append(ch)
                (ch == '.' || ch == ',') && !hasDot -> {
                    sb.append('.')
                    hasDot = true
                }
            }
            if (sb.length >= 10) break
        }
        return sb.toString()
    }
}
