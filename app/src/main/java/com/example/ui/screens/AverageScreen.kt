package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.StockCalculators
import com.example.domain.StockFormatter
import com.example.ui.components.HeroMiniMetric
import com.example.ui.components.HeroResultCard
import com.example.ui.components.LedgerRow
import com.example.ui.components.ModeToggleBar
import com.example.ui.components.ResetActionRow
import com.example.ui.components.SectionCard
import com.example.ui.components.StockInputField
import com.example.ui.theme.LocalFinanceColors
import com.example.viewmodel.AverageMode
import com.example.viewmodel.AverageUiState

@Composable
fun AverageScreen(
    state: AverageUiState,
    onModeChange: (AverageMode) -> Unit,
    onUpdateLayer: (id: Int, price: String?, lots: String?) -> Unit,
    onAddLayer: () -> Unit,
    onRemoveLayer: (Int) -> Unit,
    onTargetCurrentLotsChange: (String) -> Unit,
    onTargetCurrentAvgChange: (String) -> Unit,
    onTargetMarketPriceChange: (String) -> Unit,
    onTargetDesiredAvgChange: (String) -> Unit,
    onReset: () -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (category: String, headline: String, details: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current

    val layerPairs = remember(state.layers) {
        state.layers.map {
            StockFormatter.parseNumber(it.priceText) to StockFormatter.parseWholeNumber(it.lotsText)
        }
    }

    val layersResult = remember(layerPairs) {
        StockCalculators.calculateAverage(layerPairs)
    }

    val targetResult = remember(
        state.targetCurrentLots,
        state.targetCurrentAvg,
        state.targetMarketPrice,
        state.targetDesiredAvg
    ) {
        StockCalculators.calculateTargetAverage(
            currentLots = StockFormatter.parseWholeNumber(state.targetCurrentLots),
            currentAvgPrice = StockFormatter.parseNumber(state.targetCurrentAvg),
            marketPrice = StockFormatter.parseNumber(state.targetMarketPrice),
            desiredAvgPrice = StockFormatter.parseNumber(state.targetDesiredAvg)
        )
    }

    val summaryText = remember(state.mode, layersResult, targetResult) {
        if (state.mode == AverageMode.LAYERS) {
            "Harga Rata-rata Baru: ${StockFormatter.rupiah(layersResult.averagePrice)} (${StockFormatter.integer(layersResult.totalLots)} Lot, Total Modal ${StockFormatter.rupiah(layersResult.totalCapital)}). Perubahan vs awal: ${StockFormatter.percent(layersResult.changeFromFirstPercent, showSign = true)}."
        } else if (targetResult.isPossible) {
            "Target Avg ${StockFormatter.rupiah(targetResult.resultingAveragePrice)}: Perlu tambah ${StockFormatter.integer(targetResult.additionalLotsNeeded)} Lot (dana ${StockFormatter.rupiah(targetResult.additionalCapitalNeeded)}), total menjadi ${StockFormatter.integer(targetResult.resultingTotalLots)} Lot."
        } else {
            "Simulasi Target Average belum valid."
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
                firstLabel = stringResource(R.string.avg_mode_layers),
                secondLabel = stringResource(R.string.avg_mode_target),
                isFirstSelected = state.mode == AverageMode.LAYERS,
                onSelectFirst = { onModeChange(AverageMode.LAYERS) },
                onSelectSecond = { onModeChange(AverageMode.TARGET_AVG) },
                firstTestTag = "avg_mode_layers_tab",
                secondTestTag = "avg_mode_target_tab"
            )

            if (state.mode == AverageMode.LAYERS) {
                val isAvgDown = layersResult.changeFromFirstPercent <= 0.0
                HeroResultCard(
                    badgeText = if (isAvgDown) "AVERAGE DOWN" else "AVERAGE UP",
                    mainLabel = "Harga Rata-rata Baru",
                    mainValue = StockFormatter.rupiah(layersResult.averagePrice),
                    mainValueColor = financeColors.heroAccent,
                    subtitle = "Perubahan dari Beli #1: ${StockFormatter.percent(layersResult.changeFromFirstPercent, showSign = true)}",
                    metrics = listOf(
                        HeroMiniMetric("Total Lot", "${StockFormatter.integer(layersResult.totalLots)} Lot"),
                        HeroMiniMetric("Total Modal", StockFormatter.rupiahCompact(layersResult.totalCapital)),
                        HeroMiniMetric(
                            "Floating P/L",
                            StockFormatter.percent(layersResult.floatingPercent, showSign = true),
                            highlightColor = if (layersResult.floatingProfitLoss >= 0) financeColors.heroAccent else financeColors.loss
                        )
                    ),
                    onCopy = { onCopySummary(summaryText) },
                    onSave = {
                        onSaveHistory(
                            "Average Price",
                            "Avg ${StockFormatter.rupiah(layersResult.averagePrice)} (${StockFormatter.integer(layersResult.totalLots)} Lot)",
                            summaryText
                        )
                    }
                )

                SectionCard(
                    title = "Daftar Pembelian (${state.layers.size}/8)",
                    trailing = {
                        if (state.layers.size < 8) {
                            FilledTonalButton(
                                onClick = onAddLayer,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("avg_add_layer_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tambah")
                            }
                        }
                    }
                ) {
                    state.layers.forEachIndexed { idx, layer ->
                        if (idx > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = layer.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (state.layers.size > 2) {
                                    IconButton(
                                        onClick = { onRemoveLayer(layer.id) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("avg_remove_layer_${layer.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_layer),
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StockInputField(
                                    label = "Harga Beli",
                                    value = layer.priceText,
                                    onValueChange = { onUpdateLayer(layer.id, it, null) },
                                    prefix = "Rp",
                                    testTag = "avg_layer_price_${layer.id}",
                                    modifier = Modifier.weight(1.25f)
                                )
                                StockInputField(
                                    label = "Lot",
                                    value = layer.lotsText,
                                    onValueChange = { onUpdateLayer(layer.id, null, it) },
                                    suffix = "Lot",
                                    testTag = "avg_layer_lots_${layer.id}",
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                        }
                    }
                }

                SectionCard(title = "Ringkasan Portofolio Gabungan") {
                    LedgerRow("Total Kepemilikan", "${StockFormatter.integer(layersResult.totalLots)} Lot (${StockFormatter.integer(layersResult.totalShares)} lbr)")
                    LedgerRow("Total Modal Kumulatif", StockFormatter.rupiah(layersResult.totalCapital))
                    LedgerRow("Harga Rata-rata Baru", StockFormatter.rupiah(layersResult.averagePrice), emphasize = true, valueColor = MaterialTheme.colorScheme.primary)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    LedgerRow(
                        "Floating P/L di Harga Terakhir (${StockFormatter.rupiah(layersResult.latestPrice)})",
                        StockFormatter.rupiah(layersResult.floatingProfitLoss, showSign = true),
                        valueColor = if (layersResult.floatingProfitLoss >= 0) financeColors.profit else financeColors.loss
                    )
                }
            } else {
                HeroResultCard(
                    badgeText = "TARGET HARGA RATA-RATA",
                    mainLabel = "Tambahan Lot yang Dibutuhkan",
                    mainValue = if (targetResult.isPossible) "${StockFormatter.integer(targetResult.additionalLotsNeeded)} Lot" else "-",
                    mainValueColor = financeColors.heroGold,
                    subtitle = if (targetResult.isPossible) {
                        "Dana tambahan: ${StockFormatter.rupiah(targetResult.additionalCapitalNeeded)}"
                    } else {
                        "Sesuaikan target di antara harga pasar & avg awal"
                    },
                    metrics = listOf(
                        HeroMiniMetric("Total Lot Baru", if (targetResult.isPossible) "${StockFormatter.integer(targetResult.resultingTotalLots)} Lot" else "-"),
                        HeroMiniMetric(
                            "Avg Hasil Aktual",
                            if (targetResult.isPossible) StockFormatter.rupiah(targetResult.resultingAveragePrice) else "-",
                            highlightColor = financeColors.heroAccent
                        )
                    ),
                    onCopy = if (targetResult.isPossible) ({ onCopySummary(summaryText) }) else null,
                    onSave = if (targetResult.isPossible) ({
                        onSaveHistory(
                            "Target Average",
                            "Tambah ${StockFormatter.integer(targetResult.additionalLotsNeeded)} Lot -> Avg ${StockFormatter.rupiah(targetResult.resultingAveragePrice)}",
                            summaryText
                        )
                    }) else null
                )

                if (targetResult.errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = financeColors.lossContainer,
                        border = BorderStroke(1.dp, financeColors.loss.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = financeColors.loss,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = targetResult.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                SectionCard(title = "Posisi Saat Ini & Target") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StockInputField(
                            label = "Lot Saat Ini",
                            value = state.targetCurrentLots,
                            onValueChange = onTargetCurrentLotsChange,
                            suffix = "Lot",
                            testTag = "target_avg_current_lots",
                            modifier = Modifier.weight(1f)
                        )
                        StockInputField(
                            label = "Avg Saat Ini",
                            value = state.targetCurrentAvg,
                            onValueChange = onTargetCurrentAvgChange,
                            prefix = "Rp",
                            testTag = "target_avg_current_price",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StockInputField(
                            label = "Harga Pasar Kini",
                            value = state.targetMarketPrice,
                            onValueChange = onTargetMarketPriceChange,
                            prefix = "Rp",
                            testTag = "target_avg_market_price",
                            modifier = Modifier.weight(1f)
                        )
                        StockInputField(
                            label = "Target Harga Avg",
                            value = state.targetDesiredAvg,
                            onValueChange = onTargetDesiredAvgChange,
                            prefix = "Rp",
                            testTag = "target_avg_desired_price",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            ResetActionRow(
                infoText = "Rata-rata dihitung tertimbang (weighted average)",
                onReset = onReset,
                resetTestTag = "avg_reset_button"
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
