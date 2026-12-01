package com.loanmanagement.account.repository;

import com.loanmanagement.account.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByTransactionIdOrderByIdAsc(Long transactionId);
}
