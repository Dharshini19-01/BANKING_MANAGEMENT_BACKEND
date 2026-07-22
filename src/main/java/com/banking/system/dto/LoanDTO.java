package com.banking.system.dto;

import com.banking.system.enums.LoanStatus;
import com.banking.system.enums.LoanType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanDTO {

    private Long loanId;

    private String loanNumber;

    @NotNull(message = "Loan type is required")
    private LoanType loanType;

    @NotNull(message = "Loan amount is required")
    @Positive(message = "Loan amount must be positive")
    private BigDecimal loanAmount;

    @PositiveOrZero(message = "Interest rate must be positive or zero")
    private double interestRate;

    @Min(value = 1, message = "Loan tenure must be at least 1 month")
    private int loanTenureMonths;

    private LoanStatus loanStatus;

    private String rejectionReason;

    private LocalDate appliedDate;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    private String customerName;
}
