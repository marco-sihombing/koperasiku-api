
package com.example.koperasiku_api.cash.repository;

import com.example.koperasiku_api.cash.CashTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CashTransactionRepository
        extends JpaRepository<CashTransaction, Long> {

    List<CashTransaction> findByCashAccount_IdOrderByCreatedAtDesc(
            Long cashAccountId
    );
}
