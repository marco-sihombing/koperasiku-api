
package com.example.koperasiku_api.cash.service;

import com.example.koperasiku_api.cash.CashAccount;
import com.example.koperasiku_api.cash.CashTransaction;
import com.example.koperasiku_api.cash.dto.CashAccountResponse;
import com.example.koperasiku_api.cash.dto.CashTransactionResponse;
import com.example.koperasiku_api.cash.dto.CashTransferRequest;
import com.example.koperasiku_api.cash.dto.CashTransferResponse;
import com.example.koperasiku_api.cash.repository.CashAccountRepository;
import com.example.koperasiku_api.cash.repository.CashTransactionRepository;
import com.example.koperasiku_api.user.User;
import com.example.koperasiku_api.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CashFinanceService {

    private final CashAccountRepository cashAccountRepository;
    private final CashTransactionRepository cashTransactionRepository;
    private final UserRepository userRepository;
    @PersistenceContext
    private EntityManager entityManager;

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
                        "Pengguna yang sedang login tidak ditemukan"
                ));
    }

    @Transactional(readOnly = true)
    public List<CashAccountResponse> getAllCashAccounts() {

        return cashAccountRepository.findAllWithCashier()
                .stream()
                .map(account -> new CashAccountResponse(
                        account.getId(),
                        account.getCashier().getId(),
                        account.getCashier().getUsername(),
                        account.getCashier().getFullName(),
                        account.getBalance(),
                        account.getActive()
                ))
                .toList();
    }

    @Transactional
    public CashTransferResponse transferCash(
            CashTransferRequest request
    ) {

        User admin = getCurrentUser();

        CashAccount existingAccount = cashAccountRepository
                .findByCashier_Id(request.cashierUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Akun kas kasir tidak ditemukan"
                ));

        CashAccount account = cashAccountRepository
                .findByIdForUpdate(existingAccount.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Akun kas tidak ditemukan"
                ));

        if (!Boolean.TRUE.equals(account.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Akun kasir tidak aktif"
            );
        }

        BigDecimal amount = request.amount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nominal harus lebih dari 0"
            );
        }

        BigDecimal balanceBefore = account.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);

        account.setBalance(balanceAfter);

        CashTransaction transaction = new CashTransaction();
        transaction.setCashAccount(account);
        transaction.setTransactionType("OPERATIONAL_CASH");
        transaction.setDirection("IN");
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setReferenceNo(request.referenceNo());
        transaction.setDescription(
                request.description() == null
                        || request.description().isBlank()
                        ? "Pemberian uang operasional oleh admin"
                        : request.description().trim()
        );
        transaction.setPerformedBy(admin);

        CashTransaction savedTransaction =
                cashTransactionRepository.save(transaction);

        entityManager.flush();
        entityManager.refresh(savedTransaction);

        return new CashTransferResponse(
                "Uang operasional berhasil diberikan",
                savedTransaction.getId(),
                account.getId(),
                account.getCashier().getUsername(),
                amount,
                balanceBefore,
                balanceAfter,
                savedTransaction.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public CashAccountResponse getMyBalance() {

        User cashier = getCurrentUser();

        CashAccount account = cashAccountRepository
                .findByCashier_Id(cashier.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Akun kas Anda belum tersedia"
                ));

        return new CashAccountResponse(
                account.getId(),
                cashier.getId(),
                cashier.getUsername(),
                cashier.getFullName(),
                account.getBalance(),
                account.getActive()
        );
    }

    @Transactional(readOnly = true)
    public List<CashTransactionResponse> getMyTransactions() {

        User cashier = getCurrentUser();

        CashAccount account = cashAccountRepository
                .findByCashier_Id(cashier.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Akun kas Anda belum tersedia"
                ));

        return cashTransactionRepository
                .findByCashAccount_IdOrderByCreatedAtDesc(account.getId())
                .stream()
                .map(transaction -> new CashTransactionResponse(
                        transaction.getId(),
                        transaction.getTransactionType(),
                        transaction.getDirection(),
                        transaction.getAmount(),
                        transaction.getBalanceBefore(),
                        transaction.getBalanceAfter(),
                        transaction.getReferenceNo(),
                        transaction.getDescription(),
                        transaction.getPerformedBy().getUsername(),
                        transaction.getCreatedAt()
                ))
                .toList();
    }
}
