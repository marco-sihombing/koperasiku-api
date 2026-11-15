
package com.example.koperasiku_api.member;

import com.example.koperasiku_api.member.dto.MemberRequest;
import com.example.koperasiku_api.member.service.MemberService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping("/employee/members")
    public ResponseEntity<?> createMember(
            @Valid @RequestBody MemberRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memberService.createMember(request));
    }

    @GetMapping("/employee/members")
    public ResponseEntity<?> getAllMembersForEmployee() {
        return ResponseEntity.ok(memberService.getAllMembers());
    }

    @GetMapping("/employee/members/{id}")
    public ResponseEntity<?> getMemberForEmployee(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(memberService.getMemberById(id));
    }

    @PutMapping("/employee/members/{id}")
    public ResponseEntity<?> updateMember(
            @PathVariable Long id,
            @Valid @RequestBody MemberRequest request
    ) {
        return ResponseEntity.ok(
                memberService.updateMember(id, request)
        );
    }

    @PatchMapping("/employee/members/{id}/deactivate")
    public ResponseEntity<?> deactivateMember(
            @PathVariable Long id
    ) {
        memberService.deactivateMember(id);

        return ResponseEntity.ok(
                java.util.Map.of(
                        "message",
                        "Nasabah berhasil dinonaktifkan"
                )
        );
    }

    @GetMapping("/admin/members")
    public ResponseEntity<?> getAllMembersForAdmin() {
        return ResponseEntity.ok(memberService.getAllMembers());
    }

    @GetMapping("/admin/members/{id}")
    public ResponseEntity<?> getMemberForAdmin(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(memberService.getMemberById(id));
    }
}
