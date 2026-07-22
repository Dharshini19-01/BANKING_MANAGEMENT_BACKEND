package com.banking.system.dto;

import com.banking.system.enums.AccountStatus;
import com.banking.system.enums.AccountType;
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
public class AccountDTO {

    private Long accountId;

    private String accountNumber;

    private String customerName;

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    @Builder.Default
    @PositiveOrZero(message = "Initial balance must be zero or positive")
    private BigDecimal balance = BigDecimal.ZERO;

    private AccountStatus status;

    private LocalDate openingDate;

    @NotBlank(message = "Branch name is required")
    @Size(max = 100, message = "Branch name must be up to 100 characters")
    private String branchName;

    @NotNull(message = "Customer ID is required")
    private Long customerId;
}
