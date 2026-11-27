package com.example.koperasiku_api.loan.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanRequest(
    @NotNull Long memberId,
    @NotNull Long interestRateId,
    @NotNull @DecimalMin("1.00") BigDecimal principalAmount,
    @NotNull @Min(1) Integer installmentCount,
    LocalDate startDate   // opsional, default = hari ini
) {}