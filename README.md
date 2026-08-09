# Bank Management System

A desktop banking application built with **Java Swing and MySQL** for managing customer accounts and banking transactions.

The application supports account creation, secure login, deposits, withdrawals, and transaction history while using database transactions and parameterized SQL queries for safer data handling.

## Features

- Account creation
- Login authentication
- SHA-256 password hashing
- Deposit functionality
- Withdrawal functionality
- Balance management
- Transaction history
- MySQL database persistence
- SQL-injection-safe database queries using `PreparedStatement`
- Transactional balance updates
- Row-level locking using `SELECT ... FOR UPDATE`

## Tech Stack

- **Java 21**
- **Java Swing**
- **MySQL 8**
- **JDBC / MySQL Connector/J**
- **Maven**

## Architecture

```text
Java Swing UI
     │
     ▼
Bank Service Layer
     │
     ├── Authentication
     ├── Account Operations
     └── Transaction Operations
     │
     ▼
JDBC / PreparedStatement
     │
     ▼
MySQL Database
```

## Project Structure

```text
src/main/java/com/bank/
├── Main.java
├── db/
│   └── DBConnection.java
├── model/
│   └── User.java
├── service/
│   └── BankService.java
├── ui/
│   ├── LoginFrame.java
│   ├── RegisterFrame.java
│   └── DashboardFrame.java
└── util/
    └── PasswordUtil.java

database/
└── schema.sql

pom.xml
```

## Database Design

### Users

| Column | Type | Description |
|---|---|---|
| `id` | INT | Primary key |
| `full_name` | VARCHAR(100) | Customer name |
| `account_number` | VARCHAR(20) | Unique account number |
| `password_hash` | VARCHAR(64) | SHA-256 password hash |
| `balance` | DECIMAL(15,2) | Current account balance |
| `created_at` | TIMESTAMP | Account creation time |

### Transactions

| Column | Type | Description |
|---|---|---|
| `id` | INT | Primary key |
| `account_number` | VARCHAR(20) | Related account |
| `transaction_type` | ENUM | Deposit or withdrawal |
| `amount` | DECIMAL(15,2) | Transaction amount |
| `balance_after` | DECIMAL(15,2) | Balance after transaction |
| `transaction_time` | TIMESTAMP | Transaction timestamp |

## Security & Data Integrity

### Password Protection

Passwords are hashed using SHA-256 before being stored in the database. Plain-text passwords are not persisted.

### SQL Injection Protection

Database operations use parameterized `PreparedStatement` queries instead of string concatenation.

### Transaction Safety

Deposit and withdrawal operations use database transactions and row-level locking to protect account balances during concurrent operations.

## Getting Started

### Requirements

- Java 17 or later
- MySQL 8 or later
- Maven

### 1. Clone the repository

```bash
git clone https://github.com/aamoghbansal/Bank-Management-System.git
cd Bank-Management-System
```

### 2. Create the database

Make sure MySQL is running and execute:

```bash
mysql -u root -p < database/schema.sql
```

This creates the `bank_management` database and required tables.

### 3. Configure MySQL credentials

Open:

```text
src/main/java/com/bank/db/DBConnection.java
```

and configure your local MySQL password.

Do not commit real database credentials.

### 4. Build the project

```bash
mvn clean package
```

### 5. Run

```bash
mvn exec:java
```

The application opens with the login screen. New users can create an account before logging in to the banking dashboard.

## Application Flow

```text
Create Account
      │
      ▼
User credentials stored securely
      │
      ▼
Login
      │
      ▼
Banking Dashboard
   ┌──┼─────────────┐
   ▼  ▼             ▼
Balance Deposit   Withdraw
                    │
                    ▼
             Transaction History
```

## Learning Outcomes

This project demonstrates practical knowledge of:

- Object-oriented programming in Java
- Java Swing GUI development
- JDBC database connectivity
- Relational database design
- SQL transactions
- Prepared statements
- Password hashing
- Maven project management
- Separation of UI, service, model, database, and utility layers

## Future Improvements

- Transfer money between accounts
- Account statement export
- Admin dashboard
- Role-based access
- OTP or multi-factor authentication
- Improved password hashing such as Argon2 or bcrypt
- Unit and integration testing
- Dockerized MySQL setup
- Audit logging

## Author

**Aamogh Bansal**

GitHub: https://github.com/aamoghbansal
