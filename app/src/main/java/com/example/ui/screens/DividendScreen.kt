package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.SHARES_PER_LOT
import com.example.domain.StockCalculators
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
import com.example.viewmodel.DividendMode
import com.example.viewmodel.DividendUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DividendScreen(
    state: DividendUiState,
    onModeChange: (DividendMode) -> Unit,
    onUnitAsSharesChange: (Boolean) -> Unit,
    onSharesChange: (String) -> Unit,
    onLotsChange: (String) -> Unit,
    onBuyPriceChange: (String) -> Unit,
    onDpsChange: (String) -> Unit,
    onTaxChange: (String) -> Unit,
    onPaymentDateChange: (Long) -> Unit,
    onTargetAnnualChange: (String) -> Unit,
    onTargetPriceChange: (String) -> Unit,
    onReset: () -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (category: String, headline: String, details: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val effectiveShares = if (state.inputAsShares) {
        StockFormatter.parseWholeNumber(state.sharesInput)
    } else {
        StockFormatter.parseWholeNumber(state.lotsInput) * SHARES_PER_LOT
    }
    val equivalentLots = effectiveShares.toDouble() / SHARES_PER_LOT.toDouble()
    val buyPrice = StockFormatter.parseNumber(state.buyPriceInput)
    val dps = StockFormatter.parseNumber(state.dpsInput)
    val tax = StockFormatter.parseNumber(state.taxInput)
    val targetAnnual = StockFormatter.parseNumber(state.targetAnnualInput)
    val targetPrice = StockFormatter.parseNumber(state.targetStockPriceInput)

    var showDatePicker by remember { mutableStateOf(false) }

    val formattedPaymentDate = remember(state.paymentDateMillis) {
        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
        fmt.format(Date(state.paymentDateMillis))
    }

    val daysUntilPayment = remember(state.paymentDateMillis) {
        val diffMs = state.paymentDateMillis - System.currentTimeMillis()
        val days = TimeUnit.MILLISECONDS.toDays(diffMs)
        when {
            days > 0 -> "$days hari lagi"
            days == 0L -> "Hari ini"
            else -> "${-days} hari lalu"
        }
    }

    val estimateResult = remember(effectiveShares, buyPrice, dps, tax) {
        StockCalculators.calculateDividendByShares(
            shares = effectiveShares,
            avgBuyPrice = buyPrice,
            dividendPerShare = dps,
            taxPercent = tax
        )
    }

    val targetResult = remember(targetAnnual, targetPrice, dps, tax) {
        StockCalculators.calculateTargetDividend(
            targetAnnualNetDividend = targetAnnual,
            stockPrice = targetPrice,
            dividendPerShare = dps,
            taxPercent = tax
        )
    }

    val taxPresets = remember {
        listOf(
            "PPh Final 10%" to "10",
            "Bebas Pajak 0%" to "0",
            "PPh 15%" to "15"
        )
    }

    val targetPresets = remember {
        listOf(
            "Rp 6 Jt/thn" to "6000000",
            "Rp 12 Jt/thn" to "12000000",
            "Rp 36 Jt/thn" to "36000000",
            "Rp 60 Jt/thn" to "60000000",
            "Rp 120 Jt/thn" to "120000000"
        )
    }

    val summaryText = remember(state.mode, estimateResult, targetResult, effectiveShares, dps, tax, formattedPaymentDate) {
        if (state.mode == DividendMode.ESTIMATE) {
            "Dividen Bersih: ${StockFormatter.rupiah(estimateResult.netDividend)} (${StockFormatter.integer(effectiveShares)} lbr / ${StockFormatter.decimal(equivalentLots)} Lot, DPS Rp ${StockFormatter.decimal(dps)}, Pajak ${StockFormatter.decimal(tax)}%). Yield Net: ${StockFormatter.percent(estimateResult.netYieldPercent)}. Tgl Bayar: $formattedPaymentDate."
        } else {
            "Target Dividen ${StockFormatter.rupiah(targetAnnual)}/thn (DPS Rp ${StockFormatter.decimal(dps)}): Butuh ${StockFormatter.integer(targetResult.requiredLots)} Lot dengan modal ${StockFormatter.rupiah(targetResult.requiredCapital)}."
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.paymentDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let(onPaymentDateChange)
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("div_date_confirm_button")
                ) {
                    Text(stringResource(R.string.label_apply))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.label_close))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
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
            ModeToggleBar(
                firstLabel = stringResource(R.string.div_mode_estimate),
                secondLabel = stringResource(R.string.div_mode_target),
                isFirstSelected = state.mode == DividendMode.ESTIMATE,
                onSelectFirst = { onModeChange(DividendMode.ESTIMATE) },
                onSelectSecond = { onModeChange(DividendMode.TARGET) },
                firstTestTag = "div_mode_estimate_tab",
                secondTestTag = "div_mode_target_tab"
            )

            if (state.mode == DividendMode.ESTIMATE) {
                HeroResultCard(
                    badgeText = "BAYAR $formattedPaymentDate ($daysUntilPayment)",
                    mainLabel = "Total Dividen Bersih Diterima",
                    mainValue = StockFormatter.rupiah(estimateResult.netDividend),
                    mainValueColor = financeColors.heroGold,
                    subtitle = "Bruto ${StockFormatter.rupiah(estimateResult.grossDividend)}  •  ${StockFormatter.rupiah(estimateResult.monthlyEquivalent)} / bln",
                    metrics = listOf(
                        HeroMiniMetric(
                            "Yield Netto",
                            StockFormatter.percent(estimateResult.netYieldPercent),
                            highlightColor = financeColors.heroAccent
                        ),
                        HeroMiniMetric(
                            "Yield Bruto",
                            StockFormatter.percent(estimateResult.grossYieldPercent)
                        ),
                        HeroMiniMetric(
                            "Balik Modal",
                            estimateResult.paybackYears?.let { "${StockFormatter.decimal(it, true)} thn" } ?: "-"
                        )
                    ),
                    onCopy = { onCopySummary(summaryText) },
                    onSave = {
                        onSaveHistory(
                            "Dividen",
                            "${StockFormatter.rupiah(estimateResult.netDividend)} ($formattedPaymentDate)",
                            summaryText
                        )
                    }
                )
            } else {
                HeroResultCard(
                    badgeText = "TARGET PASSIVE INCOME",
                    mainLabel = "Kebutuhan Saham",
                    mainValue = "${StockFormatter.integer(targetResult.requiredLots)} Lot",
                    mainValueColor = financeColors.heroAccent,
                    subtitle = "Estimasi Modal: ${StockFormatter.rupiah(targetResult.requiredCapital)}",
                    metrics = listOf(
                        HeroMiniMetric("Lembar", StockFormatter.integer(targetResult.requiredShares)),
                        HeroMiniMetric(
                            "Yield Net",
                            StockFormatter.percent(targetResult.netYieldPercent),
                            highlightColor = financeColors.heroGold
                        ),
                        HeroMiniMetric("Dividen/bln", StockFormatter.rupiahCompact(targetResult.actualAnnualNetDividend / 12.0))
                    ),
                    onCopy = { onCopySummary(summaryText) },
                    onSave = {
                        onSaveHistory(
                            "Target Dividen",
                            "Butuh ${StockFormatter.integer(targetResult.requiredLots)} Lot (${StockFormatter.rupiahCompact(targetResult.requiredCapital)})",
                            summaryText
                        )
                    }
                )
            }

            SectionCard(title = "Data Saham & Dividen") {
                if (state.mode == DividendMode.ESTIMATE) {
                    StockInputField(
                        label = "Harga Saham",
                        value = state.buyPriceInput,
                        onValueChange = onBuyPriceChange,
                        prefix = "Rp",
                        supportingText = "Digunakan untuk menghitung Dividend Yield & Nilai Portofolio",
                        testTag = "div_buy_price_input"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = state.inputAsShares,
                            onClick = { onUnitAsSharesChange(true) },
                            label = { Text("Input Lembar Saham") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("div_unit_shares_chip")
                        )
                        FilterChip(
                            selected = !state.inputAsShares,
                            onClick = { onUnitAsSharesChange(false) },
                            label = { Text("Input Lot") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("div_unit_lots_chip")
                        )
                    }

                    if (state.inputAsShares) {
                        StockInputField(
                            label = "Jumlah Saham",
                            value = state.sharesInput,
                            onValueChange = onSharesChange,
                            suffix = "Lembar",
                            supportingText = "Setara ${StockFormatter.decimal(equivalentLots)} Lot BEI",
                            testTag = "div_shares_input"
                        )
                    } else {
                        StockInputField(
                            label = "Jumlah Lot Dimiliki",
                            value = state.lotsInput,
                            onValueChange = onLotsChange,
                            suffix = "Lot",
                            supportingText = "${StockFormatter.integer(effectiveShares)} lembar saham",
                            testTag = "div_lots_input"
                        )
                    }

                    // Tanggal Pembayaran Dividen Picker
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { showDatePicker = true }
                            .testTag("div_payment_date_picker")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tanggal Pembayaran Dividen",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$formattedPaymentDate ($daysUntilPayment)",
                                    style = NumericSmallStyle.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = stringResource(R.string.cd_pick_date),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else {
                    StockInputField(
                        label = "Target Dividen Bersih per Tahun",
                        value = state.targetAnnualInput,
                        onValueChange = onTargetAnnualChange,
                        prefix = "Rp",
                        supportingText = if (targetAnnual > 0) "Setara ${StockFormatter.rupiah(targetAnnual / 12.0)} / bulan" else null,
                        testTag = "div_target_annual_input"
                    )
                    QuickChipsRow(
                        items = targetPresets,
                        selectedValue = state.targetAnnualInput,
                        onSelect = onTargetAnnualChange,
                        testTagPrefix = "div_target_preset"
                    )
                    StockInputField(
                        label = "Harga Saham Saat Ini",
                        value = state.targetStockPriceInput,
                        onValueChange = onTargetPriceChange,
                        prefix = "Rp",
                        testTag = "div_target_price_input"
                    )
                }

                StockInputField(
                    label = "Dividen per Saham (DPS)",
                    value = state.dpsInput,
                    onValueChange = onDpsChange,
                    prefix = "Rp",
                    suffix = "/saham",
                    isDecimal = true,
                    testTag = "div_dps_input"
                )

                StockInputField(
                    label = "Pajak Dividen (%)",
                    value = state.taxInput,
                    onValueChange = onTaxChange,
                    suffix = "%",
                    supportingText = "Pilih 0% bila dividen direinvestasikan sesuai PMK bebas pajak",
                    isDecimal = true,
                    testTag = "div_tax_input"
                )

                QuickChipsRow(
                    items = taxPresets,
                    selectedValue = state.taxInput,
                    onSelect = onTaxChange,
                    testTagPrefix = "div_tax_preset"
                )
            }

            SectionCard(title = "Rincian Perhitungan Dividen") {
                if (state.mode == DividendMode.ESTIMATE) {
                    LedgerRow("Tanggal Pembayaran", formattedPaymentDate, valueColor = MaterialTheme.colorScheme.primary)
                    LedgerRow("Jumlah Kepemilikan", "${StockFormatter.integer(effectiveShares)} lbr (${StockFormatter.decimal(equivalentLots)} Lot)")
                    LedgerRow("Nilai Investasi (Modal)", StockFormatter.rupiah(estimateResult.investmentValue))
                    LedgerRow("Dividen Kotor (Bruto)", StockFormatter.rupiah(estimateResult.grossDividend))
                    LedgerRow(
                        label = "Potongan Pajak (${StockFormatter.decimal(tax)}%)",
                        value = "-${StockFormatter.rupiah(estimateResult.taxAmount)}",
                        valueColor = financeColors.loss
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    LedgerRow(
                        label = "Total Dividen Bersih Diterima",
                        value = StockFormatter.rupiah(estimateResult.netDividend),
                        valueColor = financeColors.profit,
                        emphasize = true
                    )
                    LedgerRow(
                        label = "Estimasi per Bulan",
                        value = StockFormatter.rupiah(estimateResult.monthlyEquivalent)
                    )
                    if (estimateResult.grossDividend > 0) {
                        val netRatio = (estimateResult.netDividend / estimateResult.grossDividend).toFloat()
                        val taxRatio = (estimateResult.taxAmount / estimateResult.grossDividend).toFloat()
                        Spacer(modifier = Modifier.height(4.dp))
                        AllocationStackedBar(
                            segments = listOf(
                                BarSegment("Bersih (${StockFormatter.decimal(100.0 - tax)}%)", netRatio, financeColors.profit),
                                BarSegment("Pajak (${StockFormatter.decimal(tax)}%)", taxRatio, financeColors.loss)
                            )
                        )
                    }
                } else {
                    LedgerRow("Dividen Bersih / Saham", "Rp ${StockFormatter.decimal(targetResult.netDividendPerShare, true)}")
                    LedgerRow("Kebutuhan Lot (Dibulatkan ke atas)", "${StockFormatter.integer(targetResult.requiredLots)} Lot")
                    LedgerRow("Total Lembar Saham", "${StockFormatter.integer(targetResult.requiredShares)} lbr")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    LedgerRow(
                        label = "Total Modal Dibutuhkan",
                        value = StockFormatter.rupiah(targetResult.requiredCapital),
                        valueColor = MaterialTheme.colorScheme.primary,
                        emphasize = true
                    )
                    LedgerRow(
                        label = "Dividen Aktual / Tahun",
                        value = StockFormatter.rupiah(targetResult.actualAnnualNetDividend),
                        valueColor = financeColors.profit
                    )
                }
            }

            ResetActionRow(
                infoText = "Yield dihitung dari Harga Saham & DPS",
                onReset = onReset,
                resetTestTag = "div_reset_button"
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
