
package com.example.koperasiku_api.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(

    @NotBlank(message = "Username wajib diisi")
    @Size(max = 80, message = "Username maksimal 80 karakter")
    String username,

    @NotBlank(message = "Password wajib diisi")
    @Size(min = 8, max = 72, message = "Password harus 8 sampai 72 karakter")
    String password,

    @NotBlank(message = "Nama lengkap wajib diisi")
    @Size(max = 150, message = "Nama lengkap maksimal 150 karakter")
    String fullName,

    @NotBlank(message = "Role wajib dipilih")
    @Size(max = 30)
    String roleCode

) {}
