package com.loanmanagement.customer.service;

import com.loanmanagement.customer.dto.ReviewKycRequest;
import com.loanmanagement.customer.entity.Customer;
import com.loanmanagement.customer.entity.KycVerification;
import com.loanmanagement.customer.repository.CustomerChangeHistoryRepository;
import com.loanmanagement.customer.repository.CustomerRepository;
import com.loanmanagement.customer.repository.KycVerificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KycServiceTest {
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private KycVerificationRepository kycRepository;
    @Mock
    private CustomerChangeHistoryRepository historyRepository;

    private KycService service;

    @BeforeEach
    void setUp() {
        service = new KycService(
                customerRepository, kycRepository, historyRepository);
    }

    @Test
    void shouldVerifyPendingKyc() {
        Customer customer = Customer.builder()
                .id(1L)
                .fullName("Test User")
                .email("test@example.com")
                .phone("9999999999")
                .kycStatus(Customer.KycStatus.PENDING)
                .build();
        KycVerification pending = KycVerification.builder()
                .customerId(1L)
                .status(KycVerification.Status.PENDING)
                .build();
        ReviewKycRequest request = new ReviewKycRequest();
        request.setDecision(ReviewKycRequest.Decision.VERIFIED);
        request.setExpiresAt(LocalDateTime.now().plusYears(1));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(kycRepository.findFirstByCustomerIdOrderBySubmittedAtDesc(1L))
                .thenReturn(Optional.of(pending));
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(kycRepository.save(any(KycVerification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        KycVerification result = service.review(1L, request, "reviewer");

        assertEquals(KycVerification.Status.VERIFIED, result.getStatus());
        assertEquals(Customer.KycStatus.VERIFIED, customer.getKycStatus());
    }
}
