
package com.example.koperasiku_api.member.service;

import com.example.koperasiku_api.member.Member;
import com.example.koperasiku_api.member.MemberAddress;
import com.example.koperasiku_api.member.dto.MemberRequest;
import com.example.koperasiku_api.member.dto.MemberResponse;
import com.example.koperasiku_api.member.repository.MemberRepository;
import com.example.koperasiku_api.user.User;
import com.example.koperasiku_api.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Anda belum login"
            );
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Pengguna tidak ditemukan"
                ));
    }

    @Transactional
    public MemberResponse createMember(MemberRequest request) {

        User employee = getCurrentUser();

        String memberNo = request.memberNo().trim();
        String nik = request.nik().trim();

        if (memberRepository.existsByMemberNo(memberNo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nomor anggota sudah digunakan"
            );
        }

        if (memberRepository.existsByNik(nik)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "NIK sudah terdaftar"
            );
        }

        validateAddresses(request.addresses());

        Member member = new Member();

        member.setMemberNo(memberNo);
        member.setNik(nik);
        member.setFullName(request.fullName().trim());
        member.setBirthPlace(request.birthPlace().trim());
        member.setBirthDate(request.birthDate());
        member.setGender(request.gender().trim().toUpperCase(Locale.ROOT));
        member.setPhone(request.phone().trim());

        member.setEmail(
                request.email() == null || request.email().isBlank()
                        ? null
                        : request.email().trim()
        );

        member.setActive(true);
        member.setCreatedBy(employee);

        for (MemberRequest.MemberAddressRequest addressRequest
                : request.addresses()) {

            MemberAddress address = new MemberAddress();

            fillAddress(address, addressRequest);

            member.addAddress(address);
        }

        Member savedMember = memberRepository.save(member);

        return toResponse(savedMember);
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> getAllMembers() {

        return memberRepository.findAllWithAddress()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {

        Member member = memberRepository.findByIdWithAddress(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nasabah tidak ditemukan"
                ));

        return toResponse(member);
    }

    @Transactional
    public MemberResponse updateMember(
            Long id,
            MemberRequest request
    ) {

        Member member = memberRepository.findByIdWithAddress(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nasabah tidak ditemukan"
                ));

        String nik = request.nik().trim();
        String memberNo = request.memberNo().trim();

        if (!member.getNik().equals(nik)
                && memberRepository.existsByNik(nik)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "NIK sudah digunakan nasabah lain"
            );
        }

        if (!member.getMemberNo().equals(memberNo)
                && memberRepository.existsByMemberNo(memberNo)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nomor anggota sudah digunakan"
            );
        }

        validateAddresses(request.addresses());

        member.setMemberNo(memberNo);
        member.setNik(nik);
        member.setFullName(request.fullName().trim());
        member.setBirthPlace(request.birthPlace().trim());
        member.setBirthDate(request.birthDate());
        member.setGender(request.gender().trim().toUpperCase(Locale.ROOT));
        member.setPhone(request.phone().trim());

        member.setEmail(
                request.email() == null || request.email().isBlank()
                        ? null
                        : request.email().trim()
        );

        member.setUpdatedAt(LocalDateTime.now());

        updateMemberAddresses(member, request.addresses());

        return toResponse(member);
    }

    private void updateMemberAddresses(
            Member member,
            List<MemberRequest.MemberAddressRequest> requestedAddresses
    ) {

        List<MemberAddress> existingAddresses =
                new ArrayList<>(member.getAddresses());

        Set<String> requestedTypes = new HashSet<>();

        for (MemberRequest.MemberAddressRequest addressRequest
                : requestedAddresses) {

            String type = normalizeAddressType(addressRequest.addressType());

            requestedTypes.add(type);

            MemberAddress existingAddress = existingAddresses.stream()
                    .filter(address -> address.getAddressType().equals(type))
                    .findFirst()
                    .orElse(null);

            if (existingAddress != null) {

                fillAddress(existingAddress, addressRequest);

            } else {

                MemberAddress newAddress = new MemberAddress();

                fillAddress(newAddress, addressRequest);

                member.addAddress(newAddress);
            }
        }

        for (MemberAddress existingAddress : existingAddresses) {

            if (!requestedTypes.contains(existingAddress.getAddressType())) {
                member.removeAddress(existingAddress);
            }
        }
    }

    private void fillAddress(
            MemberAddress address,
            MemberRequest.MemberAddressRequest request
    ) {

        address.setAddressType(
                normalizeAddressType(request.addressType())
        );

        address.setStreetAddress(request.streetAddress().trim());
        address.setProvince(request.province().trim());
        address.setCity(request.city().trim());
        address.setDistrict(request.district().trim());
        address.setVillage(request.village().trim());

        address.setPostalCode(
                request.postalCode() == null
                        || request.postalCode().isBlank()
                        ? null
                        : request.postalCode().trim()
        );
    }

    private String normalizeAddressType(String addressType) {

        return addressType.trim().toUpperCase(Locale.ROOT);
    }

    private void validateAddresses(
            List<MemberRequest.MemberAddressRequest> addresses
    ) {

        if (addresses == null || addresses.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimal satu alamat harus diisi"
            );
        }

        Set<String> addressTypes = new HashSet<>();

        for (MemberRequest.MemberAddressRequest address : addresses) {

            String type = normalizeAddressType(address.addressType());

            if (!type.equals("KTP") && !type.equals("DOMISILI")) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Jenis alamat hanya KTP atau DOMISILI"
                );
            }

            if (!addressTypes.add(type)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Jenis alamat " + type + " tidak boleh duplikat"
                );
            }
        }
    }

    @Transactional
    public void deactivateMember(Long id) {

        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nasabah tidak ditemukan"
                ));

        member.setActive(false);
        member.setUpdatedAt(LocalDateTime.now());
    }

    private MemberResponse toResponse(Member member) {

        List<MemberResponse.AddressResponse> addressResponses =
                member.getAddresses()
                        .stream()
                        .map(address -> new MemberResponse.AddressResponse(
                                address.getId(),
                                address.getAddressType(),
                                address.getStreetAddress(),
                                address.getProvince(),
                                address.getCity(),
                                address.getDistrict(),
                                address.getVillage(),
                                address.getPostalCode()
                        ))
                        .toList();

        return new MemberResponse(
                member.getId(),
                member.getMemberNo(),
                member.getNik(),
                member.getFullName(),
                member.getBirthPlace(),
                member.getBirthDate(),
                member.getGender(),
                member.getPhone(),
                member.getEmail(),
                member.getActive(),
                addressResponses,
                member.getCreatedBy().getUsername(),
                member.getCreatedAt()
        );
    }
}
