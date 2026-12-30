package com.example.pennywise.util

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.NumberFormat
import java.util.Locale

data class CurrencyOption(
    val code: String,
    val symbol: String,
    val name: String,
    val locale: Locale
)

object CurrencyUtils {
    private const val PREFS_NAME = "pennywise_prefs"
    private const val KEY_CURRENCY = "selected_currency"

    val supportedCurrencies = listOf(
        CurrencyOption("INR", "₹", "Indian Rupee", Locale("en", "IN")),
        CurrencyOption("USD", "$", "US Dollar", Locale.US),
        CurrencyOption("EUR", "€", "Euro", Locale.GERMANY),
        CurrencyOption("GBP", "£", "British Pound", Locale.UK),
        CurrencyOption("JPY", "¥", "Japanese Yen", Locale.JAPAN),
        CurrencyOption("AUD", "A$", "Australian Dollar", Locale("en", "AU")),
        CurrencyOption("CAD", "C$", "Canadian Dollar", Locale.CANADA)
    )

    private var prefs: SharedPreferences? = null

    var currentCurrency by mutableStateOf(supportedCurrencies.first())
        private set

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedCode = prefs?.getString(KEY_CURRENCY, "INR") ?: "INR"
        currentCurrency = supportedCurrencies.find { it.code == savedCode } ?: supportedCurrencies.first()
    }

    fun setCurrency(option: CurrencyOption) {
        currentCurrency = option
        prefs?.edit()?.putString(KEY_CURRENCY, option.code)?.apply()
    }

    fun format(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(currentCurrency.locale).apply {
            minimumFractionDigits = if (currentCurrency.code == "JPY") 0 else 2
            maximumFractionDigits = if (currentCurrency.code == "JPY") 0 else 2
        }
        return "${currentCurrency.symbol}${formatter.format(amount)}"
    }
}