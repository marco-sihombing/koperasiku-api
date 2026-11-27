package com.example.koperasiku_api.loan.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record InterestRateRequest(
    @NotBlank @Size(max = 50)  String code,
    @NotBlank @Size(max = 100) String name,
    @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal rate,
    String description,
    Boolean active
) {}