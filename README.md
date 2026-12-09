# Simple Banking System

A console-based banking application written in plain Java, built as a learning project
to practise object-oriented design, business rules, exception handling and unit testing.

## Features

- **Login** – customers log in with a login and password
- **Account types** – checking, savings, business, credit and foreign currency accounts
  (built with a factory: `AccountFactory`)
- **Deposits and withdrawals** with per-account limits
- **Transfers by IBAN**
  - currency conversion using buy/sell exchange rates (PLN, USD, EUR)
  - transfer fee for transfers to another customer, shown before the transfer
  - transfer limits and a block on transfers to the same account
- **Account statuses** – active, frozen, closed, each with its own rules
- **Interest and monthly fees** – interest-bearing accounts (`InterestBearing` interface),
  simulated month by month with `TimeSimulator`
- **Transaction history** recorded for every balance change
- **Custom exception hierarchy** (`BankingException` and subclasses) for business rule violations

## Tech stack

- Java 17+
- JUnit 5 (72 unit tests)
- IntelliJ IDEA
- No frameworks – plain Java on purpose, to learn the fundamentals first

## Project structure

```
src/
├── Main.java              # demo data + application entry point
├── ConsoleApp.java        # console menus (CLI)
├── model/                 # domain: accounts, customers, transactions, exchange rates
│   └── exceptions/        # custom exception hierarchy
└── service/               # business logic: transfers, auth, repository, time simulation
test/                      # JUnit 5 tests
```

## How to run

**IntelliJ IDEA:** open the project and run `Main`.

**Command line** (from the project root, requires JDK 17+):

```bash
javac -d out $(find src -name "*.java")
java -cp out Main
```

### Demo users

| Login            | Password       |
|------------------|----------------|
| `user89`         | `test`         |
| `januszKowalski` | `testPassword` |

On startup the app prints the IBAN of one of Janusz's accounts, so you can test a transfer
to another customer (with a fee).

## Running tests

Open the project in IntelliJ IDEA and run all tests in the `test` folder
(JUnit 5 is configured as a module library).

## Known limitations

This is a learning project, so some things are deliberately simplified:

- data is kept in memory only (no database) and is lost when the app closes
- passwords are stored and compared as plain text (no hashing yet)
- exchange rates are fixed, not fetched from an external API
- some error messages from the domain model are still in Polish

## Roadmap

The next version is planned as a **Spring Boot** application with:

- REST API and a relational database (JPA)
- password hashing (BCrypt) and Spring Security
- live exchange rates from the NBP API
- customer and bank employee roles
