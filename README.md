# Duo Launch

A business assistant, in Tamil and English, that turns everyday conversation into sales records, advice and loan paperwork. It is being built for the GHCI 27 Hackathon, Problem Statement 1.

## Working now

- Create an account with a mobile number and a 6-digit PIN, log in, and change your details or PIN.
- Switch between Tamil and English, and between light and dark mode.
- Add products with a selling price, a cost and stock.
- Type what happened in Tamil or English, check what the app understood, then save it.
- See today's sales and spending, recent records and stock.

Voice, GenAI, weekly summaries, scheme matching and loan applications are not built yet.

## Run it

You need Java 21.

```bash
./mvnw spring-boot:run
```

Open http://localhost:8080. Records are kept in `data/`, which Git ignores. The app only accepts connections from the same computer.

## Test it

```bash
./mvnw test
```

## Accounts and privacy

- Each owner can only see and change her own products and records.
- PINs are stored as BCrypt hashes. Five wrong PINs in a row lock the account for 15 minutes.
- Mobile numbers are not verified yet, and there is no way to reset a forgotten PIN.
- Before putting the app online, serve it over HTTPS, verify numbers by SMS and limit login attempts per device.

## How an entry is read

`EntryParser` turns a sentence into draft entries, and nothing is saved until the owner confirms them. `RuleBasedEntryParser` uses fixed rules: it does not understand number words, dates or misspelt product names. Amounts, stock and totals are always calculated by Java.
