package com.minirag.mini_rag.service;

import com.minirag.mini_rag.helper.Helper;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentIngestionService {
    private final Helper helper;
    private final TokenTextSplitter tokenTextSplitter;
    private final VectorStore vectorStore;

    public DocumentIngestionService(Helper helper, TokenTextSplitter tokenTextSplitter, VectorStore vectorStore) {
        this.helper = helper;
        this.tokenTextSplitter = tokenTextSplitter;
        this.vectorStore = vectorStore;
    }

    public int loadDocuments() {
        List<Document> document = helper.getDocuments();
        List<Document> chunks = tokenTextSplitter.apply(document);
        vectorStore.add(chunks);
        return chunks.size();

    }
}
