package com.peoplehum.hrai.controller;

import com.peoplehum.hrai.dto.ChatRequest;
import com.peoplehum.hrai.dto.ChatResponse;
import com.peoplehum.hrai.dto.DocumentIngestRequest;
import com.peoplehum.hrai.service.RagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes the AI-powered HR assistant.
 *
 *  POST /api/v1/ai/documents  -> ingest an HR policy document into the vector store
 *  POST /api/v1/ai/ask        -> ask a question, answered via RAG
 */
@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class ChatController {

    private final RagService ragService;

    @PostMapping("/documents")
    public ResponseEntity<String> ingestDocument(@Valid @RequestBody DocumentIngestRequest request) {
        ragService.ingestDocument(request);
        return ResponseEntity.ok("Document ingested successfully: " + request.getTitle());
    }

    @PostMapping("/ask")
    public ResponseEntity<ChatResponse> ask(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(ragService.ask(request.getQuestion()));
    }
}
