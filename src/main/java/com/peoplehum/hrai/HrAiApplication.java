package com.peoplehum.hrai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the HR AI Project.
 *
 * This application demonstrates:
 *  - Classic Spring Boot REST CRUD (Employee management)
 *  - JPA + MySQL persistence
 *  - A Retrieval-Augmented-Generation (RAG) chatbot built with Spring AI,
 *    used to answer employee questions about HR policies.
 */
@SpringBootApplication
public class HrAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(HrAiApplication.class, args);
    }
}
