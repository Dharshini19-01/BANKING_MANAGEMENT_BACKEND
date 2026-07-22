package com.banking.system.controller;

import com.banking.system.dto.AccountDTO;
import com.banking.system.dto.ResponseWrapper;
import com.banking.system.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<ResponseWrapper<AccountDTO>> createAccount(@Valid @RequestBody AccountDTO accountDTO) {
        AccountDTO createdAccount = accountService.createAccount(accountDTO);
        return new ResponseEntity<>(
                ResponseWrapper.success(createdAccount, "Account created successfully"),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<ResponseWrapper<AccountDTO>> closeAccount(@PathVariable Long id) {
        AccountDTO closedAccount = accountService.closeAccount(id);
        return ResponseEntity.ok(ResponseWrapper.success(closedAccount, "Account closed successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<AccountDTO>> viewAccount(@PathVariable Long id) {
        AccountDTO accountDTO = accountService.viewAccount(id);
        return ResponseEntity.ok(ResponseWrapper.success(accountDTO, "Account fetched successfully"));
    }

    @GetMapping
    public ResponseEntity<ResponseWrapper<List<AccountDTO>>> viewAllAccounts() {
        List<AccountDTO> accounts = accountService.viewAllAccounts();
        return ResponseEntity.ok(ResponseWrapper.success(accounts, "All accounts fetched successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<AccountDTO>> updateAccountBranch(
            @PathVariable Long id,
            @RequestParam String branchName) {
        AccountDTO updatedAccount = accountService.updateAccount(id, branchName);
        return ResponseEntity.ok(ResponseWrapper.success(updatedAccount, "Account branch updated successfully"));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ResponseWrapper<List<AccountDTO>>> getAccountsByCustomerId(@PathVariable Long customerId) {
        List<AccountDTO> accounts = accountService.getAccountsByCustomerId(customerId);
        return ResponseEntity.ok(ResponseWrapper.success(accounts, "Customer accounts fetched successfully"));
    }
}
