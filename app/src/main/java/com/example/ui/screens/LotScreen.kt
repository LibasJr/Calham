package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserSettings
import com.example.domain.StockCalculators
import com.example.domain.StockFormatter
import com.example.ui.components.AllocationStackedBar
import com.example.ui.components.BarSegment
import com.example.ui.components.HeroMiniMetric
import com.example.ui.components.HeroResultCard
import com.example.ui.components.LedgerRow
import com.example.ui.components.QuickChipsRow
import com.example.ui.components.ResetActionRow
import com.example.ui.components.SectionCard
import com.example.ui.components.StockInputField
import com.example.ui.theme.LocalFinanceColors
import com.example.viewmodel.LotMode
import com.example.viewmodel.LotUiState

@Composable
fun LotScreen(
    state: LotUiState,
    settings: UserSettings,
    onModeChange: (LotMode) -> Unit,
    onSharesChange: (String) -> Unit,
    onCapitalChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onLotsChange: (String) -> Unit,
    onIsSellChange: (Boolean) -> Unit,
    onIncludeFeeChange: (Boolean) -> Unit,
    onReset: () -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (category: String, headline: String, details: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val shares = StockFormatter.parseWholeNumber(state.sharesInput)
    val price = StockFormatter.parseNumber(state.priceInput)
    val capital = StockFormatter.parseNumber(state.capitalInput)
    val lots = StockFormatter.parseWholeNumber(state.lotsInput)

    val sharesResult = remember(shares, price, state.isSell, state.includeFee, settings) {
        StockCalculators.calculateLotFromShares(
            shares = shares,
            pricePerShare = price,
            isSell = state.isSell,
            buyFeePercent = settings.buyFeePercent,
            sellFeePercent = settings.sellFeePercent,
            includeFee = state.includeFee
        )
    }

    val capitalOrLotResult = remember(state.mode, capital, lots, price, state.includeFee, settings.buyFeePercent) {
        when (state.mode) {
            LotMode.FROM_CAPITAL -> StockCalculators.calculateLotFromCapital(
                capital = capital,
                pricePerShare = price,
                buyFeePercent = settings.buyFeePercent,
                includeFee = state.includeFee
            )
            LotMode.FROM_LOT -> StockCalculators.calculateCapitalFromLot(
                lots = lots,
                pricePerShare = price,
                buyFeePercent = settings.buyFeePercent,
                includeFee = state.includeFee
            )
            LotMode.FROM_SHARES -> StockCalculators.calculateCapitalFromLot(0L, 0.0, 0.0, false)
        }
    }

    val activeFeePercent = if (state.isSell) settings.sellFeePercent else settings.buyFeePercent
    val actionLabel = if (state.isSell) "Jual" else "Beli"

    val summaryText = remember(state, sharesResult, capitalOrLotResult, price, activeFeePercent) {
        when (state.mode) {
            LotMode.FROM_SHARES -> {
                val oddNote = if (sharesResult.oddLotShares > 0L) " (+${sharesResult.oddLotShares} lbr odd lot)" else ""
                "$actionLabel ${StockFormatter.integer(sharesResult.inputShares)} lembar = ${StockFormatter.decimal(sharesResult.exactLots)} Lot (${StockFormatter.integer(sharesResult.fullLots)} Lot penuh$oddNote). Nilai bersih @ ${StockFormatter.rupiah(price)}: ${StockFormatter.rupiah(sharesResult.netTransactionValue)}."
            }
            LotMode.FROM_CAPITAL -> {
                "Lot Saham (${StockFormatter.rupiah(price)}/lbr): Dapat ${StockFormatter.integer(capitalOrLotResult.lots)} Lot (${StockFormatter.integer(capitalOrLotResult.shares)} lbr). Total ${StockFormatter.rupiah(capitalOrLotResult.totalRequired)}, sisa dana ${StockFormatter.rupiah(capitalOrLotResult.remainingCash)}."
            }
            LotMode.FROM_LOT -> {
                "Beli ${StockFormatter.integer(capitalOrLotResult.lots)} Lot (${StockFormatter.integer(capitalOrLotResult.shares)} lbr) @ ${StockFormatter.rupiah(price)}: Total dana ${StockFormatter.rupiah(capitalOrLotResult.totalRequired)} (termasuk fee ${StockFormatter.rupiah(capitalOrLotResult.brokerFee)})."
            }
        }
    }

    val sharesPresets = remember {
        listOf(
            "100 lbr" to "100",
            "500 lbr" to "500",
            "1.000 lbr" to "1000",
            "2.500 lbr" to "2500",
            "5.000 lbr" to "5000",
            "10.000 lbr" to "10000"
        )
    }

    val capitalPresets = remember {
        listOf(
            "Rp 1 Jt" to "1000000",
            "Rp 5 Jt" to "5000000",
            "Rp 10 Jt" to "10000000",
            "Rp 25 Jt" to "25000000",
            "Rp 50 Jt" to "50000000"
        )
    }

    val lotPresets = remember {
        listOf(
            "5 Lot" to "5",
            "10 Lot" to "10",
            "25 Lot" to "25",
            "50 Lot" to "50",
            "100 Lot" to "100"
        )
    }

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
            // 3-Mode Segmented Selector: Lembar -> Lot | Dari Modal | Lot -> Dana
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val modes = listOf(
                        Triple(LotMode.FROM_SHARES, stringResource(R.string.lot_mode_from_shares), "lot_mode_shares_tab"),
                        Triple(LotMode.FROM_CAPITAL, stringResource(R.string.lot_mode_from_capital), "lot_mode_capital_tab"),
                        Triple(LotMode.FROM_LOT, stringResource(R.string.lot_mode_from_lot), "lot_mode_lot_tab")
                    )
                    modes.forEach { (modeItem, label, tag) ->
                        val selected = state.mode == modeItem
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { onModeChange(modeItem) }
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            when (state.mode) {
                LotMode.FROM_SHARES -> {
                    val oddWarning = if (sharesResult.oddLotShares > 0L) {
                        "${StockFormatter.integer(sharesResult.fullLots)} Lot penuh + ${sharesResult.oddLotShares} lembar ganjil (Odd Lot)"
                    } else {
                        "Pas ${StockFormatter.integer(sharesResult.fullLots)} Lot standar BEI (100 lbr/lot)"
                    }
                    HeroResultCard(
                        badgeText = "KONVERSI ${actionLabel.uppercase()} SAHAM KE LOT",
                        mainLabel = "Jumlah Lot Setara",
                        mainValue = "${StockFormatter.decimal(sharesResult.exactLots)} Lot",
                        mainValueColor = financeColors.heroAccent,
                        subtitle = oddWarning,
                        metrics = listOf(
                            HeroMiniMetric("Lot Penuh", "${StockFormatter.integer(sharesResult.fullLots)} Lot"),
                            HeroMiniMetric(
                                "Sisa Odd Lot",
                                "${sharesResult.oddLotShares} lbr",
                                highlightColor = if (sharesResult.oddLotShares > 0L) financeColors.heroGold else Color.White
                            ),
                            HeroMiniMetric(
                                if (state.isSell) "Terima Bersih" else "Total Bayar",
                                StockFormatter.rupiahCompact(sharesResult.netTransactionValue)
                            )
                        ),
                        onCopy = { onCopySummary(summaryText) },
                        onSave = {
                            onSaveHistory(
                                "Konversi Lot",
                                "${StockFormatter.integer(sharesResult.inputShares)} lbr = ${StockFormatter.decimal(sharesResult.exactLots)} Lot",
                                summaryText
                            )
                        }
                    )
                }

                LotMode.FROM_CAPITAL -> {
                    HeroResultCard(
                        badgeText = "MAKSIMAL PEMBELIAN",
                        mainLabel = "Jumlah Lot yang Didapat",
                        mainValue = "${StockFormatter.integer(capitalOrLotResult.lots)} Lot",
                        subtitle = "Setara ${StockFormatter.integer(capitalOrLotResult.shares)} lembar saham",
                        metrics = listOf(
                            HeroMiniMetric("Total Beli", StockFormatter.rupiahCompact(capitalOrLotResult.totalRequired)),
                            HeroMiniMetric("Fee Beli", StockFormatter.rupiah(capitalOrLotResult.brokerFee)),
                            HeroMiniMetric(
                                "Sisa Dana",
                                StockFormatter.rupiahCompact(capitalOrLotResult.remainingCash),
                                highlightColor = financeColors.heroGold
                            )
                        ),
                        onCopy = { onCopySummary(summaryText) },
                        onSave = {
                            onSaveHistory(
                                "Lot dari Modal",
                                "${StockFormatter.integer(capitalOrLotResult.lots)} Lot @ ${StockFormatter.rupiah(price)}",
                                summaryText
                            )
                        }
                    )
                }

                LotMode.FROM_LOT -> {
                    HeroResultCard(
                        badgeText = "TOTAL DANA DIBUTUHKAN",
                        mainLabel = "Estimasi Total Beli",
                        mainValue = StockFormatter.rupiah(capitalOrLotResult.totalRequired),
                        subtitle = "${StockFormatter.integer(capitalOrLotResult.lots)} Lot • ${StockFormatter.integer(capitalOrLotResult.shares)} lembar saham",
                        metrics = listOf(
                            HeroMiniMetric("Nilai Saham", StockFormatter.rupiahCompact(capitalOrLotResult.grossValue)),
                            HeroMiniMetric(
                                "Fee (${StockFormatter.decimal(settings.buyFeePercent)}%)",
                                StockFormatter.rupiah(capitalOrLotResult.brokerFee),
                                highlightColor = financeColors.heroGold
                            )
                        ),
                        onCopy = { onCopySummary(summaryText) },
                        onSave = {
                            onSaveHistory(
                                "Dana per Lot",
                                "${StockFormatter.rupiah(capitalOrLotResult.totalRequired)} (${StockFormatter.integer(capitalOrLotResult.lots)} Lot)",
                                summaryText
                            )
                        }
                    )
                }
            }

            SectionCard(title = "Parameter Perhitungan") {
                if (state.mode == LotMode.FROM_SHARES) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !state.isSell,
                            onClick = { onIsSellChange(false) },
                            label = { Text("Transaksi Beli") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lot_dir_buy_chip")
                        )
                        FilterChip(
                            selected = state.isSell,
                            onClick = { onIsSellChange(true) },
                            label = { Text("Transaksi Jual") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lot_dir_sell_chip")
                        )
                    }

                    StockInputField(
                        label = "Jumlah Saham yang Ingin Di${actionLabel.lowercase()}",
                        value = state.sharesInput,
                        onValueChange = onSharesChange,
                        suffix = "Lembar",
                        supportingText = "Standar BEI: 1 Lot = 100 lembar saham",
                        testTag = "lot_shares_input"
                    )
                    QuickChipsRow(
                        items = sharesPresets,
                        selectedValue = state.sharesInput,
                        onSelect = onSharesChange,
                        testTagPrefix = "lot_shares_preset"
                    )
                } else if (state.mode == LotMode.FROM_CAPITAL) {
                    StockInputField(
                        label = "Modal Tersedia",
                        value = state.capitalInput,
                        onValueChange = onCapitalChange,
                        prefix = "Rp",
                        testTag = "lot_capital_input"
                    )
                    QuickChipsRow(
                        items = capitalPresets,
                        selectedValue = state.capitalInput,
                        onSelect = onCapitalChange,
                        testTagPrefix = "lot_cap_preset"
                    )
                } else {
                    StockInputField(
                        label = "Jumlah Lot",
                        value = state.lotsInput,
                        onValueChange = onLotsChange,
                        suffix = "Lot",
                        supportingText = "${StockFormatter.integer(lots * 100L)} lembar saham",
                        testTag = "lot_count_input"
                    )
                    QuickChipsRow(
                        items = lotPresets,
                        selectedValue = state.lotsInput,
                        onSelect = onLotsChange,
                        testTagPrefix = "lot_qty_preset"
                    )
                }

                StockInputField(
                    label = if (state.mode == LotMode.FROM_SHARES) "Harga Saham per Lembar (Opsional untuk Nilai)" else "Harga Saham per Lembar",
                    value = state.priceInput,
                    onValueChange = onPriceChange,
                    prefix = "Rp",
                    supportingText = if (price > 0) "Harga per 1 Lot = ${StockFormatter.rupiah(price * 100)}" else "1 Lot = 100 lembar saham",
                    testTag = "lot_price_input"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.mode == LotMode.FROM_SHARES && state.isSell) "Sertakan Fee Jual Sekuritas" else "Sertakan Fee Beli Sekuritas",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tarif aktif: ${StockFormatter.decimal(if (state.mode == LotMode.FROM_SHARES) activeFeePercent else settings.buyFeePercent)}% (ubah di Pengaturan)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.includeFee,
                        onCheckedChange = onIncludeFeeChange,
                        modifier = Modifier.testTag("lot_include_fee_switch")
                    )
                }
            }

            SectionCard(title = "Rincian Konversi & Transaksi") {
                if (state.mode == LotMode.FROM_SHARES) {
                    LedgerRow("Jumlah Lembar Dimasukkan", "${StockFormatter.integer(sharesResult.inputShares)} lembar")
                    LedgerRow("Konversi Eksak (÷ 100)", "${StockFormatter.decimal(sharesResult.exactLots)} Lot", emphasize = true, valueColor = MaterialTheme.colorScheme.primary)
                    LedgerRow("Lot Penuh (Pasar Reguler)", "${StockFormatter.integer(sharesResult.fullLots)} Lot (${StockFormatter.integer(sharesResult.fullLots * 100L)} lbr)")
                    if (sharesResult.oddLotShares > 0L) {
                        LedgerRow(
                            "Sisa Ganjil (Odd Lot / Negosiasi)",
                            "${sharesResult.oddLotShares} lembar",
                            valueColor = financeColors.dividend
                        )
                        LedgerRow(
                            "Jika Dibulatkan ke Atas",
                            "${StockFormatter.integer(sharesResult.ceilLots)} Lot (${StockFormatter.integer(sharesResult.ceilLots * 100L)} lbr)"
                        )
                    }
                    if (price > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        LedgerRow("Nilai Transaksi Bruto", StockFormatter.rupiah(sharesResult.grossExactSharesValue))
                        LedgerRow(
                            "Fee $actionLabel (${if (state.includeFee) StockFormatter.decimal(activeFeePercent) else "0"}%)",
                            StockFormatter.rupiah(sharesResult.brokerFee),
                            valueColor = if (state.isSell) financeColors.loss else MaterialTheme.colorScheme.onSurface
                        )
                        LedgerRow(
                            label = if (state.isSell) "Estimasi Dana Diterima" else "Estimasi Total Pembayaran",
                            value = StockFormatter.rupiah(sharesResult.netTransactionValue),
                            valueColor = if (state.isSell) financeColors.profit else MaterialTheme.colorScheme.primary,
                            emphasize = true
                        )
                    }
                } else {
                    LedgerRow("Jumlah Lembar", "${StockFormatter.integer(capitalOrLotResult.shares)} lembar")
                    LedgerRow("Nilai Transaksi Bruto", StockFormatter.rupiah(capitalOrLotResult.grossValue))
                    LedgerRow(
                        label = "Biaya Broker Beli (${if (state.includeFee) StockFormatter.decimal(settings.buyFeePercent) else "0"}%)",
                        value = StockFormatter.rupiah(capitalOrLotResult.brokerFee)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    LedgerRow(
                        label = "Total Dana Terpakai",
                        value = StockFormatter.rupiah(capitalOrLotResult.totalRequired),
                        valueColor = MaterialTheme.colorScheme.primary,
                        emphasize = true
                    )
                    if (state.mode == LotMode.FROM_CAPITAL) {
                        LedgerRow(
                            label = "Sisa Dana (Cash RDN)",
                            value = StockFormatter.rupiah(capitalOrLotResult.remainingCash),
                            valueColor = financeColors.dividend
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val remainRatio = (1f - capitalOrLotResult.usedRatio - capitalOrLotResult.feeRatio).coerceAtLeast(0f)
                        AllocationStackedBar(
                            segments = listOf(
                                BarSegment("Saham", capitalOrLotResult.usedRatio, financeColors.profit),
                                BarSegment("Fee", capitalOrLotResult.feeRatio, financeColors.loss),
                                BarSegment("Sisa", remainRatio, financeColors.dividend)
                            )
                        )
                    }
                }
            }

            ResetActionRow(
                infoText = stringResource(R.string.lot_info_rule),
                onReset = onReset,
                resetTestTag = "lot_reset_button"
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
