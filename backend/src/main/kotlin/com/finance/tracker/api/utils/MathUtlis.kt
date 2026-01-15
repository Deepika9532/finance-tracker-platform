// src/main/kotlin/com/finance/tracker/api/utils/MathUtils.kt
package com.finance.tracker.api.utils

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.*

/**
 * Utility class for mathematical operations
 */
object MathUtils {

    /**
     * Calculate percentage
     */
    fun calculatePercentage(value: BigDecimal, total: BigDecimal): BigDecimal {
        return if (total.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.divide(total, 8, RoundingMode.HALF_UP)
                .multiply(BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP)
        }
    }
    
    /**
     * Calculate percentage change
     */
    fun calculatePercentageChange(oldValue: BigDecimal, newValue: BigDecimal): BigDecimal {
        return if (oldValue.compareTo(BigDecimal.ZERO) == 0) {
            if (newValue.compareTo(BigDecimal.ZERO) == 0) {
                BigDecimal.ZERO
            } else {
                BigDecimal("100")
            }
        } else {
            newValue.subtract(oldValue)
                .divide(oldValue, 8, RoundingMode.HALF_UP)
                .multiply(BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP)
        }
    }
    
    /**
     * Calculate average
     */
    fun calculateAverage(values: List<BigDecimal>): BigDecimal {
        return if (values.isEmpty()) {
            BigDecimal.ZERO
        } else {
            values.reduce { acc, value -> acc.add(value) }
                .divide(BigDecimal(values.size), 8, RoundingMode.HALF_UP)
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
        require(values.size == weights.size) { "Values and weights must have same size" }
        
        if (values.isEmpty()) {
            return BigDecimal.ZERO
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
    
    /**
     * Calculate median
     */
    fun calculateMedian(values: List<BigDecimal>): BigDecimal {
        if (values.isEmpty()) {
            return BigDecimal.ZERO
        }
        
        val sorted = values.sorted()
        val middle = sorted.size / 2
        
        return if (sorted.size % 2 == 0) {
            sorted[middle - 1].add(sorted[middle])
                .divide(BigDecimal("2"), 8, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP)
        } else {
            sorted[middle].setScale(2, RoundingMode.HALF_UP)
        }
    }
    
    /**
     * Calculate mode
     */
    fun calculateMode(values: List<BigDecimal>): List<BigDecimal> {
        if (values.isEmpty()) {
            return emptyList()
        }
        
        val frequencyMap = mutableMapOf<BigDecimal, Int>()
        values.forEach { value ->
            frequencyMap[value.setScale(2, RoundingMode.HALF_UP)] = 
                frequencyMap.getOrDefault(value, 0) + 1
        }
        
        val maxFrequency = frequencyMap.values.maxOrNull() ?: 0
        return frequencyMap.filter { it.value == maxFrequency }.keys.toList()
    }
    
    /**
     * Calculate standard deviation
     */
    fun calculateStandardDeviation(values: List<BigDecimal>): BigDecimal {
        if (values.size < 2) {
            return BigDecimal.ZERO
        }
        
        val mean = calculateAverage(values)
        val sumOfSquares = values.fold(BigDecimal.ZERO) { acc, value ->
            val diff = value.subtract(mean)
            acc.add(diff.multiply(diff))
        }
        
        val variance = sumOfSquares.divide(
            BigDecimal(values.size - 1), 
            8, 
            RoundingMode.HALF_UP
        )
        
        return sqrt(variance.toDouble()).toBigDecimal()
            .setScale(2, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate variance
     */
    fun calculateVariance(values: List<BigDecimal>): BigDecimal {
        if (values.size < 2) {
            return BigDecimal.ZERO
        }
        
        val mean = calculateAverage(values)
        val sumOfSquares = values.fold(BigDecimal.ZERO) { acc, value ->
            val diff = value.subtract(mean)
            acc.add(diff.multiply(diff))
        }
        
        return sumOfSquares.divide(
            BigDecimal(values.size - 1), 
            8, 
            RoundingMode.HALF_UP
        ).setScale(2, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate correlation coefficient
     */
    fun calculateCorrelation(
        xValues: List<BigDecimal>,
        yValues: List<BigDecimal>
    ): BigDecimal {
        require(xValues.size == yValues.size) { "X and Y values must have same size" }
        require(xValues.size >= 2) { "Need at least 2 data points" }
        
        val n = xValues.size.toBigDecimal()
        val sumX = xValues.reduce { acc, value -> acc.add(value) }
        val sumY = yValues.reduce { acc, value -> acc.add(value) }
        val sumXY = xValues.zip(yValues).fold(BigDecimal.ZERO) { acc, (x, y) ->
            acc.add(x.multiply(y))
        }
        val sumX2 = xValues.fold(BigDecimal.ZERO) { acc, value -> 
            acc.add(value.multiply(value)) 
        }
        val sumY2 = yValues.fold(BigDecimal.ZERO) { acc, value -> 
            acc.add(value.multiply(value)) 
        }
        
        val numerator = sumXY.multiply(n).subtract(sumX.multiply(sumY))
        val denominator = sqrt(
            (sumX2.multiply(n).subtract(sumX.multiply(sumX)))
                .multiply(sumY2.multiply(n).subtract(sumY.multiply(sumY)))
                .toDouble()
        )
        
        return if (denominator == 0.0) {
            BigDecimal.ZERO
        } else {
            numerator.divide(BigDecimal(denominator), 8, RoundingMode.HALF_UP)
                .setScale(4, RoundingMode.HALF_UP)
        }
    }
    
    /**
     * Calculate linear regression
     */
    fun calculateLinearRegression(
        xValues: List<BigDecimal>,
        yValues: List<BigDecimal>
    ): Pair<BigDecimal, BigDecimal> {
        require(xValues.size == yValues.size) { "X and Y values must have same size" }
        require(xValues.size >= 2) { "Need at least 2 data points" }
        
        val n = xValues.size.toBigDecimal()
        val sumX = xValues.reduce { acc, value -> acc.add(value) }
        val sumY = yValues.reduce { acc, value -> acc.add(value) }
        val sumXY = xValues.zip(yValues).fold(BigDecimal.ZERO) { acc, (x, y) ->
            acc.add(x.multiply(y))
        }
        val sumX2 = xValues.fold(BigDecimal.ZERO) { acc, value -> 
            acc.add(value.multiply(value)) 
        }
        
        val denominator = sumX2.multiply(n).subtract(sumX.multiply(sumX))
        
        if (denominator.compareTo(BigDecimal.ZERO) == 0) {
            return Pair(BigDecimal.ZERO, calculateAverage(yValues))
        }
        
        val slope = sumXY.multiply(n).subtract(sumX.multiply(sumY))
            .divide(denominator, 8, RoundingMode.HALF_UP)
            .setScale(4, RoundingMode.HALF_UP)
        
        val intercept = sumY.subtract(slope.multiply(sumX))
            .divide(n, 8, RoundingMode.HALF_UP)
            .setScale(4, RoundingMode.HALF_UP)
        
        return Pair(slope, intercept)
    }
    
    /**
     * Calculate compound annual growth rate (CAGR)
     */
    fun calculateCAGR(
        beginningValue: BigDecimal,
        endingValue: BigDecimal,
        years: Int
    ): BigDecimal {
        require(years > 0) { "Years must be positive" }
        require(beginningValue > BigDecimal.ZERO) { "Beginning value must be positive" }
        
        val power = BigDecimal.ONE.divide(years.toBigDecimal(), 8, RoundingMode.HALF_UP)
        val ratio = endingValue.divide(beginningValue, 8, RoundingMode.HALF_UP)
        
        return (ratio.pow(power.toDouble()) - BigDecimal.ONE)
            .multiply(BigDecimal("100"))
            .setScale(2, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate future value
     */
    fun calculateFutureValue(
        presentValue: BigDecimal,
        rate: BigDecimal,
        periods: Int
    ): BigDecimal {
        val factor = BigDecimal.ONE.add(
            rate.divide(BigDecimal("100"), 8, RoundingMode.HALF_UP)
        ).pow(periods)
        
        return presentValue.multiply(factor)
            .setScale(2, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate present value
     */
    fun calculatePresentValue(
        futureValue: BigDecimal,
        rate: BigDecimal,
        periods: Int
    ): BigDecimal {
        val factor = BigDecimal.ONE.add(
            rate.divide(BigDecimal("100"), 8, RoundingMode.HALF_UP)
        ).pow(periods)
        
        return futureValue.divide(factor, 8, RoundingMode.HALF_UP)
            .setScale(2, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate net present value
     */
    fun calculateNPV(
        cashFlows: List<BigDecimal>,
        discountRate: BigDecimal
    ): BigDecimal {
        val rate = discountRate.divide(BigDecimal("100"), 8, RoundingMode.HALF_UP)
        var npv = BigDecimal.ZERO
        
        cashFlows.forEachIndexed { period, cashFlow ->
            val discountFactor = BigDecimal.ONE.add(rate).pow(period + 1)
            npv = npv.add(cashFlow.divide(discountFactor, 8, RoundingMode.HALF_UP))
        }
        
        return npv.setScale(2, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate internal rate of return (Newton-Raphson method)
     */
    fun calculateIRR(cashFlows: List<BigDecimal>, maxIterations: Int = 1000): BigDecimal? {
        if (cashFlows.isEmpty()) {
            return null
        }
        
        var guess = BigDecimal("0.1")
        val tolerance = BigDecimal("0.00001")
        
        repeat(maxIterations) {
            var npv = BigDecimal.ZERO
            var dNpv = BigDecimal.ZERO
            val onePlusGuess = BigDecimal.ONE.add(guess)
            
            cashFlows.forEachIndexed { period, cashFlow ->
                val discountFactor = onePlusGuess.pow(period + 1)
                npv = npv.add(cashFlow.divide(discountFactor, 8, RoundingMode.HALF_UP))
                
                if (period > 0) {
                    val derivative = cashFlow
                        .multiply(BigDecimal(period + 1).negate())
                        .divide(discountFactor.multiply(onePlusGuess), 8, RoundingMode.HALF_UP)
                    dNpv = dNpv.add(derivative)
                }
            }
            
            if (npv.abs() < tolerance) {
                return guess.multiply(BigDecimal("100")).setScale(2, RoundingMode.HALF_UP)
            }
            
            if (dNpv.abs() < tolerance) {
                return null
            }
            
            guess = guess.subtract(npv.divide(dNpv, 8, RoundingMode.HALF_UP))
            
            // Keep guess within reasonable bounds
            if (guess.abs() > BigDecimal("10")) {
                return null
            }
        }
        
        return null
    }
    
    /**
     * Calculate moving average
     */
    fun calculateMovingAverage(
        values: List<BigDecimal>,
        windowSize: Int
    ): List<BigDecimal> {
        require(windowSize > 0) { "Window size must be positive" }
        
        if (values.size < windowSize) {
            return emptyList()
        }
        
        val movingAverages = mutableListOf<BigDecimal>()
        
        for (i in windowSize - 1 until values.size) {
            val window = values.subList(i - windowSize + 1, i + 1)
            val average = calculateAverage(window)
            movingAverages.add(average)
        }
        
        return movingAverages
    }
    
    /**
     * Calculate exponential moving average
     */
    fun calculateExponentialMovingAverage(
        values: List<BigDecimal>,
        period: Int
    ): List<BigDecimal> {
        require(period > 0) { "Period must be positive" }
        
        if (values.size < period) {
            return emptyList()
        }
        
        val ema = mutableListOf<BigDecimal>()
        val multiplier = BigDecimal("2").divide(
            BigDecimal(period + 1), 
            8, 
            RoundingMode.HALF_UP
        )
        
        // First EMA is simple average of first period values
        val firstPeriod = values.subList(0, period)
        var currentEMA = calculateAverage(firstPeriod)
        ema.add(currentEMA)
        
        // Calculate remaining EMAs
        for (i in period until values.size) {
            currentEMA = values[i].multiply(multiplier)
                .add(currentEMA.multiply(BigDecimal.ONE.subtract(multiplier)))
                .setScale(2, RoundingMode.HALF_UP)
            ema.add(currentEMA)
        }
        
        return ema
    }
    
    /**
     * Calculate Z-score for value in distribution
     */
    fun calculateZScore(
        value: BigDecimal,
        mean: BigDecimal,
        standardDeviation: BigDecimal
    ): BigDecimal {
        return if (standardDeviation.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.subtract(mean)
                .divide(standardDeviation, 8, RoundingMode.HALF_UP)
                .setScale(4, RoundingMode.HALF_UP)
        }
    }
    
    /**
     * Calculate percent rank
     */
    fun calculatePercentRank(
        value: BigDecimal,
        values: List<BigDecimal>
    ): BigDecimal {
        if (values.isEmpty()) {
            return BigDecimal.ZERO
        }
        
        val lessThanCount = values.count { it < value }
        val equalCount = values.count { it == value }
        
        return BigDecimal(lessThanCount + 0.5 * equalCount)
            .divide(BigDecimal(values.size), 8, RoundingMode.HALF_UP)
            .multiply(BigDecimal("100"))
            .setScale(2, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate quartiles
     */
    fun calculateQuartiles(values: List<BigDecimal>): Triple<BigDecimal, BigDecimal, BigDecimal> {
        if (values.isEmpty()) {
            return Triple(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
        }
        
        val sorted = values.sorted()
        val n = sorted.size
        
        val q2 = calculateMedian(sorted)
        
        val lowerHalf = if (n % 2 == 0) {
            sorted.subList(0, n / 2)
        } else {
            sorted.subList(0, n / 2)
        }
        
        val upperHalf = if (n % 2 == 0) {
            sorted.subList(n / 2, n)
        } else {
            sorted.subList(n / 2 + 1, n)
        }
        
        val q1 = calculateMedian(lowerHalf)
        val q3 = calculateMedian(upperHalf)
        
        return Triple(q1, q2, q3)
    }
    
    /**
     * Calculate interquartile range
     */
    fun calculateIQR(values: List<BigDecimal>): BigDecimal {
        val (q1, _, q3) = calculateQuartiles(values)
        return q3.subtract(q1).setScale(2, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate coefficient of variation
     */
    fun calculateCoefficientOfVariation(values: List<BigDecimal>): BigDecimal {
        val mean = calculateAverage(values)
        val stdDev = calculateStandardDeviation(values)
        
        return if (mean.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            stdDev.divide(mean, 8, RoundingMode.HALF_UP)
                .multiply(BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP)
        }
    }
    
    /**
     * Calculate skewness
     */
    fun calculateSkewness(values: List<BigDecimal>): BigDecimal {
        if (values.size < 3) {
            return BigDecimal.ZERO
        }
        
        val mean = calculateAverage(values)
        val stdDev = calculateStandardDeviation(values)
        
        if (stdDev.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO
        }
        
        val n = values.size.toBigDecimal()
        val sumCubedDeviations = values.fold(BigDecimal.ZERO) { acc, value ->
            val deviation = value.subtract(mean)
            acc.add(deviation.multiply(deviation).multiply(deviation))
        }
        
        val numerator = sumCubedDeviations.divide(n, 8, RoundingMode.HALF_UP)
        val denominator = stdDev.pow(3)
        
        return numerator.divide(denominator, 8, RoundingMode.HALF_UP)
            .setScale(4, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate kurtosis
     */
    fun calculateKurtosis(values: List<BigDecimal>): BigDecimal {
        if (values.size < 4) {
            return BigDecimal.ZERO
        }
        
        val mean = calculateAverage(values)
        val stdDev = calculateStandardDeviation(values)
        
        if (stdDev.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO
        }
        
        val n = values.size.toBigDecimal()
        val sumFourthDeviations = values.fold(BigDecimal.ZERO) { acc, value ->
            val deviation = value.subtract(mean)
            val deviationSquared = deviation.multiply(deviation)
            acc.add(deviationSquared.multiply(deviationSquared))
        }
        
        val numerator = sumFourthDeviations.divide(n, 8, RoundingMode.HALF_UP)
        val denominator = stdDev.pow(4)
        
        val kurtosis = numerator.divide(denominator, 8, RoundingMode.HALF_UP)
        val excessKurtosis = kurtosis.subtract(BigDecimal("3"))
        
        return excessKurtosis.setScale(4, RoundingMode.HALF_UP)
    }
    
    /**
     * Round to significant figures
     */
    fun roundToSignificantFigures(value: BigDecimal, significantFigures: Int): BigDecimal {
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO
        }
        
        val magnitude = floor(log10(value.abs().toDouble())).toInt()
        val scale = significantFigures - 1 - magnitude
        
        return value.setScale(scale, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate factorial
     */
    fun factorial(n: Int): BigDecimal {
        require(n >= 0) { "Factorial is only defined for non-negative integers" }
        
        var result = BigDecimal.ONE
        for (i in 2..n) {
            result = result.multiply(BigDecimal(i))
        }
        return result
    }
    
    /**
     * Calculate combinations (n choose k)
     */
    fun combinations(n: Int, k: Int): BigDecimal {
        require(n >= 0 && k >= 0 && k <= n) { "Invalid combination parameters" }
        
        if (k == 0 || k == n) {
            return BigDecimal.ONE
        }
        
        val kMin = min(k, n - k)
        var result = BigDecimal.ONE
        
        for (i in 1..kMin) {
            result = result.multiply(BigDecimal(n - i + 1))
                .divide(BigDecimal(i), 8, RoundingMode.HALF_UP)
        }
        
        return result.setScale(0, RoundingMode.HALF_UP)
    }
    
    /**
     * Calculate permutations (nPk)
     */
    fun permutations(n: Int, k: Int): BigDecimal {
        require(n >= 0 && k >= 0 && k <= n) { "Invalid permutation parameters" }
        
        var result = BigDecimal.ONE
        for (i in 0 until k) {
            result = result.multiply(BigDecimal(n - i))
        }
        return result
    }
}