package com.springai.springai1.controllers;

import com.springai.springai1.tools.WeatherTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/tool")
public class ToolController {

    private final ChatClient chatClient;
    private final WeatherTool weatherTool;

    public ToolController(ChatClient.Builder builder, WeatherTool weatherTool) {
        this.chatClient = builder.build();
        this.weatherTool = weatherTool;
    }

    @GetMapping("/weather")
    public String getWeatherHandler(@RequestParam(name = "query") String query) {
        return chatClient
                .prompt()
                .user(query)
                .tools(weatherTool)
                .call()
                .content();
    }
}
