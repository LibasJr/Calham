package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.StockCalculators
import com.example.domain.StockCalculators.AraArbMode
import com.example.domain.StockCalculators.CompoundYearPoint
import com.example.domain.StockFormatter
import com.example.ui.components.AllocationStackedBar
import com.example.ui.components.BarSegment
import com.example.ui.components.HeroMiniMetric
import com.example.ui.components.HeroResultCard
import com.example.ui.components.LedgerRow
import com.example.ui.components.ModeToggleBar
import com.example.ui.components.QuickChipsRow
import com.example.ui.components.SectionCard
import com.example.ui.components.StockInputField
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.NumericSmallStyle
import com.example.viewmodel.AraArbUiState
import com.example.viewmodel.CompoundUiState
import com.example.viewmodel.MoreTool
import com.example.viewmodel.RiskRewardUiState
import com.example.viewmodel.ValuationUiState
import kotlin.math.roundToInt

@Composable
fun MoreToolsScreen(
    activeTool: MoreTool?,
    araArbState: AraArbUiState,
    compoundState: CompoundUiState,
    riskRewardState: RiskRewardUiState,
    valuationState: ValuationUiState,
    onOpenTool: (MoreTool) -> Unit,
    onOpenTradingCost: () -> Unit,
    onCloseTool: () -> Unit,
    onAraPriceChange: (String) -> Unit,
    onAraModeChange: (AraArbMode) -> Unit,
    onCompoundInitialChange: (String) -> Unit,
    onCompoundMonthlyChange: (String) -> Unit,
    onCompoundReturnChange: (String) -> Unit,
    onCompoundYearsChange: (Int) -> Unit,
    onRrPortfolioChange: (String) -> Unit,
    onRrRiskChange: (String) -> Unit,
    onRrEntryChange: (String) -> Unit,
    onRrStopLossChange: (String) -> Unit,
    onRrTakeProfitChange: (String) -> Unit,
    onValPriceChange: (String) -> Unit,
    onValEpsChange: (String) -> Unit,
    onValBvpsChange: (String) -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (category: String, headline: String, details: String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeTool != null) {
        BackHandler(onBack = onCloseTool)
    }

    when (activeTool) {
        null -> MoreToolsHub(
            onOpenTradingCost = onOpenTradingCost,
            onOpenTool = onOpenTool,
            modifier = modifier
        )

        MoreTool.ARA_ARB -> AraArbToolScreen(
            state = araArbState,
            onPriceChange = onAraPriceChange,
            onModeChange = onAraModeChange,
            onCopySummary = onCopySummary,
            onSaveHistory = onSaveHistory,
            modifier = modifier
        )

        MoreTool.COMPOUND -> CompoundToolScreen(
            state = compoundState,
            onInitialChange = onCompoundInitialChange,
            onMonthlyChange = onCompoundMonthlyChange,
            onReturnChange = onCompoundReturnChange,
            onYearsChange = onCompoundYearsChange,
            onCopySummary = onCopySummary,
            onSaveHistory = onSaveHistory,
            modifier = modifier
        )

        MoreTool.RISK_REWARD -> RiskRewardToolScreen(
            state = riskRewardState,
            onPortfolioChange = onRrPortfolioChange,
            onRiskChange = onRrRiskChange,
            onEntryChange = onRrEntryChange,
            onStopLossChange = onRrStopLossChange,
            onTakeProfitChange = onRrTakeProfitChange,
            onCopySummary = onCopySummary,
            onSaveHistory = onSaveHistory,
            modifier = modifier
        )

        MoreTool.VALUATION -> ValuationToolScreen(
            state = valuationState,
            onPriceChange = onValPriceChange,
            onEpsChange = onValEpsChange,
            onBvpsChange = onValBvpsChange,
            onCopySummary = onCopySummary,
            onSaveHistory = onSaveHistory,
            modifier = modifier
        )
    }
}

@Composable
private fun MoreToolsHub(
    onOpenTradingCost: () -> Unit,
    onOpenTool: (MoreTool) -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Alat Lengkap Investor & Trader BEI",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )

            ToolHubCard(
                title = stringResource(R.string.tool_cost_title),
                description = stringResource(R.string.tool_cost_desc),
                icon = Icons.Rounded.ReceiptLong,
                accentColor = financeColors.dividend,
                containerColor = financeColors.dividendContainer,
                testTag = "hub_tool_cost",
                onClick = onOpenTradingCost
            )

            ToolHubCard(
                title = stringResource(R.string.tool_ara_arb_title),
                description = stringResource(R.string.tool_ara_arb_desc),
                icon = Icons.Rounded.Bolt,
                accentColor = financeColors.profit,
                containerColor = financeColors.profitContainer,
                testTag = "hub_tool_ara_arb",
                onClick = { onOpenTool(MoreTool.ARA_ARB) }
            )

            ToolHubCard(
                title = stringResource(R.string.tool_compound_title),
                description = stringResource(R.string.tool_compound_desc),
                icon = Icons.Rounded.Savings,
                accentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                testTag = "hub_tool_compound",
                onClick = { onOpenTool(MoreTool.COMPOUND) }
            )

            ToolHubCard(
                title = stringResource(R.string.tool_risk_reward_title),
                description = stringResource(R.string.tool_risk_reward_desc),
                icon = Icons.Rounded.Shield,
                accentColor = financeColors.loss,
                containerColor = financeColors.lossContainer,
                testTag = "hub_tool_risk_reward",
                onClick = { onOpenTool(MoreTool.RISK_REWARD) }
            )

            ToolHubCard(
                title = stringResource(R.string.tool_valuation_title),
                description = stringResource(R.string.tool_valuation_desc),
                icon = Icons.Rounded.Assessment,
                accentColor = MaterialTheme.colorScheme.tertiary,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                testTag = "hub_tool_valuation",
                onClick = { onOpenTool(MoreTool.VALUATION) }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ToolHubCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun AraArbToolScreen(
    state: AraArbUiState,
    onPriceChange: (String) -> Unit,
    onModeChange: (AraArbMode) -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val refPrice = StockFormatter.parseWholeNumber(state.referencePriceInput)
    val result = remember(refPrice, state.mode) {
        StockCalculators.calculateAraArb(refPrice, state.mode, days = 5)
    }

    val summaryText = remember(result) {
        "ARA/ARB Harga Acuan ${StockFormatter.rupiah(result.referencePrice.toDouble())}: ARA ${StockFormatter.rupiah(result.araPrice.toDouble())} (${StockFormatter.percent(result.araChangePercent, true)}) | ARB ${StockFormatter.rupiah(result.arbPrice.toDouble())} (${StockFormatter.percent(result.arbChangePercent)}). Fraksi: Rp ${result.tickSize}."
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
                firstLabel = "Simetris BEI",
                secondLabel = "Asimetris (ARB 15%)",
                isFirstSelected = state.mode == AraArbMode.SYMMETRIC,
                onSelectFirst = { onModeChange(AraArbMode.SYMMETRIC) },
                onSelectSecond = { onModeChange(AraArbMode.ASYMMETRIC) },
                firstTestTag = "ara_mode_sym",
                secondTestTag = "ara_mode_asym"
            )

            HeroResultCard(
                badgeText = "AUTO REJECTION • FRAKSI Rp ${result.tickSize}",
                mainLabel = "Batas Atas (ARA) Hari Ini",
                mainValue = StockFormatter.rupiah(result.araPrice.toDouble()),
                mainValueColor = financeColors.heroAccent,
                subtitle = "Batas Bawah (ARB): ${StockFormatter.rupiah(result.arbPrice.toDouble())} (${StockFormatter.percent(result.arbChangePercent)})",
                metrics = listOf(
                    HeroMiniMetric("Aturan ARA", "+${result.araPercentRule}%", financeColors.heroAccent),
                    HeroMiniMetric("Aturan ARB", "-${result.arbPercentRule}%", financeColors.loss),
                    HeroMiniMetric("Tick BEI", "Rp ${result.tickSize}", financeColors.heroGold)
                ),
                onCopy = { onCopySummary(summaryText) },
                onSave = {
                    onSaveHistory(
                        "ARA / ARB",
                        "ARA ${StockFormatter.rupiah(result.araPrice.toDouble())} / ARB ${StockFormatter.rupiah(result.arbPrice.toDouble())}",
                        summaryText
                    )
                }
            )

            SectionCard(title = "Harga Acuan (Penutupan Sebelumnya)") {
                StockInputField(
                    label = "Harga Penutupan / Acuan",
                    value = state.referencePriceInput,
                    onValueChange = onPriceChange,
                    prefix = "Rp",
                    supportingText = "Aturan BEI: Rp 50–200 (35%), Rp 200–5.000 (25%), >Rp 5.000 (20%)",
                    testTag = "ara_price_input"
                )
            }

            if (result.projectionDays.isNotEmpty()) {
                SectionCard(title = "Simulasi ARA & ARB Beruntun (5 Hari)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hari", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.6f))
                        Text("Harga ARA", style = MaterialTheme.typography.labelMedium, color = financeColors.profit, modifier = Modifier.weight(1.2f))
                        Text("Harga ARB", style = MaterialTheme.typography.labelMedium, color = financeColors.loss, modifier = Modifier.weight(1.2f))
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    result.projectionDays.forEach { step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "H+${step.day}",
                                style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(0.6f)
                            )
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text(
                                    text = StockFormatter.rupiah(step.araPrice.toDouble()),
                                    style = NumericSmallStyle.copy(fontWeight = FontWeight.SemiBold),
                                    color = financeColors.profit
                                )
                                Text(
                                    text = StockFormatter.percent(step.araCumulativePercent, showSign = true),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = financeColors.profit.copy(alpha = 0.8f)
                                )
                            }
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text(
                                    text = StockFormatter.rupiah(step.arbPrice.toDouble()),
                                    style = NumericSmallStyle.copy(fontWeight = FontWeight.SemiBold),
                                    color = financeColors.loss
                                )
                                Text(
                                    text = StockFormatter.percent(step.arbCumulativePercent),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = financeColors.loss.copy(alpha = 0.8f)
                                )
                            }
                        }
                        if (step.day < result.projectionDays.size) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CompoundToolScreen(
    state: CompoundUiState,
    onInitialChange: (String) -> Unit,
    onMonthlyChange: (String) -> Unit,
    onReturnChange: (String) -> Unit,
    onYearsChange: (Int) -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val initial = StockFormatter.parseNumber(state.initialCapitalInput)
    val monthly = StockFormatter.parseNumber(state.monthlyContributionInput)
    val annualReturn = StockFormatter.parseNumber(state.annualReturnInput)

    val result = remember(initial, monthly, annualReturn, state.years) {
        StockCalculators.calculateCompounding(initial, monthly, annualReturn, state.years)
    }

    val summaryText = remember(result, state.years, annualReturn) {
        "Nabung Saham ${state.years} Tahun (Return ${StockFormatter.decimal(annualReturn)}%/thn): Estimasi Akhir ${StockFormatter.rupiah(result.finalValue)} | Total Pokok ${StockFormatter.rupiah(result.totalContributed)} | Keuntungan Majemuk ${StockFormatter.rupiah(result.totalGain)}."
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
            HeroResultCard(
                badgeText = "PROYEKSI ${state.years} TAHUN (DCA)",
                mainLabel = "Estimasi Nilai Portofolio Akhir",
                mainValue = StockFormatter.rupiahCompact(result.finalValue),
                mainValueColor = financeColors.heroAccent,
                subtitle = "Nilai penuh: ${StockFormatter.rupiah(result.finalValue)}",
                metrics = listOf(
                    HeroMiniMetric("Total Pokok", StockFormatter.rupiahCompact(result.totalContributed)),
                    HeroMiniMetric("Bunga Majemuk", StockFormatter.rupiahCompact(result.totalGain), financeColors.heroGold),
                    HeroMiniMetric("Pertumbuhan", StockFormatter.percent(result.gainPercent, true), financeColors.heroAccent)
                ),
                onCopy = { onCopySummary(summaryText) },
                onSave = {
                    onSaveHistory(
                        "Nabung Saham",
                        "${StockFormatter.rupiahCompact(result.finalValue)} (${state.years} thn @ ${StockFormatter.decimal(annualReturn)}%)",
                        summaryText
                    )
                }
            )

            SectionCard(title = "Grafik Pertumbuhan Portofolio") {
                CompoundGrowthChart(
                    points = result.yearlyPoints,
                    principalColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                    gainColor = financeColors.dividend
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ChartLegendDot("Pokok Disetor", MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                    ChartLegendDot("Keuntungan Majemuk", financeColors.dividend)
                }
            }

            SectionCard(title = "Rencana Investasi Rutin") {
                StockInputField(
                    label = "Modal Awal",
                    value = state.initialCapitalInput,
                    onValueChange = onInitialChange,
                    prefix = "Rp",
                    testTag = "compound_initial_input"
                )
                StockInputField(
                    label = "Nabung Rutin per Bulan",
                    value = state.monthlyContributionInput,
                    onValueChange = onMonthlyChange,
                    prefix = "Rp",
                    testTag = "compound_monthly_input"
                )
                StockInputField(
                    label = "Estimasi Return per Tahun (CAGR)",
                    value = state.annualReturnInput,
                    onValueChange = onReturnChange,
                    suffix = "% / thn",
                    isDecimal = true,
                    testTag = "compound_return_input"
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Jangka Waktu Investasi", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${state.years} Tahun",
                            style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = state.years.toFloat(),
                        onValueChange = { onYearsChange(it.roundToInt()) },
                        valueRange = 1f..30f,
                        steps = 28,
                        modifier = Modifier.testTag("compound_years_slider")
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CompoundGrowthChart(
    points: List<CompoundYearPoint>,
    principalColor: Color,
    gainColor: Color
) {
    val maxVal = remember(points) { points.maxOfOrNull { it.totalValue }?.coerceAtLeast(1.0) ?: 1.0 }
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .padding(top = 6.dp)
    ) {
        if (points.isEmpty()) return@Canvas
        val h = size.height
        val w = size.width

        // Horizontal reference lines
        for (i in 0..3) {
            val y = h * (i / 3f)
            drawLine(
                color = gridColor.copy(alpha = 0.6f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val count = points.size
        val gap = (w * 0.18f / count.coerceAtLeast(1)).coerceIn(2.dp.toPx(), 10.dp.toPx())
        val barWidth = ((w - gap * (count + 1)) / count).coerceAtLeast(4.dp.toPx())
        val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

        points.forEachIndexed { idx, pt ->
            val left = gap + idx * (barWidth + gap)
            val totalHeight = ((pt.totalValue / maxVal).toFloat() * h).coerceIn(2f, h)
            val principalHeight = ((pt.totalContributed / maxVal).toFloat() * h).coerceIn(0f, totalHeight)

            // Draw total bar (gold gain on top)
            drawRoundRect(
                color = gainColor,
                topLeft = Offset(left, h - totalHeight),
                size = Size(barWidth, totalHeight),
                cornerRadius = corner
            )
            // Draw principal base on bottom
            drawRoundRect(
                color = principalColor,
                topLeft = Offset(left, h - principalHeight),
                size = Size(barWidth, principalHeight),
                cornerRadius = corner
            )
        }
    }
}

@Composable
private fun ChartLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RiskRewardToolScreen(
    state: RiskRewardUiState,
    onPortfolioChange: (String) -> Unit,
    onRiskChange: (String) -> Unit,
    onEntryChange: (String) -> Unit,
    onStopLossChange: (String) -> Unit,
    onTakeProfitChange: (String) -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val portfolio = StockFormatter.parseNumber(state.portfolioCapitalInput)
    val riskPct = StockFormatter.parseNumber(state.riskPercentInput)
    val entry = StockFormatter.parseNumber(state.entryPriceInput)
    val sl = StockFormatter.parseNumber(state.stopLossInput)
    val tp = StockFormatter.parseNumber(state.takeProfitInput)

    val result = remember(portfolio, riskPct, entry, sl, tp) {
        StockCalculators.calculateRiskReward(portfolio, riskPct, entry, sl, tp)
    }

    val riskPresets = remember { listOf("1%" to "1", "2%" to "2", "3%" to "3", "5%" to "5") }

    val summaryText = remember(result) {
        if (result.isValid) {
            "Position Sizing: Maks ${StockFormatter.integer(result.recommendedLots)} Lot (${StockFormatter.rupiah(result.positionValue)}). R:R = 1 : ${StockFormatter.decimal(result.riskRewardRatio, true)} | Potensi Profit ${StockFormatter.rupiah(result.potentialProfit)} vs Risiko ${StockFormatter.rupiah(result.potentialLoss)}."
        } else "Setup Risk/Reward belum valid."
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
            HeroResultCard(
                badgeText = "MONEY MANAGEMENT • POSITION SIZING",
                mainLabel = "Rekomendasi Maksimal Pembelian",
                mainValue = if (result.isValid) "${StockFormatter.integer(result.recommendedLots)} Lot" else "-",
                mainValueColor = financeColors.heroAccent,
                subtitle = if (result.isValid) {
                    "Alokasi ${StockFormatter.percent(result.portfolioAllocationPercent)} portofolio (${StockFormatter.rupiah(result.positionValue)})"
                } else {
                    "Masukkan Entry, Stop Loss (< Entry), & Take Profit (> Entry)"
                },
                metrics = listOf(
                    HeroMiniMetric(
                        "Risk : Reward",
                        if (result.isValid) "1 : ${StockFormatter.decimal(result.riskRewardRatio, true)}" else "-",
                        financeColors.heroGold
                    ),
                    HeroMiniMetric("Risiko Maks", if (result.isValid) StockFormatter.rupiahCompact(result.potentialLoss) else "-", financeColors.loss),
                    HeroMiniMetric("Potensi Cuan", if (result.isValid) StockFormatter.rupiahCompact(result.potentialProfit) else "-", financeColors.heroAccent)
                ),
                onCopy = if (result.isValid) ({ onCopySummary(summaryText) }) else null,
                onSave = if (result.isValid) ({
                    onSaveHistory(
                        "Risk / Reward",
                        "Maks ${StockFormatter.integer(result.recommendedLots)} Lot (R:R 1:${StockFormatter.decimal(result.riskRewardRatio, true)})",
                        summaryText
                    )
                }) else null
            )

            if (result.errorMessage != null) {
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
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = financeColors.loss, modifier = Modifier.size(20.dp))
                        Text(result.errorMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }

            SectionCard(title = "Parameter Trading Plan") {
                StockInputField(
                    label = "Total Modal Portofolio",
                    value = state.portfolioCapitalInput,
                    onValueChange = onPortfolioChange,
                    prefix = "Rp",
                    testTag = "rr_portfolio_input"
                )
                StockInputField(
                    label = "Batas Risiko per Trade (%)",
                    value = state.riskPercentInput,
                    onValueChange = onRiskChange,
                    suffix = "%",
                    isDecimal = true,
                    testTag = "rr_risk_input"
                )
                QuickChipsRow(
                    items = riskPresets,
                    selectedValue = state.riskPercentInput,
                    onSelect = onRiskChange,
                    testTagPrefix = "rr_risk_preset"
                )
                StockInputField(
                    label = "Harga Entry (Beli)",
                    value = state.entryPriceInput,
                    onValueChange = onEntryChange,
                    prefix = "Rp",
                    testTag = "rr_entry_input"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StockInputField(
                        label = "Stop Loss (SL)",
                        value = state.stopLossInput,
                        onValueChange = onStopLossChange,
                        prefix = "Rp",
                        testTag = "rr_sl_input",
                        modifier = Modifier.weight(1f)
                    )
                    StockInputField(
                        label = "Take Profit (TP)",
                        value = state.takeProfitInput,
                        onValueChange = onTakeProfitChange,
                        prefix = "Rp",
                        testTag = "rr_tp_input",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (result.isValid) {
                SectionCard(title = "Rasio Risiko vs Potensi Profit") {
                    val totalSpan = result.riskPerShare + result.rewardPerShare
                    val riskShare = if (totalSpan > 0) (result.riskPerShare / totalSpan).toFloat() else 0.5f
                    val rewardShare = (1f - riskShare).coerceAtLeast(0f)
                    AllocationStackedBar(
                        segments = listOf(
                            BarSegment("Risiko (-${StockFormatter.rupiah(result.riskPerShare)}/lbr)", riskShare, financeColors.loss),
                            BarSegment("Reward (+${StockFormatter.rupiah(result.rewardPerShare)}/lbr)", rewardShare, financeColors.profit)
                        )
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    LedgerRow("Batas Risiko Modal (${StockFormatter.decimal(riskPct)}%)", StockFormatter.rupiah(result.maxRiskRupiah))
                    LedgerRow("Estimasi Kerugian di SL", "-${StockFormatter.rupiah(result.potentialLoss)}", valueColor = financeColors.loss)
                    LedgerRow("Estimasi Profit di TP", "+${StockFormatter.rupiah(result.potentialProfit)}", valueColor = financeColors.profit, emphasize = true)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ValuationToolScreen(
    state: ValuationUiState,
    onPriceChange: (String) -> Unit,
    onEpsChange: (String) -> Unit,
    onBvpsChange: (String) -> Unit,
    onCopySummary: (String) -> Unit,
    onSaveHistory: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val price = StockFormatter.parseNumber(state.stockPriceInput)
    val eps = StockFormatter.parseNumber(state.epsInput)
    val bvps = StockFormatter.parseNumber(state.bvpsInput)

    val result = remember(price, eps, bvps) {
        StockCalculators.calculateValuation(price, eps, bvps)
    }

    val isUndervalued = (result.marginOfSafetyPercent ?: -1.0) >= 0.0
    val summaryText = remember(result, price) {
        "Valuasi Saham @ ${StockFormatter.rupiah(price)}: PER ${result.per?.let { StockFormatter.decimal(it, true) } ?: "-"}x, PBV ${result.pbv?.let { StockFormatter.decimal(it, true) } ?: "-"}x, Harga Wajar Graham ${result.grahamFairValue?.let { StockFormatter.rupiah(it) } ?: "-"} (MOS ${result.marginOfSafetyPercent?.let { StockFormatter.percent(it, true) } ?: "-"})."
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
            HeroResultCard(
                badgeText = result.statusLabel.uppercase(),
                mainLabel = "Harga Wajar (Graham Number)",
                mainValue = result.grahamFairValue?.let { StockFormatter.rupiah(it) } ?: "-",
                mainValueColor = if (isUndervalued) financeColors.heroAccent else financeColors.heroGold,
                subtitle = "Margin of Safety: ${result.marginOfSafetyPercent?.let { StockFormatter.percent(it, true) } ?: "-"}",
                metrics = listOf(
                    HeroMiniMetric("PER", result.per?.let { "${StockFormatter.decimal(it, true)}x" } ?: "-"),
                    HeroMiniMetric("PBV", result.pbv?.let { "${StockFormatter.decimal(it, true)}x" } ?: "-"),
                    HeroMiniMetric(
                        "ROE Implied",
                        result.impliedRoePercent?.let { StockFormatter.percent(it) } ?: "-",
                        financeColors.heroGold
                    )
                ),
                onCopy = { onCopySummary(summaryText) },
                onSave = {
                    onSaveHistory(
                        "Valuasi Saham",
                        "Wajar ${result.grahamFairValue?.let { StockFormatter.rupiah(it) } ?: "-"} (PER ${result.per?.let { StockFormatter.decimal(it, true) } ?: "-"}x)",
                        summaryText
                    )
                }
            )

            SectionCard(title = "Data Fundamental Emiten") {
                StockInputField(
                    label = "Harga Saham Saat Ini",
                    value = state.stockPriceInput,
                    onValueChange = onPriceChange,
                    prefix = "Rp",
                    testTag = "val_price_input"
                )
                StockInputField(
                    label = "EPS (Laba Bersih per Saham / Tahun)",
                    value = state.epsInput,
                    onValueChange = onEpsChange,
                    prefix = "Rp",
                    isDecimal = true,
                    testTag = "val_eps_input"
                )
                StockInputField(
                    label = "BVPS (Nilai Buku per Saham)",
                    value = state.bvpsInput,
                    onValueChange = onBvpsChange,
                    prefix = "Rp",
                    isDecimal = true,
                    testTag = "val_bvps_input"
                )
            }

            SectionCard(title = "Ringkasan Rasio Fundamental") {
                LedgerRow("Price to Earnings Ratio (PER)", result.per?.let { "${StockFormatter.decimal(it, true)}x" } ?: "-")
                LedgerRow("Price to Book Value (PBV)", result.pbv?.let { "${StockFormatter.decimal(it, true)}x" } ?: "-")
                LedgerRow("Earning Yield (EPS ÷ Harga)", result.earningYieldPercent?.let { StockFormatter.percent(it) } ?: "-")
                LedgerRow("Implied ROE (EPS ÷ BVPS)", result.impliedRoePercent?.let { StockFormatter.percent(it) } ?: "-")
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LedgerRow(
                    "Harga Wajar √(22,5 × EPS × BVPS)",
                    result.grahamFairValue?.let { StockFormatter.rupiah(it) } ?: "-",
                    valueColor = MaterialTheme.colorScheme.primary,
                    emphasize = true
                )
                LedgerRow(
                    "Margin of Safety (MOS)",
                    result.marginOfSafetyPercent?.let { StockFormatter.percent(it, true) } ?: "-",
                    valueColor = if (isUndervalued) financeColors.profit else financeColors.loss,
                    emphasize = true
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
