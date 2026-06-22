package com.ape.ats.resume_optimizer.infrastructure.outbound.llm.engine;

import com.ape.ats.resume_optimizer.application.ports.outbound.LlmClientPort;
import com.ape.ats.resume_optimizer.domain.model.AtsReport;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@ConditionalOnProperty(name = "ai.framework", havingValue = "spring-ai")
public class SpringAiAdapter implements LlmClientPort {

    /*private final ChatClient chatClient; // Spring AI's equivalent to ChatModel

    public SpringAiAdapter(ChatClient chatClient) {
        this.chatClient = chatClient;
    }*/

    // Implementation of evaluate() using Spring AI's syntax
    @Override
    public AtsReport evaluate(String rawResumeText, Optional<String> jobDescriptionText, String modelName) {
        return null;
    }
}
