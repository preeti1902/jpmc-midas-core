# PayFlow - Transaction-Processing-Microservice

![Java](https://img.shields.io/badge/Java-Spring%20Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Kafka](https://img.shields.io/badge/Apache-Kafka-231F20?style=for-the-badge&logo=apachekafka&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

---

## 📌 Overview
PayFlow is a backend microservice built to process high-volume financial transactions asynchronously using Apache Kafka. The system consumes transaction events from a Kafka topic, validates them, persists them to a relational database, enriches balances by calling an external Incentive API, and exposes REST endpoints for querying user balances and transaction history.

The project demonstrates an event-driven architecture where the write path (Kafka → processing → persistence) is fully decoupled from the read path (REST API → query → response) — a pattern commonly used in fintech systems like payment processors and wallet services.

---

⚙️ System Architecture

┌─────────────────────────────────────────────────────────────────┐
│                        WRITE PATH                               │
│                                                                 │
│   Kafka Topic          Spring Boot Application                  │
│  ┌──────────┐   msg   ┌──────────────────────────────────────┐ │
│  │transaction│ ──────▶│ TransactionListener (Kafka Consumer) │ │
│  │  -topic  │         └──────────────┬───────────────────────┘ │
│  └──────────┘                        │                          │
│                                      ▼                          │
│                         ┌────────────────────────┐             │
│                         │   TransactionService   │             │
│                         │  • Validate sender     │             │
│                         │  • Check balance       │             │
│                         │  • Apply transaction   │             │
│                         └────────┬───────────────┘             │
│                                  │                              │
│                    ┌─────────────┴──────────────┐              │
│                    ▼                             ▼              │
│        ┌───────────────────┐      ┌─────────────────────────┐  │
│        │  DatabaseConduit  │      │   IncentiveApiClient    │  │
│        │  Persist records  │      │   POST /api/incentive   │  │
│        │  Update balances  │      │   Add incentive amount  │  │
│        └─────────┬─────────┘      └─────────────────────────┘  │
│                  │                                               │
│                  ▼                                               │
│        ┌───────────────────┐                                    │
│        │    H2 Database    │                                    │
│        │  user_record      │                                    │
│        │  transaction_     │                                    │
│        │  record           │                                    │
│        └───────────────────┘                                    │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                        READ PATH                                │
│                                                                 │
│   Client              REST Layer            Database            │
│  ┌──────┐  GET       ┌─────────────────┐  ┌───────────────┐   │
│  │      │──────────▶ │BalanceController│─▶│ UserRepository│   │
│  │      │  /balance  └─────────────────┘  └───────────────┘   │
│  │      │                                                       │
│  │      │  GET       ┌──────────────────────┐  ┌────────────┐  │
│  │      │──────────▶ │TransactionController │─▶│Transaction │  │
│  │      │  /history  └──────────────────────┘  │Repository  │  │
│  └──────┘                                       └────────────┘  │
└─────────────────────────────────────────────────────────────────┘

---

## 🏗️ Project Structure

```
PayFlow/
├── src/
│   ├── main/java/com/jpmc/midascore/
│   │   │
│   │   ├── component/
│   │   │   └── DatabaseConduit.java        # Handles DB write operations
│   │   │
│   │   ├── entity/                          # JPA-managed DB tables
│   │   │   ├── TransactionRecord.java       # Maps to transaction_record table
│   │   │   └── UserRecord.java             # Maps to user_record table
│   │   │
│   │   ├── foundation/                      # DTOs / value objects
│   │   │   ├── Balance.java                # Balance response model
│   │   │   ├── Incentive.java              # Incentive API response model
│   │   │   └── Transaction.java            # Kafka message model
│   │   │
│   │   ├── repository/                      # Spring Data JPA interfaces
│   │   │   ├── TransactionRepository.java  # Query transaction_record
│   │   │   └── UserRepository.java         # Query user_record
│   │   │
│   │   ├── BalanceController.java          # GET /api/balance endpoint
│   │   ├── TransactionController.java      # GET /api/transactions/history
│   │   ├── IncentiveApiClient.java         # RestTemplate → Incentive API
│   │   ├── PayFlowApplication.java       # Spring Boot entry point
│   │   ├── TransactionListener.java        # @KafkaListener — entry point
│   │   └── TransactionService.java         # Core business logic
│   │
│   └── test/java/com/PayFlow/
│       ├── BalanceQuerier.java             # Test helper: query balance
│       ├── FileLoader.java                 # Test helper: load test data
│       ├── KafkaProducer.java              # Test helper: produce messages
│       ├── UserPopulator.java              # Test helper: seed users
│       ├── TaskOneTests.java               # Kafka consumption tests
│       ├── TaskTwoTests.java               # Validation & persistence tests
│       ├── TaskThreeTests.java             # Incentive API tests
│       ├── TaskFourTests.java              # Balance endpoint tests
│       └── TaskFiveTests.java              # Full end-to-end tests
│
├── services/
│   └── transaction-incentive-api.jar       # External Incentive API (local)
├── application.yml                          # Kafka + DB + server config
└── pom.xml                                 # Maven dependencies
```
---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Primary programming language |
| Spring Boot | Application framework |
| Apache Kafka | Message streaming and consumption |
| Spring Data JPA | ORM and database access |
| H2 Database | In-memory SQL database for testing |
| RestTemplate | External REST API communication |
| Maven | Build and dependency management |
| JUnit 5 | Unit and integration testing |
|Embedded Kafka | Kafka testing without a broker

---

🔑 Key Design Decisions

Why Kafka for transaction ingestion?
Kafka decouples the transaction producer from the consumer. The processing service can go down and restart without losing messages — Kafka holds them until they're consumed. This is critical for financial systems where no transaction should be dropped.

Why separate write path and read path?
The write path (Kafka → DB) and read path (REST → DB) operate independently. This means read-heavy traffic doesn't block transaction processing, and each path can be scaled or modified without affecting the other. This is a simplified form of CQRS (Command Query Responsibility Segregation).

---

## 👩‍💻 Author

**Preeti Kumari**  
[GitHub](https://github.com/preeti1902)

---

