package com.banking.system.service.impl;

import com.banking.system.dto.LoanDTO;
import com.banking.system.entity.Customer;
import com.banking.system.entity.Loan;
import com.banking.system.enums.LoanStatus;
import com.banking.system.exception.CustomerNotFoundException;
import com.banking.system.exception.LoanDeclinedException;
import com.banking.system.mapper.LoanMapper;
import com.banking.system.repository.CustomerRepository;
import com.banking.system.repository.LoanRepository;
import com.banking.system.service.LoanService;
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
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final LoanMapper loanMapper;

    @Override
    @Transactional
    public LoanDTO applyLoan(LoanDTO loanDTO) {
        log.info("Applying for a loan of type: {} for Customer ID: {}", loanDTO.getLoanType(), loanDTO.getCustomerId());
        Customer customer = customerRepository.findById(loanDTO.getCustomerId())
                .orElseThrow(() -> {
                    log.error("Customer not found with ID: {}", loanDTO.getCustomerId());
                    return new CustomerNotFoundException("Customer not found with ID: " + loanDTO.getCustomerId());
                });

        Loan loan = loanMapper.toEntity(loanDTO);
        loan.setLoanNumber(generateUniqueLoanNumber());
        loan.setLoanStatus(LoanStatus.PENDING);
        loan.setAppliedDate(LocalDate.now());
        loan.setCustomer(customer);

        // If interest rate is not specified or 0, set defaults based on loan type
        if (loan.getInterestRate() <= 0.0) {
            double defaultRate = switch (loan.getLoanType()) {
                case PERSONAL -> 12.0;
                case HOME -> 8.5;
                case EDUCATIONAL -> 7.5;
                case BUSINESS -> 15.0;
                case AGRICULTURE -> 5.0;
            };
            loan.setInterestRate(defaultRate);
        }

        Loan savedLoan = loanRepository.save(loan);
        log.info("Loan application submitted. ID: {}, Loan Number: {}", savedLoan.getLoanId(), savedLoan.getLoanNumber());
        return enrichLoanDTO(savedLoan);
    }

    @Override
    @Transactional
    public LoanDTO approveLoan(Long loanId) {
        log.info("Approving loan with ID: {}", loanId);
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> {
                    log.error("Loan not found with ID: {}", loanId);
                    return new LoanDeclinedException("Loan not found with ID: " + loanId);
                });

        if (loan.getLoanStatus() != LoanStatus.PENDING) {
            log.error("Loan approval failed. Loan ID {} is in state: {}", loanId, loan.getLoanStatus());
            throw new LoanDeclinedException("Only PENDING loans can be approved. Current status: " + loan.getLoanStatus());
        }

        loan.setLoanStatus(LoanStatus.APPROVED);
        Loan updatedLoan = loanRepository.save(loan);
        log.info("Loan with ID: {} approved successfully", loanId);
        return enrichLoanDTO(updatedLoan);
    }

    @Override
    @Transactional
    public LoanDTO rejectLoan(Long loanId, String reason) {
        log.info("Rejecting loan with ID: {}. Reason: {}", loanId, reason);
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> {
                    log.error("Loan not found with ID: {}", loanId);
                    return new LoanDeclinedException("Loan not found with ID: " + loanId);
                });

        if (loan.getLoanStatus() != LoanStatus.PENDING) {
            log.error("Loan rejection failed. Loan ID {} is in state: {}", loanId, loan.getLoanStatus());
            throw new LoanDeclinedException("Only PENDING loans can be rejected. Current status: " + loan.getLoanStatus());
        }

        loan.setLoanStatus(LoanStatus.REJECTED);
        loan.setRejectionReason(reason);
        Loan updatedLoan = loanRepository.save(loan);
        log.info("Loan with ID: {} rejected. Reason: {}", loanId, reason);
        return enrichLoanDTO(updatedLoan);
    }

    @Override
    @Transactional
    public LoanDTO closeLoan(Long loanId) {
        log.info("Closing loan with ID: {}", loanId);
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> {
                    log.error("Loan not found with ID: {}", loanId);
                    return new LoanDeclinedException("Loan not found with ID: " + loanId);
                });

        if (loan.getLoanStatus() != LoanStatus.APPROVED) {
            log.error("Loan closure failed. Loan ID {} status is: {}", loanId, loan.getLoanStatus());
            throw new LoanDeclinedException("Only APPROVED loans can be closed. Current status: " + loan.getLoanStatus());
        }

        loan.setLoanStatus(LoanStatus.CLOSED);
        Loan updatedLoan = loanRepository.save(loan);
        log.info("Loan with ID: {} closed successfully", loanId);
        return enrichLoanDTO(updatedLoan);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanDTO getLoanById(Long loanId) {
        log.info("Fetching loan with ID: {}", loanId);
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> {
                    log.error("Loan not found with ID: {}", loanId);
                    return new LoanDeclinedException("Loan not found with ID: " + loanId);
                });
        return enrichLoanDTO(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDTO> getAllLoans() {
        log.info("Fetching all loans");
        return loanRepository.findAll().stream()
                .map(this::enrichLoanDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDTO> getLoansByCustomerId(Long customerId) {
        log.info("Fetching loans for Customer ID: {}", customerId);
        return loanRepository.findByCustomer_CustomerId(customerId).stream()
                .map(this::enrichLoanDTO)
                .collect(Collectors.toList());
    }

    private LoanDTO enrichLoanDTO(Loan loan) {
        LoanDTO dto = loanMapper.toDTO(loan);
        if (loan.getCustomer() != null) {
            dto.setCustomerName(loan.getCustomer().getFirstName() + " " + loan.getCustomer().getLastName());
        }
        return dto;
    }

    private String generateUniqueLoanNumber() {
        String loanNumber;
        do {
            // Generate a unique loan number (e.g., LN-XXXXXXXX)
            loanNumber = "LN-" + String.format("%08d", (long) (Math.random() * 100000000L));
        } while (loanRepository.existsByLoanNumber(loanNumber));
        return loanNumber;
    }
}
