
package com.example.koperasiku_api.cash.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CashTransferRequest(

        @NotNull(message = "ID kasir wajib diisi")
        Long cashierUserId,

        @NotNull(message = "Nominal wajib diisi")
        @DecimalMin(value = "0.01", message = "Nominal harus lebih dari 0")
        @Digits(integer = 17, fraction = 2,
                message = "Nominal maksimal 17 digit dan 2 angka desimal")
        BigDecimal amount,

        @Size(max = 50, message = "Nomor referensi maksimal 50 karakter")
        String referenceNo,

        @Size(max = 500, message = "Deskripsi maksimal 500 karakter")
        String description
) {
}
