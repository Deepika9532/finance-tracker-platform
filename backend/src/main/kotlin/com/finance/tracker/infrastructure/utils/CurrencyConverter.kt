package utils

import java.math.BigDecimal
import java.math.RoundingMode

object CurrencyConverter {

    /**
     * rates example:
     * mapOf("USD" to 1.0, "INR" to 83.0, "EUR" to 0.92)
     */
    fun convert(
        amount: BigDecimal,
        fromCurrency: String,
        toCurrency: String,
        rates: Map<String, Double>,
        scale: Int = 2
    ): BigDecimal {
        require(rates.containsKey(fromCurrency)) { "Missing rate for $fromCurrency" }
        require(rates.containsKey(toCurrency)) { "Missing rate for $toCurrency" }

        val baseAmount = amount.divide(
            BigDecimal.valueOf(rates[fromCurrency]!!),
            scale + 2,
            RoundingMode.HALF_UP
        )

        return baseAmount.multiply(BigDecimal.valueOf(rates[toCurrency]!!))
            .setScale(scale, RoundingMode.HALF_UP)
    }
}