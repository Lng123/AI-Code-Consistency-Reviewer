# AI Code Consistency Reviewer

An AI-powered code review tool that compares proposed code against existing code to identify potential inconsistencies in naming, implementation patterns, and duplicated logic.

## Overview

As codebases grow, developers can introduce inconsistencies in how similar functionality is implemented. This tool uses AI to compare new code against existing reference code and provide feedback on potential deviations.

Rather than performing a general code review, the focus is on maintaining consistency with patterns already established within a codebase.

## Features

- Compare existing reference code against proposed code.
- Identify potential naming inconsistencies.
- Flag potentially duplicated logic.
- Highlight differences in implementation patterns.
- Generate structured findings with severity levels and recommendations.

## Technology Stack

- **Backend:** Java 21, Spring Boot 3
- **Frontend:** HTML, CSS, JavaScript
- **AI:** Ollama (local LLM)
- **API:** REST
- **Build:** Maven

## Architecture

The application uses a Spring Boot backend to handle review requests and coordinate AI analysis through Ollama. A lightweight frontend provides the interface for submitting code and viewing review results.

```text
Frontend
   |
   v
Spring Boot REST API
   |
   v
Review Service
   |
   v
AI Service
   |
   v
Ollama (Local LLM)
   |
   v
Structured Review Findings
```

## Getting Started

### Prerequisites

- Java 21 or later
- Maven
- [Ollama](https://ollama.com/) installed with a compatible model downloaded

### Running the Application

1. Start Ollama and ensure the configured model is available.
2. Run the Spring Boot application:

```bash
mvn spring-boot:run
```

3. Open the application in your browser at:

```text
http://localhost:8080
```

## Scope

This MVP focuses on comparing manually supplied reference and proposed code. It does not execute submitted code or modify source files.

AI-generated findings are intended as recommendations and should be reviewed by a developer.

## License

MIT