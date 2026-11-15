
package com.example.koperasiku_api.cash.dto;

import java.math.BigDecimal;

public record CashAccountResponse(
        Long accountId,
        Long cashierUserId,
        String username,
        String fullName,
        BigDecimal balance,
        Boolean active
) {
}
