package com.springai.springai1.configs;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.util.List;

@Component
public class DocumentLoader {

    private final VectorStore vectorStore;


    public DocumentLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void loadDocuments() throws Exception {

        String content = Files.readString(
                new ClassPathResource("docs/company.txt")
                        .getFile()
                        .toPath()
        );

        Document document = new Document(content);

        vectorStore.add(List.of(document));

        System.out.println("Company document loaded into Vector Store.");
    }
}
