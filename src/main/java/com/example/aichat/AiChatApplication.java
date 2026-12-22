package com.example.aichat;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.ollama.OllamaChatModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AiChatApplication {

    public static void main(String[] args) {
        ChatModel model = OllamaChatModel.builder()
                .baseUrl(setting("OLLAMA_BASE_URL", "http://localhost:11434"))
                .modelName(setting("OLLAMA_CHAT_MODEL", "llama3.2"))
                .temperature(0.7)
                .build();

        List<ChatMessage> conversation = new ArrayList<>();
        conversation.add(SystemMessage.from(
                "You are a helpful AI assistant. Answer clearly, accurately, and concisely."));

        System.out.println("AI Chat Application");
        System.out.println("Type 'exit' or 'quit' to stop.");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nYou: ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }
                if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                    System.out.println("Goodbye!");
                    break;
                }

                conversation.add(UserMessage.from(input));
                try {
                    ChatResponse response = model.chat(conversation);
                    AiMessage answer = response.aiMessage();
                    conversation.add(answer);
                    System.out.println("AI: " + answer.text());
                } catch (RuntimeException e) {
                    conversation.remove(conversation.size() - 1);
                    System.err.println("Could not get a response from Ollama: " + e.getMessage());
                    System.err.println("Check that Ollama is running and the configured model is installed.");
                }
            }
        }
    }

    private static String setting(String environmentVariable, String defaultValue) {
        String value = System.getenv(environmentVariable);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
