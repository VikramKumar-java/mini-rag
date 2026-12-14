package com.minirag.mini_rag.controller;

import com.minirag.mini_rag.service.RagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rag")
public class RagController {
    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }
    @GetMapping("/ask")
    public String askQuestion(@RequestParam String query) {

        return ragService.generateAnswer(query);
    }
}
