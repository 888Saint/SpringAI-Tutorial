package com.springai.springai1.advisors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

@Component
public class MyCustomAdvisor implements CallAdvisor {


    private static final Logger logger = LoggerFactory.getLogger(MyCustomAdvisor.class);

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {

        long startTime = System.currentTimeMillis();
        ChatClientResponse response = callAdvisorChain.nextCall(chatClientRequest);
        long duration = System.currentTimeMillis() - startTime;
        logger.info("Call duration: {} ms | Prompt : {}", duration, chatClientRequest.prompt().getUserMessage().getText());
        return response;
    }

    @Override
    public String getName() {
        return "MyCustomAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
