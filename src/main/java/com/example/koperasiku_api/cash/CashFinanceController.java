
package com.example.koperasiku_api.cash;

import com.example.koperasiku_api.cash.dto.CashTransferRequest;
import com.example.koperasiku_api.cash.service.CashFinanceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CashFinanceController {

    private final CashFinanceService cashFinanceService;

    @GetMapping("/admin/cash-accounts")
    public ResponseEntity<?> getAllCashAccounts() {
        return ResponseEntity.ok(
                cashFinanceService.getAllCashAccounts()
        );
    }

    @PostMapping("/admin/cash-transfers")
    public ResponseEntity<?> transferCash(
            @Valid @RequestBody CashTransferRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cashFinanceService.transferCash(request));
    }

    @GetMapping("/cashier/my-balance")
    public ResponseEntity<?> getMyBalance() {
        return ResponseEntity.ok(
                cashFinanceService.getMyBalance()
        );
    }

    @GetMapping("/cashier/my-transactions")
    public ResponseEntity<?> getMyTransactions() {
        return ResponseEntity.ok(
                cashFinanceService.getMyTransactions()
        );
    }
}
