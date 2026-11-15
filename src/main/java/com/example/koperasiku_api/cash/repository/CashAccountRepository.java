
package com.example.koperasiku_api.cash.repository;

import com.example.koperasiku_api.cash.CashAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CashAccountRepository extends JpaRepository<CashAccount, Long> {

    Optional<CashAccount> findByCashier_Id(Long cashierId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ca
        FROM CashAccount ca
        JOIN FETCH ca.cashier
        WHERE ca.id = :accountId
    """)
    Optional<CashAccount> findByIdForUpdate(
            @Param("accountId") Long accountId
    );

    @Query("""
        SELECT ca
        FROM CashAccount ca
        JOIN FETCH ca.cashier
        ORDER BY ca.id ASC
    """)
    List<CashAccount> findAllWithCashier();
}
