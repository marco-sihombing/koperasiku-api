
package com.example.koperasiku_api.cash.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CashTransferResponse(
        String message,
        Long transactionId,
        Long accountId,
        String cashierUsername,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        LocalDateTime createdAt
) {
}
