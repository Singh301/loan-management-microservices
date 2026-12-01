package com.loanmanagement.account.service;

import com.loanmanagement.account.dto.CreateAccountRequest;
import com.loanmanagement.account.dto.LedgerEntryRequest;
import com.loanmanagement.account.dto.PostEntryRequest;
import com.loanmanagement.account.entity.BankAccount;
import com.loanmanagement.account.entity.LedgerEntry;
import com.loanmanagement.account.entity.LedgerTransaction;
import com.loanmanagement.account.repository.BankAccountRepository;
import com.loanmanagement.account.repository.LedgerEntryRepository;
import com.loanmanagement.account.repository.LedgerTransactionRepository;
import com.loanmanagement.common.exception.DomainException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class LedgerService {
    private final BankAccountRepository accountRepository;
    private final LedgerTransactionRepository transactionRepository;
    private final LedgerEntryRepository entryRepository;

    private Long resolveAccountId(LedgerEntryRequest entry) {
        if (entry.getAccountId() != null) {
            return entry.getAccountId();
        }
        if (entry.getAccountNumber() == null || entry.getAccountNumber().isBlank()) {
            throw new DomainException("Ledger entry requires accountId or accountNumber",
                    HttpStatus.BAD_REQUEST);
        }

        String accountNumber = entry.getAccountNumber().trim();
        Optional<BankAccount> existing = accountRepository.findByAccountNumber(accountNumber);
        if (existing.isPresent()) {
            return existing.get().getId();
        }

        BankAccount.AccountType accountType = accountNumber.startsWith("LOAN:")
                ? BankAccount.AccountType.LOAN
                : accountNumber.startsWith("CLEAR:")
                        ? BankAccount.AccountType.CLEARING
                        : BankAccount.AccountType.CONTROL;
        BankAccount account = BankAccount.builder()
                .customerId(entry.getCustomerId() == null ? 0L : entry.getCustomerId())
                .accountNumber(accountNumber)
                .accountType(accountType)
                .currency(entry.getCurrency().toUpperCase(Locale.ROOT))
                .availableBalance(BigDecimal.ZERO)
                .heldBalance(BigDecimal.ZERO)
                .status(BankAccount.AccountStatus.ACTIVE)
                .build();
        return accountRepository.save(account).getId();
    }

    @Transactional
    public BankAccount createAccount(CreateAccountRequest request) {
        if (accountRepository.findByAccountNumber(request.getAccountNumber()).isPresent()) {
            throw new DomainException("Account number already exists", HttpStatus.CONFLICT);
        }
        BankAccount account = BankAccount.builder()
                .customerId(request.getCustomerId())
                .accountNumber(request.getAccountNumber())
                .accountType(request.getAccountType())
                .currency(request.getCurrency().toUpperCase(Locale.ROOT))
                .availableBalance(BigDecimal.ZERO)
                .heldBalance(BigDecimal.ZERO)
                .status(BankAccount.AccountStatus.ACTIVE)
                .build();
        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public Optional<BankAccount> getAccount(Long id) {
        return accountRepository.findById(id);
    }

    @Transactional
    public LedgerTransaction post(PostEntryRequest request) {
        Optional<LedgerTransaction> existing =
                transactionRepository.findByReferenceNo(request.getReferenceNo());
        if (existing.isPresent()) {
            return existing.get();
        }

        if (request.getEntries().size() < 2) {
            throw new DomainException("A ledger transaction requires at least two entries",
                    HttpStatus.BAD_REQUEST);
        }

        String currency = null;
        BigDecimal debits = BigDecimal.ZERO;
        BigDecimal credits = BigDecimal.ZERO;
        Set<Long> accountIds = new TreeSet<>();
        Map<Long, LedgerEntryRequest> entriesByAccount = new HashMap<>();

        for (LedgerEntryRequest entry : request.getEntries()) {
            if (entry.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new DomainException("Ledger entry amount must be positive",
                        HttpStatus.BAD_REQUEST);
            }
            String entryCurrency = entry.getCurrency().toUpperCase(Locale.ROOT);
            currency = currency == null ? entryCurrency : currency;
            if (!currency.equals(entryCurrency)) {
                throw new DomainException("All ledger entries must use the same currency",
                        HttpStatus.BAD_REQUEST);
            }
            Long resolvedAccountId = resolveAccountId(entry);
            entry.setAccountId(resolvedAccountId);
            accountIds.add(resolvedAccountId);
            if (entriesByAccount.putIfAbsent(resolvedAccountId, entry) != null) {
                throw new DomainException("One entry per account is allowed per transaction",
                        HttpStatus.BAD_REQUEST);
            }
            if (entry.getDirection() == LedgerEntry.Direction.DEBIT) {
                debits = debits.add(entry.getAmount());
            } else {
                credits = credits.add(entry.getAmount());
            }
        }

        if (debits.compareTo(credits) != 0) {
            throw new DomainException("Ledger transaction is not balanced",
                    HttpStatus.BAD_REQUEST,
                    "LEDGER_NOT_BALANCED");
        }

        Map<Long, BankAccount> locked = new HashMap<>();
        for (Long accountId : accountIds) {
            BankAccount account = accountRepository.findByIdForUpdate(accountId)
                    .orElseThrow(() -> new DomainException("Ledger account not found",
                            HttpStatus.NOT_FOUND));
            if (!account.getStatus().equals(BankAccount.AccountStatus.ACTIVE)) {
                throw new DomainException("Ledger account is not active", HttpStatus.CONFLICT);
            }
            if (!currency.equals(account.getCurrency())) {
                throw new DomainException("Ledger account currency mismatch",
                        HttpStatus.BAD_REQUEST);
            }
            locked.put(accountId, account);
        }

        for (LedgerEntryRequest entry : request.getEntries()) {
            if (entry.getDirection() == LedgerEntry.Direction.DEBIT) {
                BankAccount account = locked.get(entry.getAccountId());
                if (account.getAvailableBalance().compareTo(entry.getAmount()) < 0) {
                    throw new DomainException("Insufficient available account balance",
                            HttpStatus.CONFLICT,
                            "INSUFFICIENT_FUNDS");
                }
            }
        }

        LedgerTransaction transaction = LedgerTransaction.builder()
                .referenceNo(request.getReferenceNo())
                .operationType(request.getOperationType())
                .description(request.getDescription())
                .status(LedgerTransaction.Status.POSTED)
                .build();
        transaction = transactionRepository.save(transaction);

        for (LedgerEntryRequest entry : request.getEntries()) {
            BankAccount account = locked.get(entry.getAccountId());
            if (entry.getDirection() == LedgerEntry.Direction.DEBIT) {
                account.setAvailableBalance(account.getAvailableBalance().subtract(entry.getAmount()));
            } else {
                account.setAvailableBalance(account.getAvailableBalance().add(entry.getAmount()));
            }
            accountRepository.save(account);

            LedgerEntry ledgerEntry = LedgerEntry.builder()
                    .transaction(transaction)
                    .account(account)
                    .direction(entry.getDirection())
                    .amount(entry.getAmount())
                    .currency(currency)
                    .build();
            entryRepository.save(ledgerEntry);
        }
        return transaction;
    }

    @Transactional
    public LedgerTransaction reverse(String referenceNo, String reversalReference) {
        LedgerTransaction original = transactionRepository.findByReferenceNo(referenceNo)
                .orElseThrow(() -> new DomainException("Ledger transaction not found",
                        HttpStatus.NOT_FOUND));
        if (original.getStatus() == LedgerTransaction.Status.REVERSED) {
            throw new DomainException("Ledger transaction already reversed", HttpStatus.CONFLICT);
        }
        List<LedgerEntry> entries = entryRepository.findByTransactionIdOrderByIdAsc(original.getId());
        PostEntryRequest reversal = new PostEntryRequest();
        reversal.setReferenceNo(reversalReference);
        reversal.setOperationType("REVERSAL:" + original.getOperationType());
        reversal.setDescription("Reversal of " + original.getReferenceNo());
        List<LedgerEntryRequest> reversedEntries = new ArrayList<>();
        for (LedgerEntry entriesEntry : entries) {
            LedgerEntryRequest entry = new LedgerEntryRequest();
            entry.setAccountId(entriesEntry.getAccount().getId());
            entry.setDirection(entriesEntry.getDirection() == LedgerEntry.Direction.DEBIT
                    ? LedgerEntry.Direction.CREDIT
                    : LedgerEntry.Direction.DEBIT);
            entry.setAmount(entriesEntry.getAmount());
            entry.setCurrency(entriesEntry.getCurrency());
            reversedEntries.add(entry);
        }
        reversal.setEntries(reversedEntries);
        LedgerTransaction reversalTransaction = post(reversal);
        reversalTransaction.setReversalOfId(original.getId());
        transactionRepository.save(reversalTransaction);
        original.setStatus(LedgerTransaction.Status.REVERSED);
        transactionRepository.save(original);
        return reversalTransaction;
    }
}
