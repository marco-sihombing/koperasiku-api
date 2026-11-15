
package com.example.koperasiku_api.cash.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CashTransactionResponse(
        Long id,
        String transactionType,
        String direction,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        String referenceNo,
        String description,
        String performedBy,
        LocalDateTime createdAt
) {
}
