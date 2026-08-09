# Bank Management System

A desktop banking application built with Java Swing and MySQL. Supports account
creation, login authentication, deposits, withdrawals, and transaction history,
with all data persisted in a relational database.

## Features

- **Account creation** — register with a name, account number, and password
- **Login authentication** — passwords are hashed with SHA-256, never stored in plain text
- **Deposits and withdrawals** — balance updates are wrapped in a database transaction
  with row-level locking (`SELECT ... FOR UPDATE`), so concurrent operations on the
  same account can't corrupt the balance
- **Transaction history** — every deposit/withdrawal is logged with type, amount,
  resulting balance, and timestamp
- **SQL injection safe** — every query uses `PreparedStatement` placeholders, never
  string concatenation

## Tech stack

- **Java 21** (Swing for the UI)
- **MySQL 8** (persistence)
- **Maven** (build and dependency management)
- **MySQL Connector/J** (JDBC driver)

## Project structure

```
src/main/java/com/bank/
├── Main.java                  # entry point, launches the login screen
├── db/DBConnection.java       # JDBC connection to MySQL
├── model/User.java            # user record (id, name, account number, balance)
├── service/BankService.java   # all database logic: register, login, deposit,
│                               # withdraw, transaction history
├── ui/LoginFrame.java         # login screen
├── ui/RegisterFrame.java      # account creation screen
├── ui/DashboardFrame.java     # main screen: balance, deposit, withdraw, history
└── util/PasswordUtil.java     # SHA-256 password hashing

database/schema.sql            # MySQL schema (users, transactions tables)
```

## Getting started

### 1. Set up the database
Make sure MySQL is running locally, then load the schema:
```bash
mysql -u root -p < database/schema.sql
```
This creates the `bank_management` database with `users` and `transactions` tables.

### 2. Configure your database credentials
Open `src/main/java/com/bank/db/DBConnection.java` and replace the placeholder
password with your local MySQL password:
```java
private static final String PASSWORD = "YOUR_MYSQL_PASSWORD";
```

### 3. Build and run
```bash
mvn clean package
mvn exec:java
```

The login screen will open. Use "Create Account" to register a new user, then
log in to reach the dashboard.

## Database schema

**users**
| Column | Type | Notes |
|---|---|---|
| id | INT | Primary key, auto-increment |
| full_name | VARCHAR(100) | |
| account_number | VARCHAR(20) | Unique |
| password_hash | VARCHAR(64) | SHA-256 hash |
| balance | DECIMAL(15,2) | Default 0.00 |
| created_at | TIMESTAMP | Default current timestamp |

**transactions**
| Column | Type | Notes |
|---|---|---|
| id | INT | Primary key, auto-increment |
| account_number | VARCHAR(20) | Foreign key → users.account_number |
| transaction_type | ENUM | `DEPOSIT` or `WITHDRAWAL` |
| amount | DECIMAL(15,2) | |
| balance_after | DECIMAL(15,2) | Balance immediately after this transaction |
| transaction_time | TIMESTAMP | Default current timestamp |

## Security notes

- Passwords are hashed with SHA-256 before being stored — the plain-text
  password is never written to the database.
- All SQL queries use parameterized `PreparedStatement`s, which prevents SQL
  injection regardless of what a user types into the form fields.
- **Do not commit real database credentials.** `DBConnection.java` ships with
  a placeholder password; keep it that way in version control and only set
  the real value in your local, uncommitted copy.

## Requirements

- Java 17 or later
- MySQL 8 or later
- Maven
