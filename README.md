# AI-Powered ATS Resume Optimizer

An enterprise-grade, full-stack web application that leverages local Large Language Models (LLMs) to analyze and optimize resumes against specific Job Descriptions. It extracts text from raw files, evaluates structural formatting and keyword matching, and generates downloadable, ATS-optimized documents.

This project was built with a strict focus on **Clean Architecture**, specifically adhering to the **Hexagonal (Ports and Adapters) Architecture** to completely isolate the core business domain from infrastructure and framework concerns.

## 🚀 Features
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
* Vite (Build Tooling)
* Axios (HTTP Client)

**Backend Core & Infrastructure**
* Java 17+ / Spring Boot 3.x
* LangChain4j (LLM Orchestration)
* Ollama (Local AI Execution Engine)
* Apache PDFBox & Apache POI (Document Parsing & Generation)

---

## 🏛️ Architectural Integrity: Hexagonal Architecture

The backend completely decouples the **Core Domain** (business logic) from the **Infrastructure** (web, databases, external APIs) using the Ports and Adapters pattern.

* **The Core Domain (`domain` and `application` layers):** Contains the `AtsWorkflowService` and pure Java records (`OptimizationRequest`, `AtsResult`). It knows absolutely nothing about Spring Boot, HTTP requests, or the filesystem. It only speaks through defined interfaces (Ports).
* **Inbound (Driving) Adapters:** The `AtsOptimizerController` acts as the web adapter. It translates HTTP `multipart/form-data` requests into pure Java `OptimizationRequest` objects before passing them to the Inbound Port (`OptimizeResumeUseCase`).
* **Outbound (Driven) Adapters:** When the core domain needs to interact with the outside world (e.g., calling the AI, generating a file), it defines an Outbound Port (e.g., `DocumentGeneratorPort`). The infrastructure layer implements these ports, ensuring the Core never directly imports libraries like LangChain4j or Apache PDFBox.

---

## 🧩 Design Patterns Used

To maintain the Open/Closed Principle (OCP) and eliminate messy `if/else` procedural logic, this project heavily utilizes a **Registry-Based Strategy Factory**.

### 1. Inbound Document Parsing (Strategy + Factory + Registry)
When a user uploads a file, the system must dynamically determine how to extract the text based on the file extension.

* **The Strategy:** A common `SpecificFileExtractor` interface defines the contract.
* **The Concrete Implementations:** `PdfExtractor` (using PDFBox) and `DocxExtractor` (using POI) encapsulate the messy extraction logic.
* **The Registry & Factory:** The `FileTextExtractionRegistry` takes a Spring-injected `List<SpecificFileExtractor>`. At runtime, it acts as a dynamic factory, iterating through the registry using the `.supports(filename)` method to select the correct extraction strategy without requiring a hardcoded switch statement.

**Example Implementation:**
```java
public String extractText(MultipartFile file) {
    String filename = file.getOriginalFilename();
    return extractors.stream()
            .filter(extractor -> extractor.supports(filename))
            .findFirst()
            .map(extractor -> extractor.extract(file))
            .orElseThrow(() -> new IllegalArgumentException("Unsupported file type."));
}
```

### 2. Outbound Document Generation
The exact same triad of patterns is used for creating the final document. The core domain requests a file by passing an enum (`DocumentFormat.PDF`). The infrastructure's `DocumentGeneratorAdapter` loops through a registry of format-specific generators (e.g., `PdfGeneratorStrategy`) to compile the binary bytes, keeping the rendering logic beautifully isolated.

---

## 🛠️ Getting Started (Local Development)

### 1. Start the Local AI Engine
You must have [Ollama](https://ollama.com/) installed on your machine. Open a terminal and pull your preferred model:
```bash
ollama run mistral
# or: ollama run llama3
```

### 2. Start the Spring Boot Backend
Navigate to the root directory of the backend project.
```bash
./mvnw spring-boot:run
```
*The server will start on `http://localhost:8080`*

### 3. Start the React Frontend
Navigate to the `frontend` directory.
```bash
npm install
npm run dev
```
*Vite will start the dev server, typically on `http://localhost:5173`*