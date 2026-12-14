package com.minirag.mini_rag.controller;

import com.minirag.mini_rag.dto.SearchRequestDto;
import com.minirag.mini_rag.service.DocumentRetrievalService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
public class DocumentRetrievalController {

    private final DocumentRetrievalService documentRetrievalService;

    public DocumentRetrievalController(
            DocumentRetrievalService documentRetrievalService) {
        this.documentRetrievalService = documentRetrievalService;
    }

    @PostMapping
    public String searchDocuments(@RequestBody SearchRequestDto request) {

        return documentRetrievalService.retrieveDocuments(request.query());
    }
}