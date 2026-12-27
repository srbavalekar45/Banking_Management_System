# Banking Management System (Java)

A desktop teller application: open accounts, deposit, withdraw, transfer, search, close accounts, view history and reconcile the day's cash.
Built with Java 17, Swing, JDBC and MySQL. Educational project, not for real banking use.

## Research and understanding
A teller system has to get four things right:

| Need | How this project handles it |
|---|---|
| Money is never created or lost | `BigDecimal` and `DECIMAL(15,2)`; each operation is one database transaction with rollback |
| Two counters act on one account at once | Row locks (`SELECT ... FOR UPDATE`); transfers lock the lower account number first to avoid deadlock |
| Every movement is traceable | A transaction row records amount, resulting balance, teller and time; closed accounts keep their history |
| Tax and identity checks | PAN is demanded when cash in a financial year (April to March) would reach Rs 10,00,000 |

**About the PAN rule:** the Income-tax Rules, 2026 moved the cash threshold from a daily limit to an annual one
([Outlook Money](https://www.outlookmoney.com/tax/pan-rules-2026-transactions-where-pan-is-no-longer-required-and-where-it-is-mandatory)).
This project applies a simplified version, per account and separately for deposits and withdrawals.
The real rule should be read in the official notification; it covers more cases than are modelled here.

**Assumptions:** minimum balance is Rs 1,000 (savings) and Rs 5,000 (current); no overdraft or interest.

## Design
```
ui (Swing)  ->  service (rules, transactions)  ->  dao (SQL)  ->  MySQL
```
- **OOP:** `Account` is abstract; `SavingsAccount` and `CurrentAccount` extend it and each type sets its minimum balance.
- **DAO pattern:** `AccountDao`, `TransactionDao` and `UserDao` are interfaces with JDBC implementations. SQL stays out of the screens.
- **Validation:** name, mobile, PAN, account number and amount are checked in `Validator`; business rules in `BankService`.
- **Security:** passwords are stored as salted PBKDF2 hashes; user input goes into SQL only through `PreparedStatement`.

## Screenshots
All data shown is made up.

| Login | Open account |
|---|---|
| ![Login](screenshots/1_login.png) | ![Open account](screenshots/2_open_account.png) |

| PAN rule | Transfer confirmation |
|---|---|
| ![PAN rule](screenshots/3_pan_rule.png) | ![Transfer](screenshots/4_transfer_confirm.png) |

| Accounts | History |
|---|---|
| ![Accounts](screenshots/5_accounts.png) | ![History](screenshots/6_history.png) |

![Day summary](screenshots/7_day_summary.png)

## How to run
1. Install JDK 17+ and MySQL 8.
2. As MySQL root, run `sql/setup.sql`. Tables are created automatically on first start.
3. Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (Platform Independent) and put the `.jar` in a new `lib/` folder.
4. Run `run.bat` (Windows) or `./run.sh` (Linux/macOS).
5. Log in with `teller` / `teller123` (demo account).

## Testing
`run.bat test` or `./run.sh test` runs 20 checks on validation, balances, rollback, the PAN rule, account closing and
20 simultaneous withdrawals (exactly 6 succeed, as the available balance allows). All 20 passed on MariaDB 10.11,
a MySQL-compatible server. The tests add accounts, so run them on a test database.

## Insights and recommendations
1. **Rules belong in the service layer, not the screen.** The same checks then apply to any future interface, and can be tested without clicking.
2. **Concurrency is the main risk in teller software.** Without row locks, two counters could both read the same balance and both pay out.
3. **Compliance checks should run before cash is accepted.** Here the deposit is refused until PAN is recorded.
4. **Before real use, add:** teller and supervisor roles, approval for large payments, an audit log of PAN changes and failed logins, one customer record across several accounts (so limits apply per person), forced change of the demo password, and database credentials kept outside the repository.

## Limitations
One demo teller role; the database runs locally; no interest, charges, statements or account reactivation.
