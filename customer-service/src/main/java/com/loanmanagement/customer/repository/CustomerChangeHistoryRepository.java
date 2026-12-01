package com.loanmanagement.customer.repository;

import com.loanmanagement.customer.entity.CustomerChangeHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerChangeHistoryRepository
        extends JpaRepository<CustomerChangeHistory, Long> {
    List<CustomerChangeHistory> findByCustomerIdOrderByChangedAtDesc(Long customerId);
}
