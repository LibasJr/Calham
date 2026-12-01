package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserSettings
import com.example.domain.StockCalculators
import com.example.domain.StockCalculators.TradingDirection
import com.example.domain.StockFormatter
import com.example.ui.components.AllocationStackedBar
import com.example.ui.components.BarSegment
import com.example.ui.components.HeroMiniMetric
import com.example.ui.components.HeroResultCard
import com.example.ui.components.LedgerRow
import com.example.ui.components.ModeToggleBar
import com.example.ui.components.QuickChipsRow
import com.example.ui.components.ResetActionRow
import com.example.ui.components.SectionCard
import com.example.ui.components.StockInputField
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.theme.NumericValueStyle
import com.example.viewmodel.ProfitMode
import com.example.viewmodel.ProfitUiState

@Composable
fun ProfitScreen(
    state: ProfitUiState,
    settings: UserSettings,
    onModeChange: (ProfitMode) -> Unit,
    onBuyPriceChange: (String) -> Unit,
    onSellPriceChange: (String) -> Unit,
    onLotsChange: (String) -> Unit,
    onIncludeFeesChange: (Boolean) -> Unit,
    onCostDirectionChange: (TradingDirection) -> Unit,
    onCostPriceChange: (String) -> Unit,
    onCostLotsChange: (String) -> Unit,
    onCostBuyBrokerChange: (String) -> Unit,
    onCostSellBrokerChange: (String) -> Unit,
    onCostTaxChange: (String) -> Unit,
    onCostLevyChange: (String) -> Unit,
    onCostOtherFixedChange: (String) -> Unit,
    onReset: () -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (category: String, headline: String, details: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ModeToggleBar(
                firstLabel = stringResource(R.string.profit_mode_pl),
                secondLabel = stringResource(R.string.profit_mode_cost),
                isFirstSelected = state.mode == ProfitMode.PROFIT_LOSS,
                onSelectFirst = { onModeChange(ProfitMode.PROFIT_LOSS) },
                onSelectSecond = { onModeChange(ProfitMode.TRADING_COST) },
                firstTestTag = "profit_mode_pl_tab",
                secondTestTag = "profit_mode_cost_tab"
            )

            if (state.mode == ProfitMode.PROFIT_LOSS) {
                ProfitLossSection(
                    state = state,
                    settings = settings,
                    onBuyPriceChange = onBuyPriceChange,
                    onSellPriceChange = onSellPriceChange,
                    onLotsChange = onLotsChange,
                    onIncludeFeesChange = onIncludeFeesChange,
                    onReset = onReset,
                    onCopySummary = onCopySummary,
                    onSaveHistory = onSaveHistory
                )
            } else {
                TradingCostAnalyzerSection(
                    state = state,
                    onDirectionChange = onCostDirectionChange,
                    onPriceChange = onCostPriceChange,
                    onLotsChange = onCostLotsChange,
                    onBuyBrokerChange = onCostBuyBrokerChange,
                    onSellBrokerChange = onCostSellBrokerChange,
                    onTaxChange = onCostTaxChange,
                    onLevyChange = onCostLevyChange,
                    onOtherFixedChange = onCostOtherFixedChange,
                    onReset = onReset,
                    onCopySummary = onCopySummary,
                    onSaveHistory = onSaveHistory
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProfitLossSection(
    state: ProfitUiState,
    settings: UserSettings,
    onBuyPriceChange: (String) -> Unit,
    onSellPriceChange: (String) -> Unit,
    onLotsChange: (String) -> Unit,
    onIncludeFeesChange: (Boolean) -> Unit,
    onReset: () -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (category: String, headline: String, details: String) -> Unit
) {
    val financeColors = LocalFinanceColors.current
    val buyPrice = StockFormatter.parseNumber(state.buyPriceInput)
    val sellPrice = StockFormatter.parseNumber(state.sellPriceInput)
    val lots = StockFormatter.parseWholeNumber(state.lotsInput)

    val activeBuyFee = if (state.includeFees) settings.buyFeePercent else 0.0
    val activeSellFee = if (state.includeFees) settings.sellFeePercent else 0.0

    val result = remember(buyPrice, sellPrice, lots, activeBuyFee, activeSellFee) {
        StockCalculators.calculateProfitLoss(
            buyPrice = buyPrice,
            sellPrice = sellPrice,
            lots = lots,
            buyFeePercent = activeBuyFee,
            sellFeePercent = activeSellFee
        )
    }

    val isProfit = result.netProfitLoss >= 0.0
    val statusBadge = when {
        result.shares == 0L -> "SIMULASI TRANSAKSI"
        result.netProfitLoss > 0 -> "CUAN / PROFIT BERSIH"
        result.netProfitLoss < 0 -> "RUGI / LOSS BERSIH"
        else -> "IMPAS (BREAK-EVEN)"
    }

    val summaryText = remember(result, buyPrice, sellPrice, lots) {
        "Profit/Loss ${StockFormatter.integer(lots)} Lot (Beli ${StockFormatter.rupiah(buyPrice)} -> Jual ${StockFormatter.rupiah(sellPrice)}): Bersih ${StockFormatter.rupiah(result.netProfitLoss, showSign = true)} (${StockFormatter.percent(result.netReturnPercent, showSign = true)}). BEP: ${StockFormatter.rupiah(result.breakEvenPrice)}."
    }

    HeroResultCard(
        badgeText = statusBadge,
        mainLabel = "Keuntungan / Kerugian Bersih",
        mainValue = StockFormatter.rupiah(result.netProfitLoss, showSign = true),
        mainValueColor = if (isProfit) financeColors.heroAccent else financeColors.loss,
        subtitle = "Return Netto: ${StockFormatter.percent(result.netReturnPercent, showSign = true)}  •  Bruto: ${StockFormatter.percent(result.grossReturnPercent, showSign = true)}",
        metrics = listOf(
            HeroMiniMetric(
                "Harga BEP",
                StockFormatter.rupiah(result.breakEvenPrice),
                highlightColor = financeColors.heroGold
            ),
            HeroMiniMetric("Total Fee", StockFormatter.rupiah(result.totalBrokerFees)),
            HeroMiniMetric("Hasil Jual", StockFormatter.rupiahCompact(result.totalSellProceeds))
        ),
        onCopy = { onCopySummary(summaryText) },
        onSave = {
            onSaveHistory(
                "Profit/Loss",
                "${StockFormatter.rupiah(result.netProfitLoss, showSign = true)} (${StockFormatter.percent(result.netReturnPercent, showSign = true)})",
                summaryText
            )
        }
    )

    SectionCard(title = "Detail Posisi Beli & Jual") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StockInputField(
                label = "Harga Beli",
                value = state.buyPriceInput,
                onValueChange = onBuyPriceChange,
                prefix = "Rp",
                testTag = "profit_buy_price_input",
                modifier = Modifier.weight(1f)
            )
            StockInputField(
                label = "Harga Jual",
                value = state.sellPriceInput,
                onValueChange = onSellPriceChange,
                prefix = "Rp",
                testTag = "profit_sell_price_input",
                modifier = Modifier.weight(1f)
            )
        }

        StockInputField(
            label = "Jumlah Lot",
            value = state.lotsInput,
            onValueChange = onLotsChange,
            suffix = "Lot",
            supportingText = "${StockFormatter.integer(lots * 100L)} lembar saham",
            testTag = "profit_lots_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Potong Fee Sekuritas (Beli & Jual)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Beli ${StockFormatter.decimal(settings.buyFeePercent)}% • Jual ${StockFormatter.decimal(settings.sellFeePercent)}% (termasuk pajak jual)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = state.includeFees,
                onCheckedChange = onIncludeFeesChange,
                modifier = Modifier.testTag("profit_include_fees_switch")
            )
        }
    }

    if (result.scenarios.isNotEmpty()) {
        SectionCard(title = "Simulasi Target Jual & Stop Loss") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(result.scenarios) { sc ->
                    val positive = sc.netProfit >= 0
                    val accent = if (positive) financeColors.profit else financeColors.loss
                    val container = if (positive) financeColors.profitContainer else financeColors.lossContainer
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = container.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                        modifier = Modifier.width(142.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (sc.changePercent > 0) "Target +${sc.changePercent.toInt()}%" else "SL ${sc.changePercent.toInt()}%",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = accent
                            )
                            Text(
                                text = StockFormatter.rupiah(sc.targetPrice),
                                style = NumericValueStyle,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = StockFormatter.rupiah(sc.netProfit, showSign = true),
                                style = NumericSmallStyle,
                                color = accent
                            )
                        }
                    }
                }
            }
        }
    }

    SectionCard(title = "Rincian Ledger Transaksi") {
        LedgerRow("Nilai Beli Bruto", StockFormatter.rupiah(result.buyGross))
        LedgerRow("Fee Beli (${StockFormatter.decimal(activeBuyFee)}%)", StockFormatter.rupiah(result.buyFee))
        LedgerRow("Total Modal Keluar", StockFormatter.rupiah(result.totalBuyCost), emphasize = true)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LedgerRow("Nilai Jual Bruto", StockFormatter.rupiah(result.sellGross))
        LedgerRow(
            "Fee Jual (${StockFormatter.decimal(activeSellFee)}%)",
            "-${StockFormatter.rupiah(result.sellFee)}",
            valueColor = financeColors.loss
        )
        LedgerRow("Total Dana Diterima", StockFormatter.rupiah(result.totalSellProceeds), emphasize = true)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LedgerRow(
            label = "Harga Impas (BEP)",
            value = StockFormatter.rupiah(result.breakEvenPrice),
            valueColor = financeColors.dividend
        )
        LedgerRow(
            label = "Net Profit / Loss",
            value = StockFormatter.rupiah(result.netProfitLoss, showSign = true),
            valueColor = if (isProfit) financeColors.profit else financeColors.loss,
            emphasize = true
        )
    }

    ResetActionRow(
        infoText = "Harga BEP sudah memperhitungkan fee beli + jual",
        onReset = onReset,
        resetTestTag = "profit_reset_button"
    )
}

@Composable
private fun TradingCostAnalyzerSection(
    state: ProfitUiState,
    onDirectionChange: (TradingDirection) -> Unit,
    onPriceChange: (String) -> Unit,
    onLotsChange: (String) -> Unit,
    onBuyBrokerChange: (String) -> Unit,
    onSellBrokerChange: (String) -> Unit,
    onTaxChange: (String) -> Unit,
    onLevyChange: (String) -> Unit,
    onOtherFixedChange: (String) -> Unit,
    onReset: () -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (category: String, headline: String, details: String) -> Unit
) {
    val financeColors = LocalFinanceColors.current
    val price = StockFormatter.parseNumber(state.costPriceInput)
    val lots = StockFormatter.parseWholeNumber(state.costLotsInput)
    val buyBroker = StockFormatter.parseNumber(state.costBuyBrokerInput)
    val sellBroker = StockFormatter.parseNumber(state.costSellBrokerInput)
    val taxPct = StockFormatter.parseNumber(state.costTaxInput)
    val levyPct = StockFormatter.parseNumber(state.costLevyInput)
    val otherFixed = StockFormatter.parseNumber(state.costOtherFixedInput)

    val result = remember(state.costDirection, price, lots, buyBroker, sellBroker, taxPct, levyPct, otherFixed) {
        StockCalculators.calculateTradingCost(
            direction = state.costDirection,
            pricePerShare = price,
            lots = lots,
            buyBrokerFeePercent = buyBroker,
            sellBrokerFeePercent = sellBroker,
            taxPercent = taxPct,
            levyPercent = levyPct,
            otherFixedFeeRp = otherFixed
        )
    }

    val dirLabel = when (state.costDirection) {
        TradingDirection.BUY -> "Transaksi Beli"
        TradingDirection.SELL -> "Transaksi Jual"
        TradingDirection.ROUND_TRIP -> "Beli + Jual (Round-Trip)"
    }

    val materaiPresets = remember {
        listOf(
            "Tanpa Materai" to "0",
            "Materai Rp 10rb" to "10000",
            "Admin Rp 25rb" to "25000"
        )
    }

    val summaryText = remember(result, dirLabel, lots, price) {
        "Analisis Biaya ($dirLabel, ${StockFormatter.integer(lots)} Lot @ ${StockFormatter.rupiah(price)}): Total Biaya ${StockFormatter.rupiah(result.totalCost)} (${StockFormatter.percent(result.effectiveCostPercent)}). Broker ${StockFormatter.rupiah(result.brokerFeeAmount)}, Pajak ${StockFormatter.rupiah(result.taxAmount)}, Levy ${StockFormatter.rupiah(result.levyAmount)}, Lainnya ${StockFormatter.rupiah(result.otherFixedCost)}."
    }

    HeroResultCard(
        badgeText = "ANALISIS BIAYA • ${dirLabel.uppercase()}",
        mainLabel = "Total Biaya Perdagangan",
        mainValue = StockFormatter.rupiah(result.totalCost),
        mainValueColor = financeColors.heroGold,
        subtitle = "Beban Efektif: ${StockFormatter.percent(result.effectiveCostPercent)} dari nilai transaksi ${StockFormatter.rupiahCompact(result.grossTradeValue)}",
        metrics = listOf(
            HeroMiniMetric("Komisi Broker", StockFormatter.rupiah(result.brokerFeeAmount)),
            HeroMiniMetric("Pajak + Levy", StockFormatter.rupiah(result.taxAmount + result.levyAmount)),
            HeroMiniMetric(
                "Min. Naik BEP",
                StockFormatter.percent(result.minGainToBreakEvenPercent, showSign = true),
                highlightColor = financeColors.heroAccent
            )
        ),
        onCopy = { onCopySummary(summaryText) },
        onSave = {
            onSaveHistory(
                "Biaya Perdagangan",
                "Total Biaya ${StockFormatter.rupiah(result.totalCost)} (${StockFormatter.percent(result.effectiveCostPercent)})",
                summaryText
            )
        }
    )

    SectionCard(title = "Jenis & Nilai Transaksi") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val dirs = listOf(
                Triple(TradingDirection.BUY, "Beli", "cost_dir_buy"),
                Triple(TradingDirection.SELL, "Jual", "cost_dir_sell"),
                Triple(TradingDirection.ROUND_TRIP, "Beli + Jual", "cost_dir_round")
            )
            dirs.forEach { (dir, label, tag) ->
                FilterChip(
                    selected = state.costDirection == dir,
                    onClick = { onDirectionChange(dir) },
                    label = { Text(label) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(tag)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StockInputField(
                label = "Harga Saham",
                value = state.costPriceInput,
                onValueChange = onPriceChange,
                prefix = "Rp",
                testTag = "cost_price_input",
                modifier = Modifier.weight(1f)
            )
            StockInputField(
                label = "Jumlah Lot",
                value = state.costLotsInput,
                onValueChange = onLotsChange,
                suffix = "Lot",
                testTag = "cost_lots_input",
                modifier = Modifier.weight(1f)
            )
        }
    }

    SectionCard(title = "Komponen Biaya Broker, Pajak & Lainnya") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.costDirection != TradingDirection.SELL) {
                StockInputField(
                    label = "Broker Beli (%)",
                    value = state.costBuyBrokerInput,
                    onValueChange = onBuyBrokerChange,
                    suffix = "%",
                    isDecimal = true,
                    testTag = "cost_buy_broker_input",
                    modifier = Modifier.weight(1f)
                )
            }
            if (state.costDirection != TradingDirection.BUY) {
                StockInputField(
                    label = "Broker Jual (%)",
                    value = state.costSellBrokerInput,
                    onValueChange = onSellBrokerChange,
                    suffix = "%",
                    isDecimal = true,
                    testTag = "cost_sell_broker_input",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StockInputField(
                label = "Pajak Transaksi (%)",
                value = state.costTaxInput,
                onValueChange = onTaxChange,
                suffix = "%",
                supportingText = "PPh Final Jual 0,10%",
                isDecimal = true,
                testTag = "cost_tax_input",
                modifier = Modifier.weight(1f)
            )
            StockInputField(
                label = "Levy BEI/KPEI (%)",
                value = state.costLevyInput,
                onValueChange = onLevyChange,
                suffix = "%",
                supportingText = "Standar ~0,043%",
                isDecimal = true,
                testTag = "cost_levy_input",
                modifier = Modifier.weight(1f)
            )
        }

        StockInputField(
            label = "Biaya Lainnya (Materai / Admin Tetap)",
            value = state.costOtherFixedInput,
            onValueChange = onOtherFixedChange,
            prefix = "Rp",
            supportingText = "Mis. e-Materai Rp 10.000 untuk transaksi di atas Rp 5 juta",
            testTag = "cost_other_fixed_input"
        )

        QuickChipsRow(
            items = materaiPresets,
            selectedValue = state.costOtherFixedInput,
            onSelect = onOtherFixedChange,
            testTagPrefix = "cost_materai_preset"
        )
    }

    SectionCard(title = "Rincian Lengkap Biaya Perdagangan") {
        LedgerRow("Nilai Transaksi Bruto (${StockFormatter.integer(result.shares)} lbr)", StockFormatter.rupiah(result.grossTradeValue))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LedgerRow("Komisi Broker", StockFormatter.rupiah(result.brokerFeeAmount))
        LedgerRow("Pajak Transaksi", StockFormatter.rupiah(result.taxAmount))
        LedgerRow(
            if (state.costDirection == TradingDirection.ROUND_TRIP) "Levy Bursa (Beli + Jual)" else "Levy Bursa (BEI/KPEI/KSEI)",
            StockFormatter.rupiah(result.levyAmount)
        )
        LedgerRow("Biaya Lainnya (Materai / Admin)", StockFormatter.rupiah(result.otherFixedCost))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LedgerRow(
            label = "Total Biaya Dikeluarkan",
            value = StockFormatter.rupiah(result.totalCost),
            valueColor = financeColors.loss,
            emphasize = true
        )
        LedgerRow(
            label = "Persentase Biaya Efektif",
            value = StockFormatter.percent(result.effectiveCostPercent),
            valueColor = financeColors.dividend
        )
        LedgerRow(
            label = when (state.costDirection) {
                TradingDirection.BUY -> "Total Dana Harus Dibayar"
                TradingDirection.SELL -> "Dana Bersih Diterima"
                TradingDirection.ROUND_TRIP -> "Nilai Bersih Setelah Biaya PP"
            },
            value = StockFormatter.rupiah(result.netSettlementAmount),
            valueColor = MaterialTheme.colorScheme.primary,
            emphasize = true
        )

        if (result.totalCost > 0) {
            Spacer(modifier = Modifier.height(6.dp))
            AllocationStackedBar(
                segments = listOf(
                    BarSegment("Broker", result.brokerRatio, MaterialTheme.colorScheme.primary),
                    BarSegment("Pajak", result.taxRatio, financeColors.loss),
                    BarSegment("Levy", result.levyRatio, financeColors.dividend),
                    BarSegment("Lainnya", result.otherRatio, MaterialTheme.colorScheme.tertiary)
                )
            )
        }
    }

    ResetActionRow(
        infoText = "Semua komponen biaya dapat disesuaikan per sekuritas",
        onReset = onReset,
        resetTestTag = "cost_reset_button"
    )
}
