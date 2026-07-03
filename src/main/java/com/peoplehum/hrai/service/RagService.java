package com.peoplehum.hrai.service;

import com.peoplehum.hrai.dto.ChatResponse;
import com.peoplehum.hrai.dto.DocumentIngestRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Core RAG (Retrieval-Augmented Generation) pipeline.
 *
 * Flow for ingestion:
 *   raw text -> chunk (TokenTextSplitter) -> embed -> store in VectorStore
 *
 * Flow for answering a question:
 *   question -> embed -> similarity search in VectorStore -> take top-K chunks
 *   -> build a grounded prompt -> send to ChatClient (LLM) -> return answer
 *
 * This is the same pattern used for "agentic" knowledge assistants: the LLM
 * only reasons over retrieved, trusted context instead of hallucinating from
 * its own training data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    private static final int TOP_K_RESULTS = 4;
    private static final double SIMILARITY_THRESHOLD = 0.5;

    /**
     * Splits an incoming HR policy/document into chunks, embeds each chunk,
     * and stores it in the vector store for later retrieval.
     */
    public void ingestDocument(DocumentIngestRequest request) {
        log.info("Ingesting document: {}", request.getTitle());

        Document document = new Document(
                request.getContent(),
                Map.of("title", request.getTitle())
        );

        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> chunks = splitter.apply(List.of(document));

        vectorStore.add(chunks);
        log.info("Document '{}' split into {} chunks and stored", request.getTitle(), chunks.size());
    }

    /**
     * Answers a natural-language question using only the retrieved context
     * (Retrieval-Augmented Generation), so the model stays grounded in the
     * company's actual HR documents rather than guessing.
     */
    public ChatResponse ask(String question) {
        log.info("RAG query received: {}", question);

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(TOP_K_RESULTS)
                .similarityThreshold(SIMILARITY_THRESHOLD)
                .build();

        List<Document> relevantDocs = vectorStore.similaritySearch(searchRequest);

        if (relevantDocs.isEmpty()) {
            return ChatResponse.builder()
                    .answer("I don't have information about that in the HR knowledge base yet. " +
                            "Please contact the HR team directly.")
                    .sourcesUsed(List.of())
                    .build();
        }

        String context = relevantDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n---\n\n"));

        List<String> sourceTitles = relevantDocs.stream()
                .map(doc -> String.valueOf(doc.getMetadata().getOrDefault("title", "Unknown")))
                .distinct()
                .toList();

        String promptText = """
                Context from HR knowledge base:
                %s

                Employee question: %s

                Answer using only the context above.
                """.formatted(context, question);

        String answer = chatClient.prompt()
                .user(promptText)
                .call()
                .content();

        return ChatResponse.builder()
                .answer(answer)
                .sourcesUsed(sourceTitles)
                .build();
    }
}
