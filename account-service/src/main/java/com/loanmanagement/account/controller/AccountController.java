package com.loanmanagement.account.controller;

import com.loanmanagement.account.dto.CreateAccountRequest;
import com.loanmanagement.account.dto.PostEntryRequest;
import com.loanmanagement.account.entity.BankAccount;
import com.loanmanagement.account.entity.LedgerTransaction;
import com.loanmanagement.account.service.LedgerService;
import com.loanmanagement.common.dto.ApiResponse;
import com.loanmanagement.common.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AccountController {
    private final LedgerService ledgerService;

    @PostMapping("/api/v1/accounts")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<BankAccount>> create(
            @Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account created", ledgerService.createAccount(request)));
    }

    @GetMapping("/api/v1/accounts/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<BankAccount>> get(@PathVariable Long id) {
        BankAccount account = ledgerService.getAccount(id)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", id));
        return ResponseEntity.ok(ApiResponse.success(account));
    }

    @PostMapping("/api/v1/ledger/transactions")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<LedgerTransaction>> post(
            @Valid @RequestBody PostEntryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ledger transaction posted",
                        ledgerService.post(request)));
    }

    @PostMapping("/api/v1/ledger/transactions/{referenceNo}/reverse")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LedgerTransaction>> reverse(
            @PathVariable String referenceNo,
            @RequestParam String reversalReference) {
        return ResponseEntity.ok(ApiResponse.success("Ledger transaction reversed",
                ledgerService.reverse(referenceNo, reversalReference)));
    }
}
