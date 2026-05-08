# Midas
# JPMorgan Chase & Co. - Software Engineering Virtual Experience (Forage)

![JPMorgan Chase](https://img.shields.io/badge/JPMorgan%20Chase-Forage-003087?style=for-the-badge&logo=jpmorgan&logoColor=white)
![Java](https://img.shields.io/badge/Java-Spring%20Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Kafka](https://img.shields.io/badge/Apache-Kafka-231F20?style=for-the-badge&logo=apachekafka&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

---

## 📌 Overview

This project was completed as part of **JPMorgan Chase & Co.'s Software Engineering Virtual Experience Program** on [Forage](https://www.theforage.com/). The simulation involved building and extending a Spring Boot microservice called **Midas Core** — a transaction processing system that integrates Kafka messaging, database persistence, external API communication, and REST endpoint development.

---

## 🏗️ Project Structure

```
forage-midas/
├── src/
│   ├── main/java/com/jpmc/midascore/
│   │   ├── component/
│   │   │   └── DatabaseConduit.java
│   │   ├── entity/
│   │   │   ├── TransactionRecord.java
│   │   │   └── UserRecord.java
│   │   ├── foundation/
│   │   │   ├── Balance.java
│   │   │   ├── Incentive.java
│   │   │   └── Transaction.java
│   │   ├── repository/
│   │   │   ├── TransactionRepository.java
│   │   │   └── UserRepository.java
│   │   ├── BalanceController.java
│   │   ├── IncentiveApiClient.java
│   │   ├── MidasCoreApplication.java
│   │   ├── TransactionListener.java
│   │   └── TransactionService.java
│   └── test/java/com/jpmc/midascore/
│       ├── BalanceQuerier.java
│       ├── FileLoader.java
│       ├── KafkaProducer.java
│       ├── TaskOneTests.java
│       ├── TaskTwoTests.java
│       ├── TaskThreeTests.java
│       ├── TaskFourTests.java
│       ├── TaskFiveTests.java
│       └── UserPopulator.java
├── services/
│   └── transaction-incentive-api.jar
├── application.yml
└── pom.xml
```

---

## ✅ Tasks Completed

### Task 1 — Kafka Integration
- Integrated **Apache Kafka** into a Spring Boot microservice
- Configured a Kafka listener (`TransactionListener`) to consume high-volume transaction messages from a configurable topic
- Used the **embedded Kafka test framework** to simulate and verify message consumption

### Task 2 — Transaction Validation & Database Persistence
- Implemented transaction validation logic to ensure only valid transactions are processed
- Used **Spring Data JPA** with an **H2 in-memory SQL database** for persistence
- Modeled database entities (`UserRecord`, `TransactionRecord`) with relational mappings
- Implemented balance update logic across User records after each transaction

### Task 3 — External Incentive API Integration
- Connected the service to an external **REST Incentive API** using `RestTemplate`
- Built `IncentiveApiClient` to send transaction data and receive incentive responses
- Incorporated incentive amounts into the final balance calculation within transactional workflows

### Task 4 — REST Balance Endpoint
- Developed a REST endpoint (`BalanceController`) for querying individual user balances
- Returns JSON responses through a Spring MVC controller
- Maintained clean **architectural separation** between controller, service, and data layers

### Task 5 — Testing & Verification
- Verified full system behavior using **Maven test suites** (`TaskOneTests` through `TaskFiveTests`)
- Used debugger-driven inspection to trace message flow from Kafka ingestion → validation → persistence → API call → balance update
- Ensured reliability across all layers: message ingestion, database operations, and external API interactions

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

---

## 🚀 Running the Project

### Prerequisites
- Java 17+
- Maven 3.8+

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/preeti1902/jpmc-midas-core.git
   cd jpmc-midas-core
   ```

2. **Start the Incentive API** (required for Task 3+)
   ```bash
   java -jar services/transaction-incentive-api.jar
   ```

3. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Run the tests**
   ```bash
   ./mvnw test
   ```

---

## 👩‍💻 Author

**Preeti Kumari**  
[GitHub](https://github.com/preeti1902)

---

*Completed via [JPMorgan Chase Software Engineering Virtual Experience](https://www.theforage.com/) on Forage*
