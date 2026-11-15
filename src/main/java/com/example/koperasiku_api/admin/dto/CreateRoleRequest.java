
package com.example.koperasiku_api.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateRoleRequest(

    @NotBlank(message = "Kode role wajib diisi")
    @Size(max = 30, message = "Kode role maksimal 30 karakter")
    @Pattern(
        regexp = "^[A-Za-z][A-Za-z0-9_]*$",
        message = "Kode role hanya boleh berisi huruf, angka, dan underscore"
    )
    String code,

    @NotBlank(message = "Nama role wajib diisi")
    @Size(max = 100, message = "Nama role maksimal 100 karakter")
    String name

) {}
