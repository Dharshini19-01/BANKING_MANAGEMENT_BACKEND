package com.banking.system.service;

import com.banking.system.dto.TransactionDTO;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionService {
    TransactionDTO deposit(Long accountId, BigDecimal amount);
    TransactionDTO withdraw(Long accountId, BigDecimal amount);
    List<TransactionDTO> moneyTransfer(Long senderAccountId, Long receiverAccountId, String receiverAccountNumber, BigDecimal amount);
    List<TransactionDTO> getTransactionHistory(Long accountId);
    List<TransactionDTO> searchByCustomerName(String customerName);
}
