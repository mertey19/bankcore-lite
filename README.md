# BankCore Lite

Educational **banking simulation** (not production software, no real payments). Java 21, JavaFX, SQLite, layered architecture, BCrypt, JUnit 5, PDF statements (PDFBox).

## Run

- JDK 21, Maven 3.9+

```bash
mvn javafx:run
mvn test
```

Default admin: `admin` / `admin123` — **change in any non-local use**.

Database: `data/bankcore.db`. Override: `-Dbankcore.db.url=jdbc:sqlite:...`

## Structure

- `com.bankcore.app` — `BankCoreApp`, `AppContext`, `SessionContext`
- `com.bankcore.controller` — FXML controllers
- `com.bankcore.service` — business rules
- `com.bankcore.repository` — JDBC
- `com.bankcore.model`, `dto`, `exception`, `validation`, `util`

## Features

Admin: customers, accounts, freeze/unfreeze, close (balance 0), system transactions with filters.  
Customer: dashboard (ACTIVE accounts only for deposit/withdraw), transfer, history, CSV/TXT/PDF statements.

## Disclaimer

Simulation only. No compliance, no real money.
