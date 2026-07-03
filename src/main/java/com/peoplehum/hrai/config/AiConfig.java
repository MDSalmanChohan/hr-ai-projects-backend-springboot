package com.peoplehum.hrai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires up the building blocks for the RAG pipeline:
 *  - ChatClient: fluent wrapper around the LLM (OpenAI-compatible here, swappable)
 *  - VectorStore: in-memory store for embeddings (swap for PGVector/Elasticsearch/Redis in production)
 *
 * In production you would replace SimpleVectorStore with a persistent store, e.g.:
 *   PgVectorStore, RedisVectorStore, or ElasticsearchVectorStore
 * Spring AI keeps the same VectorStore interface across all of them, so the
 * rest of the RAG service code below does not need to change.
 */
@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultSystem("""
                        You are the peopleHum HR Assistant. Answer employee questions
                        ONLY using the context provided to you. If the answer is not
                        contained in the context, say you don't have that information
                        and suggest contacting the HR team. Keep answers concise and
                        professional.
                        """)
                .build();
    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        // SimpleVectorStore keeps embeddings in memory - great for learning/demo.
        // Swap this bean for a persistent VectorStore implementation in production.
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
