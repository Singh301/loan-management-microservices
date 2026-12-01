package com.loanmanagement.account.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ledger_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LedgerTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_no", nullable = false, unique = true, length = 100)
    private String referenceNo;

    @Column(name = "operation_type", nullable = false, length = 50)
    private String operationType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.POSTED;

    @Column(name = "reversal_of_id")
    private Long reversalOfId;

    @Column(length = 500)
    private String description;

    @Column(name = "posted_at", updatable = false)
    @Builder.Default
    private LocalDateTime postedAt = LocalDateTime.now();

    public enum Status { POSTED, REVERSED }
}
