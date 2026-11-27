
package com.example.koperasiku_api.member.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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
        List<AddressResponse> addresses,
        String registeredBy,
        LocalDateTime createdAt

) {

    public record AddressResponse(
            Long id,
            String addressType,
            String streetAddress,
            String province,
            String city,
            String district,
            String village,
            String postalCode
    ) {
    }
}
