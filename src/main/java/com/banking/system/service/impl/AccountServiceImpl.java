package com.banking.system.service.impl;

import com.banking.system.dto.AccountDTO;
import com.banking.system.entity.Account;
import com.banking.system.entity.Customer;
import com.banking.system.enums.AccountStatus;
import com.banking.system.exception.AccountNotFoundException;
import com.banking.system.exception.CustomerNotFoundException;
import com.banking.system.mapper.AccountMapper;
import com.banking.system.repository.AccountRepository;
import com.banking.system.repository.CustomerRepository;
import com.banking.system.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AccountMapper accountMapper;

    @Override
    @Transactional
    public AccountDTO createAccount(AccountDTO accountDTO) {
        log.info("Creating account for Customer ID: {}", accountDTO.getCustomerId());
        Customer customer = customerRepository.findById(accountDTO.getCustomerId())
                .orElseThrow(() -> {
                    log.error("Customer not found with ID: {}", accountDTO.getCustomerId());
                    return new CustomerNotFoundException("Customer not found with ID: " + accountDTO.getCustomerId());
                });

        Account account = accountMapper.toEntity(accountDTO);
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setStatus(AccountStatus.ACTIVE);
        account.setOpeningDate(LocalDate.now());
        account.setCustomer(customer);

        Account savedAccount = accountRepository.save(account);
        log.info("Account created successfully with ID: {} and Account Number: {}", 
                savedAccount.getAccountId(), savedAccount.getAccountNumber());
        return accountMapper.toDTO(savedAccount);
    }

    @Override
    @Transactional
    public AccountDTO closeAccount(Long accountId) {
        log.info("Closing account with ID: {}", accountId);
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> {
                    log.error("Account not found with ID: {}", accountId);
                    return new AccountNotFoundException("Account not found with ID: " + accountId);
                });

        account.setStatus(AccountStatus.CLOSED);
        Account updatedAccount = accountRepository.save(account);
        log.info("Account with ID: {} closed successfully", accountId);
        return accountMapper.toDTO(updatedAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDTO viewAccount(Long accountId) {
        log.info("Fetching account with ID: {}", accountId);
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> {
                    log.error("Account not found with ID: {}", accountId);
                    return new AccountNotFoundException("Account not found with ID: " + accountId);
                });
        return accountMapper.toDTO(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDTO> viewAllAccounts() {
        log.info("Fetching all accounts");
        return accountRepository.findAll().stream()
                .map(accountMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AccountDTO updateAccount(Long accountId, String branchName) {
        log.info("Updating branch name for account with ID: {} to {}", accountId, branchName);
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> {
                    log.error("Account not found with ID: {}", accountId);
                    return new AccountNotFoundException("Account not found with ID: " + accountId);
                });

        account.setBranchName(branchName);
        Account updatedAccount = accountRepository.save(account);
        log.info("Account branch updated successfully for ID: {}", accountId);
        return accountMapper.toDTO(updatedAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDTO> getAccountsByCustomerId(Long customerId) {
        log.info("Fetching accounts for Customer ID: {}", customerId);
        return accountRepository.findByCustomer_CustomerId(customerId).stream()
                .map(accountMapper::toDTO)
                .collect(Collectors.toList());
    }


    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            // Generate a random 12-digit number (prefix 1000 + 8 random digits)
            accountNumber = "1000" + String.format("%08d", (long) (Math.random() * 100000000L));
        } while (accountRepository.findByAccountNumber(accountNumber).isPresent());
        return accountNumber;
    }
}
