package com.springai.springai1.tools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
@Slf4j
public class WeatherTool {

    private final RestClient restClient;
    private final String tavilyApiKey;

    public WeatherTool(RestClient.Builder builder, @Value("${tavily.api-key}") String tavilyApiKey) {
        this.restClient = builder
                .baseUrl("https://api.tavily.com/search")
                .defaultHeader("Content-Type", "application/json")
                .build();
        this.tavilyApiKey = tavilyApiKey;
    }

    @Tool(description = "Get the current weather for a given city.")
    public String getWeather(@ToolParam(description = "city name") String city)
    {
        if (tavilyApiKey.isBlank()) {
            throw new IllegalStateException("TAVILY_API_KEY must be configured to use the weather tool.");
        }

        log.info("Tool calling for getting weather...");

        Map<String, Object> response = restClient.post()
                .body(Map.of(
                        "api_key", tavilyApiKey,
                        "query", "current weather in " + city + " today temperature conditions",
                        "include_answer", true))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        log.info("Weather Response : {}", response);

        Object answer = response != null ? response.get("answer") : null;
        return answer != null ? answer.toString() : "No weather information available.";
    }
}
