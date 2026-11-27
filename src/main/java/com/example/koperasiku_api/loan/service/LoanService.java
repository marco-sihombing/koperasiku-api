package com.example.koperasiku_api.loan.service;

import com.example.koperasiku_api.loan.*;
import com.example.koperasiku_api.loan.dto.*;
import com.example.koperasiku_api.loan.repository.*;
import com.example.koperasiku_api.member.Member;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final LoanInstallmentRepository installmentRepository;
    private final MemberRepository memberRepository;
    private final InterestRateRepository interestRateRepository;
    private final UserRepository userRepository;

    private static final DateTimeFormatter LOAN_NO_FMT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Anda belum login");
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Pengguna tidak ditemukan"));
    }

    /* =========== CREATE LOAN (Pegawai) =========== */
    @Transactional
    public LoanResponse createLoan(LoanRequest req) {
        User creator = getCurrentUser();

        Member member = memberRepository.findById(req.memberId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nasabah tidak ditemukan"));
        if (!Boolean.TRUE.equals(member.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nasabah tidak aktif");
        }

        InterestRate rate = interestRateRepository.findById(req.interestRateId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Suku bunga tidak ditemukan"));
        if (!Boolean.TRUE.equals(rate.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Suku bunga tidak aktif");
        }

        BigDecimal principal = req.principalAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal rateValue = rate.getRate();

        // Bunga flat untuk seluruh periode pinjaman
        BigDecimal totalInterest = principal
                .multiply(rateValue)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = principal.add(totalInterest);

        int count = req.installmentCount();
        BigDecimal baseInstallment = totalAmount
                .divide(BigDecimal.valueOf(count), 2, RoundingMode.DOWN);
        // Sisa pembulatan dibebankan ke angsuran terakhir
        BigDecimal lastInstallment = totalAmount
                .subtract(baseInstallment.multiply(BigDecimal.valueOf(count - 1)));

        String loanNo = "LN"
                + LocalDateTime.now().format(LOAN_NO_FMT)
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));

        Loan loan = Loan.builder()
                .loanNo(loanNo)
                .member(member)
                .interestRate(rate)
                .interestRateValue(rateValue)
                .principalAmount(principal)
                .totalInterest(totalInterest)
                .totalAmount(totalAmount)
                .installmentCount(count)
                .installmentAmount(baseInstallment)
                .status("ACTIVE")
                .createdBy(creator)
                .build();

        LocalDate start = req.startDate() != null ? req.startDate() : LocalDate.now();
        for (int i = 1; i <= count; i++) {
            BigDecimal amount = (i == count) ? lastInstallment : baseInstallment;
            LoanInstallment inst = LoanInstallment.builder()
                    .installmentNumber(i)
                    .amount(amount)
                    .dueDate(start.plusMonths(i))
                    .status("PENDING")
                    .build();
            loan.addInstallment(inst);
        }

        Loan saved = loanRepository.save(loan);
        return toResponse(saved);
    }

    /* =========== LIST / DETAIL =========== */
    @Transactional(readOnly = true)
    public List<LoanResponse> getAllLoans() {
        return loanRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long id) {
        Loan loan = loanRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pinjaman tidak ditemukan"));
        return toResponse(loan);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansByMember(Long memberId) {
        return loanRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream()
                .map(this::toResponse).toList();
    }

    /* =========== PAY INSTALLMENT (Kasir) =========== */
    @Transactional
    public LoanResponse payInstallment(Long loanId, Long installmentId) {
        Loan loan = loanRepository.findByIdWithDetails(loanId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pinjaman tidak ditemukan"));

        if ("PAID_OFF".equals(loan.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pinjaman sudah lunas");
        }

        LoanInstallment target = loan.getInstallments().stream()
                .filter(i -> i.getId().equals(installmentId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Angsuran tidak ditemukan"));

        if ("PAID".equals(target.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Angsuran sudah dibayar");
        }

        target.setStatus("PAID");
        target.setPaidAt(LocalDateTime.now());
        installmentRepository.save(target);

        // Cek apakah semua angsuran sudah lunas
        boolean allPaid = loan.getInstallments().stream()
                .allMatch(i -> "PAID".equals(i.getStatus()));

        if (allPaid) {
            loan.setStatus("PAID_OFF"); // = LUNAS
            loanRepository.save(loan);
        }

        return toResponse(loan);
    }

    /* =========== MAPPER =========== */
    private LoanResponse toResponse(Loan loan) {
        List<InstallmentResponse> instResp = loan.getInstallments().stream()
                .sorted((a, b) -> a.getInstallmentNumber().compareTo(b.getInstallmentNumber()))
                .map(i -> new InstallmentResponse(
                        i.getId(), i.getInstallmentNumber(), i.getAmount(),
                        i.getDueDate(), i.getPaidAt(), i.getStatus()))
                .toList();

        long paid = instResp.stream().filter(i -> "PAID".equals(i.status())).count();
        long remaining = instResp.size() - paid;

        return new LoanResponse(
                loan.getId(),
                loan.getLoanNo(),
                loan.getMember().getId(),
                loan.getMember().getMemberNo(),
                loan.getMember().getFullName(),
                loan.getInterestRate().getId(),
                loan.getInterestRate().getName(),
                loan.getInterestRateValue(),
                loan.getPrincipalAmount(),
                loan.getTotalInterest(),
                loan.getTotalAmount(),
                loan.getInstallmentCount(),
                loan.getInstallmentAmount(),
                loan.getStatus(),
                paid,
                remaining,
                instResp,
                loan.getCreatedBy().getUsername(),
                loan.getCreatedAt(),
                loan.getUpdatedAt()
        );
    }
}