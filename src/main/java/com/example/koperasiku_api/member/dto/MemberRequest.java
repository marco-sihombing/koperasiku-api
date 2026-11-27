
package com.example.koperasiku_api.member.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record MemberRequest(

        @NotBlank(message = "Nomor anggota wajib diisi")
        @Size(max = 30)
        String memberNo,

        @NotBlank(message = "NIK wajib diisi")
        @Pattern(
                regexp = "^[0-9]{16}$",
                message = "NIK harus terdiri dari 16 digit"
        )
        String nik,

        @NotBlank(message = "Nama lengkap wajib diisi")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "Tempat lahir wajib diisi")
        @Size(max = 100)
        String birthPlace,

        @NotNull(message = "Tanggal lahir wajib diisi")
        @Past(message = "Tanggal lahir harus di masa lalu")
        LocalDate birthDate,

        @NotBlank(message = "Jenis kelamin wajib diisi")
        @Pattern(
                regexp = "^[LP]$",
                message = "Jenis kelamin hanya L atau P"
        )
        String gender,

        @NotBlank(message = "Nomor telepon wajib diisi")
        @Size(max = 20)
        String phone,

        @Email(message = "Format email tidak valid")
        @Size(max = 150)
        String email,

        @NotEmpty(message = "Minimal satu alamat harus diisi")
        @Size(max = 2, message = "Maksimal dua alamat dapat didaftarkan")
        List<@Valid MemberAddressRequest> addresses

) {

    public record MemberAddressRequest(

            @NotBlank(message = "Jenis alamat wajib diisi")
            @Pattern(
                    regexp = "^(KTP|DOMISILI)$",
                    message = "Jenis alamat hanya KTP atau DOMISILI"
            )
            String addressType,

            @NotBlank(message = "Alamat wajib diisi")
            @Size(max = 500)
            String streetAddress,

            @NotBlank(message = "Provinsi wajib diisi")
            @Size(max = 100)
            String province,

            @NotBlank(message = "Kota atau kabupaten wajib diisi")
            @Size(max = 100)
            String city,

            @NotBlank(message = "Kecamatan wajib diisi")
            @Size(max = 100)
            String district,

            @NotBlank(message = "Kelurahan atau desa wajib diisi")
            @Size(max = 100)
            String village,

            @Size(max = 10)
            String postalCode
    ) {
    }
}
