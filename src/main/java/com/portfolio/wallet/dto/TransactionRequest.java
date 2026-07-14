package com.portfolio.wallet.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(BigDecimal amount, String description, LocalDate date, Long categoryId) {

}
