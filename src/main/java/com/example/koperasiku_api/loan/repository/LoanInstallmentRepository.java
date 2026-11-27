package com.example.koperasiku_api.loan.repository;

import com.example.koperasiku_api.loan.LoanInstallment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanInstallmentRepository extends JpaRepository<LoanInstallment, Long> {
    List<LoanInstallment> findByLoanIdOrderByInstallmentNumber(Long loanId);
}