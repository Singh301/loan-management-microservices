package com.loanmanagement.customer.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "kyc_verifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KycVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(name = "evidence_reference")
    private String evidenceReference;
    @Column(name = "evidence_type")
    private String evidenceType;
    private String source;
    @Column(name = "reviewed_by")
    private String reviewedBy;
    @Column(name = "rejection_reason")
    private String rejectionReason;
    @Column(name = "submitted_at", updatable = false)
    @Builder.Default
    private LocalDateTime submittedAt = LocalDateTime.now();
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    public enum Status { PENDING, VERIFIED, REJECTED, EXPIRED }
}
