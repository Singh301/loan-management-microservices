package com.loanmanagement.customer.repository;

import com.loanmanagement.customer.entity.KycVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KycVerificationRepository extends JpaRepository<KycVerification, Long> {
    List<KycVerification> findByCustomerIdOrderBySubmittedAtDesc(Long customerId);
    Optional<KycVerification> findFirstByCustomerIdOrderBySubmittedAtDesc(Long customerId);
}
