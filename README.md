# Spring Boot Banking Management System Backend

This repository contains a complete, production-ready Spring Boot backend for a Banking Management System. Built using Java 17+, Spring Boot 3.x, MySQL, Hibernate JPA, Lombok, MapStruct, and Maven.

---

## Features
* **Customer Management**: Add, update, delete, view individual, and list all customers.
* **Account Management**: Create bank accounts (SAVINGS, CURRENT, FIXED_DEPOSIT), update branches, close accounts, and fetch details.
* **Transaction Management**: Perform Deposits, Withdrawals, and Money Transfers between accounts atomically with transaction-safe checks and audit records.
* **Loan Management**: Apply for loans (PERSONAL, HOME, EDUCATIONAL, BUSINESS, AGRICULTURE), approve, reject (with reason), and close loans.
* **Standardized REST API**: Standardized JSON responses utilizing `ResponseWrapper<T>` and robust error mapping through a `GlobalExceptionHandler`.

---

## Tech Stack
* **Java**: 17
* **Spring Boot**: 3.2.5 (Spring Boot Starter Web, Data JPA, Validation, DevTools)
* **Database**: MySQL (Connector J)
* **Object Mapping**: MapStruct 1.5.5.Final
* **Boilerplate Reduction**: Lombok 1.18.30
* **Build Tool**: Maven

---

## Project Structure
```text
src/main/java/com/banking/system/
├── BankingSystemApplication.java
├── controller
│   ├── CustomerController.java
│   ├── AccountController.java
│   ├── TransactionController.java
│   └── LoanController.java
├── dto
│   ├── CustomerDTO.java
│   ├── AccountDTO.java
│   ├── TransactionDTO.java
│   ├── LoanDTO.java
│   ├── DepositRequest.java
│   ├── WithdrawRequest.java
│   ├── TransferRequest.java
│   ├── RejectLoanRequest.java
│   └── ResponseWrapper.java
├── entity
│   ├── Customer.java
│   ├── Account.java
│   ├── Transaction.java
│   └── Loan.java
├── enums
│   ├── Gender.java
│   ├── AccountType.java
│   ├── TransactionType.java
│   ├── LoanType.java
│   ├── AccountStatus.java
│   └── LoanStatus.java
├── exception
│   ├── CustomerNotFoundException.java
│   ├── AccountNotFoundException.java
│   ├── InsufficientBalanceException.java
│   ├── TransactionFailedException.java
│   ├── LoanDeclinedException.java
│   └── GlobalExceptionHandler.java
├── mapper
│   ├── CustomerMapper.java
│   ├── AccountMapper.java
│   ├── TransactionMapper.java
│   └── LoanMapper.java
├── repository
│   ├── CustomerRepository.java
│   ├── AccountRepository.java
│   ├── TransactionRepository.java
│   └── LoanRepository.java
└── service
    ├── CustomerService.java
    ├── AccountService.java
    ├── TransactionService.java
    ├── LoanService.java
    └── impl
        ├── CustomerServiceImpl.java
        ├── AccountServiceImpl.java
        ├── TransactionServiceImpl.java
        └── LoanServiceImpl.java
```

---

## Database Configuration

1. Make sure your local MySQL server is running on port `3306`.
2. Create a database named `banking_system`:
   ```sql
   CREATE DATABASE banking_system;
   ```
3. Update connection credentials if needed in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/banking_system?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=YOUR_MYSQL_USERNAME
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   ```

---

## How to Build and Run Locally

1. Clone or download this project.
2. Navigate to the project root directory:
   ```bash
   cd banking-management-system
   ```
3. Build the project using Maven:
   ```bash
   mvn clean install
   ```
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```
5. The application will start at `http://localhost:8080`.

---

## API Documentation & Example Requests

### 1. Customer Endpoints (`/api/v1/customers`)

#### Create Customer
* **Method**: `POST`
* **URL**: `/api/v1/customers`
* **Request Body**:
  ```json
  {
    "firstName": "John",
    "lastName": "Doe",
    "gender": "MALE",
    "dateOfBirth": "1990-05-15",
    "mobileNo": "+1234567890",
    "email": "john.doe@example.com",
    "address": "123 Main St, New York, NY"
  }
  ```
* **Response**:
  ```json
  {
    "success": true,
    "message": "Customer created successfully",
    "data": {
      "customerId": 1,
      "firstName": "John",
      "lastName": "Doe",
      "gender": "MALE",
      "dateOfBirth": "1990-05-15",
      "mobileNo": "+1234567890",
      "email": "john.doe@example.com",
      "address": "123 Main St, New York, NY",
      "createdAt": "2026-07-18T22:30:00"
    },
    "timestamp": "2026-07-18T22:30:00.123456"
  }
  ```

#### Fetch Customer by ID
* **Method**: `GET`
* **URL**: `/api/v1/customers/1`
* **Response**: Same format as above.

#### Get All Customers
* **Method**: `GET`
* **URL**: `/api/v1/customers`

#### Update Customer
* **Method**: `PUT`
* **URL**: `/api/v1/customers/1`
* **Request Body**: (same structure as create)

---

### 2. Account Endpoints (`/api/v1/accounts`)

#### Create Account
* **Method**: `POST`
* **URL**: `/api/v1/accounts`
* **Request Body**:
  ```json
  {
    "accountType": "SAVINGS",
    "balance": 1500.00,
    "branchName": "Downtown Manhattan Branch",
    "customerId": 1
  }
  ```
* **Response**:
  ```json
  {
    "success": true,
    "message": "Account created successfully",
    "data": {
      "accountId": 1,
      "accountNumber": "100078945612",
      "accountType": "SAVINGS",
      "balance": 1500.00,
      "status": "ACTIVE",
      "openingDate": "2026-07-18",
      "branchName": "Downtown Manhattan Branch",
      "customerId": 1
    },
    "timestamp": "2026-07-18T22:32:00.123456"
  }
  ```

#### Close Account
* **Method**: `PUT`
* **URL**: `/api/v1/accounts/1/close`
* **Response**: Updates account status to `CLOSED` and returns the account details.

#### Update Account Branch
* **Method**: `PUT`
* **URL**: `/api/v1/accounts/1?branchName=Brooklyn Heights Branch`
* **Response**: Returns account details with the updated branch name.

---

### 3. Transaction Endpoints (`/api/v1/transactions`)

#### Deposit
* **Method**: `POST`
* **URL**: `/api/v1/transactions/deposit`
* **Request Body**:
  ```json
  {
    "accountId": 1,
    "amount": 500.00
  }
  ```
* **Response**:
  ```json
  {
    "success": true,
    "message": "Deposit successful",
    "data": {
      "transactionId": 1,
      "transactionType": "DEPOSIT",
      "amount": 500.00,
      "dateTime": "2026-07-18T22:33:00",
      "accountId": 1,
      "relatedAccountId": null
    },
    "timestamp": "2026-07-18T22:33:00.123456"
  }
  ```

#### Withdraw
* **Method**: `POST`
* **URL**: `/api/v1/transactions/withdraw`
* **Request Body**:
  ```json
  {
    "accountId": 1,
    "amount": 200.00
  }
  ```
* **Response**: Same structure as deposit, with type `WITHDRAW`. Throws `InsufficientBalanceException` (400) if balance is too low.

#### Money Transfer
* **Method**: `POST`
* **URL**: `/api/v1/transactions/transfer`
* **Request Body**:
  ```json
  {
    "senderAccountId": 1,
    "receiverAccountId": 2,
    "amount": 300.00
  }
  ```
* **Response**:
  ```json
  {
    "success": true,
    "message": "Transfer successful",
    "data": [
      {
        "transactionId": 2,
        "transactionType": "TRANSFER",
        "amount": 300.00,
        "dateTime": "2026-07-18T22:34:00",
        "accountId": 1,
        "relatedAccountId": 2
      },
      {
        "transactionId": 3,
        "transactionType": "TRANSFER",
        "amount": 300.00,
        "dateTime": "2026-07-18T22:34:00",
        "accountId": 2,
        "relatedAccountId": 1
      }
    ],
    "timestamp": "2026-07-18T22:34:00.123456"
  }
  ```

#### Transaction History
* **Method**: `GET`
* **URL**: `/api/v1/transactions/history/1`

#### Search Transactions by Customer Name
* **Method**: `GET`
* **URL**: `/api/v1/transactions/search?customerName=John`

---

### 4. Loan Endpoints (`/api/v1/loans`)

#### Apply for a Loan
* **Method**: `POST`
* **URL**: `/api/v1/loans/apply`
* **Request Body**:
  ```json
  {
    "loanType": "HOME",
    "loanAmount": 250000.00,
    "loanTenureMonths": 180,
    "customerId": 1
  }
  ```
* **Response**:
  ```json
  {
    "success": true,
    "message": "Loan application submitted successfully",
    "data": {
      "loanId": 1,
      "loanNumber": "LN-00045612",
      "loanType": "HOME",
      "loanAmount": 250000.00,
      "interestRate": 8.5,
      "loanTenureMonths": 180,
      "loanStatus": "PENDING",
      "rejectionReason": null,
      "appliedDate": "2026-07-18",
      "customerId": 1
    },
    "timestamp": "2026-07-18T22:35:00.123456"
  }
  ```

#### Approve Loan
* **Method**: `PUT`
* **URL**: `/api/v1/loans/1/approve`
* **Response**: Sets state to `APPROVED`.

#### Reject Loan
* **Method**: `PUT`
* **URL**: `/api/v1/loans/1/reject`
* **Request Body**:
  ```json
  {
    "reason": "Credit score under the minimum threshold of 650."
  }
  ```
* **Response**: Sets state to `REJECTED` and records the rejection reason.

#### Close Loan
* **Method**: `PUT`
* **URL**: `/api/v1/loans/1/close`
* **Response**: Sets state to `CLOSED`.

---

## Exception Mapping (GlobalExceptionHandler)

If any API execution runs into constraints or logic violations, structured error JSON is returned.

### Duplicate Email (409 Conflict)
* **Response**:
  ```json
  {
    "timestamp": "2026-07-18T22:36:00.123456",
    "status": 409,
    "error": "Conflict",
    "message": "Email already exists: john.doe@example.com",
    "path": "/api/v1/customers"
  }
  ```

### Insufficient Balance (400 Bad Request)
* **Response**:
  ```json
  {
    "timestamp": "2026-07-18T22:37:00.123456",
    "status": 400,
    "error": "Bad Request",
    "message": "Insufficient balance. Current: 100.00",
    "path": "/api/v1/transactions/withdraw"
  }
  ```

### Customer Not Found (404 Not Found)
* **Response**:
  ```json
  {
    "timestamp": "2026-07-18T22:38:00.123456",
    "status": 404,
    "error": "Not Found",
    "message": "Customer not found with ID: 999",
    "path": "/api/v1/accounts"
  }
  ```
