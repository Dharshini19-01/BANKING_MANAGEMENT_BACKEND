package com.banking.system.service.impl;

import com.banking.system.dto.TransactionDTO;
import com.banking.system.entity.Account;
import com.banking.system.entity.Transaction;
import com.banking.system.enums.AccountStatus;
import com.banking.system.enums.TransactionType;
import com.banking.system.exception.AccountNotFoundException;
import com.banking.system.exception.InsufficientBalanceException;
import com.banking.system.exception.TransactionFailedException;
import com.banking.system.mapper.TransactionMapper;
import com.banking.system.repository.AccountRepository;
import com.banking.system.repository.TransactionRepository;
import com.banking.system.repository.UserRepository;
import com.banking.system.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionMapper transactionMapper;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public TransactionDTO deposit(Long accountId, BigDecimal amount) {
        log.info("Processing deposit. Account ID: {}, Amount: {}", accountId, amount);
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.error("Deposit failed. Amount must be positive: {}", amount);
            throw new TransactionFailedException("Deposit amount must be positive");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> {
                    log.error("Account not found with ID: {}", accountId);
                    return new AccountNotFoundException("Account not found with ID: " + accountId);
                });

        if (account.getStatus() != AccountStatus.ACTIVE) {
            log.error("Deposit failed. Account ID {} is not active. Status: {}", accountId, account.getStatus());
            throw new TransactionFailedException("Deposit failed. Account is " + account.getStatus());
        }

        // Update balance
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        // Save transaction
        Transaction transaction = Transaction.builder()
                .transactionType(TransactionType.DEPOSIT)
                .amount(amount)
                .dateTime(LocalDateTime.now())
                .account(account)
                .build();
        Transaction savedTransaction = transactionRepository.save(transaction);

        log.info("Deposit of {} to Account ID {} successful. New balance: {}", amount, accountId, account.getBalance());
        return enrichTransactionDTO(savedTransaction);
    }

    @Override
    @Transactional
    public TransactionDTO withdraw(Long accountId, BigDecimal amount) {
        log.info("Processing withdrawal. Account ID: {}, Amount: {}", accountId, amount);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.error("Withdrawal failed. Amount must be positive: {}", amount);
            throw new TransactionFailedException("Withdrawal amount must be positive");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> {
                    log.error("Account not found with ID: {}", accountId);
                    return new AccountNotFoundException("Account not found with ID: " + accountId);
                });

        if (account.getStatus() != AccountStatus.ACTIVE) {
            log.error("Withdrawal failed. Account ID {} is not active. Status: {}", accountId, account.getStatus());
            throw new TransactionFailedException("Withdrawal failed. Account is " + account.getStatus());
        }

        if (account.getBalance().compareTo(amount) < 0) {
            log.error("Withdrawal failed. Insufficient balance in Account ID: {}. Current: {}, Requested: {}",
                    accountId, account.getBalance(), amount);
            throw new InsufficientBalanceException("Insufficient balance in account. Current: " + account.getBalance());
        }

        // Update balance
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        // Save transaction
        Transaction transaction = Transaction.builder()
                .transactionType(TransactionType.WITHDRAW)
                .amount(amount)
                .dateTime(LocalDateTime.now())
                .account(account)
                .build();
        Transaction savedTransaction = transactionRepository.save(transaction);

        log.info("Withdrawal of {} from Account ID {} successful. New balance: {}", amount, accountId, account.getBalance());
        return enrichTransactionDTO(savedTransaction);
    }

    @Override
    @Transactional
    public List<TransactionDTO> moneyTransfer(Long senderAccountId, Long receiverAccountId, String receiverAccountNumber, BigDecimal amount) {
        log.info("Processing transfer. Sender Account ID: {}, Receiver Account ID: {}, Receiver Account Number: {}, Amount: {}",
                senderAccountId, receiverAccountId, receiverAccountNumber, amount);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.error("Transfer failed. Amount must be positive: {}", amount);
            throw new TransactionFailedException("Transfer amount must be positive");
        }

        Account senderAccount = accountRepository.findById(senderAccountId)
                .orElseThrow(() -> {
                    log.error("Sender account not found with ID: {}", senderAccountId);
                    return new AccountNotFoundException("Sender account not found with ID: " + senderAccountId);
                });

        Account receiverAccount;
        if (receiverAccountId != null) {
            receiverAccount = accountRepository.findById(receiverAccountId)
                    .orElseThrow(() -> {
                        log.error("Receiver account not found with ID: {}", receiverAccountId);
                        return new AccountNotFoundException("Receiver account not found with ID: " + receiverAccountId);
                    });
        } else if (receiverAccountNumber != null && !receiverAccountNumber.trim().isEmpty()) {
            receiverAccount = accountRepository.findByAccountNumber(receiverAccountNumber.trim())
                    .orElseThrow(() -> {
                        log.error("Receiver account not found with Account Number: {}", receiverAccountNumber);
                        return new AccountNotFoundException("Receiver account not found with account number: " + receiverAccountNumber);
                    });
        } else {
            log.error("Transfer failed. Receiver ID or Account Number must be provided");
            throw new TransactionFailedException("Receiver Account ID or Account Number is required");
        }

        if (senderAccount.getAccountId().equals(receiverAccount.getAccountId())) {
            log.error("Transfer failed. Sender and Receiver accounts are the same: {}", senderAccount.getAccountId());
            throw new TransactionFailedException("Cannot transfer money to the same account");
        }

        if (senderAccount.getStatus() != AccountStatus.ACTIVE) {
            log.error("Transfer failed. Sender Account ID {} is not active. Status: {}", senderAccountId, senderAccount.getStatus());
            throw new TransactionFailedException("Transfer failed. Sender account is " + senderAccount.getStatus());
        }

        if (receiverAccount.getStatus() != AccountStatus.ACTIVE) {
            log.error("Transfer failed. Receiver Account ID {} is not active. Status: {}", receiverAccountId, receiverAccount.getStatus());
            throw new TransactionFailedException("Transfer failed. Receiver account is " + receiverAccount.getStatus());
        }

        if (senderAccount.getBalance().compareTo(amount) < 0) {
            log.error("Transfer failed. Insufficient balance in Sender Account ID: {}. Current: {}, Requested: {}",
                    senderAccountId, senderAccount.getBalance(), amount);
            throw new InsufficientBalanceException("Insufficient balance in sender account. Current: " + senderAccount.getBalance());
        }

        // Perform Transfer
        senderAccount.setBalance(senderAccount.getBalance().subtract(amount));
        receiverAccount.setBalance(receiverAccount.getBalance().add(amount));

        accountRepository.save(senderAccount);
        accountRepository.save(receiverAccount);

        // Save Transaction for Sender (Debit)
        Transaction senderTx = Transaction.builder()
                .transactionType(TransactionType.TRANSFER_OUT)
                .amount(amount)
                .dateTime(LocalDateTime.now())
                .account(senderAccount)
                .relatedAccountId(receiverAccount.getAccountId())
                .build();

        // Save Transaction for Receiver (Credit)
        Transaction receiverTx = Transaction.builder()
                .transactionType(TransactionType.TRANSFER_IN)
                .amount(amount)
                .dateTime(LocalDateTime.now())
                .account(receiverAccount)
                .relatedAccountId(senderAccountId)
                .build();

        Transaction savedSenderTx = transactionRepository.save(senderTx);
        Transaction savedReceiverTx = transactionRepository.save(receiverTx);

        log.info("Transfer of {} from Account ID {} to Account ID {} completed successfully.",
                amount, senderAccountId, receiverAccountId);

        return Arrays.asList(
                enrichTransactionDTO(savedSenderTx),
                enrichTransactionDTO(savedReceiverTx)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionHistory(Long accountId) {
        log.info("Fetching transaction history for Account ID: {}", accountId);

        String email = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        com.banking.system.entity.User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new TransactionFailedException("User not found"));

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with ID: " + accountId));

        if (currentUser.getRole() == com.banking.system.enums.Role.ROLE_CUSTOMER) {
            if (currentUser.getCustomer() == null || !account.getCustomer().getCustomerId().equals(currentUser.getCustomer().getCustomerId())) {
                log.error("Access denied. Customer ID {} tried to view history for Account ID {}", 
                        currentUser.getCustomer() != null ? currentUser.getCustomer().getCustomerId() : null, accountId);
                throw new TransactionFailedException("Access denied. You can only view transactions for your own accounts.");
            }
        }

        return transactionRepository.findByAccount_AccountIdOrderByDateTimeDesc(accountId).stream()
                .map(this::enrichTransactionDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> searchByCustomerName(String customerName) {
        log.info("Searching transactions by customer name: {}", customerName);

        String email = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        com.banking.system.entity.User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new TransactionFailedException("User not found"));

        if (currentUser.getRole() == com.banking.system.enums.Role.ROLE_CUSTOMER) {
            if (currentUser.getCustomer() == null) {
                return java.util.Collections.emptyList();
            }
            return transactionRepository.findByAccount_Customer_CustomerIdOrderByDateTimeDesc(currentUser.getCustomer().getCustomerId()).stream()
                    .map(this::enrichTransactionDTO)
                    .collect(Collectors.toList());
        }

        if (customerName == null || customerName.trim().isEmpty()) {
            return transactionRepository.findAll().stream()
                    .sorted((t1, t2) -> t2.getDateTime().compareTo(t1.getDateTime()))
                    .map(this::enrichTransactionDTO)
                    .collect(Collectors.toList());
        }
        return transactionRepository.findByAccount_Customer_FirstNameContainingIgnoreCase(customerName).stream()
                .sorted((t1, t2) -> t2.getDateTime().compareTo(t1.getDateTime()))
                .map(this::enrichTransactionDTO)
                .collect(Collectors.toList());
    }

    private TransactionDTO enrichTransactionDTO(Transaction transaction) {
        TransactionDTO dto = transactionMapper.toDTO(transaction);
        if (transaction.getAccount() != null) {
            dto.setAccountNumber(transaction.getAccount().getAccountNumber());
            if (transaction.getAccount().getCustomer() != null) {
                dto.setCustomerName(transaction.getAccount().getCustomer().getFirstName() + " " + transaction.getAccount().getCustomer().getLastName());
            }
            if (transaction.getAccount().getAccountType() != null) {
                dto.setAccountType(transaction.getAccount().getAccountType().name());
            }
        }

        if ((transaction.getTransactionType() == TransactionType.TRANSFER_IN || transaction.getTransactionType() == TransactionType.TRANSFER_OUT || transaction.getTransactionType() == TransactionType.TRANSFER)
                && transaction.getRelatedAccountId() != null) {
            Optional<Account> relatedOpt = accountRepository.findById(transaction.getRelatedAccountId());
            if (relatedOpt.isPresent()) {
                Account relatedAcc = relatedOpt.get();
                if (transaction.getTransactionType() == TransactionType.TRANSFER_OUT || transaction.getTransactionType() == TransactionType.TRANSFER) {
                    dto.setSenderAccountNumber(transaction.getAccount().getAccountNumber());
                    if (transaction.getAccount().getCustomer() != null) {
                        dto.setSenderName(transaction.getAccount().getCustomer().getFirstName() + " " + transaction.getAccount().getCustomer().getLastName());
                    }
                    dto.setReceiverAccountNumber(relatedAcc.getAccountNumber());
                    if (relatedAcc.getCustomer() != null) {
                        dto.setReceiverName(relatedAcc.getCustomer().getFirstName() + " " + relatedAcc.getCustomer().getLastName());
                    }
                } else {
                    dto.setSenderAccountNumber(relatedAcc.getAccountNumber());
                    if (relatedAcc.getCustomer() != null) {
                        dto.setSenderName(relatedAcc.getCustomer().getFirstName() + " " + relatedAcc.getCustomer().getLastName());
                    }
                    dto.setReceiverAccountNumber(transaction.getAccount().getAccountNumber());
                    if (transaction.getAccount().getCustomer() != null) {
                        dto.setReceiverName(transaction.getAccount().getCustomer().getFirstName() + " " + transaction.getAccount().getCustomer().getLastName());
                    }
                }
            }
        }
        return dto;
    }
}
