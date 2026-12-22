# AI Chat Application

A console-based AI chat application built with Java, LangChain4j, and Ollama. The application accepts user questions, sends the conversation to a local large language model, and displays generated responses while preserving conversation context.

## Technologies

- Java 17+
- Maven
- LangChain4j 1.25.0
- Ollama

## Prerequisites

Install and start Ollama, then pull the chat model:

```bash
ollama pull llama3.2
ollama serve
```

## Run

```bash
mvn compile exec:java
```

Type a question at the `You:` prompt. Type `exit` or `quit` to stop.

## Configuration

The application uses these optional environment variables:

```bash
export OLLAMA_BASE_URL=http://localhost:11434
export OLLAMA_CHAT_MODEL=llama3.2
```

## Example

```text
You: Explain dependency injection in simple words.
AI: Dependency injection means giving an object the things it needs...
```
