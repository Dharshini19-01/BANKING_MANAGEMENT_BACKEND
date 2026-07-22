package com.banking.system.service;

import com.banking.system.dto.LoanDTO;
import java.util.List;

public interface LoanService {
    LoanDTO applyLoan(LoanDTO loanDTO);
    LoanDTO approveLoan(Long loanId);
    LoanDTO rejectLoan(Long loanId, String reason);
    LoanDTO closeLoan(Long loanId);
    LoanDTO getLoanById(Long loanId);
    List<LoanDTO> getAllLoans();
    List<LoanDTO> getLoansByCustomerId(Long customerId);
}
