package com.banking.system.controller;

import com.banking.system.dto.*;
import com.banking.system.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    public ResponseEntity<ResponseWrapper<TransactionDTO>> deposit(@Valid @RequestBody DepositRequest request) {
        TransactionDTO transactionDTO = transactionService.deposit(request.getAccountId(), request.getAmount());
        return ResponseEntity.ok(ResponseWrapper.success(transactionDTO, "Deposit successful"));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ResponseWrapper<TransactionDTO>> withdraw(@Valid @RequestBody WithdrawRequest request) {
        TransactionDTO transactionDTO = transactionService.withdraw(request.getAccountId(), request.getAmount());
        return ResponseEntity.ok(ResponseWrapper.success(transactionDTO, "Withdrawal successful"));
    }

    @PostMapping("/transfer")
    public ResponseEntity<ResponseWrapper<List<TransactionDTO>>> transfer(@Valid @RequestBody TransferRequest request) {
        List<TransactionDTO> transactions = transactionService.moneyTransfer(
                request.getSenderAccountId(),
                request.getReceiverAccountId(),
                request.getReceiverAccountNumber(),
                request.getAmount()
        );
        return ResponseEntity.ok(ResponseWrapper.success(transactions, "Transfer successful"));
    }

    @GetMapping("/history/{accountId}")
    public ResponseEntity<ResponseWrapper<List<TransactionDTO>>> getTransactionHistory(@PathVariable Long accountId) {
        List<TransactionDTO> history = transactionService.getTransactionHistory(accountId);
        return ResponseEntity.ok(ResponseWrapper.success(history, "Transaction history fetched successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ResponseWrapper<List<TransactionDTO>>> searchByCustomerName(@RequestParam String customerName) {
        List<TransactionDTO> transactions = transactionService.searchByCustomerName(customerName);
        return ResponseEntity.ok(ResponseWrapper.success(transactions, "Transactions fetched successfully for customer: " + customerName));
    }
}
