package com.loanmanagement.account.repository;

import com.loanmanagement.account.entity.LedgerTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LedgerTransactionRepository extends JpaRepository<LedgerTransaction, Long> {
    Optional<LedgerTransaction> findByReferenceNo(String referenceNo);
}
