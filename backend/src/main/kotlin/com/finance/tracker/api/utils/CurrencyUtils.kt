// src/main/kotlin/com/finance/tracker/api/utils/CurrencyUtils.kt
package com.finance.tracker.api.utils

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.*
import kotlin.math.abs

/**
 * Utility class for currency operations and formatting
 */
object CurrencyUtils {

    // Supported currencies with their symbols and formatting rules
    private val CURRENCY_DATA = mapOf(
        "USD" to CurrencyData("\$", "US Dollar", 2),
        "EUR" to CurrencyData("€", "Euro", 2),
        "GBP" to CurrencyData("£", "British Pound", 2),
        "JPY" to CurrencyData("¥", "Japanese Yen", 0),
        "CAD" to CurrencyData("C\$", "Canadian Dollar", 2),
        "AUD" to CurrencyData("A\$", "Australian Dollar", 2),
        "CHF" to CurrencyData("CHF", "Swiss Franc", 2),
        "CNY" to CurrencyData("¥", "Chinese Yuan", 2),
        "INR" to CurrencyData("₹", "Indian Rupee", 2),
        "KRW" to CurrencyData("₩", "South Korean Won", 0),
        "BRL" to CurrencyData("R\$", "Brazilian Real", 2),
        "RUB" to CurrencyData("₽", "Russian Ruble", 2),
        "MXN" to CurrencyData("MX\$", "Mexican Peso", 2),
        "SGD" to CurrencyData("S\$", "Singapore Dollar", 2),
        "HKD" to CurrencyData("HK\$", "Hong Kong Dollar", 2),
        "NZD" to CurrencyData("NZ\$", "New Zealand Dollar", 2),
        "SEK" to CurrencyData("kr", "Swedish Krona", 2),
        "NOK" to CurrencyData("kr", "Norwegian Krone", 2),
        "DKK" to CurrencyData("kr", "Danish Krone", 2),
        "ZAR" to CurrencyData("R", "South African Rand", 2),
        "TRY" to CurrencyData("₺", "Turkish Lira", 2),
        "PLN" to CurrencyData("zł", "Polish Zloty", 2),
        "THB" to CurrencyData("฿", "Thai Baht", 2),
        "IDR" to CurrencyData("Rp", "Indonesian Rupiah", 0),
        "MYR" to CurrencyData("RM", "Malaysian Ringgit", 2),
        "PHP" to CurrencyData("₱", "Philippine Peso", 2),
        "CZK" to CurrencyData("Kč", "Czech Koruna", 2),
        "HUF" to CurrencyData("Ft", "Hungarian Forint", 0),
        "ILS" to CurrencyData("₪", "Israeli Shekel", 2),
        "CLP" to CurrencyData("\$", "Chilean Peso", 0),
        "PKR" to CurrencyData("₨", "Pakistani Rupee", 0),
        "AED" to CurrencyData("د.إ", "UAE Dirham", 2),
        "SAR" to CurrencyData("﷼", "Saudi Riyal", 2),
        "BTC" to CurrencyData("₿", "Bitcoin", 8),
        "ETH" to CurrencyData("Ξ", "Ethereum", 18)
    )

    private data class CurrencyData(
        val symbol: String,
        val name: String,
        val decimalPlaces: Int
    )

    /**
     * Format amount with currency symbol
     */
    fun format(amount: BigDecimal, currencyCode: String = "USD", includeSymbol: Boolean = true): String {
        val data = CURRENCY_DATA[currencyCode.uppercase()] ?: CurrencyData("", currencyCode, 2)
        val roundedAmount = amount.setScale(data.decimalPlaces, RoundingMode.HALF_UP)
        
        return if (includeSymbol) {
            "${data.symbol}${formatNumber(roundedAmount, data.decimalPlaces)}"
        } else {
            formatNumber(roundedAmount, data.decimalPlaces)
        }
    }

    /**
     * Format number with proper decimal places and grouping
     */
    private fun formatNumber(amount: BigDecimal, decimalPlaces: Int): String {
        val format = DecimalFormat().apply {
            minimumFractionDigits = decimalPlaces
            maximumFractionDigits = decimalPlaces
            isGroupingUsed = true
            groupingSize = 3
        }
        return format.format(amount)
    }

    /**
     * Parse currency string to BigDecimal
     */
    fun parse(currencyString: String, currencyCode: String = "USD"): BigDecimal? {
        return try {
            val cleanString = currencyString.replace(Regex("[^\\d.-]"), "")
            BigDecimal(cleanString)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Convert amount from one currency to another using exchange rate
     */
    fun convert(
        amount: BigDecimal,
        fromCurrency: String,
        toCurrency: String,
        exchangeRate: BigDecimal
    ): BigDecimal {
        return amount.multiply(exchangeRate).setScale(8, RoundingMode.HALF_UP)
    }

    /**
     * Calculate percentage of total
     */
    fun calculatePercentage(part: BigDecimal, total: BigDecimal): BigDecimal {
        return if (total.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            part.divide(total, 8, RoundingMode.HALF_UP)
                .multiply(BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP)
        }
    }

    /**
     * Calculate compound interest
     */
    fun calculateCompoundInterest(
        principal: BigDecimal,
        annualRate: BigDecimal,
        years: Int,
        compoundingPeriodsPerYear: Int = 1
    ): BigDecimal {
        val ratePerPeriod = annualRate.divide(
            BigDecimal(compoundingPeriodsPerYear * 100), 
            8, 
            RoundingMode.HALF_UP
        )
        val periods = compoundingPeriodsPerYear * years
        
        val factor = BigDecimal.ONE.add(ratePerPeriod).pow(periods)
        return principal.multiply(factor).setScale(2, RoundingMode.HALF_UP)
    }

    /**
     * Calculate simple interest
     */
    fun calculateSimpleInterest(
        principal: BigDecimal,
        annualRate: BigDecimal,
        years: Int
    ): BigDecimal {
        val interest = principal
            .multiply(annualRate)
            .multiply(BigDecimal(years))
            .divide(BigDecimal("100"), 8, RoundingMode.HALF_UP)
        
        return principal.add(interest).setScale(2, RoundingMode.HALF_UP)
    }

    /**
     * Calculate future value of annuity
     */
    fun calculateFutureValueAnnuity(
        payment: BigDecimal,
        annualRate: BigDecimal,
        years: Int,
        paymentsPerYear: Int = 12
    ): BigDecimal {
        val ratePerPeriod = annualRate.divide(
            BigDecimal(paymentsPerYear * 100), 
            8, 
            RoundingMode.HALF_UP
        )
        val periods = paymentsPerYear * years
        
        val factor = (BigDecimal.ONE.add(ratePerPeriod).pow(periods) - BigDecimal.ONE)
            .divide(ratePerPeriod, 8, RoundingMode.HALF_UP)
        
        return payment.multiply(factor).setScale(2, RoundingMode.HALF_UP)
    }

    /**
     * Calculate monthly payment for loan
     */
    fun calculateMonthlyPayment(
        principal: BigDecimal,
        annualRate: BigDecimal,
        years: Int
    ): BigDecimal {
        val monthlyRate = annualRate.divide(BigDecimal("1200"), 8, RoundingMode.HALF_UP)
        val months = years * 12
        
        val numerator = monthlyRate.multiply(
            BigDecimal.ONE.add(monthlyRate).pow(months)
        )
        val denominator = BigDecimal.ONE.add(monthlyRate).pow(months) - BigDecimal.ONE
        
        return principal.multiply(numerator.divide(denominator, 8, RoundingMode.HALF_UP))
            .setScale(2, RoundingMode.HALF_UP)
    }

    /**
     * Calculate net present value
     */
    fun calculateNPV(
        cashFlows: List<BigDecimal>,
        discountRate: BigDecimal
    ): BigDecimal {
        var npv = BigDecimal.ZERO
        val rate = BigDecimal.ONE.add(discountRate.divide(BigDecimal("100"), 8, RoundingMode.HALF_UP))
        
        cashFlows.forEachIndexed { period, cashFlow ->
            val discountFactor = rate.pow(period + 1)
            npv = npv.add(cashFlow.divide(discountFactor, 8, RoundingMode.HALF_UP))
        }
        
        return npv.setScale(2, RoundingMode.HALF_UP)
    }

    /**
     * Calculate internal rate of return (simplified)
     */
    fun calculateIRR(cashFlows: List<BigDecimal>, maxIterations: Int = 1000): BigDecimal? {
        var rate = BigDecimal("0.1") // Initial guess
        val tolerance = BigDecimal("0.00001")
        
        repeat(maxIterations) {
            var npv = BigDecimal.ZERO
            var dNpv = BigDecimal.ZERO
            val onePlusRate = BigDecimal.ONE.add(rate)
            
            cashFlows.forEachIndexed { period, cashFlow ->
                val discountFactor = onePlusRate.pow(period + 1)
                npv = npv.add(cashFlow.divide(discountFactor, 8, RoundingMode.HALF_UP))
                
                if (period > 0) {
                    dNpv = dNpv.add(
                        BigDecimal(period + 1)
                            .multiply(cashFlow)
                            .divide(discountFactor.multiply(onePlusRate), 8, RoundingMode.HALF_UP)
                    )
                }
            }
            
            if (npv.abs() < tolerance) {
                return rate.multiply(BigDecimal("100")).setScale(2, RoundingMode.HALF_UP)
            }
            
            if (dNpv.compareTo(BigDecimal.ZERO) == 0) {
                return null
            }
            
            rate = rate.subtract(npv.divide(dNpv, 8, RoundingMode.HALF_UP))
            
            // Prevent unrealistic rates
            if (rate.abs() > BigDecimal("10")) {
                return null
            }
        }
        
        return null
    }

    /**
     * Calculate return on investment
     */
    fun calculateROI(initialInvestment: BigDecimal, finalValue: BigDecimal): BigDecimal {
        val gain = finalValue.subtract(initialInvestment)
        return if (initialInvestment.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            gain.divide(initialInvestment, 8, RoundingMode.HALF_UP)
                .multiply(BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP)
        }
    }

    /**
     * Calculate inflation-adjusted return
     */
    fun calculateRealReturn(
        nominalReturn: BigDecimal,
        inflationRate: BigDecimal
    ): BigDecimal {
        val realRate = (BigDecimal.ONE.add(nominalReturn.divide(BigDecimal("100"), 8, RoundingMode.HALF_UP)))
            .divide(BigDecimal.ONE.add(inflationRate.divide(BigDecimal("100"), 8, RoundingMode.HALF_UP)), 8, RoundingMode.HALF_UP)
            .subtract(BigDecimal.ONE)
        
        return realRate.multiply(BigDecimal("100")).setScale(2, RoundingMode.HALF_UP)
    }

    /**
     * Calculate debt-to-income ratio
     */
    fun calculateDebtToIncomeRatio(
        monthlyDebtPayments: BigDecimal,
        monthlyGrossIncome: BigDecimal
    ): BigDecimal {
        return if (monthlyGrossIncome.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            monthlyDebtPayments.divide(monthlyGrossIncome, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP)
        }
    }

    /**
     * Calculate savings rate
     */
    fun calculateSavingsRate(
        income: BigDecimal,
        expenses: BigDecimal
    ): BigDecimal {
        val savings = income.subtract(expenses)
        return if (income.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            savings.divide(income, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP)
        }
    }

    /**
     * Calculate emergency fund months
     */
    fun calculateEmergencyFundMonths(
        emergencyFund: BigDecimal,
        monthlyExpenses: BigDecimal
    ): BigDecimal {
        return if (monthlyExpenses.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            emergencyFund.divide(monthlyExpenses, 1, RoundingMode.HALF_UP)
        }
    }

    /**
     * Format large numbers with suffixes (K, M, B)
     */
    fun formatWithSuffix(amount: BigDecimal, decimalPlaces: Int = 1): String {
        val absAmount = amount.abs()
        
        return when {
            absAmount >= BigDecimal("1000000000") -> {
                "${formatNumber(amount.divide(BigDecimal("1000000000")), decimalPlaces)}B"
            }
            absAmount >= BigDecimal("1000000") -> {
                "${formatNumber(amount.divide(BigDecimal("1000000")), decimalPlaces)}M"
            }
            absAmount >= BigDecimal("1000") -> {
                "${formatNumber(amount.divide(BigDecimal("1000")), decimalPlaces)}K"
            }
            else -> formatNumber(amount, 2)
        }
    }

    /**
     * Round to nearest currency unit (for cash transactions)
     */
    fun roundToNearestUnit(amount: BigDecimal, unit: BigDecimal = BigDecimal("0.01")): BigDecimal {
        val divided = amount.divide(unit, 0, RoundingMode.HALF_UP)
        return divided.multiply(unit).setScale(unit.scale(), RoundingMode.HALF_UP)
    }

    /**
     * Check if currency code is valid
     */
    fun isValidCurrencyCode(currencyCode: String): Boolean {
        return CURRENCY_DATA.containsKey(currencyCode.uppercase()) ||
               Currency.getAvailableCurrencies().any { it.currencyCode == currencyCode.uppercase() }
    }

    /**
     * Get currency symbol
     */
    fun getCurrencySymbol(currencyCode: String): String {
        return CURRENCY_DATA[currencyCode.uppercase()]?.symbol ?: currencyCode
    }

    /**
     * Get currency name
     */
    fun getCurrencyName(currencyCode: String): String {
        return CURRENCY_DATA[currencyCode.uppercase()]?.name ?: currencyCode
    }

    /**
     * Get decimal places for currency
     */
    fun getDecimalPlaces(currencyCode: String): Int {
        return CURRENCY_DATA[currencyCode.uppercase()]?.decimalPlaces ?: 2
    }

    /**
     * Calculate tax amount
     */
    fun calculateTax(amount: BigDecimal, taxRate: BigDecimal): BigDecimal {
        return amount.multiply(taxRate.divide(BigDecimal("100"), 8, RoundingMode.HALF_UP))
            .setScale(2, RoundingMode.HALF_UP)
    }

    /**
     * Calculate total with tax
     */
    fun calculateTotalWithTax(amount: BigDecimal, taxRate: BigDecimal): BigDecimal {
        val tax = calculateTax(amount, taxRate)
        return amount.add(tax).setScale(2, RoundingMode.HALF_UP)
    }

    /**
     * Split amount proportionally
     */
    fun splitProportionally(
        totalAmount: BigDecimal,
        percentages: List<BigDecimal>
    ): List<BigDecimal> {
        val totalPercentage = percentages.sumOf { it }
        if (totalPercentage.compareTo(BigDecimal("100")) != 0) {
            throw IllegalArgumentException("Percentages must sum to 100")
        }
        
        return percentages.map { percentage ->
            totalAmount.multiply(percentage.divide(BigDecimal("100"), 8, RoundingMode.HALF_UP))
                .setScale(2, RoundingMode.HALF_UP)
        }
    }

    /**
     * Calculate weighted average
     */
    fun calculateWeightedAverage(
        values: List<BigDecimal>,
        weights: List<BigDecimal>
    ): BigDecimal {
        if (values.size != weights.size) {
            throw IllegalArgumentException("Values and weights must have same size")
        }
        
        var weightedSum = BigDecimal.ZERO
        var weightSum = BigDecimal.ZERO
        
        values.forEachIndexed { index, value ->
            weightedSum = weightedSum.add(value.multiply(weights[index]))
            weightSum = weightSum.add(weights[index])
        }
        
        return if (weightSum.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            weightedSum.divide(weightSum, 8, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP)
        }
    }
}