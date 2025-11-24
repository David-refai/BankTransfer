# BankTransfer – Transaktioner & Felhantering mot PostgreSQL

Detta projekt är en liten Spring Boot-applikation som simulerar banköverföringar mellan konton.
Fokus ligger på:

- databasmodell för `account` och `transaction_log`
- transaktioner i service-lagret
- felhantering (affärsfel vs tekniska fel)
- automatiska tester mot en lokal PostgreSQL-databas

Projektet är byggt i Java 17 med Spring Boot, Spring Data JPA, Flyway och PostgreSQL.

---

## Teknisk stack

- **Java**: 17+
- **Spring Boot**: 4.x (Spring Data JPA, Spring Test)
- **PostgreSQL**: 14
- **Flyway**: för databas-migrationer i "vanliga" profilen
- **Maven**: byggverktyg (`mvn test`)

---
# ER Digram
```markdown
    ACCOUNT {
        bigint id PK
        varchar owner_name
        numeric balance
    }

    TRANSACTION_LOG {
        bigint id PK
        bigint from_account_id
        bigint to_account_id
        numeric amount
        varchar status
        varchar error_message
        timestamptz created_at
    }
```

## Databasmodell

Applikationen använder två tabeller:

### `account`

Representerar ett bankkonto.

- `id` (bigint, PK, identity)
- `owner_name` (varchar, not null)
- `balance` (numeric(38,2), not null)

### `transaction_log`

Loggar alla försök till överföringar.

- `id` (bigint, PK, identity)
- `from_account_id` (bigint, not null)
- `to_account_id` (bigint, not null)
- `amount` (numeric(38,2), not null)
- `status` (varchar, enum-liknande: `SUCCESS` eller `FAILED`)
- `error_message` (varchar, nullable)
- `created_at` (timestamp with time zone, not null)

Migrationerna (t.ex. `V1__init.sql`) skapar dessa tabeller och kan köras från scratch.

---

## Lagerindelning (architecture)

Applikationen är uppdelad i följande lager:

- **Domain/Entity-lager**
    - `Account`
    - `TransactionLog`
    - `TransactionStatus` (enum: SUCCESS, FAILED)

- **Repository-lager**
    - `AccountRepository` (extends `JpaRepository<Account, Long>`)
        - `findById(Long id)`
        - ev. `updateBalance(Long id, BigDecimal newBalance)` eller så sparas hela entiteten
    - `TransactionLogRepository` (extends `JpaRepository<TransactionLog, Long>`)

- **Service-lager**
    - `TransferService`
        - ansvarar för själva överföringen och domänlogiken
    - `TransactionLogService`
        - ansvarar för att logga SUCCESS/FAILED i egna transaktioner (`REQUIRES_NEW`)

---

## Transaktioner & felhantering

### TransferService

Metoden:

```java
void transfer(long fromAccountId, long toAccountId, BigDecimal amount)
