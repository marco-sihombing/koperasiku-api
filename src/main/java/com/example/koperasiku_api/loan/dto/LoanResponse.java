package com.example.koperasiku_api.loan.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record LoanResponse(
    Long id,
    String loanNo,
    Long memberId,
    String memberNo,
    String memberName,
    Long interestRateId,
    String interestRateName,
    BigDecimal interestRateValue,
    BigDecimal principalAmount,
    BigDecimal totalInterest,
    BigDecimal totalAmount,
    Integer installmentCount,
    BigDecimal installmentAmount,
    String status,           // ACTIVE / PAID_OFF (LUNAS)
    Long paidInstallments,
    Long remainingInstallments,
    List<InstallmentResponse> installments,
    String createdBy,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}