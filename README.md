# AI-Powered ATS Resume Optimizer

An enterprise-grade, web application that leverages local Large Language Models (LLMs) to analyze and optimize resumes against specific Job Descriptions. It extracts text from raw files, evaluates structural formatting and keyword matching, and generates downloadable, ATS-optimized documents.

This project was built with a strict focus on **Clean Architecture**, specifically adhering to the **Hexagonal (Ports and Adapters) Architecture** to completely isolate the core business domain from infrastructure, message brokers, and framework concerns.

## 🚀 Features
* **Asynchronous Task Processing:** Utilizes **RabbitMQ** to offload heavy LLM computations to background workers, ensuring the main web threads are never blocked.
* **Resilient State Management:** Implements the **Claim-Check Pattern** with **PostgreSQL**, allowing users to safely navigate away or refresh the page while their resume processes without losing data.
* **Privacy-First AI:** Runs entirely on local LLMs via Ollama—no sensitive resume data is sent to cloud APIs.
* **Smart Parsing:** Extracts raw text natively from `.pdf` and `.docx` files via Apache PDFBox and POI.
* **Deep ATS Analysis:** Evaluates resumes for structural hierarchies, missing keywords, and readability constraints.
* **Dynamic Document Generation:** Re-compiles the AI-optimized text back into downloadable PDF or Word formats.
* **Provider-Agnostic Engine:** The backend is designed to swap between local models (Ollama) or cloud models (OpenAI) without altering the core domain logic.

---

## 💻 Tech Stack
**Frontend Layer**
* React 18
* TypeScript
* Vite
* Axios (HTTP Client for Database Polling)

**Backend Core & Infrastructure**
* Java 17+ / Spring Boot 3.x
* RabbitMQ (AMQP Message Broker)
* PostgreSQL & Spring Data JPA (State Management)
* Docker & Docker Compose (Infrastructure Orchestration)
* LangChain4j (LLM Orchestration)
* Ollama (Local AI Execution Engine)
* Apache PDFBox & Apache POI (Document Parsing)

---

## 🏛️ Architectural Integrity: Hexagonal Architecture

The backend completely decouples the **Core Domain** (business logic) from the **Infrastructure** (web, databases, message queues) using the Ports and Adapters pattern.

* **The Core Domain:** Contains the pure Java logic (`OptimizeResumeUseCase`). It knows absolutely nothing about Spring Boot, RabbitMQ, or PostgreSQL.
* **Inbound (Driving) Adapters:**
  * The `AtsController` receives HTTP requests, saves a pending state to PostgreSQL, and acts as a **Publisher** to RabbitMQ.
  * The `ResumeOptimizationWorker` (`@RabbitListener`) is a secondary inbound adapter. It consumes messages from the queue and triggers the Core Domain, completely detached from the web request cycle.
* **Outbound (Driven) Adapters:** When the core domain needs to interact with the outside world (e.g., calling the AI, generating a file), it defines an Outbound Port. The infrastructure layer implements these ports, ensuring the Core never directly imports external libraries.

---

## 🧩 Enterprise Architecture & Design Patterns

To maintain high availability and code maintainability, this system utilizes several enterprise design patterns:

### 1. The Claim-Check Pattern (Database Polling)
Because LLM processing can take 30-60 seconds, the frontend cannot hold a synchronous HTTP connection open.
* When a resume is submitted, the API instantly returns a HTTP 202 (Accepted) with a unique `trackingId`.
* The React frontend initiates a non-blocking **Polling Loop**, pinging a `/status` endpoint every 3 seconds.
* Once the background RabbitMQ worker finishes the LLM generation, it updates the PostgreSQL record, and the frontend resolves the UI with the final downloadable document.

### 2. Competing Consumers & Dead Letter Routing
The background tasks are managed via a **Direct Exchange** in RabbitMQ.
* If traffic spikes, multiple Spring Boot worker instances can be spun up to consume tasks from the single queue in a round-robin fashion (Competing Consumers).
* If a task fails (e.g., a corrupted PDF or LLM timeout), the message is negatively acknowledged (`NACK`) and safely routed to a **Dead Letter Queue (DLQ)**, ensuring zero data loss and enabling easy debugging.

### 3. Registry-Based Strategy Factory (File Processing)
To maintain the Open/Closed Principle (OCP), the system dynamically determines how to extract text or generate documents based on file extensions.
The `FileTextExtractionRegistry` takes a Spring-injected list of strategies. At runtime, it acts as a dynamic factory, iterating through the registry using a `.supports()` method to select the correct extraction strategy (`PdfExtractor` vs `DocxExtractor`) without requiring a hardcoded switch statement.

---

## 🛠️ Getting Started (Local Development)

### 1. Start the Infrastructure (Databases & Message Brokers)
Ensure Docker is running on your machine, then spin up PostgreSQL and RabbitMQ:
```bash
docker compose up -d
```
*(RabbitMQ Management UI will be available at `http://localhost:15672`)*

### 2. Start the Local AI Engine
You must have [Ollama](https://ollama.com/) installed. Open a terminal and pull your preferred model:
```bash
ollama run mistral
# or: ollama run llama3
```

### 3. Start the Spring Boot Backend
Navigate to the root directory of the backend project.
```bash
./mvnw spring-boot:run
```
*The server will start on `http://localhost:8080`*

### 4. Start the React Frontend
Navigate to the `frontend` directory.
```bash
npm install
npm run dev
```
*Vite will start the dev server on `http://localhost:5173`*

---

## 📝 Resume Bullet Points (For your CV)

* Architected and developed a full-stack, AI-powered ATS resume optimization platform using Spring Boot, React, and local LLMs (Ollama/LangChain4j), strictly adhering to Hexagonal Architecture to decouple core business logic from infrastructure.
* Engineered a distributed, asynchronous messaging pipeline using RabbitMQ, offloading heavy AI processing to background workers and preventing UI thread-blocking during 45+ second LLM execution cycles.
* Designed a highly available message routing system utilizing Direct Exchanges, Competing Consumers, and Dead Letter Queues (DLQ) to ensure zero data loss during prompt failures.
* Implemented the stateless Claim-Check pattern using PostgreSQL and React polling, allowing users to safely navigate away or refresh the application without dropping active AI generation tasks.
* Built a dynamic, registry-based Strategy Factory for file parsing (Apache PDFBox/POI) and document generation, strictly adhering to the Open/Closed Principle (OCP) and eliminating procedural conditional logic.