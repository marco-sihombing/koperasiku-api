package com.example.koperasiku_api.loan;

import com.example.koperasiku_api.loan.dto.InterestRateRequest;
import com.example.koperasiku_api.loan.dto.LoanRequest;
import com.example.koperasiku_api.loan.service.InterestRateService;
import com.example.koperasiku_api.loan.service.LoanService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;
    private final InterestRateService interestRateService;

    @PostMapping("/admin/interest-rates")
    public ResponseEntity<?> createInterestRate(
            @Valid @RequestBody InterestRateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(interestRateService.create(request));
    }

    @GetMapping("/admin/interest-rates")
    public ResponseEntity<?> getAllInterestRates() {
        return ResponseEntity.ok(interestRateService.getAll());
    }

    @GetMapping("/admin/interest-rates/{id}")
    public ResponseEntity<?> getInterestRate(@PathVariable Long id) {
        return ResponseEntity.ok(interestRateService.getById(id));
    }

    @PutMapping("/admin/interest-rates/{id}")
    public ResponseEntity<?> updateInterestRate(
            @PathVariable Long id,
            @Valid @RequestBody InterestRateRequest request) {
        return ResponseEntity.ok(interestRateService.update(id, request));
    }

    @PatchMapping("/admin/interest-rates/{id}/toggle")
    public ResponseEntity<?> toggleInterestRate(
            @PathVariable Long id, @RequestParam boolean active) {
        interestRateService.toggleActive(id, active);
        return ResponseEntity.ok(Map.of("message",
                "Suku bunga berhasil " + (active ? "diaktifkan" : "dinonaktifkan")));
    }

    @DeleteMapping("/admin/interest-rates/{id}")
    public ResponseEntity<?> deleteInterestRate(@PathVariable Long id) {
        interestRateService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Suku bunga berhasil dihapus"));
    }

    @GetMapping("/admin/loans")
    public ResponseEntity<?> getAllLoansForAdmin() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/admin/loans/{id}")
    public ResponseEntity<?> getLoanForAdmin(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @PostMapping("/employee/loans")
    public ResponseEntity<?> createLoan(@Valid @RequestBody LoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(loanService.createLoan(request));
    }

    @GetMapping("/employee/loans")
    public ResponseEntity<?> getAllLoansForEmployee() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/employee/loans/{id}")
    public ResponseEntity<?> getLoanForEmployee(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @GetMapping("/employee/members/{memberId}/loans")
    public ResponseEntity<?> getLoansByMemberForEmployee(@PathVariable Long memberId) {
        return ResponseEntity.ok(loanService.getLoansByMember(memberId));
    }

    @GetMapping("/cashier/loans")
    public ResponseEntity<?> getAllLoansForCashier() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/cashier/loans/{id}")
    public ResponseEntity<?> getLoanForCashier(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @PostMapping("/cashier/loans/{loanId}/installments/{installmentId}/pay")
    public ResponseEntity<?> payInstallment(
            @PathVariable Long loanId,
            @PathVariable Long installmentId) {
        return ResponseEntity.ok(loanService.payInstallment(loanId, installmentId));
    }
}