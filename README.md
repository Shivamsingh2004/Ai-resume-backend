# ResumeIntellect Backend (Spring Boot)

This repository contains the backend services for the ResumeIntellect AI application. Built with Spring Boot 3, it provides secure, stateless API endpoints to ingest resumes, parse texts, and leverage NVIDIA's Llama 3.1 70B AI model (via the NIM API) to generate ATS scores, comprehensive critiques, and tailored job-specific resumes.

## Technology Stack
- **Java 21 & Spring Boot 3.3.1**: Core framework and application server.
- **Spring Security & JWT**: Stateless authentication and route protection.
- **MongoDB Atlas**: Cloud NoSQL database.
- **Apache PDFBox & POI**: Parsing text from PDF and DOCX documents.
- **OpenAI Compatible Client (NVIDIA NIM)**: AI integrations for NLP processing.

## Getting Started

### Prerequisites
- Java 21+
- Maven
- MongoDB (Local or Atlas)
- NVIDIA NIM API Key (or OpenAI API Key)

### Local Environment Setup
Set up the following variables in `application-dev.yml` (or as system environment variables):
- `MONGODB_URI`
- `JWT_SECRET`
- `OPENAI_API_KEY`

### Running the Application
```bash
./mvnw clean compile
./mvnw spring-boot:run
```
The server will start on port `8080`.

## API Documentation
The API contains auto-generated Swagger documentation available via SpringDoc. Once the application is running, visit:
`http://localhost:8080/swagger-ui.html`

## Deployment (Render)
This backend is fully configured for zero-downtime deployment on Render. It dynamically binds to `${PORT}` and uses custom CORS configurations to allow secure cross-origin requests from the Vercel frontend. Ensure that you set `SPRING_PROFILES_ACTIVE=prod` in your Render Environment Variables.
