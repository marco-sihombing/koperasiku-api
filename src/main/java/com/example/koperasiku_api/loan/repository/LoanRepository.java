package com.example.koperasiku_api.loan.repository;

import com.example.koperasiku_api.loan.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findAllByOrderByCreatedAtDesc();

    List<Loan> findByMemberIdOrderByCreatedAtDesc(Long memberId);

    boolean existsByInterestRateId(Long interestRateId);

    @Query("""
        SELECT DISTINCT l FROM Loan l
        LEFT JOIN FETCH l.installments
        LEFT JOIN FETCH l.member
        LEFT JOIN FETCH l.interestRate
        LEFT JOIN FETCH l.createdBy
        WHERE l.id = :id
    """)
    Optional<Loan> findByIdWithDetails(@Param("id") Long id);
}