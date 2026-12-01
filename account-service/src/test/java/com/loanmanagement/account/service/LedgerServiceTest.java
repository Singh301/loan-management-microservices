package com.loanmanagement.account.service;

import com.loanmanagement.account.dto.LedgerEntryRequest;
import com.loanmanagement.account.dto.PostEntryRequest;
import com.loanmanagement.account.entity.LedgerEntry;
import com.loanmanagement.account.repository.BankAccountRepository;
import com.loanmanagement.account.repository.LedgerEntryRepository;
import com.loanmanagement.account.repository.LedgerTransactionRepository;
import com.loanmanagement.common.exception.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class LedgerServiceTest {
    private LedgerService service;

    @BeforeEach
    void setUp() {
        service = new LedgerService(mock(BankAccountRepository.class),
                mock(LedgerTransactionRepository.class),
                mock(LedgerEntryRepository.class));
    }

    @Test
    void rejectsUnbalancedTransaction() {
        PostEntryRequest request = new PostEntryRequest();
        request.setReferenceNo("TXN-000001");
        request.setOperationType("DISBURSEMENT");
        request.setEntries(List.of(entry(1L, LedgerEntry.Direction.DEBIT, "100.00"),
                entry(2L, LedgerEntry.Direction.CREDIT, "90.00")));

        assertThrows(DomainException.class, () -> service.post(request));
    }

    private LedgerEntryRequest entry(Long accountId, LedgerEntry.Direction direction,
            String amount) {
        LedgerEntryRequest entry = new LedgerEntryRequest();
        entry.setAccountId(accountId);
        entry.setDirection(direction);
        entry.setAmount(new BigDecimal(amount));
        entry.setCurrency("INR");
        return entry;
    }
}
