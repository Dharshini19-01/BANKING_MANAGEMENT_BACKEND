package com.banking.system.service;

import com.banking.system.dto.CustomerDTO;
import com.banking.system.dto.SignupRequest;

import java.util.List;

public interface CustomerService {
    CustomerDTO registerCustomer(SignupRequest signupRequest);
    CustomerDTO addCustomer(CustomerDTO customerDTO);
    CustomerDTO updateCustomer(Long customerId, CustomerDTO customerDTO);
    void deleteCustomer(Long customerId);
    CustomerDTO getCustomerById(Long customerId);
    List<CustomerDTO> getAllCustomers();
}
