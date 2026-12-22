# AI Chat Application Architecture

## 1. Purpose

The AI Chat Application is a console-based conversational assistant. It accepts user messages, sends them with prior conversation context to an Ollama-hosted large language model through LangChain4j, and displays the generated response.

## 2. High-Level Architecture

```mermaid
flowchart LR
    U[User] --> C[Console Interface]
    C --> CM[Conversation Manager]
    CM --> LC4J[LangChain4j ChatModel abstraction]
    LC4J --> OM[OllamaChatModel]
    OM --> OL[Ollama Server]
    OL --> LLM[Local LLM<br/>llama3.2 by default]
    LLM --> OL
    OL --> OM
    OM --> CM
    CM --> C
    C --> U
```

## 3. Main Components

| Component | Responsibility |
|---|---|
| `AiChatApplication` | Application entry point, console loop, error handling, and conversation orchestration |
| Conversation message list | Stores system, user, and AI messages in chronological order |
| `SystemMessage` | Defines assistant behavior and response style |
| `UserMessage` | Represents each user prompt |
| `AiMessage` | Represents each model response |
| `ChatModel` | LangChain4j model abstraction used by the application |
| `OllamaChatModel` | LangChain4j integration that communicates with Ollama |
| Ollama server | Hosts and executes the local LLM |

## 4. Runtime Flow

1. The application starts and reads optional environment configuration.
2. An `OllamaChatModel` is created with the configured base URL, model name, and temperature.
3. A system message is added to the conversation list.
4. The console reads a user message.
5. The message is converted into a LangChain4j `UserMessage` and appended to the conversation.
6. The complete conversation is sent to the chat model.
7. Ollama generates a response using the configured LLM.
8. The response is converted into an `AiMessage`, appended to the conversation, and displayed.
9. Steps 4-8 repeat until the user enters `exit` or `quit`.

## 5. Architectural Layers

```text
+---------------------------------------------------+
| Presentation Layer                                |
| Console input/output                              |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| Application Layer                                 |
| Conversation state and chat orchestration         |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| AI Integration Layer                              |
| LangChain4j ChatModel and OllamaChatModel         |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| External Model Runtime                            |
| Ollama server and local LLM                       |
+---------------------------------------------------+
```

## 6. State Management

Conversation state is stored in memory as a `List<ChatMessage>`. This design is simple and appropriate for a demonstration console application. State is not persisted when the application exits.

If a model call fails, the user message that triggered the failure is removed from the conversation. This prevents an unanswered message from corrupting subsequent conversational context.

## 7. Configuration

| Environment variable | Default | Purpose |
|---|---|---|
| `OLLAMA_BASE_URL` | `http://localhost:11434` | Ollama server address |
| `OLLAMA_CHAT_MODEL` | `llama3.2` | Ollama chat model name |

## 8. Design Decisions

- **Synchronous console interaction:** Keeps the control flow simple and easy to understand.
- **LangChain4j abstraction:** Avoids direct dependency on Ollama HTTP APIs and makes it easier to replace the model provider.
- **In-memory history:** Suitable for a single-user console session without database complexity.
- **Local model execution:** User prompts remain on the machine running Ollama rather than being sent to a cloud provider.

## 9. Error Handling

Model invocation errors are caught at the application boundary. The application prints an actionable message asking the user to verify that Ollama is running and the configured model is installed.

## 10. Extension Points

Possible future enhancements include:

- Streaming responses token by token
- Persistent chat history using a LangChain4j chat memory store
- Conversation windowing or summarization to control token usage
- Multiple user sessions using chat memory providers
- Authentication and multi-user web interfaces
- Observability using LangChain4j model listeners
