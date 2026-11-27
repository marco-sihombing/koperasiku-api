package com.example.koperasiku_api.loan.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InterestRateResponse(
    Long id, String code, String name, BigDecimal rate,
    String description, Boolean active,
    LocalDateTime createdAt, LocalDateTime updatedAt
) {}