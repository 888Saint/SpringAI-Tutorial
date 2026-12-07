package com.springai.springai1.controllers;

import com.springai.springai1.dtos.ActorFilms;
import com.springai.springai1.dtos.LanguageAnalysis;
import com.springai.springai1.dtos.ProjectIdea;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/ai")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder) {

        this.chatClient = builder
                //.defaultSystem("You are a helpful AI assistant. You are expected to answer the questions related to the given domain" +
                       // "Any question outside the domain, decline it by responding: 'I specialize in given {domain}. This query falls outside the scope of my domain.")
                .build();
    }

    @Value("classpath:/prompts/prompt1.st")
    private Resource promptResource;

    @GetMapping("/ask")
    public String ask() {
        return this.chatClient
                .prompt()
                .user("Hey, What is Spring AI?")
                .call()
                .content();
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream() {
        return this.chatClient
                .prompt()
                .user("Hey, What is Spring AI?")
                .stream()
                .content();
    }

    @GetMapping("/ask2")
    public String ask2(@RequestParam String domain, @RequestParam String question) {
        String promptTemplate = """
                You are a world-class expert in {domain}.
                Answer the following question clearly & concisely.
                Question: {question}
                """;

        return chatClient
                .prompt()
                .user(u -> u.text(promptTemplate)
                        .param("domain", domain).param("question", question))
                .call()
                .content();

    }

    @GetMapping("/ask3")
    public String ask3(@RequestParam String domain, @RequestParam String question) {
        PromptTemplate promptTemplate = new PromptTemplate(promptResource);

        Prompt prompt = promptTemplate.create(Map.of("domain", domain, "question", question));

        return chatClient
                .prompt(prompt)
                .call()
                .content();

    }

    @GetMapping("/structuredAsk")
    public ActorFilms structuredAsk() {
        ActorFilms entity = chatClient
                .prompt()
                .user("Generate the filmography of a random actor")
                .call()
                .entity(ActorFilms.class);
        log.info("Received structured response: {}", entity);
        return entity;
    }

    @GetMapping("/analyzeLanguage")
    public LanguageAnalysis analyzeLanguage(@RequestParam String language) {
        var converter = new BeanOutputConverter<>(LanguageAnalysis.class);

        return chatClient
                .prompt()
                .user(u -> u.text("""
                        Analyze the programming language: "{language}".
                        Popularity Score should be between 1-10. 1 is low and 10 is high.
                        Learning Difficulty should be one of the following: Easy, Medium, Hard.
                        {format}
                        """)
                        .param("language", language)
                        .param("format", converter.getFormat()))
                .call()
                .entity(converter);
    }

    @GetMapping("/suggestProjects")
    public List<ProjectIdea> suggestProjects(@RequestParam String TechStack) {
        var converter = new BeanOutputConverter<>(
                new ParameterizedTypeReference<List<ProjectIdea>>() {
                }
        );

        return chatClient
                .prompt()
                .user(u -> u.text("""
                        Suggest 3 beginner project ideas for a developer using {techStack}.

                        {format}
                        """)
                        .param("techStack", TechStack)
                        .param("format", converter.getFormat()))
                .call()
                .entity(converter);
    }

    @GetMapping("/ask4")
    public String ask4(@RequestParam String message)
    {
        return this.chatClient
                .prompt()
                .user(message)
                .call()
                .content();
    }
}
;