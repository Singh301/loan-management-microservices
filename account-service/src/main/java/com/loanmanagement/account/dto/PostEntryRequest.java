package com.loanmanagement.account.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PostEntryRequest {
    @NotBlank
    @Size(min = 8, max = 100)
    private String referenceNo;
    @NotBlank
    private String operationType;
    @Size(max = 500)
    private String description;
    @Valid
    @NotEmpty
    private List<LedgerEntryRequest> entries;

    public List<LedgerEntryRequest> getEntries() {
        return entries == null ? null : new ArrayList<>(entries);
    }

    public void setEntries(List<LedgerEntryRequest> entries) {
        this.entries = entries == null ? null : new ArrayList<>(entries);
    }
}
