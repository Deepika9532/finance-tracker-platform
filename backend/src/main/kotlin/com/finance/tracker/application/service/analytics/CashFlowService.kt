package com.finance.tracker.application.service.analytics

import com.finance.tracker.api.dto.response.analytics.CashFlowResponse
import com.finance.tracker.api.dto.response.analytics.CashFlowTrendResponse
import com.finance.tracker.api.dto.response.analytics.NetWorthResponse
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.AccountRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

@Service
class CashFlowService(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository
) {
    
    @Transactional(readOnly = true)
    fun getCashFlow(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): CashFlowResponse {
        val transactions = transactionRepository.findByUserIdAndDateBetween(
            userId, startDate, endDate, null
        ).content
        
        val totalInflow = transactions
            .filter { it.type == "INCOME" }
            .sumOf { it.amount }
        
        val totalOutflow = transactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amount }
        
        val netCashFlow = totalInflow - totalOutflow
        
        // Calculate operating cash flow (recurring transactions)
        val operatingInflow = transactions
            .filter { it.type == "INCOME" && it.tags.contains("recurring") }
            .sumOf { it.amount }
        
        val operatingOutflow = transactions
            .filter { it.type == "EXPENSE" && it.tags.contains("recurring") }
            .sumOf { it.amount }
        
        val operatingCashFlow = operatingInflow - operatingOutflow
        
        // Calculate investment cash flow
        val investmentInflow = transactions
            .filter { it.type == "INCOME" && it.tags.contains("investment") }
            .sumOf { it.amount }
        
        val investmentOutflow = transactions
            .filter { it.type == "EXPENSE" && it.tags.contains("investment") }
            .sumOf { it.amount }
        
        val investmentCashFlow = investmentInflow - investmentOutflow
        
        // Calculate cash flow ratio
        val cashFlowRatio = if (totalOutflow > BigDecimal.ZERO) {
            (totalInflow / totalOutflow).setScale(2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        
        return CashFlowResponse(
            startDate = startDate,
            endDate = endDate,
            totalInflow = totalInflow,
            totalOutflow = totalOutflow,
            netCashFlow = netCashFlow,
            operatingCashFlow = operatingCashFlow,
            investmentCashFlow = investmentCashFlow,
            cashFlowRatio = cashFlowRatio,
            inflowTransactionCount = transactions.count { it.type == "INCOME" },
            outflowTransactionCount = transactions.count { it.type == "EXPENSE" }
        )
    }
    
    @Transactional(readOnly = true)
    fun getMonthlyCashFlowTrend(
        userId: Long,
        months: Int = 12
    ): List<CashFlowTrendResponse> {
        val trends = mutableListOf<CashFlowTrendResponse>()
        val currentMonth = YearMonth.now()
        
        for (i in months - 1 downTo 0) {
            val month = currentMonth.minusMonths(i.toLong())
            val startDate = month.atDay(1)
            val endDate = month.atEndOfMonth()
            
            val cashFlow = getCashFlow(userId, startDate, endDate)
            
            trends.add(
                CashFlowTrendResponse(
                    period = month.toString(),
                    inflow = cashFlow.totalInflow,
                    outflow = cashFlow.totalOutflow,
                    netCashFlow = cashFlow.netCashFlow
                )
            )
        }
        
        return trends
    }
    
    @Transactional(readOnly = true)
    fun getWeeklyCashFlowTrend(
        userId: Long,
        weeks: Int = 12
    ): List<CashFlowTrendResponse> {
        val trends = mutableListOf<CashFlowTrendResponse>()
        var startDate = LocalDate.now().minusWeeks(weeks.toLong() - 1)
        
        repeat(weeks) {
            val endDate = startDate.plusDays(6)
            val cashFlow = getCashFlow(userId, startDate, endDate)
            
            trends.add(
                CashFlowTrendResponse(
                    period = "Week of ${startDate}",
                    inflow = cashFlow.totalInflow,
                    outflow = cashFlow.totalOutflow,
                    netCashFlow = cashFlow.netCashFlow
                )
            )
            
            startDate = startDate.plusWeeks(1)
        }
        
        return trends
    }
    
    @Transactional(readOnly = true)
    fun getNetWorth(userId: Long): NetWorthResponse {
        val accounts = accountRepository.findByUserId(userId)
        
        val assets = accounts
            .filter { it.type in listOf("CHECKING", "SAVINGS", "INVESTMENT", "CASH") }
            .sumOf { it.balance }
        
        val liabilities = accounts
            .filter { it.type in listOf("CREDIT_CARD", "LOAN") }
            .sumOf { it.balance.abs() }
        
        val netWorth = assets - liabilities
        
        return NetWorthResponse(
            date = LocalDate.now(),
            assets = assets,
            liabilities = liabilities,
            netWorth = netWorth,
            assetAccounts = accounts.filter { it.type in listOf("CHECKING", "SAVINGS", "INVESTMENT", "CASH") }.size,
            liabilityAccounts = accounts.filter { it.type in listOf("CREDIT_CARD", "LOAN") }.size
        )
    }
    
    @Transactional(readOnly = true)
    fun getNetWorthTrend(
        userId: Long,
        months: Int = 12
    ): List<NetWorthResponse> {
        // Note: This is a simplified version that calculates historical net worth
        // In a real application, you'd want to track net worth snapshots over time
        val trends = mutableListOf<NetWorthResponse>()
        val currentMonth = YearMonth.now()
        
        for (i in months - 1 downTo 0) {
            val month = currentMonth.minusMonths(i.toLong())
            val endDate = month.atEndOfMonth()
            
            // Calculate net worth at end of each month
            // This is simplified - you'd need historical account balances for accuracy
            val netWorth = getNetWorth(userId)
            
            trends.add(
                NetWorthResponse(
                    date = endDate,
                    assets = netWorth.assets,
                    liabilities = netWorth.liabilities,
                    netWorth = netWorth.netWorth,
                    assetAccounts = netWorth.assetAccounts,
                    liabilityAccounts = netWorth.liabilityAccounts
                )
            )
        }
        
        return trends
    }
    
    @Transactional(readOnly = true)
    fun getCashFlowForecast(
        userId: Long,
        months: Int = 3
    ): List<CashFlowTrendResponse> {
        // Get historical data for forecasting
        val historicalTrends = getMonthlyCashFlowTrend(userId, 6)
        
        if (historicalTrends.isEmpty()) {
            return emptyList()
        }
        
        // Calculate average inflow and outflow
        val avgInflow = historicalTrends.map { it.inflow }.average().toBigDecimal()
        val avgOutflow = historicalTrends.map { it.outflow }.average().toBigDecimal()
        
        // Generate forecast
        val forecasts = mutableListOf<CashFlowTrendResponse>()
        val currentMonth = YearMonth.now()
        
        for (i in 1..months) {
            val month = currentMonth.plusMonths(i.toLong())
            
            forecasts.add(
                CashFlowTrendResponse(
                    period = "${month} (Forecast)",
                    inflow = avgInflow,
                    outflow = avgOutflow,
                    netCashFlow = avgInflow - avgOutflow
                )
            )
        }
        
        return forecasts
    }
    
    @Transactional(readOnly = true)
    fun getCashFlowHealthScore(userId: Long): Int {
        val lastMonth = YearMonth.now().minusMonths(1)
        val startDate = lastMonth.atDay(1)
        val endDate = lastMonth.atEndOfMonth()
        
        val cashFlow = getCashFlow(userId, startDate, endDate)
        
        // Calculate health score based on multiple factors
        var score = 50 // Base score
        
        // Positive net cash flow adds points
        if (cashFlow.netCashFlow > BigDecimal.ZERO) {
            score += 20
        } else if (cashFlow.netCashFlow < BigDecimal.ZERO) {
            score -= 20
        }
        
        // Cash flow ratio affects score
        when {
            cashFlow.cashFlowRatio >= BigDecimal(1.5) -> score += 20
            cashFlow.cashFlowRatio >= BigDecimal(1.2) -> score += 10
            cashFlow.cashFlowRatio < BigDecimal(1.0) -> score -= 15
        }
        
        // Operating cash flow positivity
        if (cashFlow.operatingCashFlow > BigDecimal.ZERO) {
            score += 10
        }
        
        // Ensure score is between 0 and 100
        return score.coerceIn(0, 100)
    }
}