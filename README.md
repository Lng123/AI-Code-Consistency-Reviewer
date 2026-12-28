# AI Code Consistency Reviewer

An AI-powered code review tool that compares proposed code or GitHub pull requests against existing code to identify potential inconsistencies in naming, implementation patterns, and duplicated logic.

## Overview

As codebases grow, developers can introduce inconsistencies in how similar functionality is implemented. This tool uses AI to compare new code against existing reference code and provide feedback on potential deviations.

Rather than performing a general code review, the focus is on maintaining consistency with patterns already established within a codebase.

## Features

- Review a public GitHub pull request by pasting its link.
- Compare pasted reference code against proposed code.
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
Review Service / PR Review Service  -->  GitHub (PR files)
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

### Install the tools
Install [JDK 21](https://adoptium.net), then Maven and Ollama.

**Windows**
- Ollama: `winget install Ollama.Ollama`, or use [ollama.com/download](https://ollama.com/download).
- Maven: unzip the binary zip from [maven.apache.org](https://maven.apache.org/download.cgi) and add its `bin` folder to `Path`.
- Set `JAVA_HOME` to your JDK folder (the Adoptium installer can do this).

**macOS**
- Ollama: install the app from [ollama.com/download](https://ollama.com/download) and open it once.
- Maven: `brew install maven` (needs [Homebrew](https://brew.sh)).

**Linux (Ubuntu or Debian)**
- Ollama: `curl -fsSL https://ollama.com/install.sh | sh`
- Maven: `sudo apt update && sudo apt install maven`

Open a new terminal and check: `java -version`, `mvn -v` (should show Java 21 or later) and `ollama --version`.

### Run the app
In the project folder:

1. `ollama pull qwen2.5-coder:7b` (a download of several GB)
2. `mvn test`
3. `mvn spring-boot:run`
4. Open http://localhost:8080

Use another model with the `OLLAMA_MODEL` environment variable.

## Usage

**Pull request:** paste a public PR link and click **Review PR**.
- Reviews up to 5 changed Java files and lists any it skips.
- Compares each file with its previous version and up to 2 related files, chosen by class-name suffix (such as `*Service.java`).
- GitHub allows about 60 unauthenticated API requests an hour; each review uses 3.

**Paste code:** enter existing and proposed code, up to 8,000 characters each.

## Try it
Existing:

    public void validatePayment(Payment payment) {
        if (payment == null) throw new PaymentValidationException("Payment is required");
    }

Proposed:

    public void check_transaction(Payment p) {
        if (p == null) throw new RuntimeException("bad");
    }

Expect naming and exception-handling findings.

## Scope

Supports pasted code and public GitHub PRs (Java files only). It does not post comments, access private repositories, execute submitted code or modify source files. Pasted code and fetched files are analyzed by your local model.

AI-generated findings are intended as recommendations and should be reviewed by a developer.

## Demo
![Review results shipping](/images/shipping_demo.png)

![Review results order](/images/order_demo.png)

![Review results refund](/images/refund_demo.png)

## License

MIT