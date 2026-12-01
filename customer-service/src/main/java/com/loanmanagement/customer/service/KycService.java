package com.loanmanagement.customer.service;

import com.loanmanagement.common.exception.DomainException;
import com.loanmanagement.common.exception.ResourceNotFoundException;
import com.loanmanagement.customer.dto.ReviewKycRequest;
import com.loanmanagement.customer.dto.SubmitKycRequest;
import com.loanmanagement.customer.entity.Customer;
import com.loanmanagement.customer.entity.CustomerChangeHistory;
import com.loanmanagement.customer.entity.KycVerification;
import com.loanmanagement.customer.repository.CustomerChangeHistoryRepository;
import com.loanmanagement.customer.repository.CustomerRepository;
import com.loanmanagement.customer.repository.KycVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KycService {
    private final CustomerRepository customerRepository;
    private final KycVerificationRepository kycRepository;
    private final CustomerChangeHistoryRepository historyRepository;

    @Transactional
    public KycVerification submit(Long customerId, SubmitKycRequest request) {
        Customer customer = findCustomer(customerId);
        if (customer.getKycStatus() == Customer.KycStatus.VERIFIED
                && customer.getKycExpiresAt() != null
                && customer.getKycExpiresAt().isAfter(LocalDateTime.now())) {
            throw new DomainException("Customer KYC is already verified",
                    HttpStatus.CONFLICT,
                    "KYC_ALREADY_VERIFIED");
        }

        customer.setKycStatus(Customer.KycStatus.PENDING);
        customer.setKycRejectionReason(null);
        customerRepository.save(customer);

        KycVerification verification = KycVerification.builder()
                .customerId(customerId)
                .status(KycVerification.Status.PENDING)
                .evidenceReference(request.getEvidenceReference())
                .evidenceType(request.getEvidenceType())
                .source(request.getSource())
                .build();
        return kycRepository.save(verification);
    }

    @Transactional
    public KycVerification review(Long customerId, ReviewKycRequest request, String reviewer) {
        Customer customer = findCustomer(customerId);
        KycVerification verification = kycRepository
                .findFirstByCustomerIdOrderBySubmittedAtDesc(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("KycVerification", customerId));

        if (verification.getStatus() != KycVerification.Status.PENDING) {
            throw new DomainException("KYC submission has already been reviewed",
                    HttpStatus.CONFLICT,
                    "KYC_ALREADY_REVIEWED");
        }

        LocalDateTime now = LocalDateTime.now();
        if (request.getDecision() == ReviewKycRequest.Decision.VERIFIED) {
            LocalDateTime expiresAt = request.getExpiresAt() != null
                    ? request.getExpiresAt()
                    : now.plusYears(3);
            verification.setStatus(KycVerification.Status.VERIFIED);
            verification.setVerifiedAt(now);
            verification.setExpiresAt(expiresAt);
            verification.setReviewedBy(reviewer);
            customer.setKycStatus(Customer.KycStatus.VERIFIED);
            customer.setKycVerifiedAt(now);
            customer.setKycExpiresAt(expiresAt);
            customer.setKycReviewedBy(reviewer);
            customer.setKycRejectionReason(null);
        } else {
            if (request.getRejectionReason() == null
                    || request.getRejectionReason().isBlank()) {
                throw new DomainException("Rejection reason is required",
                        HttpStatus.BAD_REQUEST);
            }
            verification.setStatus(KycVerification.Status.REJECTED);
            verification.setReviewedBy(reviewer);
            verification.setRejectionReason(request.getRejectionReason());
            customer.setKycStatus(Customer.KycStatus.REJECTED);
            customer.setKycReviewedBy(reviewer);
            customer.setKycRejectionReason(request.getRejectionReason());
        }

        customerRepository.save(customer);
        KycVerification saved = kycRepository.save(verification);
        historyRepository.save(CustomerChangeHistory.builder()
                .customerId(customerId)
                .changeType("KYC_REVIEW")
                .fieldName("kycStatus")
                .oldValue(Customer.KycStatus.PENDING.name())
                .newValue(customer.getKycStatus().name())
                .actor(reviewer)
                .changeReason(request.getRejectionReason())
                .build());
        return saved;
    }

    @Scheduled(cron = "${KYC_EXPIRY_CRON:0 15 2 * * *}")
    @Transactional
    public int expireOverdueVerifications() {
        int expired = 0;
        for (Customer customer : customerRepository.findAll()) {
            if (customer.getKycStatus() == Customer.KycStatus.VERIFIED
                    && customer.getKycExpiresAt() != null
                    && customer.getKycExpiresAt().isBefore(LocalDateTime.now())) {
                customer.setKycStatus(Customer.KycStatus.EXPIRED);
                customerRepository.save(customer);
                kycRepository.findFirstByCustomerIdOrderBySubmittedAtDesc(customer.getId())
                        .ifPresent(record -> {
                            record.setStatus(KycVerification.Status.EXPIRED);
                            kycRepository.save(record);
                        });
                historyRepository.save(CustomerChangeHistory.builder()
                        .customerId(customer.getId())
                        .changeType("KYC_EXPIRY")
                        .fieldName("kycStatus")
                        .oldValue(Customer.KycStatus.VERIFIED.name())
                        .newValue(Customer.KycStatus.EXPIRED.name())
                        .actor("SYSTEM")
                        .build());
                expired++;
            }
        }
        return expired;
    }

    @Transactional(readOnly = true)
    public List<KycVerification> history(Long customerId) {
        findCustomer(customerId);
        return kycRepository.findByCustomerIdOrderBySubmittedAtDesc(customerId);
    }

    @Transactional(readOnly = true)
    public List<CustomerChangeHistory> changes(Long customerId) {
        findCustomer(customerId);
        return historyRepository.findByCustomerIdOrderByChangedAtDesc(customerId);
    }

    private Customer findCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
    }
}
