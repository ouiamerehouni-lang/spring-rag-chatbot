package com.s3.genai.chatbot.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// Chat Service Implementation
@Service
public class ChatService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    // Constructor Injection
    public ChatService(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.chatClient = chatClientBuilder
                .defaultSystem("You are a helpful assistant. You must answer using only the provided documents. If the answer is not in the documents, say you do not know.")
                .defaultAdvisors(new MessageChatMemoryAdvisor(new InMemoryChatMemory()))
                .build();
        this.vectorStore = vectorStore;
    }

    // Chat Method
    public String chat(String chatId, String userMessage, Set<String> selectedFiles) {
        // Prepare Filter
        String filterExpression = "";
        if (selectedFiles != null && !selectedFiles.isEmpty()) {
            String files = selectedFiles.stream()
                    .map(f -> "'" + f + "'")
                    .collect(Collectors.joining(", "));
            filterExpression = "filename IN [" + files + "]";
        }

        // Retrieval and Generation
        return chatClient.prompt()
                .user(userMessage)
                .advisors(new QuestionAnswerAdvisor(vectorStore, SearchRequest.defaults()
                        .withFilterExpression(filterExpression)))
                .advisors(a -> a.param(MessageChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, chatId))
                .call()
                .content();
    }
}
