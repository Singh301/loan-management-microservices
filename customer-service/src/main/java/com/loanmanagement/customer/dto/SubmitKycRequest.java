package com.loanmanagement.customer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubmitKycRequest {
    @NotBlank
    @Size(max = 255)
    private String evidenceReference;
    @NotBlank
    @Size(max = 50)
    private String evidenceType;
    @NotBlank
    @Size(max = 100)
    private String source;
}
