package com.loanmanagement.auth.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StepUpResponse {
    private String stepUpToken;
    private String action;
    private long expiresIn;
}
