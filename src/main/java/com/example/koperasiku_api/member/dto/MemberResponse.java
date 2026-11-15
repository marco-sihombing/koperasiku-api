
package com.example.koperasiku_api.member.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record MemberResponse(
        Long id,
        String memberNo,
        String nik,
        String fullName,
        String birthPlace,
        LocalDate birthDate,
        String gender,
        String phone,
        String email,
        Boolean active,
        String addressType,
        String streetAddress,
        String province,
        String city,
        String district,
        String village,
        String postalCode,
        String registeredBy,
        LocalDateTime createdAt
) {
}
