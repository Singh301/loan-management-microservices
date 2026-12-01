package com.loanmanagement.repayment.service;

import com.loanmanagement.common.exception.DomainException;
import com.loanmanagement.common.exception.ResourceNotFoundException;
import com.loanmanagement.repayment.dto.RepaymentRequestDto;
import com.loanmanagement.repayment.entity.EmiSchedule;
import com.loanmanagement.repayment.entity.Repayment;
import com.loanmanagement.repayment.repository.EmiScheduleRepository;
import com.loanmanagement.repayment.repository.RepaymentRepository;
import com.loanmanagement.repayment.client.LedgerClient;
import com.loanmanagement.repayment.client.LedgerPostRequest;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@SuppressFBWarnings(
        value = "EI_EXPOSE_REP2",
        justification = "Spring dependency injection intentionally retains the managed repayment repository beans.")
public class RepaymentService {

    private final RepaymentRepository repaymentRepository;
    private final EmiScheduleRepository emiScheduleRepository;
    private final LedgerClient ledgerClient;

    @Transactional
    public Repayment recordPayment(RepaymentRequestDto request) {
        LocalDate payDate = request.getPaymentDate() != null ? request.getPaymentDate() : LocalDate.now();
        String transactionRef = request.getTransactionRef();
        if (transactionRef != null) {
            transactionRef = transactionRef.trim();
            if (transactionRef.isBlank()) {
                transactionRef = null;
            }
        }

        EmiSchedule schedule = null;
        if (request.getEmiScheduleId() != null) {
            schedule = emiScheduleRepository.findByIdForUpdate(request.getEmiScheduleId())
                    .orElseThrow(() -> new ResourceNotFoundException("EmiSchedule", request.getEmiScheduleId()));

            if (!schedule.getLoanId().equals(request.getLoanId())) {
                throw new DomainException("EMI schedule does not belong to the supplied loan", HttpStatus.BAD_REQUEST);
            }
            if (schedule.getStatus() == EmiSchedule.Status.PAID) {
                throw new DomainException("EMI already paid", HttpStatus.CONFLICT);
            }
        }

        Repayment repayment = Repayment.builder()
                .loanId(request.getLoanId())
                .emiScheduleId(request.getEmiScheduleId())
                .amount(request.getAmount())
                .paymentMode(request.getPaymentMode())
                .transactionRef(transactionRef)
                .paymentDate(payDate)
                .remarks(request.getRemarks())
                .build();

        if (transactionRef == null) {
            repayment = repaymentRepository.save(repayment);
        } else {
            int inserted = repaymentRepository.insertIfAbsent(
                    request.getLoanId(),
                    request.getEmiScheduleId(),
                    request.getAmount(),
                    request.getPaymentMode(),
                    transactionRef,
                    payDate,
                    request.getRemarks());

            if (inserted == 0) {
                throw new DomainException(
                        "Payment transaction already processed",
                        HttpStatus.CONFLICT,
                        "PAYMENT_ALREADY_PROCESSED");
            }

            repayment = repaymentRepository.findByTransactionRef(transactionRef)
                    .orElseThrow(() -> new IllegalStateException("Payment was inserted but could not be reloaded"));
        }

        String ledgerReference = "REPAY-" + repayment.getId() + "-"
                + (transactionRef != null ? transactionRef : UUID.randomUUID());
        LedgerPostRequest ledgerRequest = LedgerPostRequest.builder()
                .referenceNo(ledgerReference)
                .operationType("LOAN_REPAYMENT")
                .description("Repayment for loan " + request.getLoanId())
                .entries(List.of(
                        LedgerPostRequest.LedgerEntryRequest.builder()
                                .accountNumber("LOAN:" + request.getLoanId())
                                .customerId(request.getLoanId())
                                .direction("DEBIT")
                                .amount(request.getAmount())
                                .currency("INR")
                                .build(),
                        LedgerPostRequest.LedgerEntryRequest.builder()
                                .accountNumber("CLEAR:REPAYMENT")
                                .customerId(0L)
                                .direction("CREDIT")
                                .amount(request.getAmount())
                                .currency("INR")
                                .build()))
                .build();
        try {
            ledgerClient.post(ledgerRequest);
        } catch (Exception ex) {
            throw new DomainException("Repayment ledger posting failed",
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "LEDGER_POSTING_FAILED");
        }

        if (schedule != null) {
            BigDecimal totalDue = schedule.getEmiAmount().add(schedule.getLateFee());
            schedule.setPaidAmount(request.getAmount());
            schedule.setPaidDate(payDate);
            schedule.setStatus(request.getAmount().compareTo(totalDue) >= 0
                    ? EmiSchedule.Status.PAID
                    : EmiSchedule.Status.PARTIALLY_PAID);
            emiScheduleRepository.save(schedule);
        }

        log.info("Repayment recorded: loan={}, amount={}", request.getLoanId(), request.getAmount());
        return repayment;
    }

    @Transactional(readOnly = true)
    public List<Repayment> getByLoan(Long loanId) {
        return repaymentRepository.findByLoanIdOrderByPaymentDateDesc(loanId);
    }

    @Transactional
    public BigDecimal calculateForeclosureAmount(Long loanId) {
        List<EmiSchedule> pending = emiScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId)
                .stream()
                .filter(s -> s.getStatus() != EmiSchedule.Status.PAID)
                .toList();

        return pending.stream()
                .map(s -> s.getPrincipalComponent().add(s.getLateFee()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
