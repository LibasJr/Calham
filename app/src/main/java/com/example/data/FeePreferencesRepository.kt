package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "saham_calc_prefs")

data class BrokerFeePreset(
    val id: String,
    val name: String,
    val buyFeePercent: Double,
    val sellFeePercent: Double
)

val DefaultBrokerPresets = listOf(
    BrokerFeePreset("standard", "Standar BEI (0,15% / 0,25%)", 0.15, 0.25),
    BrokerFeePreset("discount", "Diskon Online (0,10% / 0,20%)", 0.10, 0.20),
    BrokerFeePreset("retail_low", "Kompetitif (0,12% / 0,22%)", 0.12, 0.22),
    BrokerFeePreset("full", "Full Service (0,25% / 0,35%)", 0.25, 0.35)
)

data class UserSettings(
    val buyFeePercent: Double = 0.15,
    val sellFeePercent: Double = 0.25,
    val defaultDividendTaxPercent: Double = 10.0,
    val themePreference: ThemePreference = ThemePreference.SYSTEM
)

class FeePreferencesRepository(private val context: Context) {

    private object Keys {
        val BUY_FEE = doublePreferencesKey("buy_fee_percent")
        val SELL_FEE = doublePreferencesKey("sell_fee_percent")
        val DIV_TAX = doublePreferencesKey("default_div_tax_percent")
        val THEME = stringPreferencesKey("theme_preference")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME] ?: ThemePreference.SYSTEM.name
        val theme = runCatching { ThemePreference.valueOf(themeName) }
            .getOrDefault(ThemePreference.SYSTEM)
        UserSettings(
            buyFeePercent = prefs[Keys.BUY_FEE] ?: 0.15,
            sellFeePercent = prefs[Keys.SELL_FEE] ?: 0.25,
            defaultDividendTaxPercent = prefs[Keys.DIV_TAX] ?: 10.0,
            themePreference = theme
        )
    }

    suspend fun updateFees(buyFee: Double, sellFee: Double, divTax: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BUY_FEE] = buyFee.coerceIn(0.0, 5.0)
            prefs[Keys.SELL_FEE] = sellFee.coerceIn(0.0, 5.0)
            prefs[Keys.DIV_TAX] = divTax.coerceIn(0.0, 50.0)
        }
    }

    suspend fun updateTheme(theme: ThemePreference) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME] = theme.name
        }
    }
}
