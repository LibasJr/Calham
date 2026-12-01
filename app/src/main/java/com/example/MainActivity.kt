package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.AverageScreen
import com.example.ui.screens.DividendScreen
import com.example.ui.screens.LotScreen
import com.example.ui.screens.MoreToolsScreen
import com.example.ui.screens.ProfitScreen
import com.example.ui.theme.SahamCalcTheme
import com.example.viewmodel.MainTab
import com.example.viewmodel.MoreTool
import com.example.viewmodel.SahamCalcViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SahamCalcViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            SahamCalcTheme(themePreference = settings.themePreference) {
                SahamCalcApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NavDestinations = listOf(
    NavDestination(MainTab.LOT, R.string.nav_lot, Icons.Filled.Calculate, Icons.Outlined.Calculate, "nav_lot"),
    NavDestination(MainTab.DIVIDEND, R.string.nav_dividend, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_dividend"),
    NavDestination(MainTab.PROFIT, R.string.nav_profit, Icons.Filled.TrendingUp, Icons.Outlined.TrendingUp, "nav_profit"),
    NavDestination(MainTab.AVERAGE, R.string.nav_average, Icons.Filled.Layers, Icons.Outlined.Layers, "nav_average"),
    NavDestination(MainTab.MORE, R.string.nav_more, Icons.Filled.GridView, Icons.Outlined.GridView, "nav_more")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SahamCalcApp(viewModel: SahamCalcViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val activeMoreTool by viewModel.activeMoreTool.collectAsStateWithLifecycle()
    val lotState by viewModel.lotState.collectAsStateWithLifecycle()
    val dividendState by viewModel.dividendState.collectAsStateWithLifecycle()
    val profitState by viewModel.profitState.collectAsStateWithLifecycle()
    val averageState by viewModel.averageState.collectAsStateWithLifecycle()
    val araArbState by viewModel.araArbState.collectAsStateWithLifecycle()
    val compoundState by viewModel.compoundState.collectAsStateWithLifecycle()
    val riskRewardState by viewModel.riskRewardState.collectAsStateWithLifecycle()
    val valuationState by viewModel.valuationState.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    var showSettings by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    val copiedMsg = stringResource(R.string.msg_copied)
    val savedMsg = stringResource(R.string.msg_saved_history)

    val copyToClipboard: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("SahamCalc", text))
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(copiedMsg)
        }
    }

    val saveToHistory: (String, String, String) -> Unit = { cat, headline, details ->
        viewModel.addToHistory(cat, headline, details)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(savedMsg)
        }
    }

    val topBarTitle = when {
        activeTab == MainTab.MORE && activeMoreTool != null -> when (activeMoreTool) {
            MoreTool.ARA_ARB -> stringResource(R.string.tool_ara_arb_title)
            MoreTool.COMPOUND -> stringResource(R.string.tool_compound_title)
            MoreTool.RISK_REWARD -> stringResource(R.string.tool_risk_reward_title)
            MoreTool.VALUATION -> stringResource(R.string.tool_valuation_title)
            null -> stringResource(R.string.more_title)
        }
        activeTab == MainTab.LOT -> stringResource(R.string.lot_title)
        activeTab == MainTab.DIVIDEND -> stringResource(R.string.div_title)
        activeTab == MainTab.PROFIT -> stringResource(R.string.profit_title)
        activeTab == MainTab.AVERAGE -> stringResource(R.string.avg_title)
        else -> stringResource(R.string.more_title)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    navigationIcon = {
                        if (activeTab == MainTab.MORE && activeMoreTool != null) {
                            IconButton(
                                onClick = viewModel::closeMoreTool,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("top_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = topBarTitle,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${stringResource(R.string.app_name)} • ${stringResource(R.string.app_subtitle)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showHistory = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_history_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (history.isNotEmpty()) {
                                        Badge { Text("${history.size}") }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = stringResource(R.string.cd_history)
                                )
                            }
                        }
                        IconButton(
                            onClick = { showSettings = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.cd_settings)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        NavDestinations.forEach { dest ->
                            val selected = activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavDestinations.forEach { dest ->
                            val selected = activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(targetState = activeTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            MainTab.LOT -> LotScreen(
                                state = lotState,
                                settings = settings,
                                onModeChange = viewModel::setLotMode,
                                onSharesChange = viewModel::setLotShares,
                                onCapitalChange = viewModel::setLotCapital,
                                onPriceChange = viewModel::setLotPrice,
                                onLotsChange = viewModel::setLotCount,
                                onIsSellChange = viewModel::setLotIsSell,
                                onIncludeFeeChange = viewModel::setLotIncludeFee,
                                onReset = viewModel::resetLot,
                                onCopySummary = copyToClipboard,
                                onSaveHistory = saveToHistory
                            )

                            MainTab.DIVIDEND -> DividendScreen(
                                state = dividendState,
                                onModeChange = viewModel::setDividendMode,
                                onUnitAsSharesChange = viewModel::setDividendUnitIsShares,
                                onSharesChange = viewModel::setDividendShares,
                                onLotsChange = viewModel::setDividendLots,
                                onBuyPriceChange = viewModel::setDividendBuyPrice,
                                onDpsChange = viewModel::setDividendDps,
                                onTaxChange = viewModel::setDividendTax,
                                onPaymentDateChange = viewModel::setDividendPaymentDate,
                                onTargetAnnualChange = viewModel::setDividendTargetAnnual,
                                onTargetPriceChange = viewModel::setDividendTargetPrice,
                                onReset = viewModel::resetDividend,
                                onCopySummary = copyToClipboard,
                                onSaveHistory = saveToHistory
                            )

                            MainTab.PROFIT -> ProfitScreen(
                                state = profitState,
                                settings = settings,
                                onModeChange = viewModel::setProfitMode,
                                onBuyPriceChange = viewModel::setProfitBuyPrice,
                                onSellPriceChange = viewModel::setProfitSellPrice,
                                onLotsChange = viewModel::setProfitLots,
                                onIncludeFeesChange = viewModel::setProfitIncludeFees,
                                onCostDirectionChange = viewModel::setCostDirection,
                                onCostPriceChange = viewModel::setCostPrice,
                                onCostLotsChange = viewModel::setCostLots,
                                onCostBuyBrokerChange = viewModel::setCostBuyBroker,
                                onCostSellBrokerChange = viewModel::setCostSellBroker,
                                onCostTaxChange = viewModel::setCostTax,
                                onCostLevyChange = viewModel::setCostLevy,
                                onCostOtherFixedChange = viewModel::setCostOtherFixed,
                                onReset = viewModel::resetProfit,
                                onCopySummary = copyToClipboard,
                                onSaveHistory = saveToHistory
                            )

                            MainTab.AVERAGE -> AverageScreen(
                                state = averageState,
                                onModeChange = viewModel::setAverageMode,
                                onUpdateLayer = viewModel::updateAverageLayer,
                                onAddLayer = viewModel::addAverageLayer,
                                onRemoveLayer = viewModel::removeAverageLayer,
                                onTargetCurrentLotsChange = viewModel::setTargetAvgCurrentLots,
                                onTargetCurrentAvgChange = viewModel::setTargetAvgCurrentPrice,
                                onTargetMarketPriceChange = viewModel::setTargetAvgMarketPrice,
                                onTargetDesiredAvgChange = viewModel::setTargetAvgDesired,
                                onReset = viewModel::resetAverage,
                                onCopySummary = copyToClipboard,
                                onSaveHistory = saveToHistory
                            )

                            MainTab.MORE -> MoreToolsScreen(
                                activeTool = activeMoreTool,
                                araArbState = araArbState,
                                compoundState = compoundState,
                                riskRewardState = riskRewardState,
                                valuationState = valuationState,
                                onOpenTool = viewModel::openMoreTool,
                                onOpenTradingCost = viewModel::openTradingCostAnalyzer,
                                onCloseTool = viewModel::closeMoreTool,
                                onAraPriceChange = viewModel::setAraRefPrice,
                                onAraModeChange = viewModel::setAraMode,
                                onCompoundInitialChange = viewModel::setCompoundInitial,
                                onCompoundMonthlyChange = viewModel::setCompoundMonthly,
                                onCompoundReturnChange = viewModel::setCompoundReturn,
                                onCompoundYearsChange = viewModel::setCompoundYears,
                                onRrPortfolioChange = viewModel::setRrPortfolio,
                                onRrRiskChange = viewModel::setRrRiskPercent,
                                onRrEntryChange = viewModel::setRrEntry,
                                onRrStopLossChange = viewModel::setRrStopLoss,
                                onRrTakeProfitChange = viewModel::setRrTakeProfit,
                                onValPriceChange = viewModel::setValPrice,
                                onValEpsChange = viewModel::setValEps,
                                onValBvpsChange = viewModel::setValBvps,
                                onCopySummary = copyToClipboard,
                                onSaveHistory = saveToHistory
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettings) {
        SettingsBottomSheet(
            settings = settings,
            onDismiss = { showSettings = false },
            onSaveFees = viewModel::saveSettings,
            onSelectTheme = viewModel::updateTheme
        )
    }

    if (showHistory) {
        HistoryBottomSheet(
            entries = history,
            onDismiss = { showHistory = false },
            onCopyEntry = { copyToClipboard(it.details) },
            onDeleteEntry = viewModel::removeHistoryItem,
            onClearAll = viewModel::clearHistory
        )
    }
}
