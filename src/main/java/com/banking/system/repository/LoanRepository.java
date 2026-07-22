package com.banking.system.repository;

import com.banking.system.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByCustomer_CustomerId(Long customerId);
    boolean existsByLoanNumber(String loanNumber);
}
