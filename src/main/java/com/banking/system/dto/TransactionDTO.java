package com.banking.system.dto;

import com.banking.system.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionDTO {

    private Long transactionId;

    @NotNull(message = "Transaction type is required")
    private TransactionType transactionType;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    private LocalDateTime dateTime;

    @NotNull(message = "Account ID is required")
    private Long accountId;

    private Long relatedAccountId;

    private String accountNumber;
    private String customerName;
    private String accountType;

    private String senderName;
    private String receiverName;
    private String senderAccountNumber;
    private String receiverAccountNumber;
}
