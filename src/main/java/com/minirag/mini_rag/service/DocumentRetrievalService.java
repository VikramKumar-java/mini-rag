package com.minirag.mini_rag.service;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.ai.document.Document;
import java.util.List;

@Service
public class DocumentRetrievalService {
    private final VectorStore vectorStore;

    public DocumentRetrievalService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public String retrieveDocuments(String query) {

        SearchRequest searchRequest = SearchRequest.builder()
                .topK(3)
                .similarityThreshold(0.5)
                .query(query)
                .build();

        List<Document> documents =
                vectorStore.similaritySearch(searchRequest);

        List<String> documentList = documents.stream()
                .map(Document::getText)
                .toList();

        return String.join("\n", documentList);
    }
}
