package com.banking.system.config;

import com.banking.system.entity.Account;
import com.banking.system.entity.Customer;
import com.banking.system.entity.User;
import com.banking.system.enums.AccountStatus;
import com.banking.system.enums.AccountType;
import com.banking.system.enums.Gender;
import com.banking.system.enums.Role;
import com.banking.system.repository.AccountRepository;
import com.banking.system.repository.CustomerRepository;
import com.banking.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 1. Seed Default Admin
        String adminEmail = "admin@bankingsystem.com";
        if (userRepository.findByEmail(adminEmail).isPresent()) {
            log.info("Default admin already exists, skipping admin seeding");
        } else {
            User admin = User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ROLE_ADMIN)
                    .customer(null)
                    .build();
            userRepository.save(admin);
            log.warn("Default admin created - CHANGE PASSWORD IMMEDIATELY IN PRODUCTION: email=admin@bankingsystem.com password=Admin@123");
        }

        // 2. Seed Default Customers and Accounts if database is empty
        if (customerRepository.count() == 0) {
            log.info("Database has no customer records. Seeding default customers and accounts...");

            // Customer 1
            Customer customer1 = Customer.builder()
                    .firstName("Arun")
                    .lastName("Kumar")
                    .gender(Gender.MALE)
                    .dateOfBirth(LocalDate.of(2001, 5, 14))
                    .mobileNo("9876543210")
                    .email("arun.kumar@gmail.com")
                    .address("12 Gandhi Street, Coimbatore")
                    .build();
            customerRepository.save(customer1);

            User user1 = User.builder()
                    .email("arun.kumar@gmail.com")
                    .password(passwordEncoder.encode("Customer@123"))
                    .role(Role.ROLE_CUSTOMER)
                    .customer(customer1)
                    .build();
            userRepository.save(user1);

            Account account1 = Account.builder()
                    .accountNumber("SBIN1000001")
                    .accountType(AccountType.SAVINGS)
                    .balance(BigDecimal.valueOf(5000.00))
                    .status(AccountStatus.ACTIVE)
                    .openingDate(LocalDate.now())
                    .branchName("Coimbatore Main Branch")
                    .customer(customer1)
                    .build();
            accountRepository.save(account1);

            // Customer 2
            Customer customer2 = Customer.builder()
                    .firstName("Priya")
                    .lastName("Dharshini")
                    .gender(Gender.FEMALE)
                    .dateOfBirth(LocalDate.of(2002, 9, 23))
                    .mobileNo("9123456780")
                    .email("priya.d@gmail.com")
                    .address("45 Anna Nagar, Coimbatore")
                    .build();
            customerRepository.save(customer2);

            User user2 = User.builder()
                    .email("priya.d@gmail.com")
                    .password(passwordEncoder.encode("Customer@123"))
                    .role(Role.ROLE_CUSTOMER)
                    .customer(customer2)
                    .build();
            userRepository.save(user2);

            Account account2 = Account.builder()
                    .accountNumber("SBIN1000002")
                    .accountType(AccountType.CURRENT)
                    .balance(BigDecimal.valueOf(10000.00))
                    .status(AccountStatus.ACTIVE)
                    .openingDate(LocalDate.now())
                    .branchName("RS Puram Branch")
                    .customer(customer2)
                    .build();
            accountRepository.save(account2);

            log.info("Default customers, user credentials, and accounts seeded successfully!");
        }
    }
}
