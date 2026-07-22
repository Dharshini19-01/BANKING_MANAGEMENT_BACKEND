package com.banking.system.service;

import com.banking.system.dto.AccountDTO;

import java.util.List;

public interface AccountService {
    AccountDTO createAccount(AccountDTO accountDTO);
    AccountDTO closeAccount(Long accountId);
    AccountDTO viewAccount(Long accountId);
    List<AccountDTO> viewAllAccounts();
    AccountDTO updateAccount(Long accountId, String branchName);
    List<AccountDTO> getAccountsByCustomerId(Long customerId);
}
