package com.minirag.mini_rag.service;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.core.io.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Map;


@Service
public class RagService {
    @Value("classpath:prompts/system.st")
    private Resource systemResource;
    @Value("classpath:prompts/user.st")
    private Resource userResource;
    private final ChatClient chatClient;
    private final DocumentRetrievalService documentRetrievalService;

    public RagService(ChatClient chatClient, DocumentRetrievalService documentRetrievalService) {
        this.chatClient = chatClient;
        this.documentRetrievalService = documentRetrievalService;
    }

    public String generateAnswer(String query) {

        String context = documentRetrievalService.retrieveDocuments(query);
        if(context == null || context.isBlank()){
            return "I dont have enough information in the provided documents";
        }
        PromptTemplate systemPromptTemplate = new PromptTemplate(systemResource);
        String systemPrompt = systemPromptTemplate.create().getContents();
        PromptTemplate userPromptTemplate = new PromptTemplate(userResource);
        String userPrompt = String.valueOf(userPromptTemplate.create(Map.of(
                "context", context,
                "query", query
        )));
        return chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .content();
    }
}
