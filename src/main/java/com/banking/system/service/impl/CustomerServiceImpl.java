package com.banking.system.service.impl;

import com.banking.system.dto.CustomerDTO;
import com.banking.system.dto.SignupRequest;
import com.banking.system.entity.Customer;
import com.banking.system.entity.User;
import com.banking.system.exception.CustomerNotFoundException;
import com.banking.system.exception.TransactionFailedException;
import com.banking.system.enums.Role;
import com.banking.system.mapper.CustomerMapper;
import com.banking.system.repository.CustomerRepository;
import com.banking.system.repository.UserRepository;
import com.banking.system.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final CustomerMapper customerMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public CustomerDTO registerCustomer(SignupRequest signupRequest) {
        log.info("Registering new customer and user with email: {}", signupRequest.getEmail());
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            log.error("Registration failed. Email already exists: {}", signupRequest.getEmail());
            throw new TransactionFailedException("Email already exists: " + signupRequest.getEmail());
        }

        // 1. Save customer profile
        Customer customer = Customer.builder()
                .firstName(signupRequest.getFirstName())
                .lastName(signupRequest.getLastName())
                .gender(signupRequest.getGender())
                .dateOfBirth(signupRequest.getDateOfBirth())
                .mobileNo(signupRequest.getMobileNo())
                .email(signupRequest.getEmail())
                .address(signupRequest.getAddress())
                .build();
        Customer savedCustomer = customerRepository.save(customer);

        // 2. Save user login credentials, linking the Customer
        User user = User.builder()
                .email(signupRequest.getEmail())
                .password(passwordEncoder.encode(signupRequest.getPassword()))
                .role(Role.ROLE_CUSTOMER)
                .customer(savedCustomer)
                .build();
        userRepository.save(user);

        log.info("Customer and User registered successfully with Customer ID: {}", savedCustomer.getCustomerId());
        return customerMapper.toDTO(savedCustomer);
    }

    @Override
    @Transactional
    public CustomerDTO addCustomer(CustomerDTO customerDTO) {
        log.info("Adding new customer with email: {}", customerDTO.getEmail());
        if (customerRepository.existsByEmail(customerDTO.getEmail())) {
            log.error("Customer creation failed. Email already exists: {}", customerDTO.getEmail());
            throw new TransactionFailedException("Email already exists: " + customerDTO.getEmail());
        }

        Customer customer = customerMapper.toEntity(customerDTO);
        Customer savedCustomer = customerRepository.save(customer);

        // Auto-create default user credentials if not already present
        if (!userRepository.existsByEmail(customerDTO.getEmail())) {
            User user = User.builder()
                    .email(customerDTO.getEmail())
                    .password(passwordEncoder.encode("Customer@123"))
                    .role(Role.ROLE_CUSTOMER)
                    .customer(savedCustomer)
                    .build();
            userRepository.save(user);
        }

        log.info("Customer created successfully with ID: {}", savedCustomer.getCustomerId());
        return customerMapper.toDTO(savedCustomer);
    }

    @Override
    @Transactional
    public CustomerDTO updateCustomer(Long customerId, CustomerDTO customerDTO) {
        log.info("Updating customer with ID: {}", customerId);
        Customer existingCustomer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    log.error("Customer not found with ID: {}", customerId);
                    return new CustomerNotFoundException("Customer not found with ID: " + customerId);
                });

        // Check if updating email to one that belongs to another customer
        if (!existingCustomer.getEmail().equalsIgnoreCase(customerDTO.getEmail()) &&
                customerRepository.existsByEmail(customerDTO.getEmail())) {
            log.error("Customer update failed. Email already exists: {}", customerDTO.getEmail());
            throw new TransactionFailedException("Email already exists: " + customerDTO.getEmail());
        }

        existingCustomer.setFirstName(customerDTO.getFirstName());
        existingCustomer.setLastName(customerDTO.getLastName());
        existingCustomer.setGender(customerDTO.getGender());
        existingCustomer.setDateOfBirth(customerDTO.getDateOfBirth());
        existingCustomer.setMobileNo(customerDTO.getMobileNo());
        String oldEmail = existingCustomer.getEmail();
        existingCustomer.setEmail(customerDTO.getEmail());
        existingCustomer.setAddress(customerDTO.getAddress());

        // Update the associated User entity if email changed
        if (!oldEmail.equalsIgnoreCase(customerDTO.getEmail())) {
            userRepository.findByCustomer_CustomerId(customerId).ifPresent(user -> {
                user.setEmail(customerDTO.getEmail());
                userRepository.save(user);
                log.info("Synchronized login User email for Customer ID: {} to {}", customerId, customerDTO.getEmail());
            });
        }

        Customer updatedCustomer = customerRepository.save(existingCustomer);
        log.info("Customer updated successfully with ID: {}", updatedCustomer.getCustomerId());
        return customerMapper.toDTO(updatedCustomer);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long customerId) {
        log.info("Deleting customer with ID: {}", customerId);
        if (!customerRepository.existsById(customerId)) {
            log.error("Customer not found for deletion with ID: {}", customerId);
            throw new CustomerNotFoundException("Customer not found with ID: " + customerId);
        }
        customerRepository.deleteById(customerId);
        log.info("Customer deleted successfully with ID: {}", customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDTO getCustomerById(Long customerId) {
        log.info("Fetching customer with ID: {}", customerId);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    log.error("Customer not found with ID: {}", customerId);
                    return new CustomerNotFoundException("Customer not found with ID: " + customerId);
                });
        return customerMapper.toDTO(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDTO> getAllCustomers() {
        log.info("Fetching all customers");
        return customerRepository.findAll().stream()
                .map(customerMapper::toDTO)
                .collect(Collectors.toList());
    }
}
