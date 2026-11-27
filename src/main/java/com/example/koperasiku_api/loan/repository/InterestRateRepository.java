package com.example.koperasiku_api.loan.repository;

import com.example.koperasiku_api.loan.InterestRate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InterestRateRepository extends JpaRepository<InterestRate, Long> {
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
    Optional<InterestRate> findByCodeIgnoreCase(String code);
}