package com.loanmanagement.account.dto;

import com.loanmanagement.account.entity.LedgerEntry.Direction;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LedgerEntryRequest {
    private Long accountId;
    private Long customerId;
    private String accountNumber;
    @NotNull
    private Direction direction;
    @NotNull
    @DecimalMin(value = "0.0001", inclusive = true)
    private BigDecimal amount;
    @NotBlank
    private String currency;
}
