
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
import java.util.List;
import java.util.Locale;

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

        Member member = new Member();

        member.setMemberNo(memberNo);
        member.setNik(nik);
        member.setFullName(request.fullName().trim());
        member.setBirthPlace(request.birthPlace().trim());
        member.setBirthDate(request.birthDate());
        member.setGender(request.gender());
        member.setPhone(request.phone().trim());
        member.setEmail(
                request.email() == null || request.email().isBlank()
                        ? null
                        : request.email().trim()
        );
        member.setActive(true);
        member.setCreatedBy(employee);

        MemberAddress address = new MemberAddress();

        address.setAddressType(
                request.addressType().toUpperCase(Locale.ROOT)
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

        member.setAddress(address);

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

        member.setMemberNo(memberNo);
        member.setNik(nik);
        member.setFullName(request.fullName().trim());
        member.setBirthPlace(request.birthPlace().trim());
        member.setBirthDate(request.birthDate());
        member.setGender(request.gender());
        member.setPhone(request.phone().trim());
        member.setEmail(
                request.email() == null || request.email().isBlank()
                        ? null
                        : request.email().trim()
        );
        member.setUpdatedAt(LocalDateTime.now());

        MemberAddress address = member.getAddress();

        if (address == null) {
            address = new MemberAddress();
            member.setAddress(address);
        }

        address.setAddressType(
                request.addressType().toUpperCase(Locale.ROOT)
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

        return toResponse(member);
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

        MemberAddress address = member.getAddress();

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
                address != null ? address.getAddressType() : null,
                address != null ? address.getStreetAddress() : null,
                address != null ? address.getProvince() : null,
                address != null ? address.getCity() : null,
                address != null ? address.getDistrict() : null,
                address != null ? address.getVillage() : null,
                address != null ? address.getPostalCode() : null,
                member.getCreatedBy().getUsername(),
                member.getCreatedAt()
        );
    }
}
