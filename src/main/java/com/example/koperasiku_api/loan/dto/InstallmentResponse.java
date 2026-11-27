package com.example.koperasiku_api.loan.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InstallmentResponse(
    Long id, Integer installmentNumber, BigDecimal amount,
    LocalDate dueDate, LocalDateTime paidAt, String status
) {}