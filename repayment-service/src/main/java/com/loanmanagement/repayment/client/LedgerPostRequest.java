package com.loanmanagement.repayment.client;

import java.math.BigDecimal;
import java.util.List;

public class LedgerPostRequest {
    private final String referenceNo;
    private final String operationType;
    private final String description;
    private final List<LedgerEntryRequest> entries;

    private LedgerPostRequest(Builder builder) {
        this.referenceNo = builder.referenceNo;
        this.operationType = builder.operationType;
        this.description = builder.description;
        this.entries = builder.entries == null
                ? List.of()
                : List.copyOf(builder.entries);
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getReferenceNo() { return referenceNo; }
    public String getOperationType() { return operationType; }
    public String getDescription() { return description; }
    public List<LedgerEntryRequest> getEntries() { return entries; }

    public static class Builder {
        private String referenceNo;
        private String operationType;
        private String description;
        private List<LedgerEntryRequest> entries;

        public Builder referenceNo(String value) {
            referenceNo = value;
            return this;
        }
        public Builder operationType(String value) {
            operationType = value;
            return this;
        }
        public Builder description(String value) {
            description = value;
            return this;
        }
        public Builder entries(List<LedgerEntryRequest> value) {
            entries = value == null ? List.of() : List.copyOf(value);
            return this;
        }
        public LedgerPostRequest build() {
            return new LedgerPostRequest(this);
        }
    }

    public static class LedgerEntryRequest {
        private final Long accountId;
        private final Long customerId;
        private final String accountNumber;
        private final String direction;
        private final BigDecimal amount;
        private final String currency;

        private LedgerEntryRequest(EntryBuilder builder) {
            accountId = builder.accountId;
            customerId = builder.customerId;
            accountNumber = builder.accountNumber;
            direction = builder.direction;
            amount = builder.amount;
            currency = builder.currency;
        }
        public static EntryBuilder builder() { return new EntryBuilder(); }
        public Long getAccountId() { return accountId; }
        public Long getCustomerId() { return customerId; }
        public String getAccountNumber() { return accountNumber; }
        public String getDirection() { return direction; }
        public BigDecimal getAmount() { return amount; }
        public String getCurrency() { return currency; }

        public static class EntryBuilder {
            private Long accountId;
            private Long customerId;
            private String accountNumber;
            private String direction;
            private BigDecimal amount;
            private String currency;
            public EntryBuilder accountId(Long value) {
                accountId = value;
                return this;
            }
            public EntryBuilder customerId(Long value) {
                customerId = value;
                return this;
            }
            public EntryBuilder accountNumber(String value) {
                accountNumber = value;
                return this;
            }
            public EntryBuilder direction(String value) {
                direction = value;
                return this;
            }
            public EntryBuilder amount(BigDecimal value) {
                amount = value;
                return this;
            }
            public EntryBuilder currency(String value) {
                currency = value;
                return this;
            }
            public LedgerEntryRequest build() {
                return new LedgerEntryRequest(this);
            }
        }
    }
}
