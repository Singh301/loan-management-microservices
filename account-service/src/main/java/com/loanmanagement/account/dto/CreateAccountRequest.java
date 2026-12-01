package com.loanmanagement.account.dto;

import com.loanmanagement.account.entity.BankAccount.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAccountRequest {
    @NotNull
    private Long customerId;
    @NotBlank
    @Size(max = 34)
    private String accountNumber;
    @NotNull
    private AccountType accountType;
    @NotBlank
    @Size(min = 3, max = 3)
    private String currency;
}
