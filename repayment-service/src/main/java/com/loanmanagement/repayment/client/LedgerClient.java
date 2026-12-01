package com.loanmanagement.repayment.client;

import com.loanmanagement.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "account-service", path = "/api/v1/ledger")
public interface LedgerClient {
    @PostMapping("/transactions")
    ApiResponse<Map<String, Object>> post(@RequestBody LedgerPostRequest request);

    @PostMapping("/transactions/{referenceNo}/reverse")
    ApiResponse<Map<String, Object>> reverse(
            @PathVariable("referenceNo") String referenceNo,
            @RequestParam("reversalReference") String reversalReference);
}
