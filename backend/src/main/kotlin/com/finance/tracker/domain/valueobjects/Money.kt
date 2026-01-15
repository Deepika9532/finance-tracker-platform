package com.finance.tracker.domain.valueobjects

import jakarta.persistence.Embeddable
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.*

/**
 * Value object representing a monetary amount with currency.
 * Immutable and ensures precision in financial calculations.
 */
@Embeddable
data class Money(
    val amount: BigDecimal,
    val currency: Currency
) : Comparable<Money> {
    
    init {
        require(amount.scale() <= 2) { "Money amount cannot have more than 2 decimal places" }
    }
    
    constructor(amount: Double, currency: Currency = Currency.getInstance("USD")) : this(
        BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP),
        currency
    )
    
    constructor(amount: Double, currencyCode: String) : this(
        BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP),
        Currency.getInstance(currencyCode)
    )
    
    constructor(amount: String, currency: Currency = Currency.getInstance("USD")) : this(
        BigDecimal(amount).setScale(2, RoundingMode.HALF_UP),
        currency
    )
    
    // Convenient properties
    val isZero: Boolean
        get() = amount.compareTo(BigDecimal.ZERO) == 0
    
    val isPositive: Boolean
        get() = amount > BigDecimal.ZERO
    
    val isNegative: Boolean
        get() = amount < BigDecimal.ZERO
    
    val absoluteValue: Money
        get() = Money(amount.abs(), currency)
    
    // Arithmetic operations
    operator fun plus(other: Money): Money {
        requireSameCurrency(other)
        return Money(amount.add(other.amount), currency)
    }
    
    operator fun minus(other: Money): Money {
        requireSameCurrency(other)
        return Money(amount.subtract(other.amount), currency)
    }
    
    operator fun times(multiplier: Int): Money {
        return Money(amount.multiply(BigDecimal(multiplier)), currency)
    }
    
    operator fun times(multiplier: Double): Money {
        return Money(amount.multiply(BigDecimal.valueOf(multiplier)), currency)
    }
    
    operator fun times(multiplier: BigDecimal): Money {
        return Money(amount.multiply(multiplier), currency)
    }
    
    operator fun div(divisor: Int): Money {
        require(divisor != 0) { "Cannot divide by zero" }
        return Money(amount.divide(BigDecimal(divisor), 2, RoundingMode.HALF_UP), currency)
    }
    
    operator fun div(divisor: Double): Money {
        require(divisor != 0.0) { "Cannot divide by zero" }
        return Money(amount.divide(BigDecimal.valueOf(divisor), 2, RoundingMode.HALF_UP), currency)
    }
    
    operator fun unaryMinus(): Money {
        return Money(amount.negate(), currency)
    }
    
    // Comparison operations
    override fun compareTo(other: Money): Int {
        requireSameCurrency(other)
        return amount.compareTo(other.amount)
    }
    
    operator fun compareTo(value: Double): Int {
        return amount.compareTo(BigDecimal.valueOf(value))
    }
    
    // Utility methods
    fun negate(): Money {
        return Money(amount.negate(), currency)
    }
    
    fun abs(): Money {
        return absoluteValue
    }
    
    fun toDouble(): Double {
        return amount.toDouble()
    }
    
    fun allocate(ratios: List<Int>): List<Money> {
        require(ratios.isNotEmpty()) { "Ratios list cannot be empty" }
        require(ratios.all { it > 0 }) { "All ratios must be positive" }
        
        val totalRatio = ratios.sum()
        val results = mutableListOf<Money>()
        var remainder = amount
        
        ratios.forEachIndexed { index, ratio ->
            if (index == ratios.lastIndex) {
                // Assign remaining amount to last allocation to handle rounding
                results.add(Money(remainder, currency))
            } else {
                val share = amount
                    .multiply(BigDecimal(ratio))
                    .divide(BigDecimal(totalRatio), 2, RoundingMode.DOWN)
                results.add(Money(share, currency))
                remainder = remainder.subtract(share)
            }
        }
        
        return results
    }
    
    fun split(parts: Int): List<Money> {
        require(parts > 0) { "Parts must be positive" }
        
        val shareAmount = amount.divide(BigDecimal(parts), 2, RoundingMode.DOWN)
        val shares = MutableList(parts) { Money(shareAmount, currency) }
        
        // Distribute remainder to first share
        val remainder = amount.subtract(shareAmount.multiply(BigDecimal(parts)))
        if (remainder > BigDecimal.ZERO) {
            shares[0] = Money(shareAmount.add(remainder), currency)
        }
        
        return shares
    }
    
    fun percentage(percent: Double): Money {
        require(percent >= 0) { "Percentage must be non-negative" }
        val percentDecimal = BigDecimal.valueOf(percent).divide(BigDecimal(100), 4, RoundingMode.HALF_UP)
        return Money(amount.multiply(percentDecimal), currency)
    }
    
    fun percentage(percent: Int): Money {
        return percentage(percent.toDouble())
    }
    
    // Formatting methods
    fun format(locale: Locale = Locale.getDefault()): String {
        val formatter = NumberFormat.getCurrencyInstance(locale)
        formatter.currency = currency
        return formatter.format(amount)
    }
    
    fun formatWithoutSymbol(): String {
        return String.format("%.2f", amount)
    }
    
    fun formatWithSymbol(): String {
        return "${currency.symbol}${formatWithoutSymbol()}"
    }
    
    // Validation
    private fun requireSameCurrency(other: Money) {
        require(currency == other.currency) {
            "Cannot operate on different currencies: ${currency.currencyCode} and ${other.currency.currencyCode}"
        }
    }
    
    override fun toString(): String {
        return formatWithSymbol()
    }
    
    companion object {
        @JvmStatic
        fun zero(currency: Currency = Currency.getInstance("USD")): Money {
            return Money(BigDecimal.ZERO, currency)
        }
        
        @JvmStatic
        fun zero(currencyCode: String): Money {
            return Money(BigDecimal.ZERO, Currency.getInstance(currencyCode))
        }
        
        @JvmStatic
        fun of(amount: Double, currencyCode: String = "USD"): Money {
            return Money(amount, currencyCode)
        }
        
        @JvmStatic
        fun of(amount: BigDecimal, currency: Currency): Money {
            return Money(amount, currency)
        }
        
        @JvmStatic
        fun of(amount: String, currencyCode: String = "USD"): Money {
            return Money(amount, Currency.getInstance(currencyCode))
        }
        
        @JvmStatic
        fun sum(monies: List<Money>): Money {
            require(monies.isNotEmpty()) { "Cannot sum empty list of Money" }
            return monies.reduce { acc, money -> acc + money }
        }
        
        @JvmStatic
        fun min(first: Money, second: Money): Money {
            first.requireSameCurrency(second)
            return if (first <= second) first else second
        }
        
        @JvmStatic
        fun max(first: Money, second: Money): Money {
            first.requireSameCurrency(second)
            return if (first >= second) first else second
        }
    }
}

/**
 * Extension functions for convenient Money creation
 */
fun Double.toMoney(currencyCode: String = "USD"): Money {
    return Money.of(this, currencyCode)
}

fun Int.toMoney(currencyCode: String = "USD"): Money {
    return Money.of(this.toDouble(), currencyCode)
}

fun BigDecimal.toMoney(currency: Currency): Money {
    return Money.of(this, currency)
}

/**
 * Common currency constants
 */
object Currencies {
    val USD = Currency.getInstance("USD")
    val EUR = Currency.getInstance("EUR")
    val GBP = Currency.getInstance("GBP")
    val JPY = Currency.getInstance("JPY")
    val CAD = Currency.getInstance("CAD")
    val AUD = Currency.getInstance("AUD")
    val CHF = Currency.getInstance("CHF")
    val CNY = Currency.getInstance("CNY")
    val INR = Currency.getInstance("INR")
}