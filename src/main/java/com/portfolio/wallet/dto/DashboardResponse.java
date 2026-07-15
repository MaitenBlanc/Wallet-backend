package com.portfolio.wallet.dto;

import java.math.BigDecimal;

public record DashboardResponse(
        BigDecimal totalBalance,
        BigDecimal totalIncome,
        BigDecimal totalExpense) {
}