package com.minirag.mini_rag.controller;

import com.minirag.mini_rag.service.DocumentIngestionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DocumentController {
    private final DocumentIngestionService documentIngestionService;

    public DocumentController(DocumentIngestionService documentIngestionService) {
        this.documentIngestionService = documentIngestionService;
    }
    @PostMapping("/load")
    public Map<String, Object> loadDocuments() {
        int totalChunks = documentIngestionService.loadDocuments();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Documents loaded successfully");
        response.put("totalChunks", totalChunks);

        return response;
    }
}
