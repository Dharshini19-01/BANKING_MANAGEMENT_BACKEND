package com.banking.system.controller;

import com.banking.system.dto.LoanDTO;
import com.banking.system.dto.RejectLoanRequest;
import com.banking.system.dto.ResponseWrapper;
import com.banking.system.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping("/apply")
    public ResponseEntity<ResponseWrapper<LoanDTO>> applyLoan(@Valid @RequestBody LoanDTO loanDTO) {
        LoanDTO appliedLoan = loanService.applyLoan(loanDTO);
        return new ResponseEntity<>(
                ResponseWrapper.success(appliedLoan, "Loan application submitted successfully"),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ResponseWrapper<LoanDTO>> approveLoan(@PathVariable Long id) {
        LoanDTO approvedLoan = loanService.approveLoan(id);
        return ResponseEntity.ok(ResponseWrapper.success(approvedLoan, "Loan approved successfully"));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ResponseWrapper<LoanDTO>> rejectLoan(
            @PathVariable Long id,
            @Valid @RequestBody RejectLoanRequest rejectRequest) {
        LoanDTO rejectedLoan = loanService.rejectLoan(id, rejectRequest.getReason());
        return ResponseEntity.ok(ResponseWrapper.success(rejectedLoan, "Loan rejected successfully"));
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<ResponseWrapper<LoanDTO>> closeLoan(@PathVariable Long id) {
        LoanDTO closedLoan = loanService.closeLoan(id);
        return ResponseEntity.ok(ResponseWrapper.success(closedLoan, "Loan closed successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<LoanDTO>> getLoanById(@PathVariable Long id) {
        LoanDTO loanDTO = loanService.getLoanById(id);
        return ResponseEntity.ok(ResponseWrapper.success(loanDTO, "Loan details fetched successfully"));
    }

    @GetMapping
    public ResponseEntity<ResponseWrapper<List<LoanDTO>>> getAllLoans() {
        List<LoanDTO> loans = loanService.getAllLoans();
        return ResponseEntity.ok(ResponseWrapper.success(loans, "All loans fetched successfully"));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ResponseWrapper<List<LoanDTO>>> getLoansByCustomerId(@PathVariable Long customerId) {
        List<LoanDTO> loans = loanService.getLoansByCustomerId(customerId);
        return ResponseEntity.ok(ResponseWrapper.success(loans, "Customer loans fetched successfully"));
    }
}
