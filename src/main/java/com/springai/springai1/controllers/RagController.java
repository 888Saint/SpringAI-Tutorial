package com.springai.springai1.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;

import java.util.List;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public RagController(VectorStore vectorStore, ChatClient chatClient) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
    }

    @GetMapping("/search")
    public List<Document> search(@RequestParam String query) {

        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .build()
        );
    }

//    @GetMapping("/ask")
//    public String ask(@RequestParam String query) {
//
//        List<Document> documents = vectorStore.similaritySearch(
//                SearchRequest.builder()
//                        .query(query)
//                        .topK(3)
//                        .build()
//        );
//
//        String context = documents.stream()
//                .map(Document::getText)
//                .reduce("", (a, b) -> a + "\n" + b);
//
//        return chatClient.prompt()
//                .user("""
//                    Answer the question using ONLY the context below.
//
//                    Context:
//                    %s
//
//                    Question:
//                    %s
//                    """.formatted(context, query))
//                .call()
//                .content();
//    }

    @GetMapping("/ask")
    public String ask(@RequestParam String query) {

        return chatClient.prompt()
                .advisors(
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .build()
                )
                .user(query)
                .call()
                .content();
    }
}