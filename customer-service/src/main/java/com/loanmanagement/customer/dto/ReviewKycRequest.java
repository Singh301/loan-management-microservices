package com.loanmanagement.customer.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ReviewKycRequest {
    @NotNull
    private Decision decision;
    @Size(max = 500)
    private String rejectionReason;
    @Future
    private LocalDateTime expiresAt;

    public enum Decision { VERIFIED, REJECTED }
}
