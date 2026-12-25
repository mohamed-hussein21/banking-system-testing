# Banking System Testing

Term project for **CSE 341: Software Testing, Validation and Verification**, Fall 2026.

A simplified banking application in Java, tested with black-box, white-box, mutation, UI, state-based and integration tests. One new feature, the **Client Credit Score Check**, was added with Test-Driven Development (TDD).

## Team

| Member | Work |
|---|---|
| Reem Mohamed Eissa | Black-box, white-box and mutation testing |
| Fatma Osama Abdelaleem | UI and state-based testing, Client Dashboard and Admin pages |
| Mohamed Hussein Mohamed | TDD and integration testing, Login page, application launcher, merging |

## Requirements

- JDK 17 or later
- Maven, or an IDE with Maven support such as IntelliJ IDEA

## Run the application

Run `BankApp` in `src/main/java/com/bank/ui`. Sign in with one of the sample accounts, any password of 4 to 8 letters or digits (for example `pass1`), and a role.

| Account | Owner | Starting status |
|---|---|---|
| ACC-1001 | Ahmed Ali | Unverified |
| ACC-1002 | Sara Hassan | Verified |
| ACC-1003 | Omar Adel | Suspended |
| ACC-1004 | Mona Samir | Closed |

The data is kept in memory and resets when the application closes.

## Run the tests

```
mvn test
```

**Expected result: 244 tests, 233 pass and 11 fail.** The 11 failures are intentional, so Maven ends with `BUILD FAILURE`. Each failing test asserts what the requirements ask for and documents a defect in the code.

| Test type | Package | Tests | Failed |
|---|---|---|---|
| Black-box | `com.bank.blackbox` | 38 | 4 |
| White-box | `com.bank.whitebox` | 14 | 0 |
| Mutation baseline | `com.bank.mutation` | 11 | 0 |
| UI | `com.bank.ui` | 93 | 3 |
| State-based | `com.bank.state` | 56 | 3 |
| TDD | `com.bank.tdd` | 20 | 0 |
| Integration | `com.bank.integration` | 12 | 1 |
| **Total** | | **244** | **11** |

The white-box tests cover 100% of the branches of `deposit()`, `withdraw()` and `TransactionProcessor`. All 10 manually created mutants were killed.

## Defects found

| ID | Defect |
|---|---|
| BUG-1 | An Unverified account can deposit |
| BUG-2 | An Unverified account can withdraw |
| BUG-3 | An Unverified account can transfer |
| BUG-4 | The $1,000.00 transfer limit is checked per transfer, not per day |
| BUG-5 | The limit message shows `$1000.0` instead of `$1,000.00` |
| BUG-6 | The amount field accepts `NaN`, and the balance becomes `NaN` |

## Project structure

```
src/main/java/com/bank        Account, AccountService, ClientController,
                              TransactionProcessor, CreditScoreChecker
src/main/java/com/bank/ui     LoginPage, ClientDashboard, AdminDashboard, BankApp
src/test/java/com/bank        One package per test type
```
